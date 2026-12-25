"use client";

import { useState } from "react";
import { Activity, RotateCcw, Search, ShieldCheck } from "lucide-react";
import {
  DEMO_ACTIVITY_RECORDS,
  type ActivityCategory,
} from "../demoData";

type TabFilter = "ALL" | ActivityCategory;

const TABS: { key: TabFilter; label: string }[] = [
  { key: "ALL", label: "All Records" },
  { key: "ONLINE", label: "Online & Internet" },
  { key: "OFFLINE", label: "Offline & Files" },
  { key: "AUTHORISED", label: "Authorised Snapshots & Audio" },
];

export function ActivityWorkspaceClient() {
  const [activeTab, setActiveTab] = useState<TabFilter>("ALL");
  const [query, setQuery] = useState("");

  const filtered = DEMO_ACTIVITY_RECORDS.filter((row) => {
    const matchesTab = activeTab === "ALL" || row.category === activeTab;
    const matchesQuery =
      !query.trim() ||
      row.employee.toLowerCase().includes(query.toLowerCase()) ||
      row.summary.toLowerCase().includes(query.toLowerCase()) ||
      row.device.toLowerCase().includes(query.toLowerCase());
    return matchesTab && matchesQuery;
  });

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3 rounded border border-[#E4E8EE] bg-white p-4">
        <div role="tablist" aria-label="Activity categories" className="flex flex-wrap gap-2">
          {TABS.map((tab) => {
            const selected = activeTab === tab.key;
            return (
              <button
                key={tab.key}
                type="button"
                role="tab"
                aria-selected={selected}
                onClick={() => setActiveTab(tab.key)}
                className={`min-h-[38px] rounded-[2px] border px-3.5 py-1.5 text-xs font-semibold transition-colors focus-visible:outline-2 focus-visible:outline-[#F58220] ${
                  selected
                    ? "border-[#E94F54] bg-[#E94F54] text-white"
                    : "border-[#E4E8EE] bg-[#F5F6F8] text-[#172238] hover:bg-[#E8EDF4]"
                }`}
              >
                {tab.label}
              </button>
            );
          })}
        </div>

        <div className="relative min-w-[220px]">
          <Search
            size={15}
            className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-[#526075]"
            aria-hidden="true"
          />
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Filter by employee or device..."
            aria-label="Filter activity records"
            className="w-full rounded-[2px] border border-[#E4E8EE] py-2 pl-9 pr-3 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          />
        </div>
      </div>

      {filtered.length === 0 ? (
        <div className="rounded border border-[#E4E8EE] bg-white p-10 text-center">
          <Activity size={28} className="mx-auto text-[#E94F54]" aria-hidden="true" />
          <h2 className="mt-3 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
            No activity records match your filter
          </h2>
          <button
            type="button"
            onClick={() => {
              setActiveTab("ALL");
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
            <table className="w-full min-w-[660px] border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-[#E4E8EE] font-mono text-xs text-[#526075]">
                  <th className="py-2.5 pr-4 font-semibold">RECORD</th>
                  <th className="py-2.5 pr-4 font-semibold">EMPLOYEE</th>
                  <th className="py-2.5 pr-4 font-semibold">DEVICE</th>
                  <th className="py-2.5 pr-4 font-semibold">CATEGORY</th>
                  <th className="py-2.5 pr-4 font-semibold">ACTIVITY SUMMARY</th>
                  <th className="py-2.5 pr-4 font-semibold">DURATION</th>
                  <th className="py-2.5 font-semibold">NOTICE</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((row) => (
                  <tr key={row.id} className="border-b border-[#F1F5F9]">
                    <td className="py-3 pr-4 font-mono text-xs font-semibold text-[#0B1220]">
                      {row.id}
                    </td>
                    <td className="py-3 pr-4 text-xs font-semibold text-[#172238]">
                      {row.employee}
                    </td>
                    <td className="py-3 pr-4 font-mono text-xs text-[#526075]">
                      {row.device}
                    </td>
                    <td className="py-3 pr-4 font-mono text-xs font-semibold text-[#E94F54]">
                      {row.category}
                    </td>
                    <td className="py-3 pr-4 text-xs text-[#526075]">
                      {row.summary}
                    </td>
                    <td className="py-3 pr-4 font-mono text-xs text-[#0B1220]">
                      {row.duration}
                    </td>
                    <td className="py-3">
                      <span className="inline-block rounded-[2px] border border-[#A7F3D0] bg-[#ECFDF5] px-2 py-0.5 font-mono text-xs font-semibold text-[#0F764A]">
                        {row.noticeStatus}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <aside className="flex items-start gap-3 rounded border border-[#E4E8EE] border-l-3 border-l-[#E94F54] bg-white p-4 text-xs leading-relaxed text-[#526075]">
        <ShieldCheck size={18} className="mt-0.5 shrink-0 text-[#E94F54]" aria-hidden="true" />
        <div>
          <strong className="block text-sm font-bold text-[#0B1220]">
            Transparent Monitoring Boundary
          </strong>
          All records are disclosed, scoped to authorised corporate devices, and
          accessible to employees for self-review. Covert keylogging and
          password capture are strictly prohibited.
        </div>
      </aside>
    </div>
  );
}
