import { permanentRedirect } from "next/navigation";

export default function LegacyRedAlertRedirectPage() {
  permanentRedirect("/modules/trackora-alert");
}
