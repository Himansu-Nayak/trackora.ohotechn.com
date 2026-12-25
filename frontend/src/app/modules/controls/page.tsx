import {
  Ban,
  BellRing,
  FileSearch,
  GlobeLock,
  Mail,
  MessageSquareText,
  Network,
  Server,
} from "lucide-react";
import {
  ModuleOverview,
  type ModuleCapabilityItem,
} from "@/app/components/modules/ModuleOverview";

const features: ModuleCapabilityItem[] = [
  {
    category: "WhatsApp Digests",
    title: "Get Activity Reports via WhatsApp",
    description:
      "Configure scheduled, authorised summary notifications to designated organisation administrators through approved messaging channels.",
    icon: MessageSquareText,
  },
  {
    category: "Email Delivery",
    title: "Get Recording on Email",
    description:
      "Deliver structured activity digests and authorised audit summaries to verified administrative email recipients.",
    icon: Mail,
  },
  {
    category: "Server Archive",
    title: "Upload Recording on Server",
    description:
      "Archive authorised session records to organisation-controlled storage with encryption in transit and configurable retention.",
    icon: Server,
  },
  {
    category: "Network Scope",
    title: "Check Activities Using Network",
    description:
      "Monitor corporate network policy compliance and managed-device connectivity across approved office and remote environments.",
    icon: Network,
  },
  {
    category: "Web Filtering",
    title: "Block Unwanted Websites",
    description:
      "Enforce organisation-wide website allowlists and blocklists mapped to departments, roles, and approved work hours.",
    icon: GlobeLock,
  },
  {
    category: "Focus Policy",
    title: "Stop Staff Doing Personal Work",
    description:
      "Apply transparent application and distraction policies during work sessions with clear employee notice and exception workflows.",
    icon: Ban,
  },
  {
    category: "Keyword Rules",
    title: "Track Activities Using Keywords",
    description:
      "Flag policy-relevant document titles, URLs, or compliance keywords across authorised corporate systems.",
    icon: FileSearch,
  },
  {
    category: "Violation Alerts",
    title: "Objectionable Keywords Used",
    description:
      "Surface policy violation alerts for administrative review with full audit context and documented human sign-off.",
    icon: BellRing,
  },
];

export default function ControlsModulePage() {
  return (
    <ModuleOverview
      moduleCode="POLICY CONTROLS"
      categoryLabel="CONTROL, RESTRICT & STOP"
      titleLead="Control, Restrict &"
      titleAccent="Enforce Policy."
      description="Define website rules, application restrictions, exception approvals, and automated administrative reporting across your organisation."
      sectionTitle="Policy & Access Controls"
      sectionSubtitle="Explore the eight capabilities available in Trackora Policy Controls."
      accentColor="#268FE0"
      accentTint="#EBF5FD"
      features={features}
      governanceTitle="Transparent Policy Enforcement"
      governanceDescription="All website restrictions, keyword rules, and automated notifications operate under documented organisational policies with employee notice and approval audit trails."
    />
  );
}
