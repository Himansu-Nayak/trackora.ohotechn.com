import type { Metadata } from "next";
import { CrmKanbanClient } from "./CrmKanbanClient";

export const metadata: Metadata = {
  title: "CRM Pipeline | TRACKORA",
  description: "Enterprise CRM Kanban lead pipeline and conversion workspace.",
};

export default function DashboardCrmPage() {
  return <CrmKanbanClient />;
}
