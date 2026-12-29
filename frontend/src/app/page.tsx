import type { CSSProperties } from "react";
import Link from "next/link";
import {
  Activity,
  ArrowRight,
  BrainCircuit,
  CheckCircle2,
  Eye,
  FileCheck2,
  LockKeyhole,
  Monitor,
  Scale,
  ShieldAlert,
  ShieldCheck,
  Users,
} from "lucide-react";
import { PublicHeader } from "@/app/components/layout/PublicHeader";
import { PublicFooter } from "@/app/components/layout/PublicFooter";
import { StoryModulePreview } from "@/app/components/marketing/StoryModulePreview";
import { RevealOnScroll } from "@/app/components/ui/RevealOnScroll";
import styles from "./HomePage.module.css";

interface TrackoraModule {
  categoryLabel: string;
  subtitle: string;
  title: string;
  description: string;
  href: string;
  accent: "activity" | "controls" | "security" | "analytics";
  accentHex: string;
  icon: typeof Activity;
  capabilities: string[];
  storySummary: string;
  storyHighlights: string[];
}

const MODULES: TrackoraModule[] = [
  {
    categoryLabel: "WORKFORCE ACTIVITY",
    subtitle: "Record, Capture & Monitor",
    title: "Record, Capture & Monitor Employee Activities",
    description:
      "Comprehensive visibility across online sessions, offline file usage, input activity, and ethical productivity.",
    href: "/modules/activity",
    accent: "activity",
    accentHex: "#E94F54",
    icon: Activity,
    capabilities: [
      "Employee Activity Snapshots",
      "Detailed Recordings of Employee",
      "Online Activities & Internet Usage",
      "Offline Activities & File/Folder/Data Usage",
      "Keyboard & Typing Activities",
      "Voice & Conversation Recordings",
      "Employee Activity Video",
      "Ethical Activity Percentage",
    ],
    storySummary:
      "Give managers and employees structured, transparent visibility into work sessions, approved applications, and authorised activity records—without covert capture.",
    storyHighlights: [
      "Work session timelines",
      "Approved app & web categories",
      "Authorised evidence audit log",
      "Employee self-service access",
    ],
  },
  {
    categoryLabel: "POLICY CONTROLS",
    subtitle: "Control, Restrict & Stop",
    title: "Control, Restrict & Stop Unwanted Activities",
    description:
      "Enforce organisational policies, automate activity delivery, and restrict non-work or objectionable usage.",
    href: "/modules/controls",
    accent: "controls",
    accentHex: "#268FE0",
    icon: LockKeyhole,
    capabilities: [
      "Get Activity Reports via WhatsApp",
      "Get Recording on Email",
      "Upload Recording on Server",
      "Check Activities Using Network",
      "Block Unwanted Websites",
      "Stop Staff Doing Personal Work",
      "Track Activities Using Keywords",
      "Objectionable Keywords Used",
    ],
    storySummary:
      "Standardise acceptable-use rules by department, manage website allowlists and blocklists, and route exception requests through documented approval queues.",
    storyHighlights: [
      "Website allowlists & blocklists",
      "Department policy templates",
      "Exception approval queue",
      "Scheduled digest delivery",
    ],
  },
  {
    categoryLabel: "TRACKORA ALERT SECURITY",
    subtitle: "TRACKORA ALERT & SECURITY",
    title: "Trackora Alert Settings, Configurations & Add-ons",
    description:
      "Configure enterprise threat protection, recording customization, chartical reporting, and activity backups.",
    href: "/modules/trackora-alert",
    accent: "security",
    accentHex: "#A34BBB",
    icon: ShieldAlert,
    capabilities: [
      "Enterprise Trackora Alert Settings",
      "Antivirus & Data Security System",
      "Anti-Hacking System",
      "Customize Your Recording",
      "Chartical Output One",
      "Chartical Output Two",
      "Employee Activity Backup",
      "Additional Securities",
    ],
    storySummary:
      "Centralise suspicious sign-in alerts, endpoint protection posture, incident assignment, encrypted activity backups, and immutable security audit trails.",
    storyHighlights: [
      "Suspicious login & auth alerts",
      "Incident assignment & resolution",
      "Encrypted activity backups",
      "Immutable admin audit logs",
    ],
  },
  {
    categoryLabel: "AI ANALYTICS",
    subtitle: "AI-Based Analytics",
    title: "AI-Based Employee Analytics",
    description:
      "Evaluate online integrity, trustworthiness, data leakage risks, and workplace professionalism with AI.",
    href: "/modules/analytics",
    accent: "analytics",
    accentHex: "#E99B25",
    icon: BrainCircuit,
    capabilities: [
      "Web Reputation",
      "Web Presence",
      "Online Integrity",
      "Unethical Activity Ratio",
      "Employee Trustworthiness",
      "Data Leakage & Hacking Possibilities",
      "Work Professionalism",
      "System & Resources Misused",
    ],
    storySummary:
      "Turn verified operational data into explainable workload, department, and data-protection indicators—always separating measured facts from inferred risk.",
    storyHighlights: [
      "Explainable evidence links",
      "Department trend comparisons",
      "Data-leakage risk signals",
      "Human-reviewed indicators",
    ],
  },
];

const PLATFORM_PILLARS = [
  { icon: Users, label: "ENTERPRISE WORKFORCE GOVERNANCE" },
  { icon: Monitor, label: "REAL-TIME ACTIVITY VISIBILITY" },
  { icon: ShieldCheck, label: "TRACKORA ALERT DATA PROTECTION" },
  { icon: BrainCircuit, label: "AI-BASED INTEGRITY ANALYTICS" },
];

const TRUST_PRINCIPLES = [
  {
    icon: ShieldCheck,
    title: "Strict Multi-Tenant Isolation",
    body: "Every organisation operates inside an isolated workspace backed by server-enforced tenant boundaries.",
  },
  {
    icon: Eye,
    title: "Transparent Monitoring Notice",
    body: "Monitoring scope, retention rules, and collection purposes are disclosed—no covert capture or secret keylogging.",
  },
  {
    icon: FileCheck2,
    title: "Complete Administrative Auditability",
    body: "Policy edits, evidence access, and security configuration changes are recorded in tamper-evident audit logs.",
  },
  {
    icon: Scale,
    title: "Explainable, Human-Reviewed AI",
    body: "Analytics distinguish measured facts from inferred risk indicators and never automate disciplinary decisions.",
  },
];

export default function Home() {
  return (
    <div className="trackora-home">
      <a href="#main-content" className="skip-link">
        Skip to main content
      </a>

      <PublicHeader />

      <main id="main-content">
        <section className={styles.heroSection} aria-labelledby="hero-heading">
          <div className={styles.heroInner}>
            <span className={styles.eyebrow}>
              <span className={styles.eyebrowDot} aria-hidden="true" />
              INTELLIGENT WORKFORCE MANAGEMENT ·{" "}
              <a
                href="https://ohotechn.com"
                target="_blank"
                rel="noopener noreferrer"
                className="underline decoration-[#F58220] underline-offset-4 hover:text-[#0B1220]"
              >
                COGNISOFTOHO TECHNOLOGIES PVT. LTD.
              </a>
            </span>

            <h1 id="hero-heading" className={styles.heroTitle}>
              Track Smarter.
              <br />
              <span className={styles.heroTitleAccent}>Protect Better.</span>
            </h1>

            <p className={styles.heroLead}>
              Trackora unites authorised employee activity visibility,
              department policy controls, Trackora Alert security, and explainable AI
              workforce analytics in one multi-tenant enterprise platform.
            </p>

            <div className={styles.heroActions}>
              <a href="#modules" className={styles.primaryBtn}>
                <span>Explore Platform Modules</span>
                <ArrowRight size={16} aria-hidden="true" />
              </a>
              <Link href="/modules/activity" className={styles.secondaryBtn}>
                <span>Inspect Workforce Activity</span>
              </Link>
            </div>

            <div className={styles.heroMeta}>
              <span className={styles.heroMetaItem}>
                <CheckCircle2 size={15} aria-hidden="true" />
                Multi-Tenant Architecture
              </span>
              <span className={styles.heroMetaItem}>
                <CheckCircle2 size={15} aria-hidden="true" />
                Role-Based Access Control
              </span>
              <span className={styles.heroMetaItem}>
                <CheckCircle2 size={15} aria-hidden="true" />
                Explainable Governance
              </span>
            </div>
          </div>
        </section>

        <section
          className="module-area"
          id="modules"
          aria-labelledby="modules-heading"
        >
          <RevealOnScroll>
            <div className="module-area-heading">
              <div>
                <span>THE TRACKORA ECOSYSTEM</span>
                <h2 id="modules-heading">Enterprise Control Modules</h2>
              </div>
              <span className="module-count">INTEGRATED SUITE</span>
            </div>

            <div className="main-module-grid">
              {MODULES.map((mod) => {
                const Icon = mod.icon;

                return (
                  <Link
                    key={mod.categoryLabel}
                    href={mod.href}
                    className={`main-module-card ${mod.accent}`}
                  >
                    <div className="module-card-header">
                      <span className="module-number">{mod.categoryLabel}</span>
                      <ArrowRight
                        size={17}
                        className="module-arrow"
                        aria-hidden="true"
                      />
                    </div>

                    <div className="module-large-icon" aria-hidden="true">
                      <Icon size={32} strokeWidth={1.75} />
                    </div>

                    <div className="module-card-content">
                      <span className="module-subtitle">{mod.subtitle}</span>
                      <h3>{mod.title}</h3>
                      <p>{mod.description}</p>

                      <ul>
                        {mod.capabilities.map((capability) => (
                          <li key={capability}>
                            <span aria-hidden="true" />
                            {capability}
                          </li>
                        ))}
                      </ul>
                    </div>

                    <div className="module-card-footer">
                      <span>OPEN MODULE</span>
                      <ArrowRight size={14} aria-hidden="true" />
                    </div>
                  </Link>
                );
              })}
            </div>
          </RevealOnScroll>
        </section>

        <section
          className={styles.storySection}
          aria-labelledby="story-heading"
        >
          <div className={styles.storyInner}>
            <RevealOnScroll>
              <div className={styles.storyHeader}>
                <span>PRODUCT ARCHITECTURE</span>
                <h2 id="story-heading">
                  Built for operational clarity from activity capture to
                  executive review.
                </h2>
                <p>
                  Each Trackora module addresses a distinct governance
                  layer—keeping activity visibility, policy enforcement,
                  security alerts, and explainable analytics clearly separated.
                </p>
              </div>
            </RevealOnScroll>

            <div className={styles.storyRows}>
              {MODULES.map((mod, index) => {
                const isReversed = index % 2 === 1;

                return (
                  <RevealOnScroll key={mod.categoryLabel}>
                    <article
                      className={`${styles.storyRow} ${
                        isReversed ? styles.storyRowReverse : ""
                      }`}
                      style={
                        { "--story-accent": mod.accentHex } as CSSProperties
                      }
                    >
                      <div className={styles.storyCopy}>
                        <span className={styles.storyCode}>
                          {mod.categoryLabel} · {mod.subtitle.toUpperCase()}
                        </span>
                        <h3>{mod.title}</h3>
                        <p>{mod.storySummary}</p>

                        <ul className={styles.storyHighlights}>
                          {mod.storyHighlights.map((item) => (
                            <li key={item}>
                              <CheckCircle2 size={15} aria-hidden="true" />
                              <span>{item}</span>
                            </li>
                          ))}
                        </ul>

                        <Link href={mod.href} className={styles.storyLink}>
                          <span>Explore {mod.categoryLabel}</span>
                          <ArrowRight size={14} aria-hidden="true" />
                        </Link>
                      </div>

                      <StoryModulePreview
                        moduleLabel={mod.categoryLabel}
                        accent={mod.accent}
                        accentHex={mod.accentHex}
                      />
                    </article>
                  </RevealOnScroll>
                );
              })}
            </div>
          </div>
        </section>

        <section
          className={styles.trustSection}
          id="trust"
          aria-labelledby="trust-heading"
        >
          <RevealOnScroll>
            <div className="module-area-heading">
              <div>
                <span>ENTERPRISE TRUST &amp; GOVERNANCE</span>
                <h2 id="trust-heading">
                  Privacy, isolation, and accountability by design.
                </h2>
              </div>
              <span className="module-count">GOVERNANCE PRINCIPLES</span>
            </div>

            <div className={styles.trustGrid}>
              {TRUST_PRINCIPLES.map((principle) => {
                const Icon = principle.icon;

                return (
                  <article key={principle.title} className={styles.trustCard}>
                    <div className={styles.trustIcon} aria-hidden="true">
                      <Icon size={20} strokeWidth={1.8} />
                    </div>
                    <h3>{principle.title}</h3>
                    <p>{principle.body}</p>
                  </article>
                );
              })}
            </div>
          </RevealOnScroll>
        </section>

        <section
          className="platform-strip"
          id="platform"
          aria-label="Platform capabilities"
        >
          {PLATFORM_PILLARS.map((pillar) => {
            const Icon = pillar.icon;

            return (
              <div key={pillar.label}>
                <Icon size={18} strokeWidth={1.8} aria-hidden="true" />
                <span>{pillar.label}</span>
              </div>
            );
          })}
        </section>

        <section className={styles.ctaSection} aria-labelledby="cta-heading">
          <div className={styles.ctaInner}>
            <div>
              <h2 id="cta-heading">
                Explore Trackora’s integrated enterprise suite.
              </h2>
              <p>
                Review capability specifications across Workforce Activity,
                Policy Controls, Trackora Alert Security, and AI Analytics.
              </p>
            </div>

            <div className={styles.ctaActions}>
              <Link href="/modules/activity" className={styles.ctaOrange}>
                <span>Explore Workforce Activity</span>
                <ArrowRight size={15} aria-hidden="true" />
              </Link>
              <a href="#modules" className={styles.ctaOutline}>
                <span>View All Modules</span>
              </a>
            </div>
          </div>
        </section>
      </main>

      <PublicFooter />
    </div>
  );
}
