import type { Metadata } from "next";
import { Info } from "lucide-react";
import { AnalyticsWorkspaceClient } from "./AnalyticsWorkspaceClient";

export const metadata: Metadata = {
  title: "Module 04 · AI Analytics | TRACKORA",
  description:
    "Explainable workforce trends, workload distribution, and data-protection indicators.",
};

export default function DashboardAnalyticsPage() {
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
            Department charts and explainable observations use local typed
            demonstration fixtures until the backend AI Analytics service is
            connected.
          </p>
        </div>
      </div>

      <div>
        <span className="font-mono text-xs font-semibold text-[#E99B25]">
          MODULE 04 · AI WORKFORCE ANALYTICS
        </span>
        <h1 className="mt-1 font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Explainable Workforce &amp; Risk Analytics
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Review objective department workload patterns and evidence-backed risk
          indicators with human oversight.
        </p>
      </div>

      <AnalyticsWorkspaceClient />
    </div>
  );
}
