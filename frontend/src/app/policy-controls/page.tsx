import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight } from "lucide-react";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";

export const metadata: Metadata = {
  title: "Policy Controls | TRACKORA",
  description:
    "Module 02 — Website allowlists, blocklists, department rules, and exception approval workflows.",
};

const HIGHLIGHTS = [
  {
    code: "WEB FILTERING",
    title: "Website Allowlists & Blocklists",
    body: "Enforce acceptable-use domain policies per department and role during authorised corporate work hours.",
  },
  {
    code: "APPROVALS",
    title: "Exception & Approval Workflows",
    body: "Route temporary domain or application exception requests through documented administrative approval queues.",
  },
  {
    code: "KEYWORDS",
    title: "Keyword & Policy Violation Alerts",
    body: "Flag policy-relevant events on managed corporate systems with full audit context for human review.",
  },
  {
    code: "REPORTING",
    title: "Scheduled Administrative Delivery",
    body: "Configure authorised activity digests via approved email, messaging, or encrypted server archive channels.",
  },
];

export default function PolicyControlsPage() {
  return (
    <PublicPageLayout
      eyebrow="MODULE 02 · POLICY & ACCESS CONTROLS"
      title="Consistent acceptable-use governance across every department."
      lead="Control, restrict, and document workplace web, application, and keyword policies with clear exception workflows."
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
        <h2 className={styles.calloutTitle}>Explore Module 02 Capabilities</h2>
        <p className={styles.calloutBody}>
          Inspect all eight Module 02 capabilities or test the Policy Controls
          workspace preview.
        </p>
        <div className="mt-3 flex flex-wrap gap-6">
          <Link href="/modules/controls" className={styles.cardLink}>
            <span>Module 02 Specification</span>
            <ArrowRight size={14} aria-hidden="true" />
          </Link>
          <Link href="/dashboard/policies" className={styles.cardLink}>
            <span>Workspace Demo</span>
            <ArrowRight size={14} aria-hidden="true" />
          </Link>
        </div>
      </aside>
    </PublicPageLayout>
  );
}
