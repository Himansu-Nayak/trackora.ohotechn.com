import {
  Activity,
  BarChart3,
  Briefcase,
  Cpu,
  Globe,
  Layers,
  ShieldAlert,
  ShieldCheck,
} from "lucide-react";
import {
  ModuleOverview,
  type ModuleCapabilityItem,
} from "@/app/components/modules/ModuleOverview";

const features: ModuleCapabilityItem[] = [
  {
    category: "Domain Risk",
    title: "Web Reputation",
    description:
      "Assess corporate domain and approved workplace web-resource risk categories using objective security classification feeds.",
    icon: Globe,
  },
  {
    category: "Session Footprint",
    title: "Web Presence",
    description:
      "Summarise authorised online work-session distribution across approved business platforms and collaboration tools.",
    icon: Activity,
  },
  {
    category: "Acceptable Use",
    title: "Online Integrity",
    description:
      "Monitor adherence to corporate acceptable-use and data-handling policies with transparent, evidence-backed indicators.",
    icon: ShieldCheck,
  },
  {
    category: "Violation Ratio",
    title: "Unethical Activity Ratio",
    description:
      "Track policy-violation event ratios against total work sessions with supporting audit logs for human review.",
    icon: BarChart3,
  },
  {
    category: "Compliance Signal",
    title: "Employee Trustworthiness",
    description:
      "Present objective policy-compliance and data-governance adherence summaries—never personal loyalty or psychological scoring.",
    icon: Layers,
  },
  {
    category: "DLP Indicators",
    title: "Data Leakage & Hacking Possibilities",
    description:
      "Surface anomalous file transfers, restricted-domain attempts, and credential-risk indicators with explainable evidence.",
    icon: ShieldAlert,
  },
  {
    category: "Workload Patterns",
    title: "Work Professionalism",
    description:
      "Measure team workload balance, focus-session consistency, and departmental operational patterns across time.",
    icon: Briefcase,
  },
  {
    category: "Resource Usage",
    title: "System & Resources Misused",
    description:
      "Identify unauthorised software installations, excessive non-work bandwidth, or hardware resource anomalies on managed devices.",
    icon: Cpu,
  },
];

export default function AnalyticsModulePage() {
  return (
    <ModuleOverview
      moduleCode="AI WORKFORCE ANALYTICS"
      categoryLabel="EVIDENCE-BACKED ANALYTICS"
      titleLead="AI-Based Employee"
      titleAccent="Analytics."
      description="Explainable workforce trends, workload distribution, and data-protection risk indicators backed by verifiable operational evidence."
      sectionTitle="AI Workforce Analytics"
      sectionSubtitle="Explore the eight capabilities available in Trackora AI Analytics."
      accentColor="#E99B25"
      accentTint="#FEF6E6"
      features={features}
      governanceTitle="Explainable & Human-Reviewed AI"
      governanceDescription="Trackora AI distinguishes measured operational facts from inferred risk indicators, explains supporting evidence, and never makes automated disciplinary decisions or psychological judgements."
    />
  );
}
