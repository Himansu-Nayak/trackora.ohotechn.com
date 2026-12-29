"use client";

import { useEffect, useState } from "react";
import { AlertCircle, CheckCircle2, RefreshCw, RotateCcw } from "lucide-react";
import {
  listAdminPayments,
  reconcileAdminPayment,
  reconcileAdminPayments,
  refundAdminPayment,
  type PaymentRecordDto,
} from "@/lib/api";

export default function AdminPaymentsPage() {
  const [payments, setPayments] = useState<PaymentRecordDto[]>([]);
  const [stateFilter, setStateFilter] = useState("ALL");
  const [query, setQuery] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<string | null>(null);
  const [reconcilingAll, setReconcilingAll] = useState(false);

  async function loadPayments() {
    const data = await listAdminPayments();
    setPayments(data);
  }

  useEffect(() => {
    let active = true;
    listAdminPayments()
      .then((data) => {
        if (active) setPayments(data);
      })
      .catch((err) => {
        if (active) {
          setError(err instanceof Error ? err.message : "Platform Super Admin authentication required.");
        }
      });
    return () => {
      active = false;
    };
  }, []);

  async function handleReconcileAll() {
    setReconcilingAll(true);
    setError(null);
    setNotice(null);
    try {
      const res = await reconcileAdminPayments();
      setNotice(
        `Reconciliation inspected ${res.inspectedCount} pending orders: ${res.verifiedCount} verified, ${res.discrepancyCount} discrepancies.`
      );
      await loadPayments();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Reconciliation failed.");
    } finally {
      setReconcilingAll(false);
    }
  }

  async function handleReconcileSingle(paymentId: string) {
    setBusyId(paymentId);
    setError(null);
    setNotice(null);
    try {
      const res = await reconcileAdminPayment(paymentId);
      setNotice(`Order ${res.gatewayOrderId}: ${res.outcome} — ${res.message}`);
      await loadPayments();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not reconcile payment.");
    } finally {
      setBusyId(null);
    }
  }

  async function handleRefund(paymentId: string) {
    setBusyId(paymentId);
    setError(null);
    setNotice(null);
    try {
      const updated = await refundAdminPayment(paymentId, { reason: "Admin dashboard refund" });
      setNotice(`Refund processed for ${updated.id} (state: ${updated.paymentState}).`);
      await loadPayments();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Refund failed.");
    } finally {
      setBusyId(null);
    }
  }

  const filtered = payments.filter((p) => {
    const matchesState = stateFilter === "ALL" || p.paymentState === stateFilter;
    const q = query.trim().toLowerCase();
    const matchesQuery =
      !q ||
      p.invoiceId.toLowerCase().includes(q) ||
      p.organisationId.toLowerCase().includes(q) ||
      (p.transactionReference ?? "").toLowerCase().includes(q);
    return matchesState && matchesQuery;
  });

  return (
    <div className="mx-auto max-w-6xl space-y-6 p-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Admin — Payment Transactions
        </h1>
        <div className="flex flex-wrap items-center gap-2">
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search Invoice / Org / Cashfree Ref..."
            className="rounded border border-[#D4DCE6] bg-white px-3 py-1.5 text-xs text-[#0B1220]"
          />
          <select
            aria-label="Filter payment state"
            value={stateFilter}
            onChange={(e) => setStateFilter(e.target.value)}
            className="rounded border border-[#D4DCE6] bg-white px-3 py-1.5 text-xs text-[#0B1220]"
          >
            <option value="ALL">All States</option>
            <option value="VERIFIED">VERIFIED</option>
            <option value="CREATED">CREATED</option>
            <option value="PENDING">PENDING</option>
            <option value="FAILED">FAILED</option>
            <option value="EXPIRED">EXPIRED</option>
            <option value="REFUNDED">REFUNDED</option>
            <option value="PARTIALLY_REFUNDED">PARTIALLY_REFUNDED</option>
          </select>
          <button
            type="button"
            disabled={reconcilingAll}
            onClick={handleReconcileAll}
            className="inline-flex items-center gap-1.5 rounded bg-[#0B1220] px-3 py-1.5 text-xs font-semibold text-white hover:bg-[#172238] disabled:opacity-50"
          >
            <RefreshCw size={13} />
            {reconcilingAll ? "Reconciling..." : "Reconcile Pending"}
          </button>
        </div>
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

      <div className="overflow-x-auto rounded border border-[#E4E8EE] bg-white p-4">
        <table className="w-full text-left text-xs">
          <thead className="border-b border-[#E4E8EE] font-mono text-[#526075]">
            <tr>
              <th className="py-2 pr-4">Payment ID</th>
              <th className="py-2 pr-4">Invoice ID</th>
              <th className="py-2 pr-4">Amount</th>
              <th className="py-2 pr-4">Mode</th>
              <th className="py-2 pr-4">State</th>
              <th className="py-2 pr-4">Gateway</th>
              <th className="py-2 pr-4">Order / Ref</th>
              <th className="py-2 pr-4">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-[#F1F5F9]">
            {filtered.map((p) => (
              <tr key={p.id}>
                <td className="py-2 pr-4 font-mono">{p.id}</td>
                <td className="py-2 pr-4 font-mono">{p.invoiceId}</td>
                <td className="py-2 pr-4 font-semibold">₹{Number(p.amountInr).toLocaleString("en-IN")}</td>
                <td className="py-2 pr-4 font-mono">{p.paymentMode}</td>
                <td className="py-2 pr-4 font-mono">{p.paymentState}</td>
                <td className="py-2 pr-4">{p.gatewayName ?? "UNCONFIGURED"}</td>
                <td className="py-2 pr-4 font-mono">{p.transactionReference ?? "—"}</td>
                <td className="py-2 pr-4">
                  <div className="flex gap-1.5">
                    {(p.paymentState === "CREATED" || p.paymentState === "PENDING") && (
                      <button
                        type="button"
                        disabled={busyId === p.id}
                        onClick={() => handleReconcileSingle(p.id)}
                        className="inline-flex items-center gap-1 rounded border border-[#D4DCE6] px-2 py-1 font-mono text-[11px] text-[#0B1220] hover:bg-[#F8FAFC] disabled:opacity-50"
                      >
                        <RefreshCw size={11} />
                        Reconcile
                      </button>
                    )}
                    {(p.paymentState === "VERIFIED" || p.paymentState === "PARTIALLY_REFUNDED") && (
                      <button
                        type="button"
                        disabled={busyId === p.id}
                        onClick={() => handleRefund(p.id)}
                        className="inline-flex items-center gap-1 rounded border border-[#FCA5A5] px-2 py-1 font-mono text-[11px] text-[#991B1B] hover:bg-[#FEF2F2] disabled:opacity-50"
                      >
                        <RotateCcw size={11} />
                        Refund
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
