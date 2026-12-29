import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight, CheckCircle2, ShieldCheck, Sparkles } from "lucide-react";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import layoutStyles from "@/app/components/layout/PublicPageLayout.module.css";
import styles from "./PricingPage.module.css";

export const metadata: Metadata = {
  title: "Pricing & Plans | TRACKORA",
  description:
    "Trackora enterprise licensing: 1-Year Plan at ₹2,000 + GST and 5-Year + 1 Year Free Plan at ₹10,000 + GST with In-built Antivirus.",
};

interface PricingPlan {
  code: string;
  name: string;
  price: string;
  taxNote: string;
  antivirusBadge: string;
  featured?: boolean;
  ribbon?: string;
  summary: string;
  entitlements: string[];
  ctaLabel: string;
  ctaHref: string;
}

const PLANS: PricingPlan[] = [
  {
    code: "1 YEAR LICENSE",
    name: "Annual Protection",
    price: "₹2,000",
    taxNote: "+ GST / year",
    antivirusBadge: "In-built Antivirus Included",
    summary:
      "Complete 1-year organisation license with built-in antivirus protection, endpoint activity visibility, and core policy controls.",
    entitlements: [
      "In-built Antivirus & Data Security System",
      "Module 01 Workforce Activity & Session Records",
      "Module 02 Website Allowlists & Blocklists",
      "12 months priority updates & OHOTECH support",
    ],
    ctaLabel: "Register for 1-Year Plan",
    ctaHref: "/register?plan=1-year",
  },
  {
    code: "6 YEARS TOTAL COVERAGE",
    name: "5 Years + 1 Year Free",
    price: "₹10,000",
    taxNote: "+ GST (5 + 1 Years)",
    antivirusBadge: "In-built Antivirus + Anti-Hacking",
    featured: true,
    ribbon: "BEST VALUE · 1 YEAR FREE",
    summary:
      "Six full years of uninterrupted enterprise protection for the price of five — includes all four Trackora modules and in-built antivirus.",
    entitlements: [
      "5 Years Paid + 1 Full Year Free (6 Years Total)",
      "In-built Antivirus & Anti-Hacking Protection",
      "All 4 Modules: Activity, Controls, Trackora Alert & AI Analytics",
      "Dedicated onboarding & automated activity backups",
    ],
    ctaLabel: "Claim 5 + 1 Year Free Plan",
    ctaHref: "/register?plan=5-plus-1-year",
  },
  {
    code: "10-DAY FREE TRIAL",
    name: "10-Day Enterprise Trial",
    price: "₹0",
    taxNote: "10 days · No card required",
    antivirusBadge: "Full Modules + In-built Antivirus",
    summary:
      "Automatically activated upon organisation approval. Experience all four Trackora modules and in-built antivirus for 10 full days.",
    entitlements: [
      "Isolated multi-tenant organisation workspace",
      "Email OTP verification & admin approval onboarding",
      "All 4 Modules & In-built Antivirus for 10 days",
      "Zero data loss when upgrading to a paid plan",
    ],
    ctaLabel: "Start 10-Day Free Trial",
    ctaHref: "/register?plan=trial",
  },
  {
    code: "CUSTOM DEPLOYMENT",
    name: "Enterprise Fleet",
    price: "Custom",
    taxNote: "Volume & multi-site quote",
    antivirusBadge: "Full Trackora Alert & Custom SLA",
    summary:
      "Tailored multi-branch licensing for large teams requiring custom retention windows, dedicated VPS isolation, and SLA support.",
    entitlements: [
      "Custom seat & managed device volume",
      "Explainable AI Workforce Analytics & exports",
      "Dedicated Cognisoftoho Technologies engineering support",
      "Custom compliance & retention policies",
    ],
    ctaLabel: "Request Custom Quote",
    ctaHref: "/contact?plan=enterprise",
  },
];

export default function PricingPage() {
  return (
    <PublicPageLayout
      eyebrow="LICENSING & PRICING"
      title="Transparent annual and multi-year protection with in-built antivirus."
      lead="Choose the 1-Year plan at ₹2,000 + GST or lock in 5 Years + 1 Year Free (6 full years) at ₹10,000 + GST — every paid license includes Trackora's in-built antivirus."
    >
      <div className={styles.pricingGrid}>
        {PLANS.map((plan) => (
          <article
            key={plan.name}
            className={`${styles.planCard} ${plan.featured ? styles.planCardFeatured : ""}`}
          >
            {plan.ribbon && (
              <span className={styles.featuredRibbon}>
                <Sparkles size={13} aria-hidden="true" />
                {plan.ribbon}
              </span>
            )}
            <span className={styles.planCode}>{plan.code}</span>
            <h2 className={styles.planTitle}>{plan.name}</h2>

            <div className={styles.priceRow}>
              <span className={styles.priceAmount}>{plan.price}</span>
              <span className={styles.priceTax}>{plan.taxNote}</span>
            </div>

            <span className={styles.antivirusPill}>
              <ShieldCheck size={14} aria-hidden="true" />
              {plan.antivirusBadge}
            </span>

            <p className={styles.planSummary}>{plan.summary}</p>

            <ul className={styles.planList}>
              {plan.entitlements.map((item) => (
                <li key={item} className="flex items-start gap-2.5">
                  <CheckCircle2
                    size={16}
                    className={`mt-0.5 shrink-0 ${
                      plan.featured ? "text-[#F58220]" : "text-[#0B1220]"
                    }`}
                    aria-hidden="true"
                  />
                  <span>{item}</span>
                </li>
              ))}
            </ul>

            <Link href={plan.ctaHref} className={styles.planAction}>
              <span>{plan.ctaLabel}</span>
              <ArrowRight size={15} aria-hidden="true" />
            </Link>
          </article>
        ))}
      </div>

      <aside className={layoutStyles.callout}>
        <h2 className={layoutStyles.calloutTitle}>
          GST Invoicing &amp; Instant Lead Capture
        </h2>
        <p className={layoutStyles.calloutBody}>
          All commercial licenses are billed by Cognisoftoho Technologies Pvt.
          Ltd. with standard GST tax invoices. Once you register and verify your
          work email OTP, our Admin team reviews and activates your workspace
          promptly so no inquiry or onboarding request is missed.
        </p>
      </aside>
    </PublicPageLayout>
  );
}
