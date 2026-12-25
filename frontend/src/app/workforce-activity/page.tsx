import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight } from "lucide-react";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";

export const metadata: Metadata = {
  title: "Workforce Activity | TRACKORA",
  description:
    "Module 01 — Transparent employee activity snapshots, session timelines, and authorised usage records.",
};

const HIGHLIGHTS = [
  {
    code: "TIMELINES",
    title: "Disclosed Session & Attendance Timelines",
    body: "Track work sessions, attendance summaries, and approved application usage across managed devices with clear employee notice.",
  },
  {
    code: "USAGE CONTEXT",
    title: "Online & Offline Activity Context",
    body: "Review authorised internet categories and corporate file/folder operations without capturing passwords or private messages.",
  },
  {
    code: "EVIDENCE",
    title: "Authorised Snapshots & Media Records",
    body: "Access approved snapshots, voice, or video records strictly through role-based permissions and auditable access logs.",
  },
  {
    code: "TRANSPARENCY",
    title: "Employee Self-Service Visibility",
    body: "Employees can inspect their own recorded activity summaries and submit documented correction requests.",
  },
];

export default function WorkforceActivityPage() {
  return (
    <PublicPageLayout
      eyebrow="MODULE 01 · WORKFORCE ACTIVITY"
      title="Authorised activity visibility built on transparency."
      lead="Record, capture, and review workplace activity through structured timelines, retention limits, and employee self-visibility."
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
        <h2 className={styles.calloutTitle}>Explore Module 01 Capabilities</h2>
        <p className={styles.calloutBody}>
          View all eight Module 01 capabilities or inspect the interactive
          workspace preview.
        </p>
        <div className="mt-3 flex flex-wrap gap-6">
          <Link href="/modules/activity" className={styles.cardLink}>
            <span>Module 01 Specification</span>
            <ArrowRight size={14} aria-hidden="true" />
          </Link>
          <Link href="/dashboard/activity" className={styles.cardLink}>
            <span>Workspace Demo</span>
            <ArrowRight size={14} aria-hidden="true" />
          </Link>
        </div>
      </aside>
    </PublicPageLayout>
  );
}
