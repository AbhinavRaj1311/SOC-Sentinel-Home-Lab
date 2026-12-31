import React, { useCallback, useEffect, useState } from 'react';
import { Download, FileText, Search } from 'lucide-react';
import { reportService } from '../services/reportService';
import { SeverityBadge } from '../components/common/SeverityBadge';
import { Pagination } from '../components/common/Pagination';
import { LoadingSkeleton } from '../components/common/LoadingSkeleton';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../hooks/useToast';
import { extractApiErrorMessage, formatTimestamp } from '../utils/formatters';

export function ReportsPage() {
  const { showToast } = useToast();
  const [data, setData] = useState(null);
  const [selected, setSelected] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [exportingId, setExportingId] = useState(null);

  const loadReports = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = { page, size: 15 };
      if (search.trim()) params.search = search.trim();
      setData(await reportService.list(params));
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Failed to fetch incident reports.'));
    } finally {
      setLoading(false);
    }
  }, [page, search]);

  useEffect(() => {
    loadReports();
  }, [loadReports]);

  async function handlePreview(id) {
    try {
      setSelected(await reportService.getById(id));
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  async function handleExport(id, incidentNumber) {
    setExportingId(id);
    try {
      await reportService.downloadPdf(id, incidentNumber);
      showToast(`Exported ${incidentNumber} report PDF.`, 'success');
    } catch (err) {
      showToast(extractApiErrorMessage(err, 'PDF export failed.'), 'error');
    } finally {
      setExportingId(null);
    }
  }

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-semibold tracking-tight text-soc-text">Incident Reports</h1>
        <p className="text-sm text-soc-muted">
          Review historical incident findings, evidence references, and export executive-ready PDF reports.
        </p>
      </div>

      <div className="soc-card flex items-center gap-3 p-3.5">
        <div className="relative flex-1">
          <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-soc-dim" />
          <input
            type="text"
            placeholder="Search incident number or title..."
            value={search}
            onChange={(e) => { setPage(0); setSearch(e.target.value); }}
            className="soc-input pl-9"
          />
        </div>
      </div>

      {error ? (
        <div role="alert" className="rounded-lg border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">{error}</div>
      ) : null}

      <div className="grid gap-4 lg:grid-cols-3">
        <div className="soc-card overflow-hidden lg:col-span-2">
          {loading ? (
            <LoadingSkeleton rows={5} />
          ) : !data?.content?.length ? (
            <div className="p-6">
              <EmptyState
                icon={FileText}
                title="No Incident Reports Available"
                description="Reports are generated directly from recorded incidents. Create or investigate an incident to preview and export its PDF report."
              />
            </div>
          ) : (
            <>
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead className="border-b border-soc-border bg-soc-surface text-[11px] uppercase tracking-wider text-soc-dim">
                    <tr>
                      <th className="px-4 py-3">Incident #</th>
                      <th className="px-4 py-3">Title</th>
                      <th className="px-4 py-3">Severity</th>
                      <th className="px-4 py-3">Status</th>
                      <th className="px-4 py-3 text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-soc-border">
                    {data.content.map((rep) => (
                      <tr key={rep.id} className="hover:bg-soc-elevated/40">
                        <td className="px-4 py-3 font-mono text-xs text-soc-accent">{rep.incidentNumber}</td>
                        <td className="px-4 py-3">
                          <p className="font-medium text-soc-text">{rep.title}</p>
                          <p className="font-mono text-[11px] text-soc-dim">{formatTimestamp(rep.detectedAt)}</p>
                        </td>
                        <td className="px-4 py-3"><SeverityBadge severity={rep.severity} /></td>
                        <td className="px-4 py-3 font-mono text-xs text-soc-muted">{rep.status}</td>
                        <td className="px-4 py-3 text-right">
                          <div className="inline-flex items-center gap-2">
                            <button
                              type="button"
                              onClick={() => handlePreview(rep.id)}
                              className="text-xs font-medium text-soc-accent hover:underline"
                            >
                              Preview
                            </button>
                            <button
                              type="button"
                              onClick={() => handleExport(rep.id, rep.incidentNumber)}
                              disabled={exportingId === rep.id}
                              className="soc-btn-secondary px-2.5 py-1 text-xs"
                            >
                              <Download className="h-3.5 w-3.5" />
                              {exportingId === rep.id ? 'Exporting...' : 'PDF'}
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onPageChange={setPage} />
            </>
          )}
        </div>

        <div className="soc-card p-4">
          <h2 className="mb-3 text-sm font-semibold text-soc-text">Report Preview</h2>
          {!selected ? (
            <p className="text-xs text-soc-dim">Select any incident report on the left to inspect its structured details.</p>
          ) : (
            <div className="space-y-3 text-xs">
              <div className="flex items-center justify-between">
                <span className="font-mono font-semibold text-soc-accent">{selected.incidentNumber}</span>
                <SeverityBadge severity={selected.severity} />
              </div>
              <p className="text-sm font-medium text-soc-text">{selected.title}</p>
              <dl className="space-y-1.5 border-y border-soc-border py-2.5">
                <div className="flex justify-between"><dt className="text-soc-dim">Endpoint</dt><dd className="font-mono text-soc-text">{selected.affectedEndpoint}</dd></div>
                <div className="flex justify-between"><dt className="text-soc-dim">Source</dt><dd className="text-soc-text">{selected.detectionSources}</dd></div>
                <div className="flex justify-between"><dt className="text-soc-dim">Analyst</dt><dd className="text-soc-text">{selected.assignedAnalystName}</dd></div>
                <div className="flex justify-between"><dt className="text-soc-dim">Related Alerts</dt><dd className="font-mono text-soc-text">{selected.relatedAlertCount}</dd></div>
              </dl>
              <div>
                <p className="font-semibold text-soc-dim">Findings</p>
                <p className="mt-1 text-soc-muted">{selected.investigationFindings || 'No findings recorded yet.'}</p>
              </div>
              <div>
                <p className="font-semibold text-soc-dim">Resolution</p>
                <p className="mt-1 text-soc-muted">{selected.resolutionSummary || 'Not yet resolved.'}</p>
              </div>
              <button
                type="button"
                onClick={() => handleExport(selected.id, selected.incidentNumber)}
                className="soc-btn-primary w-full text-xs"
              >
                <Download className="h-3.5 w-3.5" /> Export PDF Report
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
