import {
  Camera,
  ClipboardList,
  FolderOpen,
  Globe,
  Keyboard,
  Mic,
  Scale,
  Video,
} from "lucide-react";
import {
  ModuleOverview,
  type ModuleCapabilityItem,
} from "@/app/components/modules/ModuleOverview";

const features: ModuleCapabilityItem[] = [
  {
    category: "Snapshots",
    title: "Employee Activity Snapshots",
    description:
      "Review authorised workplace activity snapshots with clear timestamps, employee visibility and controlled access to recorded evidence.",
    icon: Camera,
  },
  {
    category: "Records",
    title: "Detailed Employee Activity Records",
    description:
      "Explore structured employee activity records, session summaries and relevant workplace events through an organised reporting interface.",
    icon: ClipboardList,
  },
  {
    category: "Internet Usage",
    title: "Online Activities & Internet Usage",
    description:
      "Review organisation-approved website usage, browsing categories and work-related internet activity while respecting employee privacy.",
    icon: Globe,
  },
  {
    category: "File Operations",
    title: "Offline Activities & File Usage",
    description:
      "Review authorised application usage, file operations and relevant system events across managed workplace devices.",
    icon: FolderOpen,
  },
  {
    category: "Input Metrics",
    title: "Keyboard & Typing Activity",
    description:
      "View privacy-conscious productivity indicators and approved input-activity metrics without capturing passwords or private message content.",
    icon: Keyboard,
  },
  {
    category: "Audio Records",
    title: "Voice & Conversation Records",
    description:
      "Manage explicitly authorised business communication recordings with participant notice, restricted access and retention controls.",
    icon: Mic,
  },
  {
    category: "Session Video",
    title: "Employee Activity Video",
    description:
      "Access authorised workplace video evidence and review recorded sessions through a controlled and auditable interface.",
    icon: Video,
  },
  {
    category: "Policy Metrics",
    title: "Ethical Activity Percentage",
    description:
      "Review transparent, explainable workplace policy indicators with supporting evidence and human review before any assessment.",
    icon: Scale,
  },
];

export default function ModulePage() {
  return (
    <ModuleOverview
      moduleCode="WORKFORCE ACTIVITY"
      categoryLabel="RECORD, CAPTURE & MONITOR"
      titleLead="Employee Activity"
      titleAccent="Management."
      description="A structured workspace for reviewing authorised employee activity, workplace productivity and organisational operational records."
      sectionTitle="Activity Management"
      sectionSubtitle="Explore the eight capabilities available in Trackora Workforce Activity."
      accentColor="#E94F54"
      accentTint="#FDECEC"
      features={features}
      governanceTitle="Enterprise Privacy & Security"
      governanceDescription="Workforce monitoring must operate with appropriate employee notice, authorised access, data minimisation and documented retention policies."
    />
  );
}
