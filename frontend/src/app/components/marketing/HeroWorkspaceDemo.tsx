"use client";

import type { CSSProperties } from "react";
import { useState } from "react";
import {
  Activity,
  BrainCircuit,
  LockKeyhole,
  ShieldAlert,
  ShieldCheck,
} from "lucide-react";
import styles from "./HeroWorkspaceDemo.module.css";

interface DemoPane {
  id: "activity" | "controls" | "trackora-alert" | "analytics";
  shortLabel: string;
  title: string;
  metric: string;
  accent: string;
  chartLabel: string;
  bars: { day: string; height: number }[];
  rows: { label: string; status: string }[];
  icon: typeof Activity;
}

const PANES: DemoPane[] = [
  {
    id: "activity",
    shortLabel: "01 Activity",
    title: "Workforce Session Timeline",
    metric: "48/50 Enrolled (Demo)",
    accent: "#E94F54",
    chartLabel: "APPROVED SESSION HOURS · MON–FRI (DEMO)",
    bars: [
      { day: "M", height: 58 },
      { day: "T", height: 82 },
      { day: "W", height: 70 },
      { day: "T", height: 94 },
      { day: "F", height: 48 },
    ],
    rows: [
      { label: "WS-ENG-014 · Docs & Git Review", status: "Disclosed" },
      { label: "WS-OPS-011 · Local Workbook", status: "Disclosed" },
      { label: "WS-SEC-003 · Security Briefing", status: "Authorised" },
    ],
    icon: Activity,
  },
  {
    id: "controls",
    shortLabel: "02 Controls",
    title: "Policy & Domain Governance",
    metric: "14 Rules Active (Demo)",
    accent: "#268FE0",
    chartLabel: "POLICY ADHERENCE INDEX · MON–FRI (DEMO)",
    bars: [
      { day: "M", height: 92 },
      { day: "T", height: 94 },
      { day: "W", height: 96 },
      { day: "T", height: 95 },
      { day: "F", height: 98 },
    ],
    rows: [
      { label: "POL-201 · Engineering Allowlist", status: "Active" },
      { label: "POL-202 · Unapproved Upload Block", status: "Enforced" },
      { label: "EXC-019 · SDK Portal Exception", status: "Approval Queue" },
    ],
    icon: LockKeyhole,
  },
  {
    id: "trackora-alert",
    shortLabel: "03 TRACKORA ALERT",
    title: "Security & Incident Triage",
    metric: "02 Alerts Open (Demo)",
    accent: "#A34BBB",
    chartLabel: "RESOLVED VS. OPEN EVENTS · MON–FRI (DEMO)",
    bars: [
      { day: "M", height: 42 },
      { day: "T", height: 30 },
      { day: "W", height: 55 },
      { day: "T", height: 28 },
      { day: "F", height: 20 },
    ],
    rows: [
      { label: "ALT-901 · Repeated Sign-In Failure", status: "HIGH" },
      { label: "ALT-902 · Restricted Upload Attempt", status: "MEDIUM" },
      { label: "BKP-090 · Encrypted Activity Archive", status: "90-Day Policy" },
    ],
    icon: ShieldAlert,
  },
  {
    id: "analytics",
    shortLabel: "04 Analytics",
    title: "Explainable AI Indicators",
    metric: "Evidence-Linked (Demo)",
    accent: "#E99B25",
    chartLabel: "DEPARTMENT FOCUS CONSISTENCY · MON–FRI (DEMO)",
    bars: [
      { day: "M", height: 80 },
      { day: "T", height: 84 },
      { day: "W", height: 88 },
      { day: "T", height: 85 },
      { day: "F", height: 82 },
    ],
    rows: [
      { label: "Measured · 4 Blocked Upload Requests", status: "Fact" },
      { label: "Inferred · SDK Sharing Friction", status: "Human Review" },
      { label: "Evidence · POL-202 + EXC-019", status: "Auditable" },
    ],
    icon: BrainCircuit,
  },
];

export function HeroWorkspaceDemo() {
  const [activeId, setActiveId] = useState<DemoPane["id"]>("activity");
  const current = PANES.find((p) => p.id === activeId) ?? PANES[0];

  return (
    <aside
      className={styles.frame}
      aria-label="Interactive Trackora workspace demonstration"
    >
      <div className={styles.windowBar}>
        <span className={styles.windowTitle}>
          <span className={styles.windowDot} aria-hidden="true" />
          <span>ohotech-enterprise · trackora.ohotechn.com</span>
        </span>
        <span className={styles.demoBadge}>DEMO DATA</span>
      </div>

      <div className={styles.body}>
        <div
          className={styles.sidebar}
          role="tablist"
          aria-label="Preview Trackora modules"
        >
          {PANES.map((pane) => {
            const Icon = pane.icon;
            const selected = pane.id === current.id;
            return (
              <button
                key={pane.id}
                type="button"
                role="tab"
                aria-selected={selected}
                onClick={() => setActiveId(pane.id)}
                className={`${styles.tabBtn} ${
                  selected ? styles.tabBtnActive : ""
                }`}
                style={{ "--tab-accent": pane.accent } as CSSProperties}
              >
                <Icon size={14} aria-hidden="true" />
                <span>{pane.shortLabel}</span>
              </button>
            );
          })}
        </div>

        <div
          className={styles.pane}
          role="tabpanel"
          style={{ "--pane-accent": current.accent } as CSSProperties}
        >
          <div className={styles.paneHeader}>
            <span className={styles.paneTitle}>{current.title}</span>
            <span className={styles.paneMetric}>{current.metric}</span>
          </div>

          <div className={styles.chartBox}>
            <span className={styles.chartLabel}>{current.chartLabel}</span>
            <div className={styles.bars} aria-hidden="true">
              {current.bars.map((bar, idx) => (
                <div key={`${bar.day}-${idx}`} className={styles.barCol}>
                  <div className={styles.barTrack}>
                    <div
                      className={styles.barFill}
                      style={{ height: `${bar.height}%` }}
                    />
                  </div>
                  <span className={styles.barDay}>{bar.day}</span>
                </div>
              ))}
            </div>
          </div>

          <div className={styles.tableBox}>
            {current.rows.map((row) => (
              <div key={row.label} className={styles.row}>
                <span className={styles.rowLabel}>{row.label}</span>
                <span className={styles.rowStatus}>{row.status}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      <div className={styles.statusBar}>
        <span className={styles.statusItem}>
          <ShieldCheck size={14} aria-hidden="true" />
          <span>Tenant Isolated · Role-Based Access</span>
        </span>
        <span>Illustrative Demo Preview</span>
      </div>
    </aside>
  );
}
