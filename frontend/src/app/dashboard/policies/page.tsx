import type { Metadata } from "next";
import { Info } from "lucide-react";
import { PoliciesWorkspaceClient } from "./PoliciesWorkspaceClient";

export const metadata: Metadata = {
  title: "Module 02 · Policy Controls | TRACKORA",
  description:
    "Website allowlists, blocklists, department rules, and exception approvals.",
};

export default function DashboardPoliciesPage() {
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
            Policy rules and approval actions update local browser state only
            until the backend Policy Controls API is connected.
          </p>
        </div>
      </div>

      <div>
        <span className="font-mono text-xs font-semibold text-[#268FE0]">
          MODULE 02 · POLICY &amp; ACCESS CONTROLS
        </span>
        <h1 className="mt-1 font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Policy Rules &amp; Exception Approvals
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Manage website allowlists, blocklists, keyword rules, and documented
          department exceptions.
        </p>
      </div>

      <PoliciesWorkspaceClient />
    </div>
  );
}
