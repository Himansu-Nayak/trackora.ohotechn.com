import type { Metadata } from "next";
import { Info } from "lucide-react";
import { ActivityWorkspaceClient } from "./ActivityWorkspaceClient";

export const metadata: Metadata = {
  title: "Module 01 · Workforce Activity | TRACKORA",
  description:
    "Work session timelines, online/offline usage, and authorised activity records.",
};

export default function DashboardActivityPage() {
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
            Activity records shown here use typed demonstration fixtures until
            the backend Workforce Activity API is connected.
          </p>
        </div>
      </div>

      <div>
        <span className="font-mono text-xs font-semibold text-[#E94F54]">
          MODULE 01 · WORKFORCE ACTIVITY
        </span>
        <h1 className="mt-1 font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Employee Activity &amp; Session Records
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Review disclosed work sessions, approved application usage, and
          authorised operational records.
        </p>
      </div>

      <ActivityWorkspaceClient />
    </div>
  );
}
