"use client";

import { useEffect, useState } from "react";
import { AlertCircle } from "lucide-react";
import { extendAdminTrial, listAdminTrials, type TrialHistoryDto } from "@/lib/api";

export default function AdminTrialsPage() {
  const [trials, setTrials] = useState<TrialHistoryDto[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    listAdminTrials()
      .then((data) => {
        if (active) setTrials(data);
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

  async function handleExtend(orgId: string) {
    try {
      await extendAdminTrial(orgId, 7, "Admin 7-day evaluation extension");
      setTrials(await listAdminTrials());
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not extend trial.");
    }
  }

  return (
    <div className="mx-auto max-w-6xl space-y-6 p-6">
      <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
        Admin — Free Trial Tracker
      </h1>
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
              <th className="py-2 pr-4">Organisation</th>
              <th className="py-2 pr-4">Admin Email</th>
              <th className="py-2 pr-4">Ends At</th>
              <th className="py-2 pr-4">Extended Days</th>
              <th className="py-2 pr-4">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-[#F1F5F9]">
            {trials.map((t) => (
              <tr key={t.id}>
                <td className="py-2 pr-4 font-semibold">{t.normalizedOrgName}</td>
                <td className="py-2 pr-4 font-mono">{t.normalizedEmail}</td>
                <td className="py-2 pr-4">{t.trialEndsAt}</td>
                <td className="py-2 pr-4">{t.extendedDays}</td>
                <td className="py-2 pr-4">
                  <button
                    type="button"
                    onClick={() => handleExtend(t.organisationId)}
                    className="rounded border border-[#BFDBFE] px-2.5 py-1 text-[#1E40AF] hover:bg-[#EFF6FF]"
                  >
                    Extend +7 Days
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
