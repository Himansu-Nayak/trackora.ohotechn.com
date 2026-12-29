import type { Metadata } from "next";
import { DocumentsClient } from "./DocumentsClient";

export const metadata: Metadata = {
  title: "Document Library | TRACKORA",
  description: "Secure tenant-isolated Trackora document management library.",
};

export default function DashboardDocumentsPage() {
  return <DocumentsClient />;
}
