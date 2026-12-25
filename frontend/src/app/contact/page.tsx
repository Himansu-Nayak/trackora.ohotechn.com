import type { Metadata } from "next";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import styles from "@/app/components/layout/PublicPageLayout.module.css";
import { ContactForm } from "./ContactForm";

export const metadata: Metadata = {
  title: "Contact | TRACKORA",
  description:
    "Contact Cognisoftoho Technologies Pvt. Ltd. regarding Trackora enterprise licensing, security reviews, and onboarding.",
};

export default function ContactPage() {
  return (
    <PublicPageLayout
      eyebrow="CONTACT COGNISOFTOHO TECHNOLOGIES PVT. LTD."
      title="Connect with the Trackora engineering and licensing team."
      lead="Request commercial licensing details, multi-tenant architecture briefings, or onboarding guidance for your organisation."
    >
      <div className={styles.gridTwo}>
        <ContactForm />

        <div className="space-y-5">
          <article className={styles.card}>
            <span className={styles.cardCode}>CORPORATE ATTRIBUTION</span>
            <h2 className={styles.cardTitle}>
              Cognisoftoho Technologies Pvt. Ltd.
            </h2>
            <p className={styles.cardBody}>
              Product host: <span className="font-mono">trackora.ohotechn.com</span>
              <br />
              Corporate website:{" "}
              <a
                href="https://ohotechn.com"
                target="_blank"
                rel="noopener noreferrer"
                className="font-semibold text-[#0B1220] underline decoration-[#F58220] underline-offset-4"
              >
                ohotechn.com
              </a>
            </p>
          </article>

          <article className={styles.card}>
            <span className={styles.cardCode}>INTEGRATION STATUS</span>
            <h2 className={styles.cardTitle}>Backend Email Service Pending</h2>
            <p className={styles.cardBody}>
              This form validates inputs locally as a preview adapter until the
              backend contact/notification endpoint is connected.
            </p>
          </article>
        </div>
      </div>
    </PublicPageLayout>
  );
}
