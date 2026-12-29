import {
  DatabaseBackup,
  FileBarChart2,
  KeyRound,
  Lock,
  ShieldAlert,
  ShieldCheck,
  SlidersHorizontal,
  TrendingUp,
} from "lucide-react";
import {
  ModuleOverview,
  type ModuleCapabilityItem,
} from "@/app/components/modules/ModuleOverview";

const features: ModuleCapabilityItem[] = [
  {
    category: "Alert Thresholds",
    title: "Enterprise Trackora Alert Settings",
    description:
      "Configure organisation-wide security thresholds, escalation contacts, and incident severity rules from one central policy panel.",
    icon: ShieldAlert,
  },
  {
    category: "Endpoint Security",
    title: "Antivirus & Data Security System",
    description:
      "Track endpoint protection health and integrate supported security status feeds through documented enterprise APIs.",
    icon: ShieldCheck,
  },
  {
    category: "Threat Defence",
    title: "Anti-Hacking System",
    description:
      "Detect suspicious sign-ins, repeated authentication failures, and unauthorised access attempts with immediate administrative alerts.",
    icon: Lock,
  },
  {
    category: "Capture Scope",
    title: "Customize Your Recording",
    description:
      "Tailor authorised capture schedules, privacy exclusions, and role-based visibility boundaries per department.",
    icon: SlidersHorizontal,
  },
  {
    category: "Trend Charts",
    title: "Chartical Output One",
    description:
      "Review structured security incident trends, alert response times, and policy enforcement charts across time ranges.",
    icon: FileBarChart2,
  },
  {
    category: "Compliance Charts",
    title: "Chartical Output Two",
    description:
      "Compare device compliance, access-control events, and remediation velocity across organisational units.",
    icon: TrendingUp,
  },
  {
    category: "Backup Archive",
    title: "Employee Activity Backup",
    description:
      "Manage encrypted backup schedules, immutable audit archives, and retention windows for compliance readiness.",
    icon: DatabaseBackup,
  },
  {
    category: "Access Hardening",
    title: "Additional Securities",
    description:
      "Enforce session timeouts, role-based access controls, and administrative audit logging across sensitive security workflows.",
    icon: KeyRound,
  },
];

export default function TrackoraAlertModulePage() {
  return (
    <ModuleOverview
      moduleCode="TRACKORA ALERT SECURITY"
      categoryLabel="SETTINGS, CONFIGURATIONS & ADD-ONS"
      titleLead="Trackora Alert Settings &"
      titleAccent="Configurations."
      description="Centralised threat monitoring, incident escalation, endpoint security posture, backup retention, and auditable access controls."
      sectionTitle="Trackora Alert Security & Add-ons"
      sectionSubtitle="Explore the eight capabilities available in Trackora Alert."
      accentColor="#A34BBB"
      accentTint="#F6ECF9"
      features={features}
      governanceTitle="Auditable Security & Incident Governance"
      governanceDescription="Every security alert, configuration change, and backup policy is recorded in an immutable administrative audit log with strict tenant isolation."
    />
  );
}
