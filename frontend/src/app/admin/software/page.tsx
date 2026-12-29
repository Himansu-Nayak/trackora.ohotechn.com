"use client";

import { useEffect, useState } from "react";
import { AlertCircle, CheckCircle2, KeyRound, ShieldCheck, Upload } from "lucide-react";
import {
  getAdminSoftwareSummary,
  importAdminLicenseCsv,
  listAdminSoftwareInstallers,
  listAdminSoftwareOrders,
  type SoftwareInstallerDto,
  type StoreAdminSummaryDto,
  type StoreOrderDto,
} from "@/lib/api";

export default function AdminSoftwareStorePage() {
  const [summary, setSummary] = useState<StoreAdminSummaryDto | null>(null);
  const [orders, setOrders] = useState<StoreOrderDto[]>([]);
  const [installers, setInstallers] = useState<SoftwareInstallerDto[]>([]);
  const [csvContent, setCsvContent] = useState("");
  const [notice, setNotice] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    Promise.all([getAdminSoftwareSummary(), listAdminSoftwareOrders(), listAdminSoftwareInstallers()])
      .then(([sum, ords, insts]) => {
        if (!active) return;
        setSummary(sum);
        setOrders(ords);
        setInstallers(insts);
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

  async function handleImport(confirmCommit: boolean) {
    setError(null);
    setNotice(null);
    try {
      const res = await importAdminLicenseCsv({
        filename: "license-import.csv",
        csvContent,
        confirmCommit,
      });
      setNotice(
        `${confirmCommit ? "Committed" : "Dry-Run Preview"}: ${res.batch.importedCount} available, ${res.batch.duplicateCount} duplicates, ${res.batch.quarantinedCount} quarantined, ${res.batch.invalidCount} invalid.`
      );
      if (confirmCommit) {
        const sum = await getAdminSoftwareSummary();
        setSummary(sum);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : "Import failed.");
    }
  }

  return (
    <div className="mx-auto max-w-6xl space-y-6 p-6">
      <div>
        <h1 className="flex items-center gap-2 font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          <ShieldCheck size={22} />
          Admin — Software Store &amp; License Inventory
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Manage distribution authorizations, products, AES-256-GCM encrypted license keys, private installers, and deliveries.
        </p>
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

      {summary && (
        <div className="grid gap-4 sm:grid-cols-5">
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">PRODUCTS (PUB/ALL)</div>
            <div className="mt-1 text-2xl font-bold text-[#0B1220]">
              {summary.publishedProducts} / {summary.totalProducts}
            </div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">AVAILABLE KEYS</div>
            <div className="mt-1 text-2xl font-bold text-[#166534]">{summary.availableLicenses}</div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">ASSIGNED KEYS</div>
            <div className="mt-1 text-2xl font-bold text-[#268FE0]">{summary.assignedLicenses}</div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">QUARANTINED</div>
            <div className="mt-1 text-2xl font-bold text-[#B45309]">{summary.quarantinedLicenses}</div>
          </div>
          <div className="rounded border border-[#E4E8EE] bg-white p-4">
            <div className="font-mono text-xs text-[#526075]">OUT OF STOCK ORDERS</div>
            <div className="mt-1 text-2xl font-bold text-[#B91C1C]">{summary.outOfStockOrders}</div>
          </div>
        </div>
      )}

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="flex items-center gap-2 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          <Upload size={18} />
          Encrypted License Key Import (CSV Dry-Run &amp; Commit)
        </h2>
        <p className="mt-1 text-xs text-[#526075]">
          Format: <code>productCode,planCode,licenseKey</code>. Keys are AES-256-GCM encrypted and HMAC-fingerprinted; previews show masked keys only.
        </p>
        <textarea
          rows={4}
          value={csvContent}
          onChange={(e) => setCsvContent(e.target.value)}
          placeholder="productCode,planCode,licenseKey"
          className="mt-3 w-full rounded border border-[#D4DCE6] p-3 font-mono text-xs text-[#0B1220]"
        />
        <div className="mt-3 flex gap-2">
          <button
            type="button"
            onClick={() => handleImport(false)}
            className="rounded border border-[#D4DCE6] bg-white px-3 py-1.5 text-xs font-semibold text-[#0B1220] hover:bg-[#F8FAFC]"
          >
            Dry-Run Preview
          </button>
          <button
            type="button"
            onClick={() => handleImport(true)}
            className="rounded bg-[#0B1220] px-3 py-1.5 text-xs font-semibold text-white hover:bg-[#172238]"
          >
            Confirm &amp; Encrypt Import
          </button>
        </div>
      </section>

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="flex items-center gap-2 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          <ShieldCheck size={18} />
          Supplier Asset Review &amp; Inventory Mapping Status
        </h2>
        <div className="mt-2 rounded border border-[#FDE68A] bg-[#FFFBEB] p-3 text-xs text-[#92400E]">
          <strong>Inventory Mapping Status:</strong> Unmapped / Quarantined until product and subscription plan mappings are explicitly confirmed. Public checkout and installer downloads remain disabled for <code>DRAFT</code> / <code>MANUAL_REVIEW</code> assets.
        </div>
        <div className="mt-3 overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-[#E4E8EE] font-mono text-[#526075]">
              <tr>
                <th className="py-2 pr-4">Canonical File &amp; Aliases</th>
                <th className="py-2 pr-4">SHA-256</th>
                <th className="py-2 pr-4">Authenticode</th>
                <th className="py-2 pr-4">Malware Scan</th>
                <th className="py-2 pr-4">Approval</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#F1F5F9]">
              {installers.map((inst) => (
                <tr key={inst.id}>
                  <td className="py-2 pr-4">
                    <div className="font-mono font-semibold text-[#0B1220]">{inst.filename}</div>
                    <div className="font-mono text-[11px] text-[#526075]">Aliases: {inst.filenameAliases}</div>
                  </td>
                  <td className="py-2 pr-4 font-mono text-[11px]">{inst.sha256Checksum.slice(0, 16)}…</td>
                  <td className="py-2 pr-4 font-mono text-[#B45309]">{inst.signatureStatus}</td>
                  <td className="py-2 pr-4 font-mono">{inst.malwareScanStatus}</td>
                  <td className="py-2 pr-4 font-mono font-semibold text-[#B45309]">{inst.approvalStatus}</td>
                </tr>
              ))}
              {installers.length === 0 && (
                <tr>
                  <td colSpan={5} className="py-4 text-center text-[#526075]">
                    No installer assets registered yet.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="flex items-center gap-2 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          <KeyRound size={18} />
          Software Store Orders ({orders.length})
        </h2>
        <div className="mt-3 overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-[#E4E8EE] font-mono text-[#526075]">
              <tr>
                <th className="py-2 pr-4">Order #</th>
                <th className="py-2 pr-4">Total (incl. GST)</th>
                <th className="py-2 pr-4">Status</th>
                <th className="py-2 pr-4">Gateway Order</th>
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
                    No software orders recorded yet.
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
