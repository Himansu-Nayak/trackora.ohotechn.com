"use client";

import { useState } from "react";
import { CheckCircle2, ShieldAlert, UserCheck } from "lucide-react";
import {
  DEMO_DEVICE_POSTURE,
  DEMO_SECURITY_ALERTS,
  type AlertSeverity,
  type DemoSecurityAlert,
} from "../demoData";

type SecurityTab = "ALERTS" | "DEVICES" | "BACKUP";

export function SecurityWorkspaceClient() {
  const [tab, setTab] = useState<SecurityTab>("ALERTS");
  const [severity, setSeverity] = useState<"ALL" | AlertSeverity>("ALL");
  const [alerts, setAlerts] = useState<DemoSecurityAlert[]>(DEMO_SECURITY_ALERTS);

  const filteredAlerts = alerts.filter(
    (item) => severity === "ALL" || item.severity === severity
  );

  function updateAlert(
    id: string,
    status: "Assigned (Demo)" | "Resolved (Demo)",
    assignee?: string
  ) {
    setAlerts((prev) =>
      prev.map((a) =>
        a.id === id
          ? { ...a, status, assignee: assignee ?? a.assignee }
          : a
      )
    );
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3 rounded border border-[#E4E8EE] bg-white p-4">
        <div role="tablist" aria-label="Trackora Alert sections" className="flex flex-wrap gap-2">
          {(
            [
              { key: "ALERTS", label: `Alerts & Incidents (${alerts.length})` },
              { key: "DEVICES", label: `Device Posture (${DEMO_DEVICE_POSTURE.length})` },
              { key: "BACKUP", label: "Backup & Retention" },
            ] as const
          ).map((item) => (
            <button
              key={item.key}
              type="button"
              role="tab"
              aria-selected={tab === item.key}
              onClick={() => setTab(item.key)}
              className={`min-h-[38px] rounded-[2px] border px-3.5 py-1.5 text-xs font-semibold focus-visible:outline-2 focus-visible:outline-[#F58220] ${
                tab === item.key
                  ? "border-[#A34BBB] bg-[#A34BBB] text-white"
                  : "border-[#E4E8EE] bg-[#F5F6F8] text-[#172238] hover:bg-[#E8EDF4]"
              }`}
            >
              {item.label}
            </button>
          ))}
        </div>

        {tab === "ALERTS" && (
          <select
            aria-label="Filter by alert severity"
            value={severity}
            onChange={(e) => setSeverity(e.target.value as "ALL" | AlertSeverity)}
            className="min-h-[38px] rounded-[2px] border border-[#E4E8EE] bg-white px-3 text-xs font-semibold text-[#172238] focus-visible:outline-2 focus-visible:outline-[#F58220]"
          >
            <option value="ALL">All Severities</option>
            <option value="HIGH">High</option>
            <option value="MEDIUM">Medium</option>
            <option value="LOW">Low</option>
          </select>
        )}
      </div>

      {tab === "ALERTS" && (
        <div className="space-y-3">
          {filteredAlerts.map((alert) => (
            <article
              key={alert.id}
              className="flex flex-wrap items-center justify-between gap-4 rounded border border-[#E4E8EE] border-l-3 border-l-[#A34BBB] bg-white p-5"
            >
              <div>
                <div className="flex flex-wrap items-center gap-2 font-mono text-xs">
                  <span className="font-semibold text-[#A34BBB]">{alert.id}</span>
                  <span className="text-[#526075]">· {alert.category}</span>
                  <span className="rounded-[2px] border border-[#E4E8EE] bg-[#F5F6F8] px-2 py-0.5 font-semibold text-[#0B1220]">
                    {alert.severity}
                  </span>
                </div>
                <h2 className="mt-1.5 font-[family-name:var(--font-space-grotesk)] text-base font-bold text-[#0B1220]">
                  {alert.title}
                </h2>
                <p className="mt-1 font-mono text-xs text-[#526075]">
                  Device: {alert.device} · {alert.timestamp} · Assignee:{" "}
                  {alert.assignee} · Status: {alert.status}
                </p>
              </div>

              <div className="flex flex-wrap items-center gap-2">
                <button
                  type="button"
                  onClick={() =>
                    updateAlert(alert.id, "Assigned (Demo)", "Security Admin")
                  }
                  className="inline-flex min-h-[38px] items-center gap-1.5 rounded-[2px] border border-[#E4E8EE] bg-[#F5F6F8] px-3 py-1.5 text-xs font-semibold text-[#0B1220] hover:bg-[#E8EDF4] focus-visible:outline-2 focus-visible:outline-[#F58220]"
                >
                  <UserCheck size={14} aria-hidden="true" />
                  <span>Assign (Demo)</span>
                </button>
                <button
                  type="button"
                  onClick={() => updateAlert(alert.id, "Resolved (Demo)")}
                  className="inline-flex min-h-[38px] items-center gap-1.5 rounded-[2px] border border-[#A7F3D0] bg-[#ECFDF5] px-3 py-1.5 text-xs font-semibold text-[#0F764A] hover:bg-[#D1FAE5] focus-visible:outline-2 focus-visible:outline-[#F58220]"
                >
                  <CheckCircle2 size={14} aria-hidden="true" />
                  <span>Resolve (Demo)</span>
                </button>
              </div>
            </article>
          ))}
        </div>
      )}

      {tab === "DEVICES" && (
        <div className="rounded border border-[#E4E8EE] bg-white p-5">
          <div className="overflow-x-auto">
            <table className="w-full min-w-[580px] border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-[#E4E8EE] font-mono text-xs text-[#526075]">
                  <th className="py-2.5 pr-4 font-semibold">DEVICE</th>
                  <th className="py-2.5 pr-4 font-semibold">OWNER</th>
                  <th className="py-2.5 pr-4 font-semibold">OS</th>
                  <th className="py-2.5 pr-4 font-semibold">ENCRYPTION</th>
                  <th className="py-2.5 font-semibold">POSTURE</th>
                </tr>
              </thead>
              <tbody>
                {DEMO_DEVICE_POSTURE.map((dev) => (
                  <tr key={dev.id} className="border-b border-[#F1F5F9]">
                    <td className="py-3 pr-4 font-mono text-xs font-semibold text-[#0B1220]">
                      {dev.hostname}
                    </td>
                    <td className="py-3 pr-4 text-xs font-semibold text-[#172238]">
                      {dev.owner}
                    </td>
                    <td className="py-3 pr-4 text-xs text-[#526075]">{dev.os}</td>
                    <td className="py-3 pr-4 font-mono text-xs text-[#172238]">
                      {dev.diskEncryption}
                    </td>
                    <td className="py-3 font-mono text-xs font-semibold text-[#A34BBB]">
                      {dev.agentStatus}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === "BACKUP" && (
        <div className="grid gap-4 sm:grid-cols-2">
          <article className="rounded border border-[#E4E8EE] bg-white p-5">
            <ShieldAlert size={20} className="text-[#A34BBB]" aria-hidden="true" />
            <h2 className="mt-3 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
              Encrypted Activity Archive (Preview)
            </h2>
            <p className="mt-1 text-sm leading-relaxed text-[#526075]">
              Organisation-scoped activity backups and audit snapshots are
              scheduled with configurable retention windows and role-restricted
              restore permissions.
            </p>
          </article>

          <article className="rounded border border-[#E4E8EE] bg-white p-5">
            <span className="font-mono text-xs font-semibold text-[#A34BBB]">
              RETENTION POLICY
            </span>
            <h2 className="mt-2 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
              90-Day Standard Retention (Demo)
            </h2>
            <p className="mt-1 text-sm leading-relaxed text-[#526075]">
              Live backup scheduling and endpoint security integrations will
              activate once the backend Trackora Alert service is connected.
            </p>
          </article>
        </div>
      )}
    </div>
  );
}
