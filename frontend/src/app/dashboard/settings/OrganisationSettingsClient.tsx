"use client";

import { useEffect, useState, type FormEvent } from "react";
import { AlertCircle, CheckCircle2, Users } from "lucide-react";
import {
  ApiClientError,
  getOrganisationProfile,
  listOrganisationStaff,
  updateOrganisationProfile,
  updateOrganisationStaffRole,
  updateOrganisationStaffStatus,
  type OrganisationProfileDto,
  type OrganisationStaffDto,
} from "@/lib/api";

const ORG_ROLES = [
  "ORG_ADMIN",
  "HR_ADMIN",
  "SECURITY_ADMIN",
  "DEPARTMENT_MANAGER",
  "EMPLOYEE",
];

export function OrganisationSettingsClient() {
  const [profile, setProfile] = useState<OrganisationProfileDto | null>(null);
  const [staff, setStaff] = useState<OrganisationStaffDto[]>([]);
  const [name, setName] = useState("");
  const [industry, setIndustry] = useState("");
  const [phone, setPhone] = useState("");
  const [address, setAddress] = useState("");
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    Promise.all([getOrganisationProfile(), listOrganisationStaff().catch(() => [])])
      .then(([prof, members]) => {
        if (!active) return;
        setProfile(prof);
        setName(prof.name);
        setIndustry(prof.industry ?? "");
        setPhone(prof.phone ?? "");
        setAddress(prof.address ?? "");
        setStaff(members);
      })
      .catch((err) => {
        if (!active) return;
        setError(
          err instanceof ApiClientError
            ? err.message
            : "Sign in with an active organisation account to manage settings."
        );
      });
    return () => {
      active = false;
    };
  }, []);

  async function handleSave(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setMessage(null);
    setError(null);
    try {
      const updated = await updateOrganisationProfile({ name, industry, phone, address });
      setProfile(updated);
      setMessage("Organisation profile saved.");
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Could not update profile.");
    } finally {
      setSaving(false);
    }
  }

  async function handleRoleChange(userId: string, role: string) {
    setError(null);
    try {
      const updated = await updateOrganisationStaffRole(userId, role);
      setStaff((prev) => prev.map((m) => (m.id === userId ? updated : m)));
      setMessage(`Updated role for ${updated.email} to ${updated.role}.`);
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Could not update member role.");
    }
  }

  async function handleStatusToggle(member: OrganisationStaffDto) {
    setError(null);
    const next = member.status === "ACTIVE" ? "SUSPENDED" : "ACTIVE";
    try {
      const updated = await updateOrganisationStaffStatus(member.id, next);
      setStaff((prev) => prev.map((m) => (m.id === member.id ? updated : m)));
      setMessage(`Updated status for ${updated.email} to ${updated.status}.`);
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Could not update member status.");
    }
  }

  return (
    <div className="space-y-6">
      {error && (
        <div className="flex items-start gap-2 rounded border border-[#FCA5A5] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]">
          <AlertCircle size={18} className="mt-0.5 shrink-0" />
          <span>{error}</span>
        </div>
      )}
      {message && (
        <div className="flex items-start gap-2 rounded border border-[#86EFAC] bg-[#F0FDF4] p-4 text-sm text-[#166534]">
          <CheckCircle2 size={18} className="mt-0.5 shrink-0" />
          <span>{message}</span>
        </div>
      )}

      {profile && (
        <form onSubmit={handleSave} className="space-y-4 rounded border border-[#E4E8EE] bg-white p-5">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h2 className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
              Organisation Profile ({profile.slug})
            </h2>
            <span className="rounded bg-[#F5F6F8] px-2.5 py-1 font-mono text-xs font-semibold text-[#0B1220]">
              {profile.status}
            </span>
          </div>
          <div className="grid gap-3 sm:grid-cols-2">
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="Organisation Name"
              className="rounded border border-[#D4DCE6] px-3 py-2 text-sm text-[#0B1220]"
            />
            <input
              type="text"
              value={industry}
              onChange={(e) => setIndustry(e.target.value)}
              placeholder="Industry"
              className="rounded border border-[#D4DCE6] px-3 py-2 text-sm text-[#0B1220]"
            />
            <input
              type="text"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
              placeholder="Contact Phone"
              className="rounded border border-[#D4DCE6] px-3 py-2 text-sm text-[#0B1220]"
            />
            <input
              type="text"
              value={address}
              onChange={(e) => setAddress(e.target.value)}
              placeholder="Registered Address"
              className="rounded border border-[#D4DCE6] px-3 py-2 text-sm text-[#0B1220]"
            />
          </div>
          <button
            type="submit"
            disabled={saving}
            className="rounded bg-[#0B1220] px-4 py-2 text-xs font-semibold text-white hover:bg-[#172238] disabled:opacity-50"
          >
            {saving ? "Saving..." : "Save Organisation Profile"}
          </button>
        </form>
      )}

      {staff.length > 0 && (
        <section className="rounded border border-[#E4E8EE] bg-white p-5">
          <h2 className="flex items-center gap-2 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
            <Users size={18} />
            Organisation Members ({staff.length})
          </h2>
          <div className="mt-3 overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-[#E4E8EE] font-mono text-[#526075]">
                <tr>
                  <th className="py-2 pr-4">Name</th>
                  <th className="py-2 pr-4">Email</th>
                  <th className="py-2 pr-4">Role</th>
                  <th className="py-2 pr-4">Status</th>
                  <th className="py-2 pr-4">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#F1F5F9]">
                {staff.map((m) => (
                  <tr key={m.id}>
                    <td className="py-2 pr-4 font-semibold text-[#0B1220]">{m.fullName}</td>
                    <td className="py-2 pr-4 font-mono">{m.email}</td>
                    <td className="py-2 pr-4">
                      <select
                        aria-label={`Role for ${m.email}`}
                        value={m.role}
                        onChange={(e) => handleRoleChange(m.id, e.target.value)}
                        className="rounded border border-[#D4DCE6] bg-white px-2 py-1 text-xs"
                      >
                        {ORG_ROLES.map((r) => (
                          <option key={r} value={r}>
                            {r}
                          </option>
                        ))}
                      </select>
                    </td>
                    <td className="py-2 pr-4 font-mono">{m.status}</td>
                    <td className="py-2 pr-4">
                      <button
                        type="button"
                        onClick={() => handleStatusToggle(m)}
                        className="rounded border border-[#D4DCE6] px-2.5 py-1 text-xs text-[#0B1220] hover:bg-[#F8FAFC]"
                      >
                        {m.status === "ACTIVE" ? "Suspend" : "Activate"}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </div>
  );
}
