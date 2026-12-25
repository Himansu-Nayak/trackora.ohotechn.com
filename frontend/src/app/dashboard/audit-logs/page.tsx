import type { Metadata } from "next";
import { Info } from "lucide-react";
import { DEMO_AUDIT_ROWS } from "../demoData";

export const metadata: Metadata = {
  title: "Audit Logs | TRACKORA",
  description: "Immutable administrative and security audit trail.",
};

export default function DashboardAuditLogsPage() {
  return (
    <div className="space-y-6">
      <div
        role="note"
        className="flex items-start gap-3 rounded border border-[#BFDBFE] bg-[#EFF6FF] p-4 text-sm text-[#1E40AF]"
      >
        <Info size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
        <div>
          <strong>Demonstration Data Preview</strong>
          <p className="mt-0.5 text-xs leading-relaxed">
            Audit entries shown below use local demonstration fixtures until the
            backend Audit Log API is connected.
          </p>
        </div>
      </div>

      <div>
        <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Administrative Audit Logs
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Tenant-scoped record of policy changes, evidence access, and security
          actions.
        </p>
      </div>

      <div className="rounded border border-[#E4E8EE] bg-white p-5">
        <div className="overflow-x-auto">
          <table className="w-full min-w-[600px] border-collapse text-left text-sm">
            <thead>
              <tr className="border-b border-[#E4E8EE] font-mono text-xs text-[#526075]">
                <th className="py-2.5 pr-4 font-semibold">AUDIT ID</th>
                <th className="py-2.5 pr-4 font-semibold">TIMESTAMP</th>
                <th className="py-2.5 pr-4 font-semibold">ACTOR</th>
                <th className="py-2.5 pr-4 font-semibold">MODULE</th>
                <th className="py-2.5 pr-4 font-semibold">ACTION</th>
                <th className="py-2.5 font-semibold">STATUS</th>
              </tr>
            </thead>
            <tbody>
              {DEMO_AUDIT_ROWS.map((row) => (
                <tr key={row.id} className="border-b border-[#F1F5F9]">
                  <td className="whitespace-nowrap py-3 pr-4 font-mono text-xs font-semibold text-[#0B1220]">
                    {row.id}
                  </td>
                  <td className="whitespace-nowrap py-3 pr-4 font-mono text-xs text-[#526075]">
                    {row.timestamp}
                  </td>
                  <td className="py-3 pr-4 text-xs font-semibold text-[#172238]">
                    {row.actor}
                  </td>
                  <td className="py-3 pr-4 font-mono text-xs text-[#526075]">
                    {row.module}
                  </td>
                  <td className="py-3 pr-4 text-xs text-[#526075]">
                    {row.action}
                  </td>
                  <td className="py-3">
                    <span className="inline-block rounded-[2px] border border-[#E4E8EE] bg-[#F5F6F8] px-2 py-0.5 font-mono text-xs font-semibold text-[#0B1220]">
                      {row.status}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
