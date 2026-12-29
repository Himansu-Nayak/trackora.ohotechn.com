"use client";

import { useEffect, useState } from "react";
import { ArrowRight, CheckCircle2, Filter, Kanban, RefreshCw } from "lucide-react";
import {
  ApiClientError,
  convertCrmLead,
  type LeadRecord,
  listCrmLeads,
  updateCrmLead,
} from "@/lib/api";

const KANBAN_STAGES = [
  { key: "NEW", label: "New Leads", accent: "#268FE0" },
  { key: "ASSIGNED", label: "Assigned", accent: "#6366F1" },
  { key: "CONTACTED", label: "Contacted", accent: "#0EA5E9" },
  { key: "FOLLOW_UP", label: "Follow-Up", accent: "#F58220" },
  { key: "QUALIFIED", label: "Qualified", accent: "#10B981" },
  { key: "CONVERTED", label: "Converted", accent: "#059669" },
];

export function CrmKanbanClient() {
  const [leads, setLeads] = useState<LeadRecord[]>([]);
  const [query, setQuery] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState<string | null>(null);

  async function reload(search = query) {
    setError(null);
    try {
      const rows = await listCrmLeads({ q: search || undefined });
      setLeads(rows);
    } catch (err) {
      setError(
        err instanceof ApiClientError
          ? err.message
          : "Sign in with CRM Manager or Super Admin privileges to access the Kanban pipeline."
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    let active = true;
    listCrmLeads()
      .then((rows) => {
        if (active) setLeads(rows);
      })
      .catch((err) => {
        if (active) {
          setError(
            err instanceof ApiClientError
              ? err.message
              : "Sign in with CRM Manager or Super Admin privileges to access the Kanban pipeline."
          );
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  async function handleMove(leadId: string, nextStage: string) {
    setBusyId(leadId);
    setError(null);
    try {
      if (nextStage === "CONVERTED") {
        await convertCrmLead(leadId);
      } else {
        await updateCrmLead(leadId, { status: nextStage });
      }
      await reload();
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Stage update failed.");
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2">
            <Kanban size={20} className="text-[#F58220]" aria-hidden="true" />
            <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
              CRM Lead Pipeline (Kanban)
            </h1>
          </div>
          <p className="mt-1 text-sm text-[#526075]">
            Server-validated stage transitions, lead qualification, and one-click
            organisation conversion.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <div className="relative">
            <Filter size={14} className="absolute left-3 top-1/2 -translate-y-1/2 text-[#526075]" />
            <input
              type="search"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === "Enter") reload(query);
              }}
              placeholder="Search leads..."
              className="rounded border border-[#E4E8EE] bg-white py-1.5 pl-8 pr-3 text-xs text-[#0B1220]"
            />
          </div>
          <button
            type="button"
            onClick={() => reload(query)}
            className="inline-flex items-center gap-1.5 rounded border border-[#E4E8EE] bg-white px-3 py-1.5 text-xs font-semibold text-[#0B1220] hover:bg-[#F5F6F8]"
          >
            <RefreshCw size={13} aria-hidden="true" />
            <span>Refresh</span>
          </button>
        </div>
      </div>

      {error && (
        <div
          role="alert"
          className="rounded border border-[#FECACA] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]"
        >
          {error}
        </div>
      )}

      {loading ? (
        <div className="rounded border border-[#E4E8EE] bg-white p-6 text-sm text-[#526075]">
          Loading CRM pipeline...
        </div>
      ) : (
        <div className="grid gap-4 md:grid-cols-3 xl:grid-cols-6">
          {KANBAN_STAGES.map((stage, stageIdx) => {
            const stageLeads = leads.filter((l) => l.status === stage.key);
            const nextStage = KANBAN_STAGES[stageIdx + 1];
            return (
              <div
                key={stage.key}
                className="flex flex-col rounded border border-[#E4E8EE] bg-[#F8FAFC] p-3"
              >
                <div
                  className="mb-3 flex items-center justify-between border-b border-[#E4E8EE] pb-2"
                  style={{ borderTop: `3px solid ${stage.accent}`, paddingTop: 6 }}
                >
                  <span className="font-[family-name:var(--font-space-grotesk)] text-xs font-bold text-[#0B1220]">
                    {stage.label}
                  </span>
                  <span className="rounded bg-white px-1.5 py-0.5 font-mono text-[11px] font-semibold text-[#526075]">
                    {stageLeads.length}
                  </span>
                </div>

                <div className="space-y-2.5">
                  {stageLeads.length === 0 ? (
                    <p className="py-4 text-center text-xs text-[#718096]">
                      No leads
                    </p>
                  ) : (
                    stageLeads.map((lead) => (
                      <article
                        key={lead.id}
                        className="rounded border border-[#E4E8EE] bg-white p-3 shadow-xs"
                      >
                        <div className="font-semibold text-xs text-[#0B1220]">
                          {lead.organisationName}
                        </div>
                        <div className="mt-0.5 text-[11px] text-[#526075]">
                          {lead.fullName}
                        </div>
                        <div className="mt-1 truncate font-mono text-[10px] text-[#718096]">
                          {lead.email}
                        </div>
                        {nextStage && (
                          <button
                            type="button"
                            disabled={busyId === lead.id}
                            onClick={() => handleMove(lead.id, nextStage.key)}
                            className="mt-2.5 inline-flex w-full items-center justify-center gap-1 rounded bg-[#0B1220] px-2 py-1 text-[11px] font-semibold text-white hover:bg-[#172238] disabled:opacity-50"
                          >
                            {nextStage.key === "CONVERTED" ? (
                              <CheckCircle2 size={11} />
                            ) : (
                              <ArrowRight size={11} />
                            )}
                            <span>Move to {nextStage.label}</span>
                          </button>
                        )}
                      </article>
                    ))
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
