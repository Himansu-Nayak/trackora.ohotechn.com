"use client";

import { useEffect, useState } from "react";
import { AlertCircle } from "lucide-react";
import {
  listAdminSubscriptions,
  suspendAdminSubscription,
  type OrganisationSubscriptionDto,
} from "@/lib/api";

export default function AdminSubscriptionsPage() {
  const [items, setItems] = useState<OrganisationSubscriptionDto[]>([]);
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [query, setQuery] = useState("");
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    listAdminSubscriptions()
      .then((data) => {
        if (active) setItems(data);
      })
      .catch((err) => {
        if (active) {
          setError(err instanceof Error ? err.message : "Platform Super Admin authentication required.");
        }
      });
    return () => {
      active = false;
    };
  }, []);

  async function handleSuspend(id: string) {
    try {
      await suspendAdminSubscription(id, "Administrative suspension from /admin/subscriptions");
      setItems(await listAdminSubscriptions());
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not suspend subscription.");
    }
  }

  const filtered = items.filter((sub) => {
    const matchesStatus = statusFilter === "ALL" || sub.status === statusFilter;
    const matchesQuery =
      !query.trim() ||
      sub.organisationId.toLowerCase().includes(query.trim().toLowerCase());
    return matchesStatus && matchesQuery;
  });

  return (
    <div className="mx-auto max-w-6xl space-y-6 p-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Admin — Organisation Subscriptions
        </h1>
        <div className="flex flex-wrap gap-2">
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Filter by Organisation ID..."
            className="rounded border border-[#D4DCE6] bg-white px-3 py-1.5 text-xs text-[#0B1220]"
          />
          <select
            aria-label="Filter subscription status"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            className="rounded border border-[#D4DCE6] bg-white px-3 py-1.5 text-xs text-[#0B1220]"
          >
            <option value="ALL">All Statuses</option>
            <option value="TRIAL">TRIAL</option>
            <option value="ACTIVE">ACTIVE</option>
            <option value="EXPIRED">EXPIRED</option>
            <option value="SUSPENDED">SUSPENDED</option>
          </select>
        </div>
      </div>
      {error && (
        <div className="flex items-start gap-2 rounded border border-[#FCA5A5] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]">
          <AlertCircle size={18} className="mt-0.5 shrink-0" />
          <span>{error}</span>
        </div>
      )}
      <div className="overflow-x-auto rounded border border-[#E4E8EE] bg-white p-4">
        <table className="w-full text-left text-xs">
          <thead className="border-b border-[#E4E8EE] font-mono text-[#526075]">
            <tr>
              <th className="py-2 pr-4">Organisation ID</th>
              <th className="py-2 pr-4">Status</th>
              <th className="py-2 pr-4">Trial Ends</th>
              <th className="py-2 pr-4">Expires At</th>
              <th className="py-2 pr-4">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-[#F1F5F9]">
            {filtered.map((sub) => (
              <tr key={sub.id}>
                <td className="py-2 pr-4 font-mono">{sub.organisationId}</td>
                <td className="py-2 pr-4 font-mono font-semibold">{sub.status}</td>
                <td className="py-2 pr-4">{sub.trialEndsAt ?? "—"}</td>
                <td className="py-2 pr-4">{sub.expiresAt ?? "—"}</td>
                <td className="py-2 pr-4">
                  {sub.status !== "SUSPENDED" && (
                    <button
                      type="button"
                      onClick={() => handleSuspend(sub.id)}
                      className="rounded border border-[#FCA5A5] px-2.5 py-1 text-[#991B1B] hover:bg-[#FEF2F2]"
                    >
                      Suspend
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
