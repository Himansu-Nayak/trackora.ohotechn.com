import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight, CheckCircle2 } from "lucide-react";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";

export const metadata: Metadata = {
  title: "Pricing & Plans | TRACKORA",
  description:
    "Trackora SaaS subscription tiers for organisations: Free Trial, Starter, Professional, and Enterprise.",
};

const PLANS = [
  {
    code: "EVALUATION",
    name: "Free Trial",
    licensing: "Time-bounded evaluation · No card required",
    summary:
      "Evaluate Trackora's multi-tenant workspace, policy structure, and Module 01 visibility with your team.",
    entitlements: [
      "Isolated organisation workspace",
      "Core Module 01 activity overview",
      "Role-based admin & employee access",
      "Transparent notice templates",
    ],
  },
  {
    code: "GROWING TEAMS",
    name: "Starter",
    licensing: "Commercial licensing via OHOTECH",
    summary:
      "Designed for small organisations establishing transparent attendance, session visibility, and baseline website rules.",
    entitlements: [
      "Module 01 Workforce Activity",
      "Module 02 Website allowlists & blocklists",
      "Department & employee directory",
      "Standard data retention controls",
    ],
  },
  {
    code: "OPERATIONS",
    name: "Professional",
    licensing: "Commercial licensing via OHOTECH",
    summary:
      "Adds RED ALERT security monitoring, incident assignment workflows, and scheduled administrative reporting.",
    entitlements: [
      "Everything in Starter",
      "Module 03 RED ALERT Security & Backups",
      "Exception approval workflows",
      "Audit logs & exportable reports",
    ],
  },
  {
    code: "ENTERPRISE",
    name: "Enterprise",
    licensing: "Custom organisation agreement",
    summary:
      "Full four-module governance including AI Workforce Analytics, custom retention policies, and dedicated onboarding.",
    entitlements: [
      "All four Trackora modules (01–04)",
      "Explainable AI risk & workload reports",
      "Custom user & device limits",
      "Dedicated OHOTECH deployment support",
    ],
  },
];

export default function PricingPage() {
  return (
    <PublicPageLayout
      eyebrow="SUBSCRIPTION TIERS"
      title="Structured SaaS plans built around organisation scale."
      lead="Trackora supports Free Trial, Starter, Professional, and Enterprise tiers with server-enforced user limits, device limits, and module entitlements."
    >
      <div className={styles.gridTwo}>
        {PLANS.map((plan) => (
          <article key={plan.name} className={styles.card}>
            <span className={styles.cardCode}>{plan.code}</span>
            <h2 className={styles.cardTitle}>{plan.name}</h2>
            <p className="mb-3 font-mono text-xs font-semibold text-[#268FE0]">
              {plan.licensing}
            </p>
            <p className={styles.cardBody}>{plan.summary}</p>
            <ul className="mt-4 space-y-2 text-sm text-[#172238]">
              {plan.entitlements.map((item) => (
                <li key={item} className="flex items-center gap-2">
                  <CheckCircle2
                    size={15}
                    className="shrink-0 text-[#F58220]"
                    aria-hidden="true"
                  />
                  <span>{item}</span>
                </li>
              ))}
            </ul>
            <Link href="/contact" className={styles.cardLink}>
              <span>Request Plan Details</span>
              <ArrowRight size={14} aria-hidden="true" />
            </Link>
          </article>
        ))}
      </div>

      <aside className={styles.callout}>
        <h2 className={styles.calloutTitle}>Licensing &amp; Billing Transparency</h2>
        <p className={styles.calloutBody}>
          Commercial pricing is configured per organisation seat count, device
          volume, and retention requirements. Paid entitlements are activated
          only after verified server-side billing confirmation.
        </p>
      </aside>
    </PublicPageLayout>
  );
}
