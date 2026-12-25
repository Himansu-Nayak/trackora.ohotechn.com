import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight } from "lucide-react";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";

export const metadata: Metadata = {
  title: "AI Workforce Analytics | TRACKORA",
  description:
    "Module 04 — Explainable workforce trends, workload distribution, and data-protection risk indicators.",
};

const HIGHLIGHTS = [
  {
    code: "EXPLAINABILITY",
    title: "Measured Facts vs. Inferred Indicators",
    body: "Every analytical summary separates verified operational counts from inferred risk signals so reviewers always see the source data.",
  },
  {
    code: "WORKLOAD",
    title: "Department Workload & Focus Trends",
    body: "Compare workload distribution and approved focus-session consistency across departments over time.",
  },
  {
    code: "RISK SIGNALS",
    title: "Data-Leakage & Resource Risk Signals",
    body: "Surface anomalous upload attempts, restricted-domain spikes, and unauthorised software indicators with linked evidence.",
  },
  {
    code: "HUMAN REVIEW",
    title: "Human-Reviewed Governance",
    body: "Trackora never generates moral, loyalty, or psychological scores and never automates disciplinary decisions.",
  },
];

export default function AnalyticsPublicPage() {
  return (
    <PublicPageLayout
      eyebrow="MODULE 04 · AI WORKFORCE ANALYTICS"
      title="Explainable workforce intelligence backed by verifiable evidence."
      lead="Turn operational activity and policy logs into objective, human-reviewed department trends and data-protection indicators."
    >
      <div className={styles.gridTwo}>
        {HIGHLIGHTS.map((item) => (
          <article key={item.code} className={styles.card}>
            <span className={styles.cardCode}>{item.code}</span>
            <h2 className={styles.cardTitle}>{item.title}</h2>
            <p className={styles.cardBody}>{item.body}</p>
          </article>
        ))}
      </div>

      <aside className={styles.callout}>
        <h2 className={styles.calloutTitle}>Explore Module 04 Capabilities</h2>
        <p className={styles.calloutBody}>
          Review all eight Module 04 capabilities or inspect the explainable AI
          workspace preview.
        </p>
        <div className="mt-3 flex flex-wrap gap-6">
          <Link href="/modules/analytics" className={styles.cardLink}>
            <span>Module 04 Specification</span>
            <ArrowRight size={14} aria-hidden="true" />
          </Link>
          <Link href="/dashboard/analytics" className={styles.cardLink}>
            <span>Workspace Demo</span>
            <ArrowRight size={14} aria-hidden="true" />
          </Link>
        </div>
      </aside>
    </PublicPageLayout>
  );
}
