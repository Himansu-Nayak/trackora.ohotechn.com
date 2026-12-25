import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight } from "lucide-react";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";

export const metadata: Metadata = {
  title: "Resources | TRACKORA",
  description:
    "Trackora enterprise guides: security architecture, privacy governance, onboarding, and design system.",
};

const RESOURCES = [
  {
    code: "SECURITY GUIDE",
    title: "Multi-Tenant Security Architecture",
    body: "Understand how Trackora isolates organisation workspaces, enforces role-based access control, and maintains immutable audit logs.",
    href: "/security",
    cta: "Read Security Architecture",
  },
  {
    code: "PRIVACY GUIDE",
    title: "Transparent Monitoring & Privacy",
    body: "Review Trackora's employee notice requirements, data minimisation standards, and strict boundaries against covert capture.",
    href: "/privacy",
    cta: "Read Privacy Principles",
  },
  {
    code: "ONBOARDING",
    title: "Organisation Onboarding Checklist",
    body: "Step-by-step workspace setup covering monitoring notices, department mapping, and baseline policy rules.",
    href: "/onboarding",
    cta: "Open Onboarding Guide",
  },
  {
    code: "DESIGN TOKENS",
    title: "Design System & UI Reference",
    body: "Inspect Trackora's brand colour tokens, module accents, and Space Grotesk / Inter / JetBrains Mono typography.",
    href: "/ui",
    cta: "View Design Reference",
  },
];

export default function ResourcesPage() {
  return (
    <PublicPageLayout
      eyebrow="TRACKORA RESOURCES"
      title="Architecture briefs, governance guides, and onboarding documentation."
      lead="Practical references for IT, HR, and Security teams evaluating or configuring Trackora."
    >
      <div className={styles.gridTwo}>
        {RESOURCES.map((item) => (
          <article key={item.code} className={styles.card}>
            <span className={styles.cardCode}>{item.code}</span>
            <h2 className={styles.cardTitle}>{item.title}</h2>
            <p className={styles.cardBody}>{item.body}</p>
            <Link href={item.href} className={styles.cardLink}>
              <span>{item.cta}</span>
              <ArrowRight size={14} aria-hidden="true" />
            </Link>
          </article>
        ))}
      </div>
    </PublicPageLayout>
  );
}
