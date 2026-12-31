import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Search, ShieldAlert } from 'lucide-react';
import { alertService } from '../services/alertService';
import { SeverityBadge } from '../components/common/SeverityBadge';
import { Pagination } from '../components/common/Pagination';
import { LoadingSkeleton } from '../components/common/LoadingSkeleton';
import { EmptyState } from '../components/common/EmptyState';
import { extractApiErrorMessage, formatTimestamp } from '../utils/formatters';

export function AlertsPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [severity, setSeverity] = useState('');
  const [status, setStatus] = useState('');
  const [page, setPage] = useState(0);

  const loadAlerts = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = { page, size: 15, sortBy: 'detectedAt', sortDir: 'desc' };
      if (search.trim()) params.search = search.trim();
      if (severity) params.severity = severity;
      if (status) params.status = status;
      const result = await alertService.list(params);
      setData(result);
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Failed to fetch security alerts.'));
    } finally {
      setLoading(false);
    }
  }, [page, search, severity, status]);

  useEffect(() => {
    loadAlerts();
  }, [loadAlerts]);

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-semibold tracking-tight text-soc-text">Security Alerts</h1>
        <p className="text-sm text-soc-muted">
          Filter, search, and open alerts in the SOC L1 Investigation Center.
        </p>
      </div>

      <div className="soc-card flex flex-wrap items-center gap-3 p-3.5">
        <div className="relative min-w-[220px] flex-1">
          <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-soc-dim" />
          <input
            type="text"
            placeholder="Search title, rule ID, IP, host, user..."
            value={search}
            onChange={(e) => {
              setPage(0);
              setSearch(e.target.value);
            }}
            className="soc-input pl-9"
          />
        </div>

        <select
          value={severity}
          onChange={(e) => {
            setPage(0);
            setSeverity(e.target.value);
          }}
          className="soc-input w-auto"
          aria-label="Filter by severity"
        >
          <option value="">All Severities</option>
          <option value="CRITICAL">CRITICAL</option>
          <option value="HIGH">HIGH</option>
          <option value="MEDIUM">MEDIUM</option>
          <option value="LOW">LOW</option>
          <option value="INFO">INFO</option>
        </select>

        <select
          value={status}
          onChange={(e) => {
            setPage(0);
            setStatus(e.target.value);
          }}
          className="soc-input w-auto"
          aria-label="Filter by status"
        >
          <option value="">All Statuses</option>
          <option value="NEW">NEW</option>
          <option value="IN_PROGRESS">IN_PROGRESS</option>
          <option value="INVESTIGATING">INVESTIGATING</option>
          <option value="ESCALATED">ESCALATED</option>
          <option value="RESOLVED">RESOLVED</option>
          <option value="FALSE_POSITIVE">FALSE_POSITIVE</option>
        </select>
      </div>

      {error ? (
        <div role="alert" className="rounded-lg border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">
          {error}
        </div>
      ) : null}

      <div className="soc-card overflow-hidden">
        {loading ? (
          <LoadingSkeleton rows={6} />
        ) : !data?.content?.length ? (
          <div className="p-6">
            <EmptyState
              icon={ShieldAlert}
              title="No Security Alerts Found"
              description="No alerts match the current filters or none have been ingested yet. When Wazuh is activated later, real alerts will appear here automatically."
            />
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead className="border-b border-soc-border bg-soc-surface text-[11px] uppercase tracking-wider text-soc-dim">
                  <tr>
                    <th className="px-4 py-3">Severity</th>
                    <th className="px-4 py-3">Alert / Rule</th>
                    <th className="px-4 py-3">Endpoint</th>
                    <th className="px-4 py-3">Source IP</th>
                    <th className="px-4 py-3">Status</th>
                    <th className="px-4 py-3">Analyst</th>
                    <th className="px-4 py-3">Detected</th>
                    <th className="px-4 py-3 text-right">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-soc-border">
                  {data.content.map((alert) => (
                    <tr key={alert.id} className="hover:bg-soc-elevated/40">
                      <td className="px-4 py-3"><SeverityBadge severity={alert.severity} /></td>
                      <td className="px-4 py-3">
                        <p className="font-medium text-soc-text">{alert.title}</p>
                        <p className="font-mono text-[11px] text-soc-dim">
                          Rule {alert.ruleId || '—'} · {alert.detectionSource}
                        </p>
                      </td>
                      <td className="px-4 py-3 font-mono text-xs text-soc-muted">{alert.affectedHost || '—'}</td>
                      <td className="px-4 py-3 font-mono text-xs text-soc-muted">{alert.sourceIp || '—'}</td>
                      <td className="px-4 py-3">
                        <span className="rounded border border-soc-border bg-soc-surface px-2 py-0.5 font-mono text-[11px] text-soc-text">
                          {alert.status}
                        </span>
                      </td>
                      <td className="px-4 py-3 text-xs text-soc-muted">{alert.assignedAnalystName || 'Unassigned'}</td>
                      <td className="px-4 py-3 font-mono text-xs text-soc-dim">{formatTimestamp(alert.detectedAt)}</td>
                      <td className="px-4 py-3 text-right">
                        <Link
                          to={`/investigations/${alert.id}`}
                          className="text-xs font-medium text-soc-accent hover:underline"
                        >
                          Investigate
                        </Link>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination
              page={data.page}
              totalPages={data.totalPages}
              totalElements={data.totalElements}
              onPageChange={setPage}
            />
          </>
        )}
      </div>
    </div>
  );
}
