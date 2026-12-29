"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { AlertCircle, BarChart3, Download } from "lucide-react";
import {
  downloadAdminGstRegisterCsv,
  getAdminFinancialSummary,
  getAdminRevenueSummary,
  listAdminFinancialNotes,
  type AdminRevenueSummaryDto,
  type FinancialNoteDto,
  type FinancialSummaryDto,
} from "@/lib/api";

export default function AdminRevenuePage() {
  const [summary, setSummary] = useState<AdminRevenueSummaryDto | null>(null);
  const [finSummary, setFinSummary] = useState<FinancialSummaryDto | null>(null);
  const [notes, setNotes] = useState<FinancialNoteDto[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    Promise.all([
      getAdminRevenueSummary(),
      getAdminFinancialSummary().catch(() => null),
      listAdminFinancialNotes().catch(() => []),
    ])
      .then(([rev, fin, nts]) => {
        if (!active) return;
        setSummary(rev);
        setFinSummary(fin);
        setNotes(nts);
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

  async function handleDownloadCsv() {
    try {
      const csv = await downloadAdminGstRegisterCsv();
      const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = "trackora-gst-register.csv";
      a.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not export GST register.");
    }
  }

  return (
    <div className="mx-auto max-w-6xl space-y-6 p-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="flex items-center gap-2 font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
            <BarChart3 size={22} />
            Platform Revenue, Collections &amp; GST
          </h1>
          <p className="mt-1 text-sm text-[#526075]">
            Super Admin financial overview across invoiced totals, collections, refunds, GST breakdown, and credit/debit notes.
          </p>
        </div>
        <div className="flex flex-wrap gap-2 font-mono text-xs">
          <button
            type="button"
            onClick={handleDownloadCsv}
            className="inline-flex items-center gap-1.5 rounded bg-[#0B1220] px-3 py-2 font-semibold text-white hover:bg-[#172238]"
          >
            <Download size={13} />
            Export GST Register CSV
          </button>
          <Link href="/admin/subscriptions" className="rounded border border-[#D4DCE6] bg-white px-3 py-2 text-[#0B1220]">
            Subscriptions
          </Link>
          <Link href="/admin/trials" className="rounded border border-[#D4DCE6] bg-white px-3 py-2 text-[#0B1220]">
            Trials
          </Link>
          <Link href="/admin/payments" className="rounded border border-[#D4DCE6] bg-white px-3 py-2 text-[#0B1220]">
            Payments
          </Link>
        </div>
      </div>

      {error && (
        <div className="flex items-start gap-2 rounded border border-[#FCA5A5] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]">
          <AlertCircle size={18} className="mt-0.5 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {summary && (
        <div className="grid gap-4 sm:grid-cols-4">
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">VERIFIED COLLECTIONS</div>
            <div className="mt-1 text-2xl font-bold text-[#0B1220]">
              ₹{Number(summary.totalVerifiedInr).toLocaleString("en-IN")}
            </div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">ACTIVE TRIALS</div>
            <div className="mt-1 text-2xl font-bold text-[#268FE0]">{summary.activeTrials}</div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">ACTIVE PAID</div>
            <div className="mt-1 text-2xl font-bold text-[#166534]">{summary.activePaidSubscriptions}</div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">EXPIRED / SUSPENDED</div>
            <div className="mt-1 text-2xl font-bold text-[#B91C1C]">
              {summary.expiredSubscriptions} / {summary.suspendedSubscriptions}
            </div>
          </div>
        </div>
      )}

      {finSummary && (
        <div className="grid gap-4 sm:grid-cols-4">
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">INVOICED ({finSummary.invoiceCount})</div>
            <div className="mt-1 text-xl font-bold text-[#0B1220]">
              ₹{(finSummary.invoicedPaise / 100).toLocaleString("en-IN")}
            </div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">NET COLLECTIONS</div>
            <div className="mt-1 text-xl font-bold text-[#166534]">
              ₹{(finSummary.netCollectionsPaise / 100).toLocaleString("en-IN")}
            </div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">TOTAL GST (CGST+SGST+IGST)</div>
            <div className="mt-1 text-xl font-bold text-[#0B1220]">
              ₹{(finSummary.totalTaxPaise / 100).toLocaleString("en-IN")}
            </div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">CREDIT / DEBIT NOTES</div>
            <div className="mt-1 text-sm font-bold text-[#0B1220]">
              CN: ₹{(finSummary.creditNotesPaise / 100).toLocaleString("en-IN")} · DN: ₹{(finSummary.debitNotesPaise / 100).toLocaleString("en-IN")}
            </div>
          </div>
        </div>
      )}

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
                <th className="py-2 pr-4">FY</th>
                <th className="py-2 pr-4">Taxable</th>
                <th className="py-2 pr-4">Total (incl. GST)</th>
                <th className="py-2 pr-4">Reason</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#F1F5F9]">
              {notes.map((n) => (
                <tr key={n.id}>
                  <td className="py-2 pr-4 font-mono font-semibold">{n.noteNumber}</td>
                  <td className="py-2 pr-4 font-mono">{n.noteType}</td>
                  <td className="py-2 pr-4 font-mono">{n.financialYear}</td>
                  <td className="py-2 pr-4">₹{(n.taxablePaise / 100).toLocaleString("en-IN")}</td>
                  <td className="py-2 pr-4 font-semibold">₹{(n.totalPaise / 100).toLocaleString("en-IN")}</td>
                  <td className="py-2 pr-4 text-[#526075]">{n.reason}</td>
                </tr>
              ))}
              {notes.length === 0 && (
                <tr>
                  <td colSpan={6} className="py-4 text-center text-[#526075]">
                    No credit or debit notes issued yet.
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
