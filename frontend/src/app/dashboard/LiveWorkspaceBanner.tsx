"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { CheckCircle2, Info, LogOut } from "lucide-react";
import {
  type AuthUser,
  type DashboardSummary,
  fetchCurrentUser,
  fetchDashboardSummary,
  logoutUser,
} from "@/lib/api";

export function LiveWorkspaceBanner() {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [checked, setChecked] = useState(false);

  useEffect(() => {
    let active = true;
    async function load() {
      try {
        const [me, dash] = await Promise.all([
          fetchCurrentUser(),
          fetchDashboardSummary(),
        ]);
        if (active) {
          setUser(me);
          setSummary(dash);
        }
      } catch {
        // Backend offline or unauthenticated: remain in demonstration preview mode.
      } finally {
        if (active) {
          setChecked(true);
        }
      }
    }
    load();
    return () => {
      active = false;
    };
  }, []);

  async function handleLogout() {
    await logoutUser();
    setUser(null);
    setSummary(null);
  }

  if (checked && user && summary) {
    return (
      <div
        role="status"
        className="flex flex-wrap items-center justify-between gap-4 rounded border border-[#BBF7D0] bg-[#F0FDF4] p-4 text-sm text-[#166534]"
      >
        <div className="flex items-start gap-3">
          <CheckCircle2 size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
          <div>
            <strong>
              Connected: {user.organisationName} ({user.role})
            </strong>
            <p className="mt-0.5 font-mono text-xs">
              Signed in as {user.email} · Employees: {summary.totalEmployees} ·
              Departments: {summary.totalDepartments} · Devices:{" "}
              {summary.totalDevices} · Active Policies:{" "}
              {summary.activePolicyCount} · Open Incidents:{" "}
              {summary.openSecurityIncidents}
            </p>
          </div>
        </div>
        <button
          type="button"
          onClick={handleLogout}
          className="inline-flex items-center gap-1.5 rounded border border-[#166534]/30 bg-white px-3 py-1.5 text-xs font-semibold text-[#166534] hover:bg-[#DCFCE7]"
        >
          <LogOut size={14} aria-hidden="true" />
          <span>Sign Out</span>
        </button>
      </div>
    );
  }

  return (
    <div
      role="note"
      className="flex flex-wrap items-center justify-between gap-3 rounded border border-[#BFDBFE] bg-[#EFF6FF] p-4 text-sm text-[#1E40AF]"
    >
      <div className="flex items-start gap-3">
        <Info size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
        <div>
          <strong>Demonstration Data Preview</strong>
          <p className="mt-0.5 text-xs leading-relaxed">
            Metrics and audit rows below use local typed demonstration fixtures
            until you sign in with an active backend session.
          </p>
        </div>
      </div>
      <Link
        href="/login"
        className="rounded border border-[#1E40AF]/30 bg-white px-3 py-1.5 text-xs font-semibold text-[#1E40AF] hover:bg-[#DBEAFE]"
      >
        Sign In
      </Link>
    </div>
  );
}
