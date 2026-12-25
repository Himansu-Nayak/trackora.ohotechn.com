import type { Metadata } from "next";
import { Info } from "lucide-react";
import { DEMO_DEVICE_POSTURE } from "../demoData";

export const metadata: Metadata = {
  title: "Managed Devices | TRACKORA",
  description: "Organisation-managed workstation registry and security posture.",
};

export default function DashboardDevicesPage() {
  return (
    <div className="space-y-6">
      <div
        role="note"
        className="flex items-start gap-3 rounded border border-[#BFDBFE] bg-[#EFF6FF] p-4 text-sm text-[#1E40AF]"
      >
        <Info size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
        <div>
          <strong>Demonstration Data Preview</strong>
          <p className="mt-0.5 text-xs leading-relaxed">
            Device inventory entries use local demonstration fixtures until the
            backend Device Registry API is connected.
          </p>
        </div>
      </div>

      <div>
        <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Managed Device Registry
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Authorised corporate endpoints enrolled under organisation policies.
        </p>
      </div>

      <div className="rounded border border-[#E4E8EE] bg-white p-5">
        <div className="overflow-x-auto">
          <table className="w-full min-w-[580px] border-collapse text-left text-sm">
            <thead>
              <tr className="border-b border-[#E4E8EE] font-mono text-xs text-[#526075]">
                <th className="py-2.5 pr-4 font-semibold">ID</th>
                <th className="py-2.5 pr-4 font-semibold">HOSTNAME</th>
                <th className="py-2.5 pr-4 font-semibold">ASSIGNED TO</th>
                <th className="py-2.5 pr-4 font-semibold">OS</th>
                <th className="py-2.5 pr-4 font-semibold">DISK ENCRYPTION</th>
                <th className="py-2.5 font-semibold">STATUS</th>
              </tr>
            </thead>
            <tbody>
              {DEMO_DEVICE_POSTURE.map((dev) => (
                <tr key={dev.id} className="border-b border-[#F1F5F9]">
                  <td className="py-3 pr-4 font-mono text-xs font-semibold text-[#0B1220]">
                    {dev.id}
                  </td>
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
                  <td className="py-3 font-mono text-xs font-semibold text-[#268FE0]">
                    {dev.agentStatus}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
