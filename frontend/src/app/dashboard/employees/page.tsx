import type { Metadata } from "next";
import { Info } from "lucide-react";
import { EmployeesClient } from "./EmployeesClient";

export const metadata: Metadata = {
  title: "Employee Directory | TRACKORA",
  description: "Organisation employee directory and role assignments.",
};

export default function EmployeesPage() {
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
            Directory entries use local demonstration fixtures until the
            tenant-scoped Employee API is connected.
          </p>
        </div>
      </div>

      <div>
        <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Employee Directory
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Filter organisation personnel by department, role, and enrollment
          status.
        </p>
      </div>

      <EmployeesClient />
    </div>
  );
}
