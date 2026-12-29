import type { Metadata } from "next";
import { WorkflowsClient } from "./WorkflowsClient";

export const metadata: Metadata = {
  title: "Workflow Automation | TRACKORA",
  description: "Idempotent organisation workflow automation rules.",
};

export default function DashboardWorkflowsPage() {
  return <WorkflowsClient />;
}
