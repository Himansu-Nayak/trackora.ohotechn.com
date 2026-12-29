"use client";

import { useEffect, useState } from "react";
import { FileText, RefreshCw, ShieldAlert } from "lucide-react";
import { ApiClientError, type DocumentRecordDto, listDocuments } from "@/lib/api";

export function DocumentsClient() {
  const [docs, setDocs] = useState<DocumentRecordDto[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  async function reload() {
    setError(null);
    try {
      const rows = await listDocuments();
      setDocs(rows);
    } catch (err) {
      setError(
        err instanceof ApiClientError
          ? err.message
          : "Sign in to access your organisation document library."
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    let active = true;
    listDocuments()
      .then((rows) => {
        if (active) setDocs(rows);
      })
      .catch((err) => {
        if (active) {
          setError(
            err instanceof ApiClientError
              ? err.message
              : "Sign in to access your organisation document library."
          );
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2">
            <FileText size={20} className="text-[#268FE0]" aria-hidden="true" />
            <h1 className="font-[family-name:var(--font-space-grotesk)] text-2xl font-bold text-[#0B1220]">
              Document Library
            </h1>
          </div>
          <p className="mt-1 text-sm text-[#526075]">
            Tenant-isolated document storage with magic-byte validation and
            malware scan status tracking.
          </p>
        </div>
        <button
          type="button"
          onClick={reload}
          className="inline-flex items-center gap-2 rounded border border-[#E4E8EE] bg-white px-4 py-2 text-xs font-semibold text-[#0B1220] hover:bg-[#F5F6F8]"
        >
          <RefreshCw size={14} aria-hidden="true" />
          <span>Refresh</span>
        </button>
      </div>

      <div className="flex items-start gap-3 rounded border border-[#FDE68A] bg-[#FFFBEB] p-4 text-xs text-[#92400E]">
        <ShieldAlert size={16} className="mt-0.5 shrink-0" aria-hidden="true" />
        <span>
          <strong>Malware Scanner Status:</strong> Uploads validate extensions,
          file size (max 10 MB), and binary signatures, and are held in{" "}
          <code>PENDING_SCAN</code> until a live ClamAV daemon is connected.
        </span>
      </div>

      {error && (
        <div role="alert" className="rounded border border-[#FECACA] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]">
          {error}
        </div>
      )}

      <section className="rounded border border-[#E4E8EE] bg-white p-5">
        <h2 className="mb-4 font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          Organisation Documents ({docs.length})
        </h2>
        {loading ? (
          <p className="text-sm text-[#526075]">Loading documents...</p>
        ) : docs.length === 0 ? (
          <p className="text-sm text-[#526075]">No documents uploaded yet.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-[#E4E8EE] font-mono text-xs text-[#526075]">
                  <th className="py-2 pr-4">Filename</th>
                  <th className="py-2 pr-4">Category</th>
                  <th className="py-2 pr-4">Size</th>
                  <th className="py-2 pr-4">Scan Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#E4E8EE]">
                {docs.map((doc) => (
                  <tr key={doc.id}>
                    <td className="py-2.5 pr-4 font-semibold text-[#0B1220]">{doc.originalFilename}</td>
                    <td className="py-2.5 pr-4 font-mono text-xs">{doc.category}</td>
                    <td className="py-2.5 pr-4 font-mono text-xs">{Math.round(doc.sizeBytes / 1024)} KB</td>
                    <td className="py-2.5 pr-4">
                      <span className="rounded bg-[#FFFBEB] px-2 py-0.5 font-mono text-xs font-semibold text-[#92400E]">
                        {doc.scanStatus}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
