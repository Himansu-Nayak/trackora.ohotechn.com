import type { CSSProperties } from "react";
import Link from "next/link";
import { ArrowLeft, ArrowUpRight, type LucideIcon } from "lucide-react";
import { PublicHeader } from "@/app/components/layout/PublicHeader";
import { PublicFooter } from "@/app/components/layout/PublicFooter";
import { RevealOnScroll } from "@/app/components/ui/RevealOnScroll";
import styles from "./ModuleOverview.module.css";

export interface ModuleCapabilityItem {
  category: string;
  title: string;
  description: string;
  icon: LucideIcon;
}

export interface ModuleOverviewProps {
  moduleCode: string;
  categoryLabel: string;
  titleLead: string;
  titleAccent: string;
  description: string;
  sectionTitle: string;
  sectionSubtitle: string;
  accentColor: string;
  accentTint: string;
  features: ModuleCapabilityItem[];
  governanceTitle: string;
  governanceDescription: string;
}

export function ModuleOverview({
  moduleCode,
  categoryLabel,
  titleLead,
  titleAccent,
  description,
  sectionTitle,
  sectionSubtitle,
  accentColor,
  accentTint,
  features,
  governanceTitle,
  governanceDescription,
}: ModuleOverviewProps) {
  const themeVars = {
    "--mod-accent": accentColor,
    "--mod-tint": accentTint,
  } as CSSProperties;

  return (
    <div className={styles.page} style={themeVars}>
      <a href="#main-content" className="skip-link">
        Skip to main content
      </a>

      <PublicHeader />

      <main id="main-content" className={styles.main}>
        <section className={styles.hero}>
          <div className={styles.breadcrumbRow}>
            <Link href="/" className={styles.backLink}>
              <ArrowLeft size={14} aria-hidden="true" />
              <span>Back to Main Menu</span>
            </Link>
          </div>

          <div className={styles.eyebrow}>
            <span>{moduleCode}</span>
            <span className={styles.heroDivider} aria-hidden="true">
              /
            </span>
            <span>{categoryLabel}</span>
          </div>

          <h1 className={styles.title}>
            {titleLead}
            <br />
            <span className={styles.moduleAccent}>{titleAccent}</span>
          </h1>

          <p className={styles.description}>{description}</p>
        </section>

        <section className={styles.content}>
          <div className={styles.sectionHeading}>
            <div>
              <h2>{sectionTitle}</h2>
              <p>{sectionSubtitle}</p>
            </div>

            <span className={styles.featureCount}>CORE CAPABILITIES</span>
          </div>

          <RevealOnScroll>
            <div className={styles.featureGrid}>
              {features.map((feature) => {
                const Icon = feature.icon;

                return (
                  <article className={styles.featureCard} key={feature.title}>
                    <div className={styles.cardTop}>
                      <span className={styles.featureNumber}>
                        {feature.category}
                      </span>
                      <ArrowUpRight
                        size={19}
                        className={styles.cardArrow}
                        aria-hidden="true"
                      />
                    </div>

                    <div className={styles.featureIcon} aria-hidden="true">
                      <Icon size={24} strokeWidth={1.7} />
                    </div>

                    <h3>{feature.title}</h3>
                    <p>{feature.description}</p>

                    <div className={styles.cardFooter}>
                      <span>{moduleCode}</span>
                      <span className={styles.previewLabel}>ENTERPRISE MODULE</span>
                    </div>
                  </article>
                );
              })}
            </div>
          </RevealOnScroll>

          <aside className={styles.privacyNote}>
            <div>
              <strong>{governanceTitle}</strong>
              <p>{governanceDescription}</p>
            </div>
          </aside>
        </section>
      </main>

      <PublicFooter />
    </div>
  );
}
