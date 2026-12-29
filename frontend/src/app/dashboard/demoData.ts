export interface DemoOrganisation {
  id: string;
  name: string;
  slug: string;
  plan: string;
}

export interface DemoNotification {
  id: string;
  title: string;
  detail: string;
  time: string;
  module: "ACTIVITY" | "CONTROLS" | "TRACKORA ALERT" | "ANALYTICS";
}

export interface DemoKpiCard {
  code: string;
  label: string;
  value: string;
  note: string;
  accent: string;
}

export interface DemoAuditRow {
  id: string;
  timestamp: string;
  actor: string;
  action: string;
  module: string;
  status: "Verified" | "Review" | "Policy";
}

export const DEMO_ORGANISATIONS: DemoOrganisation[] = [
  {
    id: "org-ohotech-01",
    name: "OHOTECH Enterprise",
    slug: "ohotech-enterprise",
    plan: "Enterprise Preview",
  },
  {
    id: "org-ohotech-02",
    name: "OHOTECH Engineering Lab",
    slug: "ohotech-lab",
    plan: "Professional Preview",
  },
];

export const DEMO_NOTIFICATIONS: DemoNotification[] = [
  {
    id: "notif-1",
    title: "Policy Exception Request (Demo)",
    detail: "Engineering requested temporary allowlist access for docs portal.",
    time: "10m ago",
    module: "CONTROLS",
  },
  {
    id: "notif-2",
    title: "Trackora Alert Sign-In Review (Demo)",
    detail: "2 failed sign-in attempts detected on managed workstation WS-042.",
    time: "34m ago",
    module: "TRACKORA ALERT",
  },
  {
    id: "notif-3",
    title: "Weekly Activity Digest Ready (Demo)",
    detail: "Department session summary prepared for human review.",
    time: "2h ago",
    module: "ANALYTICS",
  },
];

export const DEMO_KPIS: DemoKpiCard[] = [
  {
    code: "MOD-01",
    label: "Authorised Workstations",
    value: "48 / 50",
    note: "Demo fixture · Managed device registry",
    accent: "#E94F54",
  },
  {
    code: "MOD-02",
    label: "Active Policy Rules",
    value: "14",
    note: "Demo fixture · Allowlists & department rules",
    accent: "#268FE0",
  },
  {
    code: "MOD-03",
    label: "Open Security Alerts",
    value: "02",
    note: "Demo fixture · Pending human triage",
    accent: "#A34BBB",
  },
  {
    code: "MOD-04",
    label: "Explainable AI Reports",
    value: "06",
    note: "Demo fixture · Evidence-backed summaries",
    accent: "#E99B25",
  },
];

export const DEMO_AUDIT_ROWS: DemoAuditRow[] = [
  {
    id: "AUD-1042",
    timestamp: "2026-12-24 09:42 UTC",
    actor: "Org Admin",
    action: "Updated department website allowlist (Engineering)",
    module: "Policy Controls",
    status: "Policy",
  },
  {
    id: "AUD-1041",
    timestamp: "2026-12-24 09:15 UTC",
    actor: "Security Admin",
    action: "Assigned failed-login alert WS-042 for review",
    module: "TRACKORA ALERT",
    status: "Review",
  },
  {
    id: "AUD-1040",
    timestamp: "2026-12-24 08:50 UTC",
    actor: "HR Admin",
    action: "Published updated employee monitoring notice",
    module: "Workforce Activity",
    status: "Verified",
  },
  {
    id: "AUD-1039",
    timestamp: "2026-12-24 08:10 UTC",
    actor: "Department Manager",
    action: "Exported weekly workload distribution report",
    module: "AI Analytics",
    status: "Verified",
  },
];

export interface DemoEmployee {
  id: string;
  name: string;
  email: string;
  department: "Engineering" | "Security" | "Human Resources" | "Operations";
  role: string;
  device: string;
  status: "Active" | "Invited";
}

export interface DemoDepartment {
  id: string;
  name: string;
  leadRole: string;
  memberCount: number;
  policyProfile: string;
}

export const DEMO_DEPARTMENTS: DemoDepartment[] = [
  {
    id: "DEPT-ENG",
    name: "Engineering",
    leadRole: "Department Manager",
    memberCount: 22,
    policyProfile: "Standard Dev Allowlist",
  },
  {
    id: "DEPT-SEC",
    name: "Security",
    leadRole: "Security Admin",
    memberCount: 8,
    policyProfile: "Restricted Trackora Alert Profile",
  },
  {
    id: "DEPT-HR",
    name: "Human Resources",
    leadRole: "HR Admin",
    memberCount: 6,
    policyProfile: "HR Privacy-Scoped Profile",
  },
  {
    id: "DEPT-OPS",
    name: "Operations",
    leadRole: "Department Manager",
    memberCount: 14,
    policyProfile: "Standard Corporate Profile",
  },
];

export const DEMO_EMPLOYEES: DemoEmployee[] = [
  {
    id: "EMP-101",
    name: "Aarav Sharma",
    email: "aarav.sharma@ohotech-demo.example",
    department: "Engineering",
    role: "EMPLOYEE",
    device: "WS-ENG-014",
    status: "Active",
  },
  {
    id: "EMP-102",
    name: "Priya Nair",
    email: "priya.nair@ohotech-demo.example",
    department: "Security",
    role: "SECURITY_ADMIN",
    device: "WS-SEC-003",
    status: "Active",
  },
  {
    id: "EMP-103",
    name: "Rohan Verma",
    email: "rohan.verma@ohotech-demo.example",
    department: "Human Resources",
    role: "HR_ADMIN",
    device: "WS-HR-007",
    status: "Active",
  },
  {
    id: "EMP-104",
    name: "Meera Iyer",
    email: "meera.iyer@ohotech-demo.example",
    department: "Operations",
    role: "DEPARTMENT_MANAGER",
    device: "WS-OPS-011",
    status: "Active",
  },
  {
    id: "EMP-105",
    name: "Kabir Patel",
    email: "kabir.patel@ohotech-demo.example",
    department: "Engineering",
    role: "DEPARTMENT_MANAGER",
    device: "WS-ENG-002",
    status: "Active",
  },
  {
    id: "EMP-106",
    name: "Ananya Rao",
    email: "ananya.rao@ohotech-demo.example",
    department: "Operations",
    role: "EMPLOYEE",
    device: "Pending Enrollment",
    status: "Invited",
  },
];

export type ActivityCategory = "ONLINE" | "OFFLINE" | "AUTHORISED";

export interface DemoActivityRecord {
  id: string;
  employee: string;
  device: string;
  category: ActivityCategory;
  summary: string;
  duration: string;
  timestamp: string;
  noticeStatus: "Disclosed & Approved";
}

export const DEMO_ACTIVITY_RECORDS: DemoActivityRecord[] = [
  {
    id: "ACT-401",
    employee: "Aarav Sharma",
    device: "WS-ENG-014",
    category: "ONLINE",
    summary: "Approved documentation portal & Git repository review",
    duration: "01h 45m",
    timestamp: "2026-12-24 09:00 UTC",
    noticeStatus: "Disclosed & Approved",
  },
  {
    id: "ACT-402",
    employee: "Meera Iyer",
    device: "WS-OPS-011",
    category: "OFFLINE",
    summary: "Quarterly operations workbook (Local workspace folder)",
    duration: "01h 10m",
    timestamp: "2026-12-24 09:20 UTC",
    noticeStatus: "Disclosed & Approved",
  },
  {
    id: "ACT-403",
    employee: "Priya Nair",
    device: "WS-SEC-003",
    category: "AUTHORISED",
    summary: "Scheduled security briefing recording (Participant notice active)",
    duration: "00h 35m",
    timestamp: "2026-12-24 10:05 UTC",
    noticeStatus: "Disclosed & Approved",
  },
  {
    id: "ACT-404",
    employee: "Kabir Patel",
    device: "WS-ENG-002",
    category: "ONLINE",
    summary: "CI/CD build verification & staging telemetry console",
    duration: "02h 15m",
    timestamp: "2026-12-24 10:30 UTC",
    noticeStatus: "Disclosed & Approved",
  },
];

export type PolicyRuleType = "ALLOWLIST" | "BLOCKLIST" | "KEYWORD";

export interface DemoPolicyRule {
  id: string;
  name: string;
  type: PolicyRuleType;
  target: string;
  department: string;
  status: "Active" | "Draft";
}

export interface DemoPolicyException {
  id: string;
  requester: string;
  department: string;
  resource: string;
  reason: string;
  status: "Pending" | "Approved (Demo)" | "Declined (Demo)";
}

export const DEMO_POLICY_RULES: DemoPolicyRule[] = [
  {
    id: "POL-201",
    name: "Engineering Documentation Domains",
    type: "ALLOWLIST",
    target: "docs.github.com, developer.mozilla.org",
    department: "Engineering",
    status: "Active",
  },
  {
    id: "POL-202",
    name: "Unapproved File-Sharing Hosts",
    type: "BLOCKLIST",
    target: "public-anon-upload.example",
    department: "All Departments",
    status: "Active",
  },
  {
    id: "POL-203",
    name: "Confidential Export Keyword Alert",
    type: "KEYWORD",
    target: "payroll-export, customer-dump",
    department: "Human Resources",
    status: "Active",
  },
  {
    id: "POL-204",
    name: "Non-Work Streaming Domains",
    type: "BLOCKLIST",
    target: "video-stream-demo.example",
    department: "Operations",
    status: "Active",
  },
];

export const DEMO_POLICY_EXCEPTIONS: DemoPolicyException[] = [
  {
    id: "EXC-019",
    requester: "Aarav Sharma",
    department: "Engineering",
    resource: "vendor-sdk-portal.example",
    reason: "Temporary SDK documentation access for sprint integration",
    status: "Pending",
  },
  {
    id: "EXC-020",
    requester: "Meera Iyer",
    department: "Operations",
    resource: "logistics-partner.example",
    reason: "Carrier portal verification during vendor onboarding",
    status: "Pending",
  },
];

export type AlertSeverity = "HIGH" | "MEDIUM" | "LOW";

export interface DemoSecurityAlert {
  id: string;
  title: string;
  category: string;
  severity: AlertSeverity;
  device: string;
  timestamp: string;
  assignee: string;
  status: "Open" | "Assigned (Demo)" | "Resolved (Demo)";
}

export interface DemoDevicePosture {
  id: string;
  hostname: string;
  owner: string;
  os: string;
  diskEncryption: "Enabled" | "Pending";
  agentStatus: "Configured (Demo)" | "Attention";
}

export const DEMO_SECURITY_ALERTS: DemoSecurityAlert[] = [
  {
    id: "ALT-901",
    title: "Repeated Failed Sign-In Attempts",
    category: "Authentication",
    severity: "HIGH",
    device: "WS-OPS-011",
    timestamp: "2026-12-24 09:15 UTC",
    assignee: "Unassigned",
    status: "Open",
  },
  {
    id: "ALT-902",
    title: "Restricted Upload Domain Attempt",
    category: "DLP Policy",
    severity: "MEDIUM",
    device: "WS-ENG-014",
    timestamp: "2026-12-24 08:40 UTC",
    assignee: "Security Admin",
    status: "Open",
  },
  {
    id: "ALT-903",
    title: "Off-Hours Session Notice Triggered",
    category: "Session Policy",
    severity: "LOW",
    device: "WS-SEC-003",
    timestamp: "2026-12-24 06:20 UTC",
    assignee: "Security Admin",
    status: "Resolved (Demo)",
  },
];

export const DEMO_DEVICE_POSTURE: DemoDevicePosture[] = [
  {
    id: "DEV-01",
    hostname: "WS-ENG-014",
    owner: "Aarav Sharma",
    os: "Windows 11 Pro",
    diskEncryption: "Enabled",
    agentStatus: "Configured (Demo)",
  },
  {
    id: "DEV-02",
    hostname: "WS-SEC-003",
    owner: "Priya Nair",
    os: "Windows 11 Pro",
    diskEncryption: "Enabled",
    agentStatus: "Configured (Demo)",
  },
  {
    id: "DEV-03",
    hostname: "WS-OPS-011",
    owner: "Meera Iyer",
    os: "Windows 11 Pro",
    diskEncryption: "Pending",
    agentStatus: "Attention",
  },
];

export interface DemoDepartmentWorkload {
  department: string;
  approvedFocusPercent: number;
  policyCompliancePercent: number;
  activeDevices: number;
}

export interface DemoExplainableInsight {
  id: string;
  title: string;
  department: string;
  measuredFact: string;
  inferredIndicator: string;
  supportingEvidence: string;
  reviewStatus: "Human Review Required" | "Reviewed (Demo)";
}

export const DEMO_DEPARTMENT_WORKLOAD: DemoDepartmentWorkload[] = [
  {
    department: "Engineering",
    approvedFocusPercent: 84,
    policyCompliancePercent: 98,
    activeDevices: 22,
  },
  {
    department: "Security",
    approvedFocusPercent: 88,
    policyCompliancePercent: 100,
    activeDevices: 8,
  },
  {
    department: "Human Resources",
    approvedFocusPercent: 81,
    policyCompliancePercent: 99,
    activeDevices: 6,
  },
  {
    department: "Operations",
    approvedFocusPercent: 78,
    policyCompliancePercent: 95,
    activeDevices: 14,
  },
];

export const DEMO_AI_INSIGHTS: DemoExplainableInsight[] = [
  {
    id: "INS-301",
    title: "Elevated Restricted-Upload Attempts",
    department: "Engineering",
    measuredFact: "4 blocked upload requests to unapproved file-sharing hosts recorded over 7 days.",
    inferredIndicator: "Potential workflow friction around external SDK artifact sharing (Medium DLP indicator).",
    supportingEvidence: "Policy Rule POL-202 logs + Exception Request EXC-019.",
    reviewStatus: "Human Review Required",
  },
  {
    id: "INS-302",
    title: "After-Hours Authentication Variance",
    department: "Operations",
    measuredFact: "2 failed sign-in events on WS-OPS-011 outside scheduled shift window.",
    inferredIndicator: "Credential hygiene review recommended for shared shift workstation.",
    supportingEvidence: "Trackora Alert event ALT-901 + session audit log AUD-1041.",
    reviewStatus: "Human Review Required",
  },
];
