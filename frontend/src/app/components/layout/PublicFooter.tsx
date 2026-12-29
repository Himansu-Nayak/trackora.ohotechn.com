import Link from "next/link";
import { TrackoraBrand } from "@/app/components/brand/TrackoraBrand";
import styles from "./PublicFooter.module.css";

export function PublicFooter() {
  return (
    <footer className={styles.footer}>
      <div className={styles.inner}>
        <div>
          <Link href="/" className={styles.brand} aria-label="Trackora Home">
            <TrackoraBrand showTagline={false} size={34} />
          </Link>
          <p className={styles.summary}>
            Enterprise workforce activity, policy governance, Trackora Alert security,
            and explainable AI analytics. A product of{" "}
            <strong className="text-white">
              Cognisoftoho Technologies Pvt. Ltd.
            </strong>
          </p>
          <p className="mt-3 text-xs text-[#CBD5E1]">
            Parent company:{" "}
            <a
              href="https://ohotechn.com"
              target="_blank"
              rel="noopener noreferrer"
              className="font-semibold text-[#F58220] underline underline-offset-4 hover:text-white focus-visible:outline-2 focus-visible:outline-[#F58220]"
            >
              ohotechn.com
            </a>
          </p>
        </div>

        <div>
          <span className={styles.colTitle}>MODULES</span>
          <ul className={styles.linkList}>
            <li>
              <Link href="/modules/activity" className={styles.link}>
                Workforce Activity
              </Link>
            </li>
            <li>
              <Link href="/modules/controls" className={styles.link}>
                Policy Controls
              </Link>
            </li>
            <li>
              <Link href="/modules/trackora-alert" className={styles.link}>
                Trackora Alert Security
              </Link>
            </li>
            <li>
              <Link href="/modules/analytics" className={styles.link}>
                AI Analytics
              </Link>
            </li>
          </ul>
        </div>

        <div>
          <span className={styles.colTitle}>COMPANY &amp; GOVERNANCE</span>
          <ul className={styles.linkList}>
            <li>
              <Link href="/product" className={styles.link}>
                Product Overview
              </Link>
            </li>
            <li>
              <Link href="/features" className={styles.link}>
                Features Matrix
              </Link>
            </li>
            <li>
              <Link href="/pricing" className={styles.link}>
                Pricing &amp; Plans
              </Link>
            </li>
            <li>
              <Link href="/resources" className={styles.link}>
                Resources &amp; Guides
              </Link>
            </li>
            <li>
              <Link href="/security" className={styles.link}>
                Security Architecture
              </Link>
            </li>
            <li>
              <Link href="/privacy" className={styles.link}>
                Privacy &amp; Governance
              </Link>
            </li>
            <li>
              <Link href="/about" className={styles.link}>
                About Cognisoftoho
              </Link>
            </li>
            <li>
              <Link href="/contact" className={styles.link}>
                Contact
              </Link>
            </li>
            <li>
              <Link href="/terms" className={styles.link}>
                Terms of Service
              </Link>
            </li>
            <li>
              <a
                href="https://ohotechn.com"
                target="_blank"
                rel="noopener noreferrer"
                className={styles.link}
              >
                ohotechn.com ↗
              </a>
            </li>
          </ul>
        </div>
      </div>

      <div className={styles.bottom}>
        <span>
          © 2026 TRACKORA · A product of Cognisoftoho Technologies Pvt. Ltd.
        </span>
        <a
          href="https://ohotechn.com"
          target="_blank"
          rel="noopener noreferrer"
          className="text-[#CBD5E1] hover:text-white"
        >
          ohotechn.com
        </a>
      </div>
    </footer>
  );
}
