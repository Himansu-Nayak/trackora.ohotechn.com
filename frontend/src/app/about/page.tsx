import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight } from "lucide-react";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";

export const metadata: Metadata = {
  title: "About Trackora | Cognisoftoho Technologies Pvt. Ltd.",
  description:
    "About Trackora — an enterprise workforce intelligence and security platform built by Cognisoftoho Technologies Pvt. Ltd. (ohotechn.com).",
};

export default function AboutPage() {
  return (
    <PublicPageLayout
      eyebrow="ABOUT TRACKORA · COGNISOFTOHO TECHNOLOGIES PVT. LTD."
      title="Built to replace opaque surveillance with accountable workforce intelligence."
      lead="Trackora is developed by Cognisoftoho Technologies Pvt. Ltd. (OHOTECH) to help organisations protect corporate data, enforce clear policies, and understand team operations without covert practices."
    >
      <div className={styles.gridTwo}>
        <article className={styles.card}>
          <span className={styles.cardCode}>MISSION</span>
          <h2 className={styles.cardTitle}>Track Smarter. Protect Better.</h2>
          <p className={styles.cardBody}>
            Modern distributed teams need operational clarity and strong data
            protection without invasive, hidden monitoring. Trackora brings
            activity visibility, acceptable-use governance, and security alerts
            into one transparent system.
          </p>
        </article>

        <article className={styles.card}>
          <span className={styles.cardCode}>PARENT COMPANY</span>
          <h2 className={styles.cardTitle}>
            Cognisoftoho Technologies Pvt. Ltd.
          </h2>
          <p className={styles.cardBody}>
            Engineered as an independent multi-tenant SaaS product under
            Cognisoftoho Technologies Pvt. Ltd. Visit our corporate portal for
            company information and enterprise inquiries.
          </p>
          <a
            href="https://ohotechn.com"
            target="_blank"
            rel="noopener noreferrer"
            className={styles.cardLink}
          >
            <span>Visit ohotechn.com</span>
            <ArrowRight size={14} aria-hidden="true" />
          </a>
        </article>
      </div>

      <aside className={styles.callout}>
        <h2 className={styles.calloutTitle}>Get in Touch with Our Team</h2>
        <p className={styles.calloutBody}>
          Have questions about deploying Trackora for your organisation or
          reviewing security and privacy controls?
        </p>
        <Link href="/contact" className={styles.cardLink}>
          <span>Contact Trackora Team</span>
          <ArrowRight size={14} aria-hidden="true" />
        </Link>
      </aside>
    </PublicPageLayout>
  );
}
