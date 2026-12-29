import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight, CheckCircle2 } from "lucide-react";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";

export const metadata: Metadata = {
  title: "Features | TRACKORA",
  description:
    "Complete capability overview across Trackora's four workforce management and enterprise security modules.",
};

const FEATURE_GROUPS = [
  {
    code: "WORKFORCE ACTIVITY",
    title: "Workforce Activity",
    href: "/modules/activity",
    items: [
      "Employee Activity Snapshots",
      "Detailed Employee Activity Records",
      "Online Activities & Internet Usage",
      "Offline Activities & File Usage",
      "Keyboard & Typing Activity (Privacy-Scoped)",
      "Authorised Voice & Conversation Records",
      "Employee Activity Video",
      "Transparent Ethical Activity Reporting",
    ],
  },
  {
    code: "POLICY CONTROLS",
    title: "Policy & Access Controls",
    href: "/modules/controls",
    items: [
      "Get Activity Reports via WhatsApp",
      "Get Recording on Email",
      "Upload Recording on Server",
      "Check Activities Using Network",
      "Block Unwanted Websites",
      "Stop Staff Doing Personal Work",
      "Track Activities Using Keywords",
      "Objectionable Keywords Used",
    ],
  },
  {
    code: "TRACKORA ALERT SECURITY",
    title: "Trackora Alert Security",
    href: "/modules/trackora-alert",
    items: [
      "Enterprise Trackora Alert Settings",
      "Antivirus & Data Security System",
      "Anti-Hacking System",
      "Customize Your Recording",
      "Chartical Output One & Two",
      "Employee Activity Backup",
      "Device Security Posture",
      "Immutable Administrative Audit Logs",
    ],
  },
  {
    code: "AI ANALYTICS",
    title: "AI Workforce Analytics",
    href: "/modules/analytics",
    items: [
      "Web Reputation & Web Presence",
      "Online Integrity Indicators",
      "Unethical Activity Ratio",
      "Objective Compliance Summaries",
      "Data Leakage & Hacking Risk Signals",
      "Workload & Focus Consistency",
      "System & Resources Misused",
      "Explainable, Evidence-Backed Reports",
    ],
  },
];

export default function FeaturesPage() {
  return (
    <PublicPageLayout
      eyebrow="CAPABILITY MATRIX"
      title="Every Trackora capability organised by governance domain."
      lead="Inspect the four integrated modules that power workforce visibility, acceptable-use controls, Trackora Alert security, and explainable analytics."
    >
      <div className={styles.gridTwo}>
        {FEATURE_GROUPS.map((group) => (
          <article key={group.code} className={styles.card}>
            <span className={styles.cardCode}>{group.code}</span>
            <h2 className={styles.cardTitle}>{group.title}</h2>
            <ul className="mt-3 space-y-2 text-sm text-[#172238]">
              {group.items.map((item) => (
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
            <Link href={group.href} className={styles.cardLink}>
              <span>Inspect {group.code}</span>
              <ArrowRight size={14} aria-hidden="true" />
            </Link>
          </article>
        ))}
      </div>
    </PublicPageLayout>
  );
}
