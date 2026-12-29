import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight } from "lucide-react";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";

export const metadata: Metadata = {
  title: "Product Overview | TRACKORA",
  description:
    "Explore Trackora's four integrated enterprise workforce intelligence and security modules.",
};

const MODULE_SUMMARY = [
  {
    code: "WORKFORCE ACTIVITY",
    title: "Workforce Activity Management",
    body: "Authorised session timelines, online/offline usage summaries, approved file/application records, and employee self-visibility.",
    href: "/modules/activity",
  },
  {
    code: "POLICY CONTROLS",
    title: "Policy & Access Controls",
    body: "Website allowlists and blocklists, department policy assignments, exception approval queues, and scheduled digest reporting.",
    href: "/modules/controls",
  },
  {
    code: "TRACKORA ALERT SECURITY",
    title: "Trackora Alert Security",
    body: "Suspicious authentication alerts, incident management, device security posture, encrypted backups, and immutable audit trails.",
    href: "/modules/trackora-alert",
  },
  {
    code: "AI ANALYTICS",
    title: "AI Workforce Analytics",
    body: "Explainable workload distribution, department trends, and data-protection risk indicators backed by linked evidence.",
    href: "/modules/analytics",
  },
];

export default function ProductPage() {
  return (
    <PublicPageLayout
      eyebrow="TRACKORA PLATFORM"
      title="One cohesive architecture for workforce visibility and enterprise security."
      lead="Trackora separates activity capture, policy enforcement, security incident response, and explainable analytics into dedicated governance modules."
    >
      <div className={styles.gridTwo}>
        {MODULE_SUMMARY.map((item) => (
          <article key={item.code} className={styles.card}>
            <span className={styles.cardCode}>{item.code}</span>
            <h2 className={styles.cardTitle}>{item.title}</h2>
            <p className={styles.cardBody}>{item.body}</p>
            <Link href={item.href} className={styles.cardLink}>
              <span>Inspect {item.title}</span>
              <ArrowRight size={14} aria-hidden="true" />
            </Link>
          </article>
        ))}
      </div>

      <aside className={styles.callout}>
        <h2 className={styles.calloutTitle}>Multi-Tenant Organisation Isolation</h2>
        <p className={styles.calloutBody}>
          Every organisation workspace is isolated at the application and database
          layers with role-based permissions across Platform Super Admin,
          Organisation Admin, HR Admin, Security Admin, Department Manager, and
          Employee roles.
        </p>
      </aside>
    </PublicPageLayout>
  );
}
