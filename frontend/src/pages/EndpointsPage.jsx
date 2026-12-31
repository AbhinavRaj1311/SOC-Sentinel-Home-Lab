import React, { useCallback, useEffect, useState } from 'react';
import { Server, Search } from 'lucide-react';
import { socResourceService } from '../services/socResourceService';
import { StatusPill } from '../components/common/StatusPill';
import { Pagination } from '../components/common/Pagination';
import { LoadingSkeleton } from '../components/common/LoadingSkeleton';
import { EmptyState } from '../components/common/EmptyState';
import { extractApiErrorMessage, formatTimestamp } from '../utils/formatters';

export function EndpointsPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [page, setPage] = useState(0);

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = { page, size: 15 };
      if (search.trim()) params.search = search.trim();
      if (status) params.status = status;
      setData(await socResourceService.listEndpoints(params));
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Failed to fetch endpoints.'));
    } finally {
      setLoading(false);
    }
  }, [page, search, status]);

  useEffect(() => {
    load();
  }, [load]);

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-semibold tracking-tight text-soc-text">Endpoints</h1>
        <p className="text-sm text-soc-muted">Monitored Windows and Linux hosts synchronized from Wazuh agents.</p>
      </div>

      <div className="soc-card flex flex-wrap gap-3 p-3.5">
        <div className="relative min-w-[220px] flex-1">
          <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-soc-dim" />
          <input
            type="text"
            placeholder="Search hostname, agent ID, IP, OS..."
            value={search}
            onChange={(e) => { setPage(0); setSearch(e.target.value); }}
            className="soc-input pl-9"
          />
        </div>
        <select value={status} onChange={(e) => { setPage(0); setStatus(e.target.value); }} className="soc-input w-auto">
          <option value="">All Statuses</option>
          <option value="ACTIVE">ACTIVE</option>
          <option value="DISCONNECTED">DISCONNECTED</option>
          <option value="NEVER_CONNECTED">NEVER_CONNECTED</option>
          <option value="UNKNOWN">UNKNOWN</option>
        </select>
      </div>

      {error ? (
        <div role="alert" className="rounded-lg border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">{error}</div>
      ) : null}

      <div className="soc-card overflow-hidden">
        {loading ? (
          <LoadingSkeleton rows={5} />
        ) : !data?.content?.length ? (
          <div className="p-6">
            <EmptyState
              icon={Server}
              title="No Endpoints Registered"
              description="Once Wazuh Manager is enabled and agents enroll, real Windows and Linux host status will populate here automatically."
            />
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead className="border-b border-soc-border bg-soc-surface text-[11px] uppercase tracking-wider text-soc-dim">
                  <tr>
                    <th className="px-4 py-3">Agent ID</th>
                    <th className="px-4 py-3">Hostname</th>
                    <th className="px-4 py-3">Operating System</th>
                    <th className="px-4 py-3">IP Address</th>
                    <th className="px-4 py-3">Status</th>
                    <th className="px-4 py-3">Alerts</th>
                    <th className="px-4 py-3">Last Seen</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-soc-border">
                  {data.content.map((ep) => (
                    <tr key={ep.id} className="hover:bg-soc-elevated/40">
                      <td className="px-4 py-3 font-mono text-xs text-soc-accent">{ep.agentId}</td>
                      <td className="px-4 py-3 font-medium text-soc-text">{ep.hostname}</td>
                      <td className="px-4 py-3 text-xs text-soc-muted">{ep.operatingSystem || '—'}</td>
                      <td className="px-4 py-3 font-mono text-xs text-soc-muted">{ep.ipAddress || '—'}</td>
                      <td className="px-4 py-3"><StatusPill status={ep.status} /></td>
                      <td className="px-4 py-3 font-mono text-xs text-soc-text">{ep.alertCount}</td>
                      <td className="px-4 py-3 font-mono text-xs text-soc-dim">{formatTimestamp(ep.lastKeepAlive)}</td>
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
