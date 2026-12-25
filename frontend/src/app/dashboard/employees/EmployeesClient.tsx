"use client";

import { useEffect, useState } from "react";
import { RotateCcw, Search, Users, X } from "lucide-react";
import { DEMO_EMPLOYEES, type DemoEmployee } from "../demoData";

const PAGE_SIZE = 4;

export function EmployeesClient() {
  const [query, setQuery] = useState("");
  const [department, setDepartment] = useState("ALL");
  const [status, setStatus] = useState("ALL");
  const [page, setPage] = useState(1);
  const [selectedEmployee, setSelectedEmployee] = useState<DemoEmployee | null>(
    null
  );

  useEffect(() => {
    if (!selectedEmployee) return;
    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === "Escape") {
        setSelectedEmployee(null);
      }
    }
    document.addEventListener("keydown", handleKeyDown);
    return () => document.removeEventListener("keydown", handleKeyDown);
  }, [selectedEmployee]);

  const filtered = DEMO_EMPLOYEES.filter((emp) => {
    const matchesQuery =
      !query.trim() ||
      emp.name.toLowerCase().includes(query.toLowerCase()) ||
      emp.email.toLowerCase().includes(query.toLowerCase()) ||
      emp.id.toLowerCase().includes(query.toLowerCase());
    const matchesDept = department === "ALL" || emp.department === department;
    const matchesStatus = status === "ALL" || emp.status === status;
    return matchesQuery && matchesDept && matchesStatus;
  });

  const totalPages = Math.max(1, Math.ceil(filtered.length / PAGE_SIZE));
  const safePage = Math.min(page, totalPages);
  const pageItems = filtered.slice(
    (safePage - 1) * PAGE_SIZE,
    safePage * PAGE_SIZE
  );

  function resetFilters() {
    setQuery("");
    setDepartment("ALL");
    setStatus("ALL");
    setPage(1);
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-end gap-3 rounded border border-[#E4E8EE] bg-white p-4">
        <div className="min-w-[220px] flex-1">
          <label
            htmlFor="emp-search"
            className="mb-1 block font-mono text-xs font-semibold text-[#526075]"
          >
            SEARCH DIRECTORY
          </label>
          <div className="relative">
            <Search
              size={15}
              className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-[#526075]"
              aria-hidden="true"
            />
            <input
              id="emp-search"
              type="search"
              value={query}
              onChange={(e) => {
                setQuery(e.target.value);
                setPage(1);
              }}
              placeholder="Name, email, or ID..."
              className="w-full rounded-[2px] border border-[#E4E8EE] py-2 pl-9 pr-3 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
            />
          </div>
        </div>

        <div>
          <label
            htmlFor="emp-dept"
            className="mb-1 block font-mono text-xs font-semibold text-[#526075]"
          >
            DEPARTMENT
          </label>
          <select
            id="emp-dept"
            value={department}
            onChange={(e) => {
              setDepartment(e.target.value);
              setPage(1);
            }}
            className="min-h-[38px] rounded-[2px] border border-[#E4E8EE] bg-white px-3 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          >
            <option value="ALL">All Departments</option>
            <option value="Engineering">Engineering</option>
            <option value="Security">Security</option>
            <option value="Human Resources">Human Resources</option>
            <option value="Operations">Operations</option>
          </select>
        </div>

        <div>
          <label
            htmlFor="emp-status"
            className="mb-1 block font-mono text-xs font-semibold text-[#526075]"
          >
            STATUS
          </label>
          <select
            id="emp-status"
            value={status}
            onChange={(e) => {
              setStatus(e.target.value);
              setPage(1);
            }}
            className="min-h-[38px] rounded-[2px] border border-[#E4E8EE] bg-white px-3 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          >
            <option value="ALL">All Statuses</option>
            <option value="Active">Active</option>
            <option value="Invited">Invited</option>
          </select>
        </div>
      </div>

      {pageItems.length === 0 ? (
        <div className="rounded border border-[#E4E8EE] bg-white p-10 text-center">
          <Users size={28} className="mx-auto text-[#526075]" aria-hidden="true" />
          <h2 className="mt-3 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
            No matching employees
          </h2>
          <p className="mt-1 text-sm text-[#526075]">
            Adjust your search query or department filter to view directory
            records.
          </p>
          <button
            type="button"
            onClick={resetFilters}
            className="mt-4 inline-flex min-h-[40px] items-center gap-2 rounded-[2px] border border-[#E4E8EE] px-4 py-2 text-sm font-semibold text-[#0B1220] hover:bg-[#F5F6F8] focus-visible:outline-2 focus-visible:outline-[#F58220]"
          >
            <RotateCcw size={14} aria-hidden="true" />
            <span>Reset Filters</span>
          </button>
        </div>
      ) : (
        <div className="rounded border border-[#E4E8EE] bg-white p-5">
          <div className="overflow-x-auto">
            <table className="w-full min-w-[680px] border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-[#E4E8EE] font-mono text-xs text-[#526075]">
                  <th className="py-2.5 pr-4 font-semibold">ID</th>
                  <th className="py-2.5 pr-4 font-semibold">EMPLOYEE</th>
                  <th className="py-2.5 pr-4 font-semibold">DEPARTMENT</th>
                  <th className="py-2.5 pr-4 font-semibold">ROLE</th>
                  <th className="py-2.5 pr-4 font-semibold">DEVICE</th>
                  <th className="py-2.5 pr-4 font-semibold">STATUS</th>
                  <th className="py-2.5 font-semibold">DETAILS</th>
                </tr>
              </thead>
              <tbody>
                {pageItems.map((emp) => (
                  <tr key={emp.id} className="border-b border-[#F1F5F9]">
                    <td className="py-3 pr-4 font-mono text-xs font-semibold text-[#0B1220]">
                      {emp.id}
                    </td>
                    <td className="py-3 pr-4">
                      <strong className="block text-sm font-semibold text-[#0B1220]">
                        {emp.name}
                      </strong>
                      <span className="font-mono text-xs text-[#526075]">
                        {emp.email}
                      </span>
                    </td>
                    <td className="py-3 pr-4 text-xs text-[#172238]">
                      {emp.department}
                    </td>
                    <td className="py-3 pr-4 font-mono text-xs text-[#526075]">
                      {emp.role}
                    </td>
                    <td className="py-3 pr-4 font-mono text-xs text-[#526075]">
                      {emp.device}
                    </td>
                    <td className="py-3 pr-4">
                      <span className="inline-block rounded-[2px] border border-[#E4E8EE] bg-[#F5F6F8] px-2 py-0.5 font-mono text-xs font-semibold text-[#0B1220]">
                        {emp.status}
                      </span>
                    </td>
                    <td className="py-3">
                      <button
                        type="button"
                        onClick={() => setSelectedEmployee(emp)}
                        className="min-h-[34px] rounded-[2px] border border-[#E4E8EE] px-3 py-1 font-mono text-xs font-semibold text-[#0B1220] hover:bg-[#F5F6F8] focus-visible:outline-2 focus-visible:outline-[#F58220]"
                      >
                        Inspect
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="mt-4 flex flex-wrap items-center justify-between gap-3 border-t border-[#E4E8EE] pt-4 text-xs text-[#526075]">
            <span className="font-mono">
              Showing {pageItems.length} of {filtered.length} demo records (Page{" "}
              {safePage} of {totalPages})
            </span>

            <div className="flex items-center gap-2">
              <button
                type="button"
                disabled={safePage <= 1}
                onClick={() => setPage((p) => Math.max(1, p - 1))}
                className="min-h-[36px] rounded-[2px] border border-[#E4E8EE] px-3 py-1.5 font-semibold text-[#0B1220] disabled:cursor-not-allowed disabled:opacity-50"
              >
                Previous
              </button>
              <button
                type="button"
                disabled={safePage >= totalPages}
                onClick={() => setPage((p) => Math.min(totalPages, p + 1))}
                className="min-h-[36px] rounded-[2px] border border-[#E4E8EE] px-3 py-1.5 font-semibold text-[#0B1220] disabled:cursor-not-allowed disabled:opacity-50"
              >
                Next
              </button>
            </div>
          </div>
        </div>
      )}

      {selectedEmployee && (
        <div
          className="fixed inset-0 z-50 flex justify-end bg-[#0B1220]/55"
          onClick={() => setSelectedEmployee(null)}
        >
          <aside
            role="dialog"
            aria-modal="true"
            aria-labelledby="drawer-emp-name"
            className="flex h-full w-full max-w-md flex-col justify-between bg-white p-6 shadow-xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="space-y-5">
              <div className="flex items-start justify-between gap-3 border-b border-[#E4E8EE] pb-4">
                <div>
                  <span className="font-mono text-xs font-semibold text-[#F58220]">
                    {selectedEmployee.id} · DEMO RECORD
                  </span>
                  <h2
                    id="drawer-emp-name"
                    className="mt-1 font-[family-name:var(--font-space-grotesk)] text-xl font-bold text-[#0B1220]"
                  >
                    {selectedEmployee.name}
                  </h2>
                  <p className="font-mono text-xs text-[#526075]">
                    {selectedEmployee.email}
                  </p>
                </div>

                <button
                  type="button"
                  onClick={() => setSelectedEmployee(null)}
                  aria-label="Close employee details"
                  className="inline-flex h-9 w-9 items-center justify-center rounded-[2px] border border-[#E4E8EE] text-[#0B1220] hover:bg-[#F5F6F8] focus-visible:outline-2 focus-visible:outline-[#F58220]"
                >
                  <X size={16} />
                </button>
              </div>

              <dl className="space-y-3 text-sm">
                <div className="flex justify-between border-b border-[#F1F5F9] pb-2">
                  <dt className="font-mono text-xs text-[#526075]">DEPARTMENT</dt>
                  <dd className="font-semibold text-[#0B1220]">
                    {selectedEmployee.department}
                  </dd>
                </div>
                <div className="flex justify-between border-b border-[#F1F5F9] pb-2">
                  <dt className="font-mono text-xs text-[#526075]">RBAC ROLE</dt>
                  <dd className="font-mono text-xs font-semibold text-[#0B1220]">
                    {selectedEmployee.role}
                  </dd>
                </div>
                <div className="flex justify-between border-b border-[#F1F5F9] pb-2">
                  <dt className="font-mono text-xs text-[#526075]">DEVICE</dt>
                  <dd className="font-mono text-xs font-semibold text-[#0B1220]">
                    {selectedEmployee.device}
                  </dd>
                </div>
                <div className="flex justify-between border-b border-[#F1F5F9] pb-2">
                  <dt className="font-mono text-xs text-[#526075]">MONITORING NOTICE</dt>
                  <dd className="font-mono text-xs font-semibold text-[#0F764A]">
                    Disclosed (Demo)
                  </dd>
                </div>
              </dl>
            </div>

            <button
              type="button"
              onClick={() => setSelectedEmployee(null)}
              className="min-h-[42px] w-full rounded-[2px] bg-[#0B1220] px-4 py-2 text-sm font-semibold text-white hover:bg-[#111D30] focus-visible:outline-2 focus-visible:outline-[#F58220]"
            >
              Close Drawer
            </button>
          </aside>
        </div>
      )}
    </div>
  );
}
