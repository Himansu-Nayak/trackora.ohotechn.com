import type { Metadata } from "next";
import { Info } from "lucide-react";
import { SecurityWorkspaceClient } from "./SecurityWorkspaceClient";

export const metadata: Metadata = {
  title: "Module 03 · Trackora Alert Security | TRACKORA",
  description:
    "Security alerts, incident assignment, device posture, and backup retention.",
};

export default function DashboardSecurityPage() {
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
            Alerts, device posture, and triage actions update local browser state
            only until the backend Trackora Alert API is connected.
          </p>
        </div>
      </div>

      <div>
        <span className="font-mono text-xs font-semibold text-[#A34BBB]">
          MODULE 03 · TRACKORA ALERT SECURITY
        </span>
        <h1 className="mt-1 font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Security Alerts, Incidents &amp; Device Posture
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Triage authentication anomalies, review managed device security
          status, and configure backup retention policies.
        </p>
      </div>

      <SecurityWorkspaceClient />
    </div>
  );
}
