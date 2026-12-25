import type { Metadata } from "next";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";

export const metadata: Metadata = {
  title: "Privacy & Governance | TRACKORA",
  description:
    "Trackora privacy principles: transparent employee notice, data minimisation, access/correction workflows, and human-reviewed AI.",
};

const PRIVACY_PILLARS = [
  {
    code: "DISCLOSURE",
    title: "Transparent Employee Notice",
    body: "Monitoring scope, collection purpose, and active retention windows are disclosed clearly to employees—never covert capture or secret keylogging.",
  },
  {
    code: "MINIMISATION",
    title: "Data Minimisation & Retention",
    body: "Organisations configure scoped capture schedules and retention limits so only authorised workplace data is retained.",
  },
  {
    code: "EMPLOYEE RIGHTS",
    title: "Employee Access & Correction",
    body: "Employees can view their own recorded summaries and submit documented data access or correction requests.",
  },
  {
    code: "AI GOVERNANCE",
    title: "Human-Reviewed AI Boundaries",
    body: "AI analytics separate measured operational facts from inferred risk indicators and never generate moral, loyalty, or psychological scores.",
  },
];

export default function PrivacyPage() {
  return (
    <PublicPageLayout
      eyebrow="PRIVACY & GOVERNANCE"
      title="Workforce intelligence designed around transparency and proportionality."
      lead="Trackora enforces strict boundaries against covert surveillance and automated disciplinary judgement."
    >
      <div className={styles.gridTwo}>
        {PRIVACY_PILLARS.map((item) => (
          <article key={item.code} className={styles.card}>
            <span className={styles.cardCode}>{item.code}</span>
            <h2 className={styles.cardTitle}>{item.title}</h2>
            <p className={styles.cardBody}>{item.body}</p>
          </article>
        ))}
      </div>

      <aside className={styles.callout}>
        <h2 className={styles.calloutTitle}>Governance Note</h2>
        <p className={styles.calloutBody}>
          Organisations remain responsible for configuring retention schedules,
          employee notices, and legal compliance reviews appropriate for their
          jurisdiction before enabling workplace monitoring.
        </p>
      </aside>
    </PublicPageLayout>
  );
}
