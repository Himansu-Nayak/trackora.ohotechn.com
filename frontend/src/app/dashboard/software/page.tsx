"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { AlertCircle, CheckCircle2, Eye, KeyRound, PackageCheck, ShoppingBag } from "lucide-react";
import {
  createStoreOrder,
  listStoreLicenses,
  listStoreOrders,
  listStoreProducts,
  revealStoreLicenseKey,
  type CustomerLicenseDto,
  type StoreCatalogueItemDto,
  type StoreOrderDto,
} from "@/lib/api";

export default function CustomerSoftwareStorePage() {
  const [catalogue, setCatalogue] = useState<StoreCatalogueItemDto[]>([]);
  const [orders, setOrders] = useState<StoreOrderDto[]>([]);
  const [licenses, setLicenses] = useState<CustomerLicenseDto[]>([]);
  const [revealedKeys, setRevealedKeys] = useState<Record<string, string>>({});
  const [notice, setNotice] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busyPlan, setBusyPlan] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    listStoreProducts()
      .then((items) => {
        if (active) setCatalogue(items);
      })
      .catch(() => {});

    Promise.all([listStoreOrders(), listStoreLicenses()])
      .then(([ords, lics]) => {
        if (!active) return;
        setOrders(ords);
        setLicenses(lics);
      })
      .catch(() => {
        // Unauthenticated visitors can still browse published products
      });
    return () => {
      active = false;
    };
  }, []);

  async function handlePurchase(planCode: string) {
    setBusyPlan(planCode);
    setError(null);
    setNotice(null);
    try {
      const res = await createStoreOrder({ planCode, quantity: 1 });
      setNotice(
        `Order ${res.order.orderNumber} created (₹${(res.order.totalPaise / 100).toLocaleString("en-IN")}). ${res.gatewayOrder.message}`
      );
      const [ords, lics] = await Promise.all([listStoreOrders(), listStoreLicenses()]);
      setOrders(ords);
      setLicenses(lics);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Sign in to purchase software licenses.");
    } finally {
      setBusyPlan(null);
    }
  }

  async function handleReveal(assignmentId: string) {
    setError(null);
    try {
      const res = await revealStoreLicenseKey(assignmentId);
      setRevealedKeys((prev) => ({ ...prev, [assignmentId]: res.licenseKey }));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to reveal license key.");
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="flex items-center gap-2 font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
            <ShoppingBag size={22} />
            Software Store &amp; License Vault
          </h1>
          <p className="mt-1 text-sm text-[#526075]">
            Browse distribution-approved software packages, complete Cashfree checkout, and access encrypted license keys &amp; installers.
          </p>
        </div>
        <Link href="/dashboard/support" className="rounded border border-[#D4DCE6] bg-white px-3 py-2 font-mono text-xs text-[#0B1220]">
          Raise Support Ticket
        </Link>
      </div>

      {error && (
        <div className="flex items-start gap-2 rounded border border-[#FCA5A5] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]">
          <AlertCircle size={18} className="mt-0.5 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {notice && (
        <div className="flex items-start gap-2 rounded border border-[#86EFAC] bg-[#F0FDF4] p-4 text-sm text-[#166534]">
          <CheckCircle2 size={18} className="mt-0.5 shrink-0" />
          <span>{notice}</span>
        </div>
      )}

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          Available Software Products ({catalogue.length})
        </h2>
        <div className="mt-4 grid gap-4 sm:grid-cols-2">
          {catalogue.map((item) => (
            <article key={item.product.id} className="rounded border border-[#E4E8EE] p-4">
              <div className="font-mono text-xs text-[#F58220]">{item.product.vendorName}</div>
              <h3 className="mt-1 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
                {item.product.name}
              </h3>
              <p className="mt-1 text-xs text-[#526075]">{item.product.description ?? "Verified enterprise software package."}</p>
              <div className="mt-3 space-y-2">
                {item.plans.map((pl) => (
                  <div key={pl.id} className="flex items-center justify-between rounded bg-[#F8FAFC] px-3 py-2 text-xs">
                    <div>
                      <div className="font-semibold text-[#0B1220]">{pl.name}</div>
                      <div className="font-mono text-[#526075]">
                        ₹{(pl.basePricePaise / 100).toLocaleString("en-IN")} + {pl.gstRatePct}% GST · {pl.durationDays} days
                      </div>
                    </div>
                    <button
                      type="button"
                      disabled={busyPlan === pl.code}
                      onClick={() => handlePurchase(pl.code)}
                      className="rounded bg-[#0B1220] px-3 py-1.5 font-semibold text-white hover:bg-[#172238] disabled:opacity-50"
                    >
                      {busyPlan === pl.code ? "Processing..." : "Buy"}
                    </button>
                  </div>
                ))}
              </div>
            </article>
          ))}
          {catalogue.length === 0 && (
            <p className="text-sm text-[#526075]">
              No published software products yet. Trackora supplier assets are currently in Draft / Manual Review; checkout and public downloads remain disabled until Authenticode signing, distribution authorization, and product/plan mappings are complete.
            </p>
          )}
        </div>
      </section>

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="flex items-center gap-2 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          <KeyRound size={18} />
          My Assigned Licenses ({licenses.length})
        </h2>
        <div className="mt-3 overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-[#E4E8EE] font-mono text-[#526075]">
              <tr>
                <th className="py-2 pr-4">Assignment</th>
                <th className="py-2 pr-4">Key (Masked by Default)</th>
                <th className="py-2 pr-4">Status</th>
                <th className="py-2 pr-4">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#F1F5F9]">
              {licenses.map((lic) => (
                <tr key={lic.assignmentId}>
                  <td className="py-2 pr-4 font-mono">{lic.assignmentId}</td>
                  <td className="py-2 pr-4 font-mono font-semibold text-[#0B1220]">
                    {revealedKeys[lic.assignmentId] ?? lic.maskedKey}
                  </td>
                  <td className="py-2 pr-4 font-mono">{lic.keyStatus}</td>
                  <td className="py-2 pr-4">
                    <button
                      type="button"
                      onClick={() => handleReveal(lic.assignmentId)}
                      className="inline-flex items-center gap-1 rounded border border-[#D4DCE6] px-2 py-1 font-mono text-[11px] text-[#0B1220] hover:bg-[#F8FAFC]"
                    >
                      <Eye size={11} />
                      Reveal Key
                    </button>
                  </td>
                </tr>
              ))}
              {licenses.length === 0 && (
                <tr>
                  <td colSpan={4} className="py-4 text-center text-[#526075]">
                    No assigned software licenses yet.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="flex items-center gap-2 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          <PackageCheck size={18} />
          Software Orders ({orders.length})
        </h2>
        <div className="mt-3 overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-[#E4E8EE] font-mono text-[#526075]">
              <tr>
                <th className="py-2 pr-4">Order #</th>
                <th className="py-2 pr-4">Total (incl. GST)</th>
                <th className="py-2 pr-4">Status</th>
                <th className="py-2 pr-4">Gateway Ref</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#F1F5F9]">
              {orders.map((o) => (
                <tr key={o.id}>
                  <td className="py-2 pr-4 font-mono font-semibold">{o.orderNumber}</td>
                  <td className="py-2 pr-4">₹{(o.totalPaise / 100).toLocaleString("en-IN")}</td>
                  <td className="py-2 pr-4 font-mono">{o.status}</td>
                  <td className="py-2 pr-4 font-mono">{o.gatewayOrderId ?? "—"}</td>
                </tr>
              ))}
              {orders.length === 0 && (
                <tr>
                  <td colSpan={4} className="py-4 text-center text-[#526075]">
                    No software orders placed yet.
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
