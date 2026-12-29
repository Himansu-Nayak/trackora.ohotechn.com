import type { Metadata } from "next";
import { FileBarChart2, Info } from "lucide-react";

export const metadata: Metadata = {
  title: "Reports | TRACKORA",
  description: "Scheduled and exportable workforce and security reports.",
};

const REPORT_TEMPLATES = [
  {
    code: "RPT-01",
    title: "Workforce Session & Attendance Summary",
    module: "Module 01 · Activity",
    format: "CSV / PDF (Pending Export API)",
    description:
      "Aggregated work session timelines, approved application usage, and employee-accessible activity summaries.",
  },
  {
    code: "RPT-02",
    title: "Policy Compliance & Exception Audit",
    module: "Module 02 · Policy Controls",
    format: "CSV / PDF (Pending Export API)",
    description:
      "Department allowlist/blocklist adherence and documented exception approvals.",
  },
  {
    code: "RPT-03",
    title: "Trackora Alert Incident & Posture Digest",
    module: "Module 03 · TRACKORA ALERT",
    format: "JSON / PDF (Pending Export API)",
    description:
      "Authentication anomalies, incident resolution metrics, and managed device encryption posture.",
  },
  {
    code: "RPT-04",
    title: "Explainable Department Trend Report",
    module: "Module 04 · AI Analytics",
    format: "PDF (Pending Export API)",
    description:
      "Measured operational workload patterns paired with supporting evidence links.",
  },
];

export default function DashboardReportsPage() {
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
            Report generation and file exports will activate once the backend
            Reporting API is connected.
          </p>
        </div>
      </div>

      <div>
        <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Reports &amp; Exports
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Structured governance reports across all four Trackora modules.
        </p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        {REPORT_TEMPLATES.map((rpt) => (
          <article
            key={rpt.code}
            className="rounded border border-[#E4E8EE] bg-white p-5"
          >
            <div className="flex items-center justify-between gap-2">
              <span className="font-mono text-xs font-semibold text-[#526075]">
                {rpt.code} · {rpt.module}
              </span>
              <FileBarChart2 size={17} className="text-[#0B1220]" aria-hidden="true" />
            </div>
            <h2 className="mt-2 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
              {rpt.title}
            </h2>
            <p className="mt-1 text-sm leading-relaxed text-[#526075]">
              {rpt.description}
            </p>
            <p className="mt-3 font-mono text-xs font-semibold text-[#268FE0]">
              {rpt.format}
            </p>
          </article>
        ))}
      </div>
    </div>
  );
}
