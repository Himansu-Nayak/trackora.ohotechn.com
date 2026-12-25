import type { ReactNode } from "react";
import Link from "next/link";
import { ArrowLeft, CheckCircle2 } from "lucide-react";
import { TrackoraBrand } from "@/app/components/brand/TrackoraBrand";
import styles from "./AuthLayout.module.css";

interface AuthLayoutProps {
  eyebrow: string;
  asideTitle: string;
  asideDescription: string;
  formTitle: string;
  formSubtitle: string;
  children: ReactNode;
}

const GUARANTEES = [
  "Server-managed HttpOnly session cookies (no localStorage tokens)",
  "Strict tenant isolation per organisation workspace",
  "Role-based access across Admin, HR, Security, and Employee roles",
];

export function AuthLayout({
  eyebrow,
  asideTitle,
  asideDescription,
  formTitle,
  formSubtitle,
  children,
}: AuthLayoutProps) {
  return (
    <div className={styles.shell}>
      <a href="#main-content" className="skip-link">
        Skip to main content
      </a>

      <aside className={styles.aside}>
        <Link href="/" className={styles.brand} aria-label="Trackora Home">
          <TrackoraBrand showTagline={false} size={36} />
        </Link>

        <div className={styles.asideBody}>
          <span className={styles.eyebrow}>{eyebrow}</span>
          <h2 className={styles.asideTitle}>{asideTitle}</h2>
          <p className={styles.asideText}>{asideDescription}</p>

          <ul className={styles.guarantees}>
            {GUARANTEES.map((item) => (
              <li key={item}>
                <CheckCircle2 size={16} aria-hidden="true" />
                <span>{item}</span>
              </li>
            ))}
          </ul>
        </div>

        <div className={styles.asideFooter}>
          <Link href="/" className={styles.backLink}>
            <ArrowLeft size={14} aria-hidden="true" />
            <span>Back to Trackora</span>
          </Link>
          <a
            href="https://ohotechn.com"
            target="_blank"
            rel="noopener noreferrer"
            className="hover:text-white"
          >
            Cognisoftoho Technologies Pvt. Ltd. · ohotechn.com
          </a>
        </div>
      </aside>

      <main id="main-content" className={styles.main}>
        <section className={styles.card}>
          <div className={styles.cardHeader}>
            <h1>{formTitle}</h1>
            <p>{formSubtitle}</p>
          </div>
          {children}
        </section>
      </main>
    </div>
  );
}
