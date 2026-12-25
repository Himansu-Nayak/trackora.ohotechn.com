import type { ReactNode } from "react";
import { PublicHeader } from "./PublicHeader";
import { PublicFooter } from "./PublicFooter";
import styles from "./PublicPageLayout.module.css";

interface PublicPageLayoutProps {
  eyebrow: string;
  title: string;
  lead: string;
  children: ReactNode;
}

export function PublicPageLayout({
  eyebrow,
  title,
  lead,
  children,
}: PublicPageLayoutProps) {
  return (
    <div className={styles.shell}>
      <a href="#main-content" className="skip-link">
        Skip to main content
      </a>

      <PublicHeader />

      <main id="main-content" className={styles.main}>
        <section className={styles.hero}>
          <div className={styles.heroInner}>
            <span className={styles.eyebrow}>{eyebrow}</span>
            <h1 className={styles.title}>{title}</h1>
            <p className={styles.lead}>{lead}</p>
          </div>
        </section>

        <div className={styles.content}>{children}</div>
      </main>

      <PublicFooter />
    </div>
  );
}
