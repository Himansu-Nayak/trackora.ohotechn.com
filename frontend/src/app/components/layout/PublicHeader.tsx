"use client";

import type { CSSProperties } from "react";
import { useEffect, useRef, useState } from "react";
import Link from "next/link";
import { ArrowRight, ChevronDown, Menu, X } from "lucide-react";
import { TrackoraBrand } from "@/app/components/brand/TrackoraBrand";
import styles from "./PublicHeader.module.css";

interface NavDropdownItem {
  code: string;
  title: string;
  description: string;
  href: string;
  accent: string;
}

const PRODUCT_ITEMS: NavDropdownItem[] = [
  {
    code: "ACT",
    title: "Workforce Activity",
    description: "Authorised session records, online/offline usage, and snapshots.",
    href: "/modules/activity",
    accent: "#E94F54",
  },
  {
    code: "POL",
    title: "Policy Controls",
    description: "Website rules, application policies, and exception approvals.",
    href: "/modules/controls",
    accent: "#268FE0",
  },
  {
    code: "SEC",
    title: "Trackora Alert Security",
    description: "Security alerts, incident workflows, backups, and access controls.",
    href: "/modules/trackora-alert",
    accent: "#A34BBB",
  },
  {
    code: "AI",
    title: "AI Analytics",
    description: "Explainable workforce trends and data-protection risk indicators.",
    href: "/modules/analytics",
    accent: "#E99B25",
  },
];

const SOLUTION_ITEMS: NavDropdownItem[] = [
  {
    code: "HR",
    title: "Transparent Workforce Visibility",
    description: "Clear attendance, focus-session summaries, and employee access.",
    href: "/modules/activity",
    accent: "#E94F54",
  },
  {
    code: "IT",
    title: "Acceptable Use & Device Policy",
    description: "Manage department allowlists, blocklists, and compliance digests.",
    href: "/modules/controls",
    accent: "#268FE0",
  },
  {
    code: "SEC",
    title: "Incident & DLP Readiness",
    description: "Monitor authentication anomalies and endpoint protection posture.",
    href: "/modules/trackora-alert",
    accent: "#A34BBB",
  },
  {
    code: "OPS",
    title: "Explainable Team Insights",
    description: "Objective workload distribution and operational trend reporting.",
    href: "/modules/analytics",
    accent: "#E99B25",
  },
];

type MenuKey = "product" | "solutions" | null;

export function PublicHeader() {
  const [openMenu, setOpenMenu] = useState<MenuKey>(null);
  const [mobileOpen, setMobileOpen] = useState(false);
  const headerRef = useRef<HTMLElement>(null);

  useEffect(() => {
    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === "Escape") {
        setOpenMenu(null);
        setMobileOpen(false);
      }
    }

    function handleClickOutside(event: MouseEvent) {
      if (headerRef.current && !headerRef.current.contains(event.target as Node)) {
        setOpenMenu(null);
      }
    }

    document.addEventListener("keydown", handleKeyDown);
    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("keydown", handleKeyDown);
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);

  function toggleMenu(key: Exclude<MenuKey, null>) {
    setOpenMenu((prev) => (prev === key ? null : key));
  }

  return (
    <header className={styles.header} ref={headerRef}>
      <div className={styles.inner}>
        <Link href="/" className={styles.brand} aria-label="Trackora Home">
          <TrackoraBrand showTagline size={42} />
        </Link>

        <nav className={styles.desktopNav} aria-label="Primary navigation">
          <div className={styles.navItem}>
            <button
              type="button"
              className={styles.navTrigger}
              aria-expanded={openMenu === "product"}
              aria-controls="nav-product-menu"
              onClick={() => toggleMenu("product")}
            >
              <span>Product</span>
              <ChevronDown
                size={15}
                className={`${styles.chevron} ${openMenu === "product" ? styles.chevronOpen : ""}`}
                aria-hidden="true"
              />
            </button>

            {openMenu === "product" && (
              <div id="nav-product-menu" className={styles.dropdown}>
                {PRODUCT_ITEMS.map((item) => (
                  <Link
                    key={item.code}
                    href={item.href}
                    className={styles.dropdownLink}
                    onClick={() => setOpenMenu(null)}
                  >
                    <span
                      className={styles.dropdownCode}
                      style={{ "--item-accent": item.accent } as CSSProperties}
                    >
                      {item.code}
                    </span>
                    <span>
                      <span className={styles.dropdownTitle}>{item.title}</span>
                      <span className={styles.dropdownDesc}>{item.description}</span>
                    </span>
                  </Link>
                ))}
              </div>
            )}
          </div>

          <div className={styles.navItem}>
            <button
              type="button"
              className={styles.navTrigger}
              aria-expanded={openMenu === "solutions"}
              aria-controls="nav-solutions-menu"
              onClick={() => toggleMenu("solutions")}
            >
              <span>Solutions</span>
              <ChevronDown
                size={15}
                className={`${styles.chevron} ${openMenu === "solutions" ? styles.chevronOpen : ""}`}
                aria-hidden="true"
              />
            </button>

            {openMenu === "solutions" && (
              <div id="nav-solutions-menu" className={styles.dropdown}>
                {SOLUTION_ITEMS.map((item) => (
                  <Link
                    key={item.code}
                    href={item.href}
                    className={styles.dropdownLink}
                    onClick={() => setOpenMenu(null)}
                  >
                    <span
                      className={styles.dropdownCode}
                      style={{ "--item-accent": item.accent } as CSSProperties}
                    >
                      {item.code}
                    </span>
                    <span>
                      <span className={styles.dropdownTitle}>{item.title}</span>
                      <span className={styles.dropdownDesc}>{item.description}</span>
                    </span>
                  </Link>
                ))}
              </div>
            )}
          </div>

          <Link href="/features" className={styles.navLink}>
            Features
          </Link>
          <Link href="/security" className={styles.navLink}>
            Security
          </Link>
          <Link href="/pricing" className={styles.navLink}>
            Pricing
          </Link>
          <Link href="/resources" className={styles.navLink}>
            Resources
          </Link>
          <Link href="/contact" className={styles.navLink}>
            Contact
          </Link>
        </nav>

        <div className={styles.actions}>
          <Link href="/login" className={styles.secondaryCta}>
            <span>Sign In</span>
          </Link>
          <Link href="/register" className={styles.primaryCta}>
            <span>Get Started</span>
            <ArrowRight size={15} aria-hidden="true" />
          </Link>
        </div>

        <button
          type="button"
          className={styles.mobileToggle}
          aria-label={mobileOpen ? "Close navigation menu" : "Open navigation menu"}
          aria-expanded={mobileOpen}
          aria-controls="mobile-nav-drawer"
          onClick={() => setMobileOpen((prev) => !prev)}
        >
          {mobileOpen ? <X size={20} /> : <Menu size={20} />}
        </button>
      </div>

      {mobileOpen && (
        <div id="mobile-nav-drawer" className={styles.mobileDrawer}>
          <div className={styles.mobileGroup}>
            <span className={styles.mobileGroupTitle}>PRODUCT MODULES</span>
            {PRODUCT_ITEMS.map((item) => (
              <Link
                key={item.code}
                href={item.href}
                className={styles.mobileLink}
                onClick={() => setMobileOpen(false)}
              >
                <span>
                  {item.code} · {item.title}
                </span>
                <ArrowRight size={15} aria-hidden="true" />
              </Link>
            ))}
          </div>

          <div className={styles.mobileGroup}>
            <span className={styles.mobileGroupTitle}>PLATFORM</span>
            <Link
              href="/features"
              className={styles.mobileLink}
              onClick={() => setMobileOpen(false)}
            >
              <span>Features</span>
            </Link>
            <Link
              href="/security"
              className={styles.mobileLink}
              onClick={() => setMobileOpen(false)}
            >
              <span>Security</span>
            </Link>
            <Link
              href="/pricing"
              className={styles.mobileLink}
              onClick={() => setMobileOpen(false)}
            >
              <span>Pricing</span>
            </Link>
            <Link
              href="/resources"
              className={styles.mobileLink}
              onClick={() => setMobileOpen(false)}
            >
              <span>Resources</span>
            </Link>
            <Link
              href="/contact"
              className={styles.mobileLink}
              onClick={() => setMobileOpen(false)}
            >
              <span>Contact</span>
            </Link>
          </div>

          <div className={styles.mobileActions}>
            <Link
              href="/login"
              className={styles.secondaryCta}
              onClick={() => setMobileOpen(false)}
            >
              <span>Sign In</span>
            </Link>
            <Link
              href="/register"
              className={styles.primaryCta}
              onClick={() => setMobileOpen(false)}
            >
              <span>Get Started</span>
              <ArrowRight size={15} aria-hidden="true" />
            </Link>
          </div>
        </div>
      )}
    </header>
  );
}
