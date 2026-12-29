"use client";

import { useEffect, useState } from "react";
import { CheckCircle2, Clock, Download, RefreshCw, ShieldCheck, Users, XCircle } from "lucide-react";
import {
  type AdminApprovalsOverview,
  ApiClientError,
  approveOrganisation,
  fetchAdminApprovals,
  getApiBaseUrl,
  reactivateOrganisation,
  rejectOrganisation,
  suspendOrganisation,
} from "@/lib/api";

export function ApprovalsClient() {
  const [data, setData] = useState<AdminApprovalsOverview | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState<string | null>(null);

  async function load() {
    setLoading(true);
    setError(null);
    try {
      const overview = await fetchAdminApprovals();
      setData(overview);
    } catch (err) {
      setError(
        err instanceof ApiClientError
          ? err.message
          : "Sign in as an Administrator to view Approvals & Leads."
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    let active = true;
    fetchAdminApprovals()
      .then((overview) => {
        if (active) {
          setData(overview);
          setError(null);
        }
      })
      .catch((err) => {
        if (active) {
          setError(
            err instanceof ApiClientError
              ? err.message
              : "Sign in as an Administrator to view Approvals & Leads."
          );
        }
      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });
    return () => {
      active = false;
    };
  }, []);

  async function handleApprove(orgId: string) {
    setBusyId(orgId);
    try {
      await approveOrganisation(orgId);
      await load();
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Approval failed.");
    } finally {
      setBusyId(null);
    }
  }

  async function handleReject(orgId: string) {
    setBusyId(orgId);
    try {
      await rejectOrganisation(orgId);
      await load();
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Rejection failed.");
    } finally {
      setBusyId(null);
    }
  }

  async function handleSuspend(orgId: string) {
    setBusyId(orgId);
    try {
      await suspendOrganisation(orgId, "Suspended by Platform Administrator");
      await load();
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Suspension failed.");
    } finally {
      setBusyId(null);
    }
  }

  async function handleReactivate(orgId: string) {
    setBusyId(orgId);
    try {
      await reactivateOrganisation(orgId);
      await load();
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Reactivation failed.");
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
            Approvals &amp; Lead Capture
          </h1>
          <p className="mt-1 text-sm text-[#526075]">
            Review email-verified organisation registrations and every captured
            inbound lead so no prospect is missed.
          </p>
        </div>
        <button
          type="button"
          onClick={load}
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

      {loading ? (
        <div className="rounded border border-[#E4E8EE] bg-white p-6 text-sm text-[#526075]">
          Loading approvals and captured leads...
        </div>
      ) : (
        data && (
          <>
            <section className="rounded border border-[#E4E8EE] bg-white p-5">
              <div className="mb-4 flex items-center gap-2">
                <ShieldCheck size={18} className="text-[#F58220]" aria-hidden="true" />
                <h2 className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
                  Organisation Approvals ({data.organisations.length})
                </h2>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full border-collapse text-left text-sm">
                  <thead>
                    <tr className="border-b border-[#E4E8EE] font-mono text-xs text-[#526075]">
                      <th className="py-2.5 pr-4">Organisation</th>
                      <th className="py-2.5 pr-4">Administrator</th>
                      <th className="py-2.5 pr-4">Status</th>
                      <th className="py-2.5 text-right">Action</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#E4E8EE]">
                    {data.organisations.map((org) => (
                      <tr key={org.organisationId}>
                        <td className="py-3 pr-4">
                          <div className="font-semibold text-[#0B1220]">
                            {org.organisationName}
                          </div>
                          <div className="font-mono text-xs text-[#526075]">
                            {org.organisationSlug}
                          </div>
                        </td>
                        <td className="py-3 pr-4">
                          <div className="text-[#172238]">{org.adminName}</div>
                          <div className="font-mono text-xs text-[#526075]">
                            {org.adminEmail}
                          </div>
                        </td>
                        <td className="py-3 pr-4">
                          <span className="inline-flex items-center gap-1 rounded bg-[#F5F6F8] px-2.5 py-1 font-mono text-xs font-semibold text-[#0B1220]">
                            {org.status === "PENDING_APPROVAL" && (
                              <Clock size={12} className="text-[#F58220]" />
                            )}
                            {org.status}
                          </span>
                        </td>
                        <td className="py-3 text-right">
                          <div className="inline-flex flex-wrap justify-end gap-2">
                            {org.status === "PENDING_APPROVAL" && (
                              <>
                                <button
                                  type="button"
                                  disabled={busyId === org.organisationId}
                                  onClick={() => handleApprove(org.organisationId)}
                                  className="inline-flex items-center gap-1 rounded bg-[#0B1220] px-3 py-1.5 text-xs font-semibold text-white hover:bg-[#172238] disabled:opacity-50"
                                >
                                  <CheckCircle2 size={13} />
                                  Approve
                                </button>
                                <button
                                  type="button"
                                  disabled={busyId === org.organisationId}
                                  onClick={() => handleReject(org.organisationId)}
                                  className="inline-flex items-center gap-1 rounded border border-[#FECACA] bg-[#FEF2F2] px-3 py-1.5 text-xs font-semibold text-[#991B1B] hover:bg-[#FEE2E2] disabled:opacity-50"
                                >
                                  <XCircle size={13} />
                                  Reject
                                </button>
                              </>
                            )}
                            {org.status === "ACTIVE" && (
                              <button
                                type="button"
                                disabled={busyId === org.organisationId}
                                onClick={() => handleSuspend(org.organisationId)}
                                className="inline-flex items-center gap-1 rounded border border-[#FCD34D] bg-[#FFFBEB] px-3 py-1.5 text-xs font-semibold text-[#92400E] hover:bg-[#FEF3C7] disabled:opacity-50"
                              >
                                Suspend
                              </button>
                            )}
                            {org.status === "SUSPENDED" && (
                              <button
                                type="button"
                                disabled={busyId === org.organisationId}
                                onClick={() => handleReactivate(org.organisationId)}
                                className="inline-flex items-center gap-1 rounded bg-[#0B1220] px-3 py-1.5 text-xs font-semibold text-white hover:bg-[#172238] disabled:opacity-50"
                              >
                                Reactivate
                              </button>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>

            <section className="rounded border border-[#E4E8EE] bg-white p-5">
              <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
                <div className="flex items-center gap-2">
                  <Users size={18} className="text-[#268FE0]" aria-hidden="true" />
                  <h2 className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
                    Captured Leads ({data.leads.length})
                  </h2>
                </div>
                <a
                  href={`${getApiBaseUrl()}/api/v1/crm/leads/export`}
                  className="inline-flex items-center gap-1.5 rounded border border-[#E4E8EE] bg-[#F5F6F8] px-3 py-1.5 text-xs font-semibold text-[#0B1220] hover:bg-[#E8EDF4]"
                >
                  <Download size={13} aria-hidden="true" />
                  <span>Export CSV</span>
                </a>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full border-collapse text-left text-sm">
                  <thead>
                    <tr className="border-b border-[#E4E8EE] font-mono text-xs text-[#526075]">
                      <th className="py-2.5 pr-4">Source</th>
                      <th className="py-2.5 pr-4">Organisation / Contact</th>
                      <th className="py-2.5 pr-4">Email</th>
                      <th className="py-2.5 pr-4">Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#E4E8EE]">
                    {data.leads.map((lead) => (
                      <tr key={lead.id}>
                        <td className="py-3 pr-4 font-mono text-xs text-[#526075]">
                          {lead.source}
                        </td>
                        <td className="py-3 pr-4">
                          <div className="font-semibold text-[#0B1220]">
                            {lead.organisationName}
                          </div>
                          <div className="text-xs text-[#526075]">
                            {lead.fullName}
                          </div>
                        </td>
                        <td className="py-3 pr-4 font-mono text-xs text-[#172238]">
                          {lead.email}
                        </td>
                        <td className="py-3 pr-4">
                          <span className="rounded bg-[#EFF6FF] px-2.5 py-1 font-mono text-xs font-semibold text-[#1E40AF]">
                            {lead.status}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>
          </>
        )
      )}
    </div>
  );
}
