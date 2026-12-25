import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight, Info } from "lucide-react";

export const metadata: Metadata = {
  title: "Subscription & Billing | TRACKORA",
  description: "Organisation subscription tier, seat usage, and billing status.",
};

export default function DashboardSubscriptionPage() {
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
            Paid plan entitlements activate only after verified server-side
            payment provider confirmation. No payment gateway is connected in
            this preview.
          </p>
        </div>
      </div>

      <div>
        <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
          Subscription &amp; Entitlements
        </h1>
        <p className="mt-1 text-sm text-[#526075]">
          Review organisation plan limits, seat allocations, and commercial
          licensing status.
        </p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <article className="rounded border border-[#E4E8EE] border-t-3 border-t-[#F58220] bg-white p-5">
          <span className="font-mono text-xs font-semibold text-[#526075]">
            CURRENT WORKSPACE TIER
          </span>
          <h2 className="mt-2 font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
            Enterprise Preview
          </h2>
          <p className="mt-2 text-sm text-[#526075]">
            Includes Modules 01–04 preview access, role-based permissions, and
            isolated tenant workspace configuration.
          </p>
          <Link
            href="/pricing"
            className="mt-4 inline-flex items-center gap-1.5 font-mono text-xs font-semibold text-[#0B1220] underline decoration-[#F58220] underline-offset-4"
          >
            <span>Compare Plan Tiers</span>
            <ArrowRight size={13} aria-hidden="true" />
          </Link>
        </article>

        <article className="rounded border border-[#E4E8EE] bg-white p-5">
          <span className="font-mono text-xs font-semibold text-[#526075]">
            USAGE LIMITS (DEMO)
          </span>
          <div className="mt-3 space-y-3 text-sm">
            <div>
              <div className="flex justify-between font-mono text-xs text-[#172238]">
                <span>User Seats</span>
                <span>50 / 100</span>
              </div>
              <div className="mt-1 h-2 w-full rounded-[2px] bg-[#E8EDF4]">
                <div className="h-2 w-1/2 rounded-[2px] bg-[#268FE0]" />
              </div>
            </div>

            <div>
              <div className="flex justify-between font-mono text-xs text-[#172238]">
                <span>Managed Devices</span>
                <span>48 / 100</span>
              </div>
              <div className="mt-1 h-2 w-full rounded-[2px] bg-[#E8EDF4]">
                <div className="h-2 w-[48%] rounded-[2px] bg-[#F58220]" />
              </div>
            </div>
          </div>
        </article>
      </div>
    </div>
  );
}
