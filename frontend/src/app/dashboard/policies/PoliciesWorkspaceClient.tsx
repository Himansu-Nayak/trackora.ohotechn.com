"use client";

import { useState } from "react";
import { Check, LockKeyhole, RotateCcw, Search, X } from "lucide-react";
import {
  DEMO_POLICY_EXCEPTIONS,
  DEMO_POLICY_RULES,
  type DemoPolicyException,
  type PolicyRuleType,
} from "../demoData";

type ViewTab = "RULES" | "EXCEPTIONS";

export function PoliciesWorkspaceClient() {
  const [view, setView] = useState<ViewTab>("RULES");
  const [ruleType, setRuleType] = useState<"ALL" | PolicyRuleType>("ALL");
  const [query, setQuery] = useState("");
  const [exceptions, setExceptions] = useState<DemoPolicyException[]>(
    DEMO_POLICY_EXCEPTIONS
  );

  const filteredRules = DEMO_POLICY_RULES.filter((rule) => {
    const matchesType = ruleType === "ALL" || rule.type === ruleType;
    const matchesQuery =
      !query.trim() ||
      rule.name.toLowerCase().includes(query.toLowerCase()) ||
      rule.target.toLowerCase().includes(query.toLowerCase()) ||
      rule.department.toLowerCase().includes(query.toLowerCase());
    return matchesType && matchesQuery;
  });

  function updateExceptionStatus(
    id: string,
    nextStatus: "Approved (Demo)" | "Declined (Demo)"
  ) {
    setExceptions((prev) =>
      prev.map((item) =>
        item.id === id ? { ...item, status: nextStatus } : item
      )
    );
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3 rounded border border-[#E4E8EE] bg-white p-4">
        <div role="tablist" aria-label="Policy workspace views" className="flex gap-2">
          <button
            type="button"
            role="tab"
            aria-selected={view === "RULES"}
            onClick={() => setView("RULES")}
            className={`min-h-[38px] rounded-[2px] border px-3.5 py-1.5 text-xs font-semibold focus-visible:outline-2 focus-visible:outline-[#F58220] ${
              view === "RULES"
                ? "border-[#268FE0] bg-[#268FE0] text-white"
                : "border-[#E4E8EE] bg-[#F5F6F8] text-[#172238] hover:bg-[#E8EDF4]"
            }`}
          >
            Policy Rules ({DEMO_POLICY_RULES.length})
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={view === "EXCEPTIONS"}
            onClick={() => setView("EXCEPTIONS")}
            className={`min-h-[38px] rounded-[2px] border px-3.5 py-1.5 text-xs font-semibold focus-visible:outline-2 focus-visible:outline-[#F58220] ${
              view === "EXCEPTIONS"
                ? "border-[#268FE0] bg-[#268FE0] text-white"
                : "border-[#E4E8EE] bg-[#F5F6F8] text-[#172238] hover:bg-[#E8EDF4]"
            }`}
          >
            Exception Queue ({exceptions.length})
          </button>
        </div>

        {view === "RULES" && (
          <div className="flex flex-wrap items-center gap-2">
            <select
              aria-label="Filter by rule type"
              value={ruleType}
              onChange={(e) =>
                setRuleType(e.target.value as "ALL" | PolicyRuleType)
              }
              className="min-h-[38px] rounded-[2px] border border-[#E4E8EE] bg-white px-3 text-xs font-semibold text-[#172238] focus-visible:outline-2 focus-visible:outline-[#F58220]"
            >
              <option value="ALL">All Rule Types</option>
              <option value="ALLOWLIST">Allowlist</option>
              <option value="BLOCKLIST">Blocklist</option>
              <option value="KEYWORD">Keyword</option>
            </select>

            <div className="relative min-w-[200px]">
              <Search
                size={15}
                className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-[#526075]"
                aria-hidden="true"
              />
              <input
                type="search"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Filter rules..."
                aria-label="Filter policy rules"
                className="w-full rounded-[2px] border border-[#E4E8EE] py-2 pl-9 pr-3 text-sm text-[#172238] focus-visible:outline-2 focus-visible:outline-[#F58220]"
              />
            </div>
          </div>
        )}
      </div>

      {view === "RULES" ? (
        filteredRules.length === 0 ? (
          <div className="rounded border border-[#E4E8EE] bg-white p-10 text-center">
            <LockKeyhole size={28} className="mx-auto text-[#268FE0]" aria-hidden="true" />
            <h2 className="mt-3 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
              No matching policy rules
            </h2>
            <button
              type="button"
              onClick={() => {
                setRuleType("ALL");
                setQuery("");
              }}
              className="mt-4 inline-flex min-h-[40px] items-center gap-2 rounded-[2px] border border-[#E4E8EE] px-4 py-2 text-sm font-semibold text-[#0B1220] hover:bg-[#F5F6F8]"
            >
              <RotateCcw size={14} aria-hidden="true" />
              <span>Reset Filters</span>
            </button>
          </div>
        ) : (
          <div className="rounded border border-[#E4E8EE] bg-white p-5">
            <div className="overflow-x-auto">
              <table className="w-full min-w-[640px] border-collapse text-left text-sm">
                <thead>
                  <tr className="border-b border-[#E4E8EE] font-mono text-xs text-[#526075]">
                    <th className="py-2.5 pr-4 font-semibold">ID</th>
                    <th className="py-2.5 pr-4 font-semibold">POLICY NAME</th>
                    <th className="py-2.5 pr-4 font-semibold">TYPE</th>
                    <th className="py-2.5 pr-4 font-semibold">TARGET</th>
                    <th className="py-2.5 pr-4 font-semibold">DEPARTMENT</th>
                    <th className="py-2.5 font-semibold">STATUS</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredRules.map((rule) => (
                    <tr key={rule.id} className="border-b border-[#F1F5F9]">
                      <td className="py-3 pr-4 font-mono text-xs font-semibold text-[#0B1220]">
                        {rule.id}
                      </td>
                      <td className="py-3 pr-4 text-xs font-semibold text-[#172238]">
                        {rule.name}
                      </td>
                      <td className="py-3 pr-4 font-mono text-xs font-semibold text-[#268FE0]">
                        {rule.type}
                      </td>
                      <td className="py-3 pr-4 font-mono text-xs text-[#526075]">
                        {rule.target}
                      </td>
                      <td className="py-3 pr-4 text-xs text-[#526075]">
                        {rule.department}
                      </td>
                      <td className="py-3">
                        <span className="inline-block rounded-[2px] border border-[#BFDBFE] bg-[#EFF6FF] px-2 py-0.5 font-mono text-xs font-semibold text-[#1E40AF]">
                          {rule.status}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )
      ) : (
        <div className="space-y-3">
          {exceptions.map((item) => (
            <article
              key={item.id}
              className="flex flex-wrap items-center justify-between gap-4 rounded border border-[#E4E8EE] bg-white p-5"
            >
              <div>
                <span className="font-mono text-xs font-semibold text-[#268FE0]">
                  {item.id} · {item.department}
                </span>
                <h2 className="mt-1 font-[family-name:var(--font-space-grotesk)] text-base font-bold text-[#0B1220]">
                  {item.requester} — {item.resource}
                </h2>
                <p className="mt-1 text-xs text-[#526075]">{item.reason}</p>
                <p className="mt-2 font-mono text-xs font-semibold text-[#0B1220]">
                  Status: {item.status}
                </p>
              </div>

              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() =>
                    updateExceptionStatus(item.id, "Approved (Demo)")
                  }
                  className="inline-flex min-h-[38px] items-center gap-1.5 rounded-[2px] border border-[#A7F3D0] bg-[#ECFDF5] px-3 py-1.5 text-xs font-semibold text-[#0F764A] hover:bg-[#D1FAE5] focus-visible:outline-2 focus-visible:outline-[#F58220]"
                >
                  <Check size={14} aria-hidden="true" />
                  <span>Approve (Demo)</span>
                </button>
                <button
                  type="button"
                  onClick={() =>
                    updateExceptionStatus(item.id, "Declined (Demo)")
                  }
                  className="inline-flex min-h-[38px] items-center gap-1.5 rounded-[2px] border border-[#FECACA] bg-[#FEF3F2] px-3 py-1.5 text-xs font-semibold text-[#B42318] hover:bg-[#FEE4E2] focus-visible:outline-2 focus-visible:outline-[#F58220]"
                >
                  <X size={14} aria-hidden="true" />
                  <span>Decline (Demo)</span>
                </button>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
