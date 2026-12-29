import type { Metadata } from "next";
import { ApprovalsClient } from "./ApprovalsClient";

export const metadata: Metadata = {
  title: "Approvals & Leads | TRACKORA",
  description:
    "Admin approval queue for new organisation registrations and captured inbound leads.",
};

export default function DashboardApprovalsPage() {
  return <ApprovalsClient />;
}
