"use client";

import { useEffect, useState, type FormEvent } from "react";
import { Plus, RefreshCw, Workflow } from "lucide-react";
import {
  ApiClientError,
  createWorkflow,
  listWorkflows,
  toggleWorkflow,
  type WorkflowRuleDto,
} from "@/lib/api";

export function WorkflowsClient() {
  const [rules, setRules] = useState<WorkflowRuleDto[]>([]);
  const [name, setName] = useState("");
  const [triggerEvent, setTriggerEvent] = useState("SUPPORT_TICKET_CREATED");
  const [actionType, setActionType] = useState("SEND_NOTIFICATION");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  async function reload() {
    setError(null);
    try {
      const rows = await listWorkflows();
      setRules(rows);
    } catch (err) {
      setError(
        err instanceof ApiClientError
          ? err.message
          : "Sign in as an Organisation Admin to manage automation workflows."
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    let active = true;
    listWorkflows()
      .then((rows) => {
        if (active) setRules(rows);
      })
      .catch((err) => {
        if (active) {
          setError(
            err instanceof ApiClientError
              ? err.message
              : "Sign in as an Organisation Admin to manage automation workflows."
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

  async function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!name.trim()) {
      setError("Workflow name is required.");
      return;
    }
    setSubmitting(true);
    setError(null);
    try {
      await createWorkflow({ name: name.trim(), triggerEvent, actionType });
      setName("");
      await reload();
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Failed to create workflow.");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleToggle(id: string) {
    try {
      await toggleWorkflow(id);
      await reload();
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Failed to toggle workflow.");
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2">
            <Workflow size={20} className="text-[#F58220]" aria-hidden="true" />
            <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
              Workflow Automation
            </h1>
          </div>
          <p className="mt-1 text-sm text-[#526075]">
            Configure RBAC-safe, idempotent trigger-to-action rules for your
            organisation.
          </p>
        </div>
        <button
          type="button"
          onClick={reload}
          className="inline-flex items-center gap-2 rounded border border-[#E4E8EE] bg-white px-4 py-2 text-xs font-semibold text-[#0B1220] hover:bg-[#F5F6F8]"
        >
          <RefreshCw size={14} aria-hidden="true" />
          <span>Refresh</span>
        </button>
      </div>

      {error && (
        <div role="alert" className="rounded border border-[#FECACA] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]">
          {error}
        </div>
      )}

      <form onSubmit={handleCreate} className="grid gap-4 rounded border border-[#E4E8EE] bg-white p-5 sm:grid-cols-4">
        <input
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="Rule name"
          className="rounded border border-[#E4E8EE] px-3 py-2 text-sm"
        />
        <select
          value={triggerEvent}
          onChange={(e) => setTriggerEvent(e.target.value)}
          className="rounded border border-[#E4E8EE] px-3 py-2 text-sm"
        >
          <option value="SUPPORT_TICKET_CREATED">SUPPORT_TICKET_CREATED</option>
          <option value="SUPPORT_SLA_APPROACHING">SUPPORT_SLA_APPROACHING</option>
          <option value="ORGANISATION_APPROVED">ORGANISATION_APPROVED</option>
          <option value="SUBSCRIPTION_EXPIRING">SUBSCRIPTION_EXPIRING</option>
        </select>
        <select
          value={actionType}
          onChange={(e) => setActionType(e.target.value)}
          className="rounded border border-[#E4E8EE] px-3 py-2 text-sm"
        >
          <option value="SEND_NOTIFICATION">SEND_NOTIFICATION</option>
          <option value="SEND_EMAIL">SEND_EMAIL</option>
          <option value="CREATE_TASK">CREATE_TASK</option>
          <option value="ESCALATE_TO_MANAGER">ESCALATE_TO_MANAGER</option>
        </select>
        <button
          type="submit"
          disabled={submitting}
          className="inline-flex items-center justify-center gap-2 rounded bg-[#0B1220] px-4 py-2 text-xs font-semibold text-white hover:bg-[#172238] disabled:opacity-50"
        >
          <Plus size={14} aria-hidden="true" />
          <span>{submitting ? "Saving..." : "Add Workflow"}</span>
        </button>
      </form>

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="mb-4 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          Configured Rules ({rules.length})
        </h2>
        {loading ? (
          <p className="text-sm text-[#526075]">Loading workflows...</p>
        ) : rules.length === 0 ? (
          <p className="text-sm text-[#526075]">No workflow rules configured yet.</p>
        ) : (
          <div className="space-y-2.5">
            {rules.map((r) => (
              <div
                key={r.id}
                className="flex flex-wrap items-center justify-between gap-3 rounded border border-[#E4E8EE] p-3"
              >
                <div>
                  <div className="font-semibold text-sm text-[#0B1220]">{r.name}</div>
                  <div className="font-mono text-xs text-[#526075]">
                    {r.triggerEvent} → {r.actionType}
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => handleToggle(r.id)}
                  className={`rounded px-3 py-1 font-mono text-xs font-semibold ${
                    r.enabled
                      ? "bg-[#ECFDF5] text-[#065F46]"
                      : "bg-[#F5F6F8] text-[#526075]"
                  }`}
                >
                  {r.enabled ? "ENABLED" : "DISABLED"}
                </button>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
