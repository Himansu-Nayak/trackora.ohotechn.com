import type { Metadata } from "next";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";

export const metadata: Metadata = {
  title: "Design System Reference | TRACKORA",
  description:
    "Trackora brand palette, module accent tokens, and typography scale.",
};

const BRAND_SWATCHES = [
  { name: "Midnight Navy", hex: "#0B1220" },
  { name: "Deep Slate", hex: "#111D30" },
  { name: "Trackora Orange", hex: "#F58220" },
  { name: "Signal Blue", hex: "#268FE0" },
  { name: "Soft Silver", hex: "#E8EDF4" },
  { name: "Surface", hex: "#F5F6F8" },
];

const MODULE_SWATCHES = [
  { name: "Module 01 · Activity", hex: "#E94F54" },
  { name: "Module 02 · Controls", hex: "#268FE0" },
  { name: "Module 03 · TRACKORA ALERT", hex: "#A34BBB" },
  { name: "Module 04 · AI Analytics", hex: "#E99B25" },
];

export default function UiReferencePage() {
  return (
    <PublicPageLayout
      eyebrow="DESIGN SYSTEM REFERENCE"
      title="Trackora Visual Tokens & Typography"
      lead="Centralised brand colours, module accents, and Space Grotesk / Inter / JetBrains Mono typography tokens."
    >
      <div className="space-y-8">
        <section>
          <h2 className="font-[family-name:var(--font-space-grotesk)] text-xl font-bold text-[#0B1220]">
            Brand Palette
          </h2>
          <div className="mt-4 grid gap-4 sm:grid-cols-3 lg:grid-cols-6">
            {BRAND_SWATCHES.map((swatch) => (
              <div
                key={swatch.name}
                className="rounded border border-[#E4E8EE] bg-white p-3"
              >
                <div
                  className="h-14 w-full rounded-[2px] border border-[#E4E8EE]"
                  style={{ backgroundColor: swatch.hex }}
                />
                <strong className="mt-2 block text-xs font-bold text-[#0B1220]">
                  {swatch.name}
                </strong>
                <span className="font-mono text-xs text-[#526075]">
                  {swatch.hex}
                </span>
              </div>
            ))}
          </div>
        </section>

        <section>
          <h2 className="font-[family-name:var(--font-space-grotesk)] text-xl font-bold text-[#0B1220]">
            Module Accents
          </h2>
          <div className="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {MODULE_SWATCHES.map((swatch) => (
              <div
                key={swatch.name}
                className="rounded border border-[#E4E8EE] bg-white p-4"
                style={{ borderTop: `3px solid ${swatch.hex}` }}
              >
                <strong className="block text-sm font-bold text-[#0B1220]">
                  {swatch.name}
                </strong>
                <span className="font-mono text-xs text-[#526075]">
                  {swatch.hex}
                </span>
              </div>
            ))}
          </div>
        </section>
      </div>
    </PublicPageLayout>
  );
}
