import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight } from "lucide-react";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";

export const metadata: Metadata = {
  title: "Enterprise Security | TRACKORA",
  description:
    "Trackora security architecture: tenant isolation, role-based access control, session security, and Trackora Alert auditability.",
};

const SECURITY_CONTROLS = [
  {
    code: "TENANT ISOLATION",
    title: "Server-Enforced Tenant Isolation",
    body: "Organisation identifiers are resolved from authenticated server-side sessions and enforced on every repository query—never trusted from client input.",
  },
  {
    code: "ACCESS CONTROL",
    title: "Role-Based Access Control (RBAC)",
    body: "Fine-grained permissions separate Organisation Admins, HR Admins, Security Admins, Department Managers, and Employees.",
  },
  {
    code: "TRANSPORT & SESSION",
    title: "Session & Transport Protection",
    body: "Designed around server-managed HttpOnly cookies, CSRF protections, strict CORS origin rules, input validation, and TLS termination.",
  },
  {
    code: "AUDITABILITY",
    title: "Immutable Security Audit Logs",
    body: "Every policy change, evidence access, failed authentication event, and incident update is logged for administrative review.",
  },
];

export default function SecurityPage() {
  return (
    <PublicPageLayout
      eyebrow="SECURITY ARCHITECTURE"
      title="Security controls built into every layer of the platform."
      lead="Trackora is engineered to protect organisational data, isolate tenant workspaces, and provide clear auditability for security teams."
    >
      <div className={styles.gridTwo}>
        {SECURITY_CONTROLS.map((item) => (
          <article key={item.code} className={styles.card}>
            <span className={styles.cardCode}>{item.code}</span>
            <h2 className={styles.cardTitle}>{item.title}</h2>
            <p className={styles.cardBody}>{item.body}</p>
          </article>
        ))}
      </div>

      <aside className={styles.callout}>
        <h2 className={styles.calloutTitle}>Explore Module 03 — Trackora Alert</h2>
        <p className={styles.calloutBody}>
          Review how Trackora structures suspicious sign-in alerts, incident
          assignment, device posture, and encrypted activity backups.
        </p>
        <Link href="/modules/trackora-alert" className={styles.cardLink}>
          <span>Inspect Module 03</span>
          <ArrowRight size={14} aria-hidden="true" />
        </Link>
      </aside>
    </PublicPageLayout>
  );
}
