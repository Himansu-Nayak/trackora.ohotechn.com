import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight, Info } from "lucide-react";
import { DEMO_AUDIT_ROWS, DEMO_KPIS } from "./demoData";

export const metadata: Metadata = {
  title: "Workspace Overview | TRACKORA",
  description:
    "Trackora enterprise organisation dashboard overview (demonstration preview).",
};

const MODULE_LINKS = [
  {
    code: "MODULE 01",
    title: "Workforce Activity",
    desc: "Session timelines, approved usage, and employee self-view.",
    href: "/modules/activity",
    accent: "#E94F54",
  },
  {
    code: "MODULE 02",
    title: "Policy Controls",
    desc: "Website allowlists, blocklists, and exception approvals.",
    href: "/modules/controls",
    accent: "#268FE0",
  },
  {
    code: "MODULE 03",
    title: "RED ALERT Security",
    desc: "Security alerts, incident assignment, and encrypted backups.",
    href: "/modules/red-alert",
    accent: "#A34BBB",
  },
  {
    code: "MODULE 04",
    title: "AI Analytics",
    desc: "Explainable workload trends and data-protection indicators.",
    href: "/modules/analytics",
    accent: "#E99B25",
  },
];

export default function DashboardPage() {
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
            Metrics and audit rows below use local typed demonstration fixtures
            until the authenticated Spring Boot API is connected.
          </p>
        </div>
      </div>

      <section aria-labelledby="dash-heading">
        <h1
          id="dash-heading"
          className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]"
        >
          Organisation Overview
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Unified governance summary across Trackora’s four control modules.
        </p>
      </section>

      <section
        aria-label="Key indicators (demonstration data)"
        className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4"
      >
        {DEMO_KPIS.map((kpi) => (
          <article
            key={kpi.code}
            className="rounded border border-[#E4E8EE] bg-white p-5"
            style={{ borderTop: `3px solid ${kpi.accent}` }}
          >
            <span className="font-mono text-xs font-semibold text-[#526075]">
              {kpi.code}
            </span>
            <h2 className="mt-2 font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
              {kpi.value}
            </h2>
            <p className="mt-1 text-sm font-semibold text-[#172238]">
              {kpi.label}
            </p>
            <p className="mt-2 font-mono text-xs text-[#526075]">{kpi.note}</p>
          </article>
        ))}
      </section>

      <div className="grid gap-6 lg:grid-cols-3">
        <section
          aria-labelledby="dash-modules"
          className="rounded border border-[#E4E8EE] bg-white p-5 lg:col-span-1"
        >
          <h2
            id="dash-modules"
            className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]"
          >
            Control Modules
          </h2>
          <div className="mt-4 space-y-3">
            {MODULE_LINKS.map((mod) => (
              <Link
                key={mod.code}
                href={mod.href}
                className="flex items-center justify-between gap-3 rounded-[2px] border border-[#E4E8EE] p-3.5 transition-colors hover:bg-[#F5F6F8] focus-visible:outline-2 focus-visible:outline-[#F58220]"
                style={{ borderLeft: `3px solid ${mod.accent}` }}
              >
                <div>
                  <span className="block font-mono text-xs font-semibold text-[#526075]">
                    {mod.code}
                  </span>
                  <strong className="block text-sm font-bold text-[#0B1220]">
                    {mod.title}
                  </strong>
                  <span className="block text-xs text-[#526075]">{mod.desc}</span>
                </div>
                <ArrowRight size={15} className="shrink-0 text-[#0B1220]" aria-hidden="true" />
              </Link>
            ))}
          </div>
        </section>

        <section
          aria-labelledby="dash-audit"
          className="rounded border border-[#E4E8EE] bg-white p-5 lg:col-span-2"
        >
          <div className="flex items-center justify-between gap-2">
            <h2
              id="dash-audit"
              className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]"
            >
              Recent Administrative Events (Demo)
            </h2>
            <span className="font-mono text-xs font-semibold text-[#526075]">
              FIXTURE
            </span>
          </div>

          <div className="mt-4 overflow-x-auto">
            <table className="w-full min-w-[540px] border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-[#E4E8EE] font-mono text-xs text-[#526075]">
                  <th className="py-2.5 pr-4 font-semibold">ID</th>
                  <th className="py-2.5 pr-4 font-semibold">TIMESTAMP</th>
                  <th className="py-2.5 pr-4 font-semibold">ACTOR</th>
                  <th className="py-2.5 pr-4 font-semibold">EVENT</th>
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
        </section>
      </div>
    </div>
  );
}
