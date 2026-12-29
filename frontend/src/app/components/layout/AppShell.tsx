"use client";

import { useEffect, useState, type ReactNode } from "react";
import Image from "next/image";
import Link from "next/link";
import { usePathname } from "next/navigation";
import {
  Activity,
  Bell,
  BrainCircuit,
  Building2,
  ChevronDown,
  CreditCard,
  FileBarChart2,
  FileClock,
  LayoutDashboard,
  LockKeyhole,
  Menu,
  Monitor,
  PanelLeftClose,
  PanelLeftOpen,
  Search,
  Settings,
  ShieldAlert,
  UserCircle2,
  Users,
  X,
} from "lucide-react";
import {
  DEMO_NOTIFICATIONS,
  DEMO_ORGANISATIONS,
} from "@/app/dashboard/demoData";
import styles from "./AppShell.module.css";

interface NavItem {
  label: string;
  href: string;
  icon: typeof LayoutDashboard;
}

const WORKSPACE_LINKS: NavItem[] = [
  { label: "Dashboard Overview", href: "/dashboard", icon: LayoutDashboard },
  { label: "Employee Directory", href: "/dashboard/employees", icon: Users },
  { label: "Departments", href: "/dashboard/departments", icon: Building2 },
  { label: "Managed Devices", href: "/dashboard/devices", icon: Monitor },
];

const MODULE_LINKS: NavItem[] = [
  { label: "Workforce Activity", href: "/dashboard/activity", icon: Activity },
  { label: "Policy Controls", href: "/dashboard/policies", icon: LockKeyhole },
  { label: "Trackora Alert Security", href: "/dashboard/security", icon: ShieldAlert },
  { label: "AI Analytics", href: "/dashboard/analytics", icon: BrainCircuit },
];

const GOVERNANCE_LINKS: NavItem[] = [
  { label: "Approvals & Leads", href: "/dashboard/approvals", icon: ShieldAlert },
  { label: "CRM Pipeline", href: "/dashboard/crm", icon: Building2 },
  { label: "Workflows", href: "/dashboard/workflows", icon: Activity },
  { label: "Documents", href: "/dashboard/documents", icon: FileBarChart2 },
  { label: "Support Tickets", href: "/dashboard/support", icon: Bell },
  { label: "Reports", href: "/dashboard/reports", icon: FileBarChart2 },
  { label: "Audit Logs", href: "/dashboard/audit-logs", icon: FileClock },
  { label: "Billing & Invoices", href: "/dashboard/billing", icon: CreditCard },
  { label: "Software Store", href: "/dashboard/software", icon: Monitor },
  { label: "Subscription", href: "/dashboard/subscription", icon: CreditCard },
  { label: "Admin Revenue", href: "/admin/revenue", icon: CreditCard },
  { label: "Admin Software", href: "/admin/software", icon: Monitor },
  { label: "Settings", href: "/dashboard/settings", icon: Settings },
];

export function AppShell({ children }: { children: ReactNode }) {
  const pathname = usePathname();
  const [collapsed, setCollapsed] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);
  const [orgMenuOpen, setOrgMenuOpen] = useState(false);
  const [selectedOrg, setSelectedOrg] = useState(DEMO_ORGANISATIONS[0]);
  const [searchQuery, setSearchQuery] = useState("");
  const [notifOpen, setNotifOpen] = useState(false);
  const [unreadCount, setUnreadCount] = useState(DEMO_NOTIFICATIONS.length);
  const [profileOpen, setProfileOpen] = useState(false);

  useEffect(() => {
    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === "Escape") {
        setMobileOpen(false);
        setOrgMenuOpen(false);
        setNotifOpen(false);
        setProfileOpen(false);
      }
    }
    document.addEventListener("keydown", handleKeyDown);
    return () => document.removeEventListener("keydown", handleKeyDown);
  }, []);

  const allNavItems = [...WORKSPACE_LINKS, ...MODULE_LINKS, ...GOVERNANCE_LINKS];
  const filteredNav = searchQuery.trim()
    ? allNavItems.filter((item) =>
        item.label.toLowerCase().includes(searchQuery.toLowerCase())
      )
    : [];

  return (
    <div className={styles.shell}>
      <a href="#main-content" className="skip-link">
        Skip to main content
      </a>

      {mobileOpen && (
        <div
          className={styles.mobileOverlay}
          onClick={() => setMobileOpen(false)}
          aria-hidden="true"
        />
      )}

      <aside
        className={`${styles.sidebar} ${
          collapsed ? styles.sidebarCollapsed : ""
        } ${mobileOpen ? styles.sidebarMobileOpen : ""}`}
        aria-label="Workspace sidebar"
      >
        <div className={styles.sidebarTop}>
          <Link href="/" className={styles.brand} aria-label="Trackora Home">
            <Image
              src="/images/trackora-mark.png"
              alt=""
              width={30}
              height={30}
              className="shrink-0 object-contain"
              aria-hidden="true"
            />
            {!collapsed && <span>TRACKORA</span>}
          </Link>

          <button
            type="button"
            className={styles.collapseBtn}
            onClick={() => setCollapsed((prev) => !prev)}
            aria-label={collapsed ? "Expand sidebar" : "Collapse sidebar"}
          >
            {collapsed ? <PanelLeftOpen size={16} /> : <PanelLeftClose size={16} />}
          </button>

          {mobileOpen && (
            <button
              type="button"
              className={styles.mobileMenuBtn}
              onClick={() => setMobileOpen(false)}
              aria-label="Close sidebar"
            >
              <X size={18} />
            </button>
          )}
        </div>

        {!collapsed && (
          <div className={styles.orgBox}>
            <button
              type="button"
              className={styles.orgTrigger}
              aria-expanded={orgMenuOpen}
              onClick={() => setOrgMenuOpen((prev) => !prev)}
            >
              <span className={styles.orgMeta}>
                <span className={styles.orgName}>{selectedOrg.name}</span>
                <span className={styles.orgPlan}>{selectedOrg.plan}</span>
              </span>
              <ChevronDown size={15} aria-hidden="true" />
            </button>

            {orgMenuOpen && (
              <div className={styles.orgMenu} role="menu">
                {DEMO_ORGANISATIONS.map((org) => (
                  <button
                    key={org.id}
                    type="button"
                    role="menuitem"
                    className={styles.orgOption}
                    onClick={() => {
                      setSelectedOrg(org);
                      setOrgMenuOpen(false);
                    }}
                  >
                    <span className={styles.orgOptionTitle}>{org.name}</span>
                    <span className={styles.orgOptionSlug}>{org.slug}</span>
                  </button>
                ))}
              </div>
            )}
          </div>
        )}

        <nav className={styles.nav} aria-label="Workspace navigation">
          <div>
            {!collapsed && <span className={styles.navGroupLabel}>WORKSPACE</span>}
            {WORKSPACE_LINKS.map((item) => {
              const Icon = item.icon;
              const isActive = pathname === item.href;
              return (
                <Link
                  key={item.href}
                  href={item.href}
                  className={`${styles.navLink} ${isActive ? styles.navLinkActive : ""}`}
                  onClick={() => setMobileOpen(false)}
                >
                  <Icon size={17} aria-hidden="true" />
                  {!collapsed && <span>{item.label}</span>}
                </Link>
              );
            })}
          </div>

          <div>
            {!collapsed && <span className={styles.navGroupLabel}>MODULES</span>}
            {MODULE_LINKS.map((item) => {
              const Icon = item.icon;
              const isActive = pathname === item.href;
              return (
                <Link
                  key={item.href}
                  href={item.href}
                  className={`${styles.navLink} ${isActive ? styles.navLinkActive : ""}`}
                  onClick={() => setMobileOpen(false)}
                >
                  <Icon size={17} aria-hidden="true" />
                  {!collapsed && <span>{item.label}</span>}
                </Link>
              );
            })}
          </div>

          <div>
            {!collapsed && <span className={styles.navGroupLabel}>GOVERNANCE</span>}
            {GOVERNANCE_LINKS.map((item) => {
              const Icon = item.icon;
              const isActive = pathname === item.href;
              return (
                <Link
                  key={item.href}
                  href={item.href}
                  className={`${styles.navLink} ${isActive ? styles.navLinkActive : ""}`}
                  onClick={() => setMobileOpen(false)}
                >
                  <Icon size={17} aria-hidden="true" />
                  {!collapsed && <span>{item.label}</span>}
                </Link>
              );
            })}
          </div>
        </nav>
      </aside>

      <div className={styles.mainColumn}>
        <header className={styles.topbar}>
          <div className={styles.topbarLeft}>
            <button
              type="button"
              className={styles.mobileMenuBtn}
              onClick={() => setMobileOpen(true)}
              aria-label="Open workspace menu"
            >
              <Menu size={18} />
            </button>

            <nav className={styles.breadcrumbs} aria-label="Breadcrumb">
              <span>{selectedOrg.slug}</span>
              <span aria-hidden="true">/</span>
              <span className={styles.breadcrumbCurrent}>
                {pathname === "/dashboard" ? "Overview" : pathname}
              </span>
            </nav>
          </div>

          <div className={styles.topbarRight}>
            <div className={styles.searchWrap}>
              <Search size={15} className={styles.searchIcon} aria-hidden="true" />
              <input
                type="search"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Jump to module..."
                aria-label="Jump to module"
                className={styles.searchInput}
              />
              {filteredNav.length > 0 && (
                <div className={styles.searchResults}>
                  {filteredNav.map((item) => (
                    <Link
                      key={item.href}
                      href={item.href}
                      className={styles.searchResultLink}
                      onClick={() => setSearchQuery("")}
                    >
                      <span>{item.label}</span>
                      <span>→</span>
                    </Link>
                  ))}
                </div>
              )}
            </div>

            <div className={styles.popoverWrap}>
              <button
                type="button"
                className={styles.iconBtn}
                aria-label="Notifications"
                aria-expanded={notifOpen}
                onClick={() => {
                  setNotifOpen((prev) => !prev);
                  setProfileOpen(false);
                }}
              >
                <Bell size={17} />
                {unreadCount > 0 && <span className={styles.notifDot} />}
              </button>

              {notifOpen && (
                <div className={styles.popover}>
                  <div className={styles.popoverHeader}>
                    <span>Notifications (Demo)</span>
                    <button
                      type="button"
                      className={styles.markReadBtn}
                      onClick={() => setUnreadCount(0)}
                    >
                      Mark read
                    </button>
                  </div>
                  {DEMO_NOTIFICATIONS.map((item) => (
                    <div key={item.id} className={styles.notifItem}>
                      <span className={styles.notifTitle}>{item.title}</span>
                      <span className={styles.notifDetail}>{item.detail}</span>
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className={styles.popoverWrap}>
              <button
                type="button"
                className={styles.profileBtn}
                aria-expanded={profileOpen}
                onClick={() => {
                  setProfileOpen((prev) => !prev);
                  setNotifOpen(false);
                }}
              >
                <UserCircle2 size={18} aria-hidden="true" />
                <span>Admin Preview</span>
              </button>

              {profileOpen && (
                <div className={styles.profileMenu}>
                  <div className={styles.profileMeta}>
                    <strong>Demo Administrator</strong>
                    <span>ROLE: ORG_ADMIN (PREVIEW)</span>
                  </div>
                  <Link href="/" className={styles.profileLink}>
                    Public Website
                  </Link>
                  <Link href="/login" className={styles.profileLink}>
                    Sign In Page
                  </Link>
                </div>
              )}
            </div>
          </div>
        </header>

        <main id="main-content" className={styles.content}>
          {children}
        </main>
      </div>
    </div>
  );
}
