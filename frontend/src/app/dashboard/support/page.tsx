import type { Metadata } from "next";
import { SupportClient } from "./SupportClient";

export const metadata: Metadata = {
  title: "Support Tickets | TRACKORA",
  description: "Organisation-scoped Trackora customer support ticket desk.",
};

export default function DashboardSupportPage() {
  return <SupportClient />;
}
