"use client";

import { useState } from "react";
import Link from "next/link";
import { ArrowRight, CheckCircle2 } from "lucide-react";

const STEPS = [
  {
    step: "STEP 01",
    title: "Publish Employee Monitoring Notice",
    detail:
      "Confirm transparent notice of collection scope, retention limits, and employee self-access rights.",
    href: "/dashboard/settings",
    linkLabel: "Review Settings",
  },
  {
    step: "STEP 02",
    title: "Structure Departments & Personnel",
    detail:
      "Organise teams into departments and assign HR, Security, and Department Manager roles.",
    href: "/dashboard/departments",
    linkLabel: "Open Departments",
  },
  {
    step: "STEP 03",
    title: "Configure Baseline Policy & Trackora Alert Rules",
    detail:
      "Set website allowlists/blocklists, backup retention, and authentication alert thresholds.",
    href: "/dashboard/policies",
    linkLabel: "Open Policy Controls",
  },
];

export function OnboardingClient() {
  const [completed, setCompleted] = useState<string[]>([]);

  function toggleStep(step: string) {
    setCompleted((prev) =>
      prev.includes(step) ? prev.filter((s) => s !== step) : [...prev, step]
    );
  }

  return (
    <div className="space-y-4">
      {STEPS.map((item) => {
        const done = completed.includes(item.step);
        return (
          <article
            key={item.step}
            className="flex flex-wrap items-center justify-between gap-4 rounded border border-[#E4E8EE] bg-white p-5"
          >
            <div className="max-w-xl">
              <span className="font-mono text-xs font-semibold text-[#F58220]">
                {item.step}
              </span>
              <h2 className="mt-1 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
                {item.title}
              </h2>
              <p className="mt-1 text-sm text-[#526075]">{item.detail}</p>
            </div>

            <div className="flex flex-wrap items-center gap-3">
              <button
                type="button"
                onClick={() => toggleStep(item.step)}
                className={`inline-flex min-h-[40px] items-center gap-2 rounded-[2px] border px-3.5 py-2 text-xs font-semibold focus-visible:outline-2 focus-visible:outline-[#F58220] ${
                  done
                    ? "border-[#A7F3D0] bg-[#ECFDF5] text-[#0F764A]"
                    : "border-[#E4E8EE] bg-[#F5F6F8] text-[#0B1220]"
                }`}
              >
                <CheckCircle2 size={15} aria-hidden="true" />
                <span>{done ? "Marked Complete (Demo)" : "Mark Complete"}</span>
              </button>

              <Link
                href={item.href}
                className="inline-flex min-h-[40px] items-center gap-1.5 rounded-[2px] bg-[#0B1220] px-4 py-2 text-xs font-semibold text-white hover:bg-[#111D30] focus-visible:outline-2 focus-visible:outline-[#F58220]"
              >
                <span>{item.linkLabel}</span>
                <ArrowRight size={14} aria-hidden="true" />
              </Link>
            </div>
          </article>
        );
      })}
    </div>
  );
}
