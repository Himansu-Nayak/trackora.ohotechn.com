import type { Metadata } from "next";
import { Info } from "lucide-react";

export const metadata: Metadata = {
  title: "Organisation Settings | TRACKORA",
  description: "Workspace privacy notice, retention, and security settings.",
};

const SETTING_SECTIONS = [
  {
    code: "SET-01",
    title: "Employee Monitoring Notice",
    value: "Disclosed & Required",
    detail:
      "Employees receive clear notice of active collection scope and can inspect their own session summaries.",
  },
  {
    code: "SET-02",
    title: "Default Data Retention",
    value: "90 Days (Preview)",
    detail:
      "Activity snapshots and session records expire automatically according to organisation retention policy.",
  },
  {
    code: "SET-03",
    title: "Authentication & Session Policy",
    value: "HttpOnly Server Session",
    detail:
      "Session lifecycle, CSRF protection, and role-based permissions are enforced server-side.",
  },
  {
    code: "SET-04",
    title: "Tenant Workspace Domain",
    value: "ohotech-enterprise",
    detail:
      "Isolated multi-tenant workspace boundary; cross-tenant queries are blocked at the repository layer.",
  },
];

export default function DashboardSettingsPage() {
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
            Settings are displayed as read-only workspace configuration previews
            until the backend Organisation Settings API is connected.
          </p>
        </div>
      </div>

      <div>
        <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Organisation Settings
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Privacy notice governance, retention rules, and tenant workspace
          configuration.
        </p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        {SETTING_SECTIONS.map((item) => (
          <article
            key={item.code}
            className="rounded border border-[#E4E8EE] bg-white p-5"
          >
            <span className="font-mono text-xs font-semibold text-[#526075]">
              {item.code}
            </span>
            <h2 className="mt-2 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
              {item.title}
            </h2>
            <p className="mt-1 font-mono text-xs font-semibold text-[#F58220]">
              {item.value}
            </p>
            <p className="mt-2 text-sm leading-relaxed text-[#526075]">
              {item.detail}
            </p>
          </article>
        ))}
      </div>
    </div>
  );
}
