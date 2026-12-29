"use client";

import { useEffect, useState } from "react";
import { AlertCircle, CheckCircle2, CreditCard, FileText, ShieldCheck } from "lucide-react";
import {
  createBillingOrder,
  downloadOrgInvoicePdf,
  downloadOrgNotePdf,
  getBillingEntitlement,
  getBillingLegalEntity,
  getBillingOrderStatus,
  getBillingUsage,
  listBillingPlans,
  listOrgFinancialNotes,
  listOrgInvoices,
  listOrgPayments,
  listOrgSubscriptions,
  type BillingUsageSummaryDto,
  type EntitlementSnapshotDto,
  type FinancialNoteDto,
  type InvoiceDto,
  type OrganisationSubscriptionDto,
  type PaymentRecordDto,
  type SubscriptionPlanDto,
} from "@/lib/api";

declare global {
  interface Window {
    Cashfree?: (opts: { mode: "sandbox" | "production" }) => {
      checkout: (params: { paymentSessionId: string; redirectTarget?: "_self" | "_modal" }) => Promise<unknown>;
    };
  }
}

function loadCashfreeSdk(): Promise<boolean> {
  if (typeof window === "undefined") return Promise.resolve(false);
  if (window.Cashfree) return Promise.resolve(true);
  return new Promise((resolve) => {
    const script = document.createElement("script");
    script.src = "https://sdk.cashfree.com/js/v3/cashfree.js";
    script.async = true;
    script.onload = () => resolve(Boolean(window.Cashfree));
    script.onerror = () => resolve(false);
    document.body.appendChild(script);
  });
}

export default function CustomerBillingPage() {
  const [entitlement, setEntitlement] = useState<EntitlementSnapshotDto | null>(null);
  const [plans, setPlans] = useState<SubscriptionPlanDto[]>([]);
  const [subscriptions, setSubscriptions] = useState<OrganisationSubscriptionDto[]>([]);
  const [invoices, setInvoices] = useState<InvoiceDto[]>([]);
  const [notes, setNotes] = useState<FinancialNoteDto[]>([]);
  const [payments, setPayments] = useState<PaymentRecordDto[]>([]);
  const [usage, setUsage] = useState<BillingUsageSummaryDto | null>(null);
  const [legalEntity, setLegalEntity] = useState<{ legalName: string; gstin: string; address: string }>({
    legalName: "COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED",
    gstin: "",
    address: "",
  });
  const [gstin, setGstin] = useState("");
  const [placeOfSupply, setPlaceOfSupply] = useState("");
  const [billingAddress, setBillingAddress] = useState("");
  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const [checkoutState, setCheckoutState] = useState<"IDLE" | "PENDING" | "VERIFIED" | "FAILED" | "CANCELLED">("IDLE");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [submittingCode, setSubmittingCode] = useState<string | null>(null);

  async function reloadBilling() {
    const [ent, pl, subs, inv, nts, pay, usg, legal] = await Promise.all([
      getBillingEntitlement(),
      listBillingPlans(),
      listOrgSubscriptions(),
      listOrgInvoices(),
      listOrgFinancialNotes().catch(() => []),
      listOrgPayments().catch(() => []),
      getBillingUsage().catch(() => null),
      getBillingLegalEntity().catch(() => ({
        legalName: "COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED",
        gstin: "",
        address: "",
      })),
    ]);
    setEntitlement(ent);
    setPlans(pl);
    setSubscriptions(subs);
    setInvoices(inv);
    setNotes(nts);
    setPayments(pay);
    setUsage(usg);
    setLegalEntity(legal);
  }

  useEffect(() => {
    let active = true;
    const params = typeof window !== "undefined" ? new URLSearchParams(window.location.search) : null;
    const returnedOrderId = params?.get("order_id");

    Promise.all([
      getBillingEntitlement(),
      listBillingPlans(),
      listOrgSubscriptions(),
      listOrgInvoices(),
      listOrgFinancialNotes().catch(() => []),
      listOrgPayments().catch(() => []),
      getBillingUsage().catch(() => null),
      getBillingLegalEntity().catch(() => ({
        legalName: "COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED",
        gstin: "",
        address: "",
      })),
    ])
      .then(async ([ent, pl, subs, inv, nts, pay, usg, legal]) => {
        if (!active) return;
        setEntitlement(ent);
        setPlans(pl);
        setSubscriptions(subs);
        setInvoices(inv);
        setNotes(nts);
        setPayments(pay);
        setUsage(usg);
        setLegalEntity(legal);

        if (returnedOrderId) {
          const orderRes = await getBillingOrderStatus(returnedOrderId);
          if (!active) return;
          if (orderRes.paymentState === "VERIFIED") {
            setCheckoutState("VERIFIED");
            setStatusMessage(
              `Payment verified for invoice ${orderRes.invoiceNumber} (₹${Number(orderRes.totalInr).toLocaleString("en-IN")}). Subscription activated.`
            );
          } else if (orderRes.paymentState === "FAILED") {
            setCheckoutState("FAILED");
            setErrorMessage(`Payment failed for order ${orderRes.orderId}. Please retry below.`);
          } else {
            setCheckoutState("PENDING");
            setStatusMessage(`Payment for order ${orderRes.orderId} is currently ${orderRes.paymentState}. Awaiting Cashfree confirmation.`);
          }
        }
      })
      .catch((err) => {
        if (!active) return;
        setErrorMessage(
          err instanceof Error
            ? err.message
            : "Sign in with an active organisation account to load live billing data."
        );
      });
    return () => {
      active = false;
    };
  }, []);

  async function handleSelectPlan(planCode: string) {
    setSubmittingCode(planCode);
    setStatusMessage(null);
    setErrorMessage(null);
    setCheckoutState("PENDING");
    try {
      const res = await createBillingOrder({
        planCode,
        billingGstin: gstin || undefined,
        billingAddress: billingAddress || undefined,
        placeOfSupply: placeOfSupply || undefined,
      });

      if (res.gatewayOrder?.configured && res.gatewayOrder.paymentSessionId) {
        const sdkLoaded = await loadCashfreeSdk();
        if (sdkLoaded && window.Cashfree) {
          const cf = window.Cashfree({ mode: res.gatewayOrder.environmentMode ?? "sandbox" });
          await cf.checkout({
            paymentSessionId: res.gatewayOrder.paymentSessionId,
            redirectTarget: "_self",
          });
          return;
        }
      }

      const gatewayNote =
        res.gatewayOrder && !res.gatewayOrder.configured
          ? ` ${res.gatewayOrder.message}`
          : "";
      setCheckoutState("CANCELLED");
      setStatusMessage(
        `Invoice ${res.invoice.invoiceNumber} created for ₹${Number(res.invoice.totalInr).toLocaleString("en-IN")} (incl. GST).${gatewayNote}`
      );
      await reloadBilling();
    } catch (err) {
      setCheckoutState("FAILED");
      setErrorMessage(err instanceof Error ? err.message : "Could not create subscription order.");
    } finally {
      setSubmittingCode(null);
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Billing, Trial &amp; Invoices
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Manage your 10-day free trial, commercial license upgrades, GST details, and Cashfree checkout.
        </p>
      </div>

      {errorMessage && (
        <div className="flex items-start gap-2 rounded border border-[#FCA5A5] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]">
          <AlertCircle size={18} className="mt-0.5 shrink-0" />
          <span>{errorMessage}</span>
        </div>
      )}

      {statusMessage && (
        <div className="flex items-start gap-2 rounded border border-[#86EFAC] bg-[#F0FDF4] p-4 text-sm text-[#166534]">
          <CheckCircle2 size={18} className="mt-0.5 shrink-0" />
          <span>{statusMessage} (Checkout State: {checkoutState})</span>
        </div>
      )}

      {entitlement && entitlement.inGracePeriod && (
        <div
          role="alert"
          className="flex items-start gap-2 rounded border border-[#FCD34D] bg-[#FFFBEB] p-4 text-sm text-[#92400E]"
        >
          <AlertCircle size={18} className="mt-0.5 shrink-0" />
          <div>
            <strong>3-Day Read-Only Grace Period Active</strong>
            <p className="mt-0.5 text-xs">{entitlement.message}</p>
          </div>
        </div>
      )}

      {entitlement && (
        <section className="rounded border border-[#E4E8EE] border-t-3 border-t-[#F58220] bg-white p-5">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div>
              <span className="font-mono text-xs font-semibold text-[#526075]">
                CURRENT ENTITLEMENT STATUS
              </span>
              <h2 className="mt-1 font-[family-name:var(--font-space-grotesk)] text-xl font-bold text-[#0B1220]">
                {entitlement.status} {entitlement.planName ? `· ${entitlement.planName}` : ""}
              </h2>
              <p className="mt-1 text-sm text-[#526075]">{entitlement.message}</p>
            </div>
            <div className="flex items-center gap-6 font-mono text-xs text-[#172238]">
              <div>
                <div className="text-[#526075]">DAYS REMAINING</div>
                <div className="text-lg font-bold text-[#0B1220]">{entitlement.daysRemaining}</div>
              </div>
              <div>
                <div className="text-[#526075]">IN-BUILT ANTIVIRUS</div>
                <div className="flex items-center gap-1 text-sm font-bold text-[#166534]">
                  <ShieldCheck size={15} />
                  {entitlement.antivirusIncluded ? "INCLUDED" : "STANDARD"}
                </div>
              </div>
            </div>
          </div>
        </section>
      )}

      {usage && (
        <section className="grid gap-4 sm:grid-cols-2">
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="flex justify-between font-mono text-xs text-[#526075]">
              <span>USER SEATS USED</span>
              <span>{usage.currentUsers} / {usage.maxUsers}</span>
            </div>
            <div className="mt-2 h-2 w-full rounded bg-[#E8EDF4]">
              <div
                className="h-2 rounded bg-[#268FE0]"
                style={{ width: `${Math.min(100, usage.maxUsers > 0 ? Math.round((usage.currentUsers / usage.maxUsers) * 100) : 0)}%` }}
              />
            </div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="flex justify-between font-mono text-xs text-[#526075]">
              <span>MANAGED DEVICES</span>
              <span>{usage.currentDevices} / {usage.maxDevices}</span>
            </div>
            <div className="mt-2 h-2 w-full rounded bg-[#E8EDF4]">
              <div
                className="h-2 rounded bg-[#F58220]"
                style={{ width: `${Math.min(100, usage.maxDevices > 0 ? Math.round((usage.currentDevices / usage.maxDevices) * 100) : 0)}%` }}
              />
            </div>
          </div>
        </section>
      )}

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          GST &amp; Billing Details (Optional)
        </h2>
        <div className="mt-3 grid gap-3 sm:grid-cols-3">
          <input
            type="text"
            value={gstin}
            onChange={(e) => setGstin(e.target.value)}
            placeholder="GSTIN (e.g. 21AAAAA0000A1Z5)"
            className="rounded border border-[#D4DCE6] px-3 py-2 text-sm text-[#0B1220]"
          />
          <input
            type="text"
            value={placeOfSupply}
            onChange={(e) => setPlaceOfSupply(e.target.value)}
            placeholder="Place of Supply (State)"
            className="rounded border border-[#D4DCE6] px-3 py-2 text-sm text-[#0B1220]"
          />
          <input
            type="text"
            value={billingAddress}
            onChange={(e) => setBillingAddress(e.target.value)}
            placeholder="Registered Billing Address"
            className="rounded border border-[#D4DCE6] px-3 py-2 text-sm text-[#0B1220]"
          />
        </div>
      </section>

      <section className="grid gap-4 sm:grid-cols-2">
        {plans.map((plan) => (
          <article key={plan.id} className="rounded border border-[#E4E8EE] bg-white p-5">
            <span className="font-mono text-xs font-semibold text-[#F58220]">{plan.code}</span>
            <h3 className="mt-1 font-[family-name:var(--font-space-grotesk)] text-xl font-bold text-[#0B1220]">
              {plan.name}
            </h3>
            <div className="mt-2 font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
              ₹{Number(plan.basePriceInr).toLocaleString("en-IN")}{" "}
              <span className="text-sm font-normal text-[#526075]">
                + {plan.gstRatePct}% GST
              </span>
            </div>
            <p className="mt-2 text-xs text-[#526075]">
              Validity: {plan.totalValidityYears > 0 ? `${plan.totalValidityYears} calendar year(s)` : `${plan.effectiveDurationDays} days`} · Max Users: {plan.maxUsers} · Max Devices:{" "}
              {plan.maxDevices} · In-built Antivirus Included
            </p>
            <button
              type="button"
              onClick={() => handleSelectPlan(plan.code)}
              disabled={submittingCode === plan.code}
              className="mt-4 inline-flex items-center gap-2 rounded bg-[#0B1220] px-4 py-2 text-xs font-semibold text-white hover:bg-[#172238] disabled:opacity-50"
            >
              <CreditCard size={14} />
              {submittingCode === plan.code ? "Initializing Cashfree..." : "Proceed to Cashfree Checkout"}
            </button>
          </article>
        ))}
      </section>

      {usage && (
        <section className="grid gap-4 sm:grid-cols-2">
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="flex justify-between font-mono text-xs text-[#526075]">
              <span>USER SEATS USED</span>
              <span>{usage.currentUsers} / {usage.maxUsers}</span>
            </div>
            <div className="mt-2 h-2 w-full rounded bg-[#E8EDF4]">
              <div
                className="h-2 rounded bg-[#268FE0]"
                style={{ width: `${Math.min(100, usage.maxUsers > 0 ? Math.round((usage.currentUsers / usage.maxUsers) * 100) : 0)}%` }}
              />
            </div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="flex justify-between font-mono text-xs text-[#526075]">
              <span>MANAGED DEVICES</span>
              <span>{usage.currentDevices} / {usage.maxDevices}</span>
            </div>
            <div className="mt-2 h-2 w-full rounded bg-[#E8EDF4]">
              <div
                className="h-2 rounded bg-[#F58220]"
                style={{ width: `${Math.min(100, usage.maxDevices > 0 ? Math.round((usage.currentDevices / usage.maxDevices) * 100) : 0)}%` }}
              />
            </div>
          </div>
        </section>
      )}

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h2 className="flex items-center gap-2 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
            <FileText size={18} />
            Invoices ({invoices.length})
          </h2>
          <span className="font-mono text-[11px] text-[#526075]">
            Issued by {legalEntity.legalName}{legalEntity.gstin ? ` · GSTIN ${legalEntity.gstin}` : ""}
          </span>
        </div>
        <div className="mt-3 overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-[#E4E8EE] font-mono text-[#526075]">
              <tr>
                <th className="py-2 pr-4">Invoice #</th>
                <th className="py-2 pr-4">Plan</th>
                <th className="py-2 pr-4">Subtotal</th>
                <th className="py-2 pr-4">GST</th>
                <th className="py-2 pr-4">Total</th>
                <th className="py-2 pr-4">Status</th>
                <th className="py-2 pr-4">Receipt</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#F1F5F9]">
              {invoices.map((inv) => (
                <tr key={inv.id}>
                  <td className="py-2 pr-4 font-mono font-semibold text-[#0B1220]">{inv.invoiceNumber}</td>
                  <td className="py-2 pr-4 text-[#526075]">{inv.planNameSnapshot ?? "—"}</td>
                  <td className="py-2 pr-4">₹{Number(inv.subtotalInr).toLocaleString("en-IN")}</td>
                  <td className="py-2 pr-4">₹{Number(inv.gstAmountInr).toLocaleString("en-IN")} ({inv.taxType})</td>
                  <td className="py-2 pr-4 font-semibold">₹{Number(inv.totalInr).toLocaleString("en-IN")}</td>
                  <td className="py-2 pr-4 font-mono">{inv.status}</td>
                  <td className="py-2 pr-4">
                    <button
                      type="button"
                      onClick={async () => {
                        try {
                          const blob = await downloadOrgInvoicePdf(inv.id);
                          const url = URL.createObjectURL(blob);
                          const a = document.createElement("a");
                          a.href = url;
                          a.download = `${inv.invoiceNumber.replaceAll("/", "-")}.pdf`;
                          a.click();
                          URL.revokeObjectURL(url);
                        } catch (err) {
                          setErrorMessage(err instanceof Error ? err.message : "Could not download PDF.");
                        }
                      }}
                      className="rounded border border-[#D4DCE6] px-2 py-1 font-mono text-[11px] text-[#0B1220] hover:bg-[#F8FAFC]"
                    >
                      Download PDF
                    </button>
                  </td>
                </tr>
              ))}
              {invoices.length === 0 && (
                <tr>
                  <td colSpan={7} className="py-4 text-center text-[#526075]">
                    No invoices generated yet. Active subscription records: {subscriptions.length}.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          Credit &amp; Debit Notes ({notes.length})
        </h2>
        <div className="mt-3 overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-[#E4E8EE] font-mono text-[#526075]">
              <tr>
                <th className="py-2 pr-4">Note Number</th>
                <th className="py-2 pr-4">Type</th>
                <th className="py-2 pr-4">Total (incl. GST)</th>
                <th className="py-2 pr-4">Reason</th>
                <th className="py-2 pr-4">PDF</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#F1F5F9]">
              {notes.map((n) => (
                <tr key={n.id}>
                  <td className="py-2 pr-4 font-mono font-semibold">{n.noteNumber}</td>
                  <td className="py-2 pr-4 font-mono">{n.noteType}</td>
                  <td className="py-2 pr-4 font-semibold">₹{(n.totalPaise / 100).toLocaleString("en-IN")}</td>
                  <td className="py-2 pr-4 text-[#526075]">{n.reason}</td>
                  <td className="py-2 pr-4">
                    <button
                      type="button"
                      onClick={async () => {
                        try {
                          const blob = await downloadOrgNotePdf(n.id);
                          const url = URL.createObjectURL(blob);
                          const a = document.createElement("a");
                          a.href = url;
                          a.download = `${n.noteNumber.replaceAll("/", "-")}.pdf`;
                          a.click();
                          URL.revokeObjectURL(url);
                        } catch (err) {
                          setErrorMessage(err instanceof Error ? err.message : "Could not download note PDF.");
                        }
                      }}
                      className="rounded border border-[#D4DCE6] px-2 py-1 font-mono text-[11px] text-[#0B1220] hover:bg-[#F8FAFC]"
                    >
                      Download PDF
                    </button>
                  </td>
                </tr>
              ))}
              {notes.length === 0 && (
                <tr>
                  <td colSpan={5} className="py-4 text-center text-[#526075]">
                    No credit or debit notes issued.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          Payment History ({payments.length})
        </h2>
        <div className="mt-3 overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-[#E4E8EE] font-mono text-[#526075]">
              <tr>
                <th className="py-2 pr-4">Payment ID</th>
                <th className="py-2 pr-4">Amount</th>
                <th className="py-2 pr-4">Mode</th>
                <th className="py-2 pr-4">State</th>
                <th className="py-2 pr-4">Reference</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#F1F5F9]">
              {payments.map((p) => (
                <tr key={p.id}>
                  <td className="py-2 pr-4 font-mono">{p.id}</td>
                  <td className="py-2 pr-4 font-semibold">₹{Number(p.amountInr).toLocaleString("en-IN")}</td>
                  <td className="py-2 pr-4 font-mono">{p.paymentMode}</td>
                  <td className="py-2 pr-4 font-mono">{p.paymentState}</td>
                  <td className="py-2 pr-4 font-mono">
                    <span>{p.transactionReference ?? "—"}</span>
                    {(p.paymentState === "CREATED" || p.paymentState === "PENDING") && p.transactionReference && (
                      <button
                        type="button"
                        onClick={async () => {
                          try {
                            const res = await getBillingOrderStatus(p.transactionReference!);
                            setStatusMessage(
                              `Order ${res.orderId}: ${res.paymentState} (Invoice ${res.invoiceNumber}: ${res.invoiceStatus}).`
                            );
                            await reloadBilling();
                          } catch (err) {
                            setErrorMessage(err instanceof Error ? err.message : "Status check failed.");
                          }
                        }}
                        className="ml-2 rounded border border-[#D4DCE6] px-2 py-0.5 text-[11px] text-[#0B1220] hover:bg-[#F8FAFC]"
                      >
                        Refresh Status
                      </button>
                    )}
                  </td>
                </tr>
              ))}
              {payments.length === 0 && (
                <tr>
                  <td colSpan={5} className="py-4 text-center text-[#526075]">
                    No payment records yet.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
