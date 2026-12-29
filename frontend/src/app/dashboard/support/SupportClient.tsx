"use client";

import { useEffect, useState, type FormEvent } from "react";
import { LifeBuoy, Plus, RefreshCw } from "lucide-react";
import {
  ApiClientError,
  createSupportTicket,
  listSupportTickets,
  type SupportTicketDto,
} from "@/lib/api";

export function SupportClient() {
  const [tickets, setTickets] = useState<SupportTicketDto[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [subject, setSubject] = useState("");
  const [description, setDescription] = useState("");
  const [priority, setPriority] = useState("MEDIUM");
  const [category, setCategory] = useState("GENERAL");
  const [submitting, setSubmitting] = useState(false);

  async function reload() {
    setError(null);
    try {
      const rows = await listSupportTickets();
      setTickets(rows);
    } catch (err) {
      setError(
        err instanceof ApiClientError
          ? err.message
          : "Sign in to view and create organisation support tickets."
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    let active = true;
    listSupportTickets()
      .then((rows) => {
        if (active) setTickets(rows);
      })
      .catch((err) => {
        if (active) {
          setError(
            err instanceof ApiClientError
              ? err.message
              : "Sign in to view and create organisation support tickets."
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
    if (!subject.trim() || !description.trim()) {
      setError("Subject and description are required.");
      return;
    }
    setSubmitting(true);
    setError(null);
    try {
      await createSupportTicket({
        subject: subject.trim(),
        description: description.trim(),
        priority,
        category,
      });
      setSubject("");
      setDescription("");
      await reload();
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Failed to create ticket.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
            Support Tickets
          </h1>
          <p className="mt-1 text-sm text-[#526075]">
            Raise and track organisation-scoped support requests with Cognisoftoho
            Technologies.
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
        <div
          role="alert"
          className="rounded border border-[#FECACA] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]"
        >
          {error}
        </div>
      )}

      <form
        onSubmit={handleCreate}
        className="space-y-4 rounded border border-[#E4E8EE] bg-white p-5"
      >
        <div className="flex items-center gap-2 font-[family-name:var(--font-space-grotesk)] text-base font-bold text-[#0B1220]">
          <Plus size={16} className="text-[#F58220]" aria-hidden="true" />
          <span>New Support Ticket</span>
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label htmlFor="tkt-subject" className="mb-1 block text-xs font-semibold text-[#172238]">
              Subject
            </label>
            <input
              id="tkt-subject"
              value={subject}
              onChange={(e) => setSubject(e.target.value)}
              className="w-full rounded border border-[#E4E8EE] px-3 py-2 text-sm"
              placeholder="Endpoint agent activation question"
            />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label htmlFor="tkt-priority" className="mb-1 block text-xs font-semibold text-[#172238]">
                Priority
              </label>
              <select
                id="tkt-priority"
                value={priority}
                onChange={(e) => setPriority(e.target.value)}
                className="w-full rounded border border-[#E4E8EE] px-3 py-2 text-sm"
              >
                <option value="LOW">LOW</option>
                <option value="MEDIUM">MEDIUM</option>
                <option value="HIGH">HIGH</option>
                <option value="CRITICAL">CRITICAL</option>
              </select>
            </div>
            <div>
              <label htmlFor="tkt-category" className="mb-1 block text-xs font-semibold text-[#172238]">
                Category
              </label>
              <select
                id="tkt-category"
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                className="w-full rounded border border-[#E4E8EE] px-3 py-2 text-sm"
              >
                <option value="GENERAL">GENERAL</option>
                <option value="BILLING">BILLING</option>
                <option value="SECURITY">SECURITY</option>
                <option value="TECHNICAL">TECHNICAL</option>
              </select>
            </div>
          </div>
        </div>

        <div>
          <label htmlFor="tkt-desc" className="mb-1 block text-xs font-semibold text-[#172238]">
            Description
          </label>
          <textarea
            id="tkt-desc"
            rows={3}
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            className="w-full rounded border border-[#E4E8EE] px-3 py-2 text-sm"
            placeholder="Describe the issue or request..."
          />
        </div>

        <button
          type="submit"
          disabled={submitting}
          className="inline-flex items-center gap-2 rounded bg-[#0B1220] px-4 py-2 text-xs font-semibold text-white hover:bg-[#172238] disabled:opacity-50"
        >
          <LifeBuoy size={14} aria-hidden="true" />
          <span>{submitting ? "Creating Ticket..." : "Create Support Ticket"}</span>
        </button>
      </form>

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="mb-4 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          Ticket Queue ({tickets.length})
        </h2>
        {loading ? (
          <p className="text-sm text-[#526075]">Loading tickets...</p>
        ) : tickets.length === 0 ? (
          <p className="text-sm text-[#526075]">No support tickets recorded yet.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-[#E4E8EE] font-mono text-xs text-[#526075]">
                  <th className="py-2 pr-4">Ticket</th>
                  <th className="py-2 pr-4">Subject</th>
                  <th className="py-2 pr-4">Priority</th>
                  <th className="py-2 pr-4">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#E4E8EE]">
                {tickets.map((t) => (
                  <tr key={t.id}>
                    <td className="py-2.5 pr-4 font-mono text-xs font-semibold text-[#0B1220]">
                      {t.ticketCode}
                    </td>
                    <td className="py-2.5 pr-4 text-[#172238]">{t.subject}</td>
                    <td className="py-2.5 pr-4 font-mono text-xs">{t.priority}</td>
                    <td className="py-2.5 pr-4">
                      <span className="rounded bg-[#EFF6FF] px-2 py-0.5 font-mono text-xs font-semibold text-[#1E40AF]">
                        {t.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
