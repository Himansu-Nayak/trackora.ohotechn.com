import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight, Info } from "lucide-react";
import { DEMO_DEPARTMENTS } from "../demoData";

export const metadata: Metadata = {
  title: "Departments | TRACKORA",
  description: "Organisation departments and assigned policy profiles.",
};

export default function DepartmentsPage() {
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
            Department structures use local demonstration fixtures until the
            backend Department API is connected.
          </p>
        </div>
      </div>

      <div>
        <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Departments
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Organisational units mapped to leadership roles and policy profiles.
        </p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        {DEMO_DEPARTMENTS.map((dept) => (
          <article
            key={dept.id}
            className="rounded border border-[#E4E8EE] border-t-3 border-t-[#268FE0] bg-white p-5"
          >
            <div className="flex items-center justify-between gap-2">
              <span className="font-mono text-xs font-semibold text-[#526075]">
                {dept.id}
              </span>
              <span className="font-mono text-xs font-semibold text-[#0B1220]">
                {dept.memberCount} MEMBERS (DEMO)
              </span>
            </div>

            <h2 className="mt-2 font-[family-name:var(--font-space-grotesk)] text-xl font-bold text-[#0B1220]">
              {dept.name}
            </h2>
            <p className="mt-1 text-sm text-[#526075]">
              Lead Role: <span className="font-semibold text-[#172238]">{dept.leadRole}</span>
            </p>
            <p className="mt-1 font-mono text-xs text-[#268FE0]">
              Policy: {dept.policyProfile}
            </p>

            <div className="mt-4 border-t border-[#E4E8EE] pt-3">
              <Link
                href="/dashboard/employees"
                className="inline-flex items-center gap-1.5 font-mono text-xs font-semibold text-[#0B1220] hover:underline focus-visible:outline-2 focus-visible:outline-[#F58220]"
              >
                <span>View Department Personnel</span>
                <ArrowRight size={13} aria-hidden="true" />
              </Link>
            </div>
          </article>
        ))}
      </div>
    </div>
  );
}
