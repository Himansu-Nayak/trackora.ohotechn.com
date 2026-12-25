import type { Metadata } from "next";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";

export const metadata: Metadata = {
  title: "Terms of Service | TRACKORA",
  description:
    "Trackora enterprise platform terms: authorised organisational use, tenant data responsibility, and privacy boundaries.",
};

const TERMS_SECTIONS = [
  {
    code: "AUTHORISED USE",
    title: "Authorised Organisational Use",
    body: "Trackora may only be deployed on organisation-owned or explicitly authorised devices with clear prior notice to employees and personnel.",
  },
  {
    code: "PROHIBITED PRACTICES",
    title: "Prohibited Monitoring Practices",
    body: "Trackora prohibits covert keylogging, password capture, secret microphone recording, and automated disciplinary scoring without human review.",
  },
  {
    code: "DATA OWNERSHIP",
    title: "Tenant Data Ownership",
    body: "Each organisation retains ownership and administrative responsibility for its workspace records, retention policies, and access approvals.",
  },
  {
    code: "AUDIT GOVERNANCE",
    title: "Service & Security Governance",
    body: "Administrative actions, role changes, and evidence access are subject to audit logging to maintain accountability across tenant workspaces.",
  },
];

export default function TermsPage() {
  return (
    <PublicPageLayout
      eyebrow="LEGAL & GOVERNANCE"
      title="Platform Terms of Service"
      lead="Baseline operational terms governing authorised organisational deployment of Trackora."
    >
      <div className={styles.gridTwo}>
        {TERMS_SECTIONS.map((item) => (
          <article key={item.code} className={styles.card}>
            <span className={styles.cardCode}>{item.code}</span>
            <h2 className={styles.cardTitle}>{item.title}</h2>
            <p className={styles.cardBody}>{item.body}</p>
          </article>
        ))}
      </div>
    </PublicPageLayout>
  );
}
