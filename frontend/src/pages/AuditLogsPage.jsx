import React, { useCallback, useEffect, useState } from 'react';
import { ScrollText, Search } from 'lucide-react';
import { socResourceService } from '../services/socResourceService';
import { Pagination } from '../components/common/Pagination';
import { LoadingSkeleton } from '../components/common/LoadingSkeleton';
import { EmptyState } from '../components/common/EmptyState';
import { extractApiErrorMessage, formatTimestamp } from '../utils/formatters';

export function AuditLogsPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [actor, setActor] = useState('');
  const [action, setAction] = useState('');
  const [result, setResult] = useState('');
  const [page, setPage] = useState(0);

  const loadLogs = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = { page, size: 20 };
      if (actor.trim()) params.actor = actor.trim();
      if (action.trim()) params.action = action.trim();
      if (result) params.result = result;
      setData(await socResourceService.listAuditLogs(params));
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Failed to fetch audit logs.'));
    } finally {
      setLoading(false);
    }
  }, [page, actor, action, result]);

  useEffect(() => {
    loadLogs();
  }, [loadLogs]);

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-semibold tracking-tight text-soc-text">Audit Logs</h1>
        <p className="text-sm text-soc-muted">Immutable security trail of authentication, RBAC, alert, and incident operations.</p>
      </div>

      <div className="soc-card flex flex-wrap gap-3 p-3.5">
        <div className="relative min-w-[180px] flex-1">
          <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-soc-dim" />
          <input
            placeholder="Filter by actor username..."
            value={actor}
            onChange={(e) => { setPage(0); setActor(e.target.value); }}
            className="soc-input pl-9"
          />
        </div>
        <input
          placeholder="Filter by action (e.g. LOGIN_FAILURE)..."
          value={action}
          onChange={(e) => { setPage(0); setAction(e.target.value); }}
          className="soc-input w-64"
        />
        <select value={result} onChange={(e) => { setPage(0); setResult(e.target.value); }} className="soc-input w-auto">
          <option value="">All Results</option>
          <option value="SUCCESS">SUCCESS</option>
          <option value="FAILURE">FAILURE</option>
          <option value="DENIED">DENIED</option>
        </select>
      </div>

      {error ? (
        <div role="alert" className="rounded-lg border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">{error}</div>
      ) : null}

      <div className="soc-card overflow-hidden">
        {loading ? (
          <LoadingSkeleton rows={6} />
        ) : !data?.content?.length ? (
          <div className="p-6">
            <EmptyState icon={ScrollText} title="No Matching Audit Events" description="No audit records match the active filter criteria." />
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead className="border-b border-soc-border bg-soc-surface text-[11px] uppercase tracking-wider text-soc-dim">
                  <tr>
                    <th className="px-4 py-3">Timestamp</th>
                    <th className="px-4 py-3">Actor</th>
                    <th className="px-4 py-3">Action</th>
                    <th className="px-4 py-3">Target</th>
                    <th className="px-4 py-3">Result</th>
                    <th className="px-4 py-3">IP</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-soc-border">
                  {data.content.map((log) => (
                    <tr key={log.id} className="hover:bg-soc-elevated/40">
                      <td className="px-4 py-2.5 font-mono text-soc-dim">{formatTimestamp(log.createdAt)}</td>
                      <td className="px-4 py-2.5 font-medium text-soc-text">{log.actorUsername}</td>
                      <td className="px-4 py-2.5 font-mono text-soc-accent">{log.action}</td>
                      <td className="px-4 py-2.5 font-mono text-soc-muted">
                        {log.targetResource}{log.targetId ? ` #${log.targetId}` : ''}
                      </td>
                      <td className="px-4 py-2.5">
                        <span className={`font-mono font-semibold ${log.result === 'SUCCESS' ? 'text-emerald-400' : 'text-red-400'}`}>
                          {log.result}
                        </span>
                      </td>
                      <td className="px-4 py-2.5 font-mono text-soc-dim">{log.ipAddress || '—'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onPageChange={setPage} />
          </>
        )}
      </div>
    </div>
  );
}
