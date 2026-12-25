"use client";

import { useState } from "react";
import { CheckCircle2, Scale } from "lucide-react";
import {
  DEMO_AI_INSIGHTS,
  DEMO_DEPARTMENT_WORKLOAD,
  type DemoExplainableInsight,
} from "../demoData";

export function AnalyticsWorkspaceClient() {
  const [selectedDept, setSelectedDept] = useState("ALL");
  const [insights, setInsights] =
    useState<DemoExplainableInsight[]>(DEMO_AI_INSIGHTS);

  const visibleWorkload = DEMO_DEPARTMENT_WORKLOAD.filter(
    (d) => selectedDept === "ALL" || d.department === selectedDept
  );

  const visibleInsights = insights.filter(
    (i) => selectedDept === "ALL" || i.department === selectedDept
  );

  function markReviewed(id: string) {
    setInsights((prev) =>
      prev.map((item) =>
        item.id === id ? { ...item, reviewStatus: "Reviewed (Demo)" } : item
      )
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3 rounded border border-[#E4E8EE] bg-white p-4">
        <span className="font-mono text-xs font-semibold text-[#526075]">
          DEPARTMENT SCOPE (DEMO FIXTURE)
        </span>
        <select
          aria-label="Filter analytics by department"
          value={selectedDept}
          onChange={(e) => setSelectedDept(e.target.value)}
          className="min-h-[38px] rounded-[2px] border border-[#E4E8EE] bg-white px-3 text-xs font-semibold text-[#172238] focus-visible:outline-2 focus-visible:outline-[#F58220]"
        >
          <option value="ALL">All Departments</option>
          {DEMO_DEPARTMENT_WORKLOAD.map((d) => (
            <option key={d.department} value={d.department}>
              {d.department}
            </option>
          ))}
        </select>
      </div>

      <section
        aria-labelledby="workload-heading"
        className="rounded border border-[#E4E8EE] bg-white p-5"
      >
        <h2
          id="workload-heading"
          className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]"
        >
          Department Focus &amp; Policy Compliance (Demo)
        </h2>
        <div className="mt-4 grid gap-4 sm:grid-cols-2">
          {visibleWorkload.map((dept) => (
            <article
              key={dept.department}
              className="rounded-[2px] border border-[#E4E8EE] bg-[#F5F6F8] p-4"
            >
              <div className="flex items-center justify-between gap-2">
                <strong className="font-[family-name:var(--font-space-grotesk)] text-base font-bold text-[#0B1220]">
                  {dept.department}
                </strong>
                <span className="font-mono text-xs text-[#526075]">
                  {dept.activeDevices} devices
                </span>
              </div>

              <div className="mt-3 space-y-2.5">
                <div>
                  <div className="flex justify-between font-mono text-xs text-[#172238]">
                    <span>Approved Focus Sessions</span>
                    <span>{dept.approvedFocusPercent}%</span>
                  </div>
                  <div className="mt-1 h-2 w-full rounded-[2px] bg-[#E8EDF4]">
                    <div
                      className="h-2 rounded-[2px] bg-[#E99B25]"
                      style={{ width: `${dept.approvedFocusPercent}%` }}
                    />
                  </div>
                </div>

                <div>
                  <div className="flex justify-between font-mono text-xs text-[#172238]">
                    <span>Policy Adherence</span>
                    <span>{dept.policyCompliancePercent}%</span>
                  </div>
                  <div className="mt-1 h-2 w-full rounded-[2px] bg-[#E8EDF4]">
                    <div
                      className="h-2 rounded-[2px] bg-[#268FE0]"
                      style={{ width: `${dept.policyCompliancePercent}%` }}
                    />
                  </div>
                </div>
              </div>
            </article>
          ))}
        </div>
      </section>

      <section aria-labelledby="insights-heading" className="space-y-3">
        <h2
          id="insights-heading"
          className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]"
        >
          Explainable Observations (Measured vs. Inferred)
        </h2>

        {visibleInsights.length === 0 ? (
          <div className="rounded border border-[#E4E8EE] bg-white p-8 text-center text-sm text-[#526075]">
            No active AI observations for this department in the current demo
            dataset.
          </div>
        ) : (
          visibleInsights.map((insight) => (
            <article
              key={insight.id}
              className="rounded border border-[#E4E8EE] border-l-3 border-l-[#E99B25] bg-white p-5"
            >
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <span className="font-mono text-xs font-semibold text-[#E99B25]">
                    {insight.id} · {insight.department}
                  </span>
                  <h3 className="mt-1 font-[family-name:var(--font-space-grotesk)] text-base font-bold text-[#0B1220]">
                    {insight.title}
                  </h3>
                </div>

                <button
                  type="button"
                  onClick={() => markReviewed(insight.id)}
                  className="inline-flex min-h-[36px] items-center gap-1.5 rounded-[2px] border border-[#E4E8EE] bg-[#F5F6F8] px-3 py-1.5 font-mono text-xs font-semibold text-[#0B1220] hover:bg-[#E8EDF4] focus-visible:outline-2 focus-visible:outline-[#F58220]"
                >
                  <CheckCircle2 size={14} aria-hidden="true" />
                  <span>{insight.reviewStatus}</span>
                </button>
              </div>

              <div className="mt-4 grid gap-3 sm:grid-cols-3">
                <div className="rounded-[2px] border border-[#E4E8EE] bg-[#F5F6F8] p-3">
                  <span className="block font-mono text-xs font-semibold text-[#0B1220]">
                    MEASURED FACT
                  </span>
                  <p className="mt-1 text-xs leading-relaxed text-[#526075]">
                    {insight.measuredFact}
                  </p>
                </div>

                <div className="rounded-[2px] border border-[#E4E8EE] bg-[#F5F6F8] p-3">
                  <span className="block font-mono text-xs font-semibold text-[#E99B25]">
                    INFERRED INDICATOR
                  </span>
                  <p className="mt-1 text-xs leading-relaxed text-[#526075]">
                    {insight.inferredIndicator}
                  </p>
                </div>

                <div className="rounded-[2px] border border-[#E4E8EE] bg-[#F5F6F8] p-3">
                  <span className="block font-mono text-xs font-semibold text-[#268FE0]">
                    SUPPORTING EVIDENCE
                  </span>
                  <p className="mt-1 text-xs leading-relaxed text-[#526075]">
                    {insight.supportingEvidence}
                  </p>
                </div>
              </div>
            </article>
          ))
        )}
      </section>

      <aside className="flex items-start gap-3 rounded border border-[#E4E8EE] border-l-3 border-l-[#E99B25] bg-white p-4 text-xs leading-relaxed text-[#526075]">
        <Scale size={18} className="mt-0.5 shrink-0 text-[#E99B25]" aria-hidden="true" />
        <div>
          <strong className="block text-sm font-bold text-[#0B1220]">
            Explainable AI Governance Guarantee
          </strong>
          Trackora AI never generates personal moral, loyalty, or psychological
          scores and never executes automated disciplinary actions. Every
          observation links to verifiable operational evidence for human review.
        </div>
      </aside>
    </div>
  );
}
