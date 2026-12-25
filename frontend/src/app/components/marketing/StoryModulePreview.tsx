import type { CSSProperties } from "react";
import styles from "./StoryModulePreview.module.css";

interface StoryModulePreviewProps {
  moduleLabel: string;
  accent: "activity" | "controls" | "security" | "analytics";
  accentHex: string;
}

export function StoryModulePreview({
  moduleLabel,
  accent,
  accentHex,
}: StoryModulePreviewProps) {
  return (
    <div
      className={styles.card}
      style={{ "--story-accent": accentHex } as CSSProperties}
    >
      <div className={styles.topBar}>
        <span>{moduleLabel}</span>
        <span className={styles.badge}>DEMO PREVIEW</span>
      </div>

      {accent === "activity" && (
        <div className={styles.stack}>
          {[
            { label: "09:00–10:45 · Docs & Git Review", pct: 86 },
            { label: "11:00–12:30 · Local Workspace Files", pct: 72 },
            { label: "14:00–15:15 · Authorised Team Briefing", pct: 64 },
          ].map((slot) => (
            <div key={slot.label} className={styles.timelineRow}>
              <div className={styles.timelineMeta}>
                <span>{slot.label}</span>
                <span>Disclosed</span>
              </div>
              <div className={styles.timelineTrack} aria-hidden="true">
                <div
                  className={styles.timelineFill}
                  style={{ width: `${slot.pct}%` }}
                />
              </div>
            </div>
          ))}
        </div>
      )}

      {accent === "controls" && (
        <div className={styles.stack}>
          {[
            { target: "docs.github.com", scope: "ALLOWLIST · ENG" },
            { target: "public-anon-upload.example", scope: "BLOCKLIST · ALL" },
            { target: "payroll-export", scope: "KEYWORD · HR" },
          ].map((rule) => (
            <div key={rule.target} className={styles.ruleRow}>
              <span className={styles.ruleTarget}>{rule.target}</span>
              <span className={styles.ruleScope}>{rule.scope}</span>
            </div>
          ))}
        </div>
      )}

      {accent === "security" && (
        <div className={styles.stack}>
          {[
            {
              title: "Repeated Failed Sign-In Attempts",
              meta: "WS-OPS-011 · Triage Queue",
              severity: "HIGH",
            },
            {
              title: "Restricted Upload Attempt",
              meta: "WS-ENG-014 · DLP Policy",
              severity: "MEDIUM",
            },
            {
              title: "Encrypted Activity Backup",
              meta: "90-Day Retention Policy",
              severity: "ACTIVE",
            },
          ].map((alert) => (
            <div key={alert.title} className={styles.alertRow}>
              <div>
                <span className={styles.alertTitle}>{alert.title}</span>
                <span className={styles.alertMeta}>{alert.meta}</span>
              </div>
              <span className={styles.severityTag}>{alert.severity}</span>
            </div>
          ))}
        </div>
      )}

      {accent === "analytics" && (
        <div className={styles.evidenceGrid}>
          <div className={styles.evidenceBox}>
            <span className={styles.evidenceLabel}>MEASURED FACT</span>
            <p className={styles.evidenceText}>
              4 blocked upload requests to unapproved hosts over 7 days.
            </p>
          </div>
          <div className={styles.evidenceBox}>
            <span className={styles.evidenceLabel}>INFERRED INDICATOR</span>
            <p className={styles.evidenceText}>
              External SDK sharing friction (Medium DLP indicator).
            </p>
          </div>
          <div className={styles.evidenceBox}>
            <span className={styles.evidenceLabel}>SUPPORTING EVIDENCE · HUMAN REVIEW</span>
            <p className={styles.evidenceText}>
              Policy Rule POL-202 logs + Exception Request EXC-019.
            </p>
          </div>
        </div>
      )}
    </div>
  );
}
