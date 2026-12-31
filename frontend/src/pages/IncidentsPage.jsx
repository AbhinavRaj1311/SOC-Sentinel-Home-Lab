import React, { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Flame, Plus, Search, X } from 'lucide-react';
import { incidentService } from '../services/incidentService';
import { SeverityBadge } from '../components/common/SeverityBadge';
import { Pagination } from '../components/common/Pagination';
import { LoadingSkeleton } from '../components/common/LoadingSkeleton';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../hooks/useToast';
import { extractApiErrorMessage, formatTimestamp } from '../utils/formatters';

export function IncidentsPage() {
  const navigate = useNavigate();
  const { showToast } = useToast();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [page, setPage] = useState(0);
  const [showCreate, setShowCreate] = useState(false);

  const [form, setForm] = useState({
    title: '',
    description: '',
    severity: 'HIGH',
    priority: 'P2_HIGH',
  });

  const loadIncidents = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = { page, size: 15, sortBy: 'updatedAt', sortDir: 'desc' };
      if (search.trim()) params.search = search.trim();
      if (status) params.status = status;
      setData(await incidentService.list(params));
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Failed to load incidents.'));
    } finally {
      setLoading(false);
    }
  }, [page, search, status]);

  useEffect(() => {
    loadIncidents();
  }, [loadIncidents]);

  async function handleCreate(e) {
    e.preventDefault();
    if (!form.title.trim() || !form.description.trim()) {
      showToast('Title and description are required.', 'error');
      return;
    }
    try {
      const created = await incidentService.create(form);
      showToast(`Incident ${created.incidentNumber} created.`, 'success');
      setShowCreate(false);
      setForm({ title: '', description: '', severity: 'HIGH', priority: 'P2_HIGH' });
      navigate(`/incidents/${created.id}`);
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-xl font-semibold tracking-tight text-soc-text">Incidents</h1>
          <p className="text-sm text-soc-muted">Track escalations, containment, investigation findings, and resolution.</p>
        </div>
        <button type="button" onClick={() => setShowCreate((v) => !v)} className="soc-btn-primary text-xs">
          {showCreate ? <X className="h-4 w-4" /> : <Plus className="h-4 w-4" />}
          {showCreate ? 'Cancel' : 'Create Incident'}
        </button>
      </div>

      {showCreate ? (
        <form onSubmit={handleCreate} className="soc-card space-y-3 p-4">
          <h2 className="text-sm font-semibold text-soc-text">New Security Incident</h2>
          <div className="grid gap-3 sm:grid-cols-2">
            <input
              placeholder="Incident title"
              value={form.title}
              onChange={(e) => setForm({ ...form, title: e.target.value })}
              className="soc-input sm:col-span-2"
            />
            <textarea
              rows={3}
              placeholder="Description, scope, and initial observations..."
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              className="soc-input sm:col-span-2"
            />
            <select value={form.severity} onChange={(e) => setForm({ ...form, severity: e.target.value })} className="soc-input">
              <option value="CRITICAL">CRITICAL</option>
              <option value="HIGH">HIGH</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="LOW">LOW</option>
            </select>
            <select value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })} className="soc-input">
              <option value="P1_CRITICAL">P1_CRITICAL</option>
              <option value="P2_HIGH">P2_HIGH</option>
              <option value="P3_MEDIUM">P3_MEDIUM</option>
              <option value="P4_LOW">P4_LOW</option>
            </select>
          </div>
          <div className="flex justify-end">
            <button type="submit" className="soc-btn-primary text-xs">Create Incident</button>
          </div>
        </form>
      ) : null}

      <div className="soc-card flex flex-wrap items-center gap-3 p-3.5">
        <div className="relative min-w-[220px] flex-1">
          <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-soc-dim" />
          <input
            type="text"
            placeholder="Search incident number, title, description..."
            value={search}
            onChange={(e) => {
              setPage(0);
              setSearch(e.target.value);
            }}
            className="soc-input pl-9"
          />
        </div>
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
          <option value="OPEN">OPEN</option>
          <option value="INVESTIGATING">INVESTIGATING</option>
          <option value="ESCALATED">ESCALATED</option>
          <option value="CONTAINED">CONTAINED</option>
          <option value="RESOLVED">RESOLVED</option>
          <option value="CLOSED">CLOSED</option>
        </select>
      </div>

      {error ? (
        <div role="alert" className="rounded-lg border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">
          {error}
        </div>
      ) : null}

      <div className="soc-card overflow-hidden">
        {loading ? (
          <LoadingSkeleton rows={5} />
        ) : !data?.content?.length ? (
          <div className="p-6">
            <EmptyState
              icon={Flame}
              title="No Incidents Recorded"
              description="Create an incident manually above or escalate a security alert from the Investigation Center."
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
                    <th className="px-4 py-3">Tier</th>
                    <th className="px-4 py-3">Analyst</th>
                    <th className="px-4 py-3">Updated</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-soc-border">
                  {data.content.map((inc) => (
                    <tr key={inc.id} className="hover:bg-soc-elevated/40">
                      <td className="px-4 py-3 font-mono text-xs text-soc-accent">
                        <Link to={`/incidents/${inc.id}`} className="hover:underline">{inc.incidentNumber}</Link>
                      </td>
                      <td className="px-4 py-3 font-medium text-soc-text">{inc.title}</td>
                      <td className="px-4 py-3"><SeverityBadge severity={inc.severity} /></td>
                      <td className="px-4 py-3">
                        <span className="rounded border border-soc-border bg-soc-surface px-2 py-0.5 font-mono text-[11px]">
                          {inc.status}
                        </span>
                      </td>
                      <td className="px-4 py-3 font-mono text-xs text-soc-muted">{inc.escalatedToTier || 'L1'}</td>
                      <td className="px-4 py-3 text-xs text-soc-muted">{inc.assignedAnalystName || 'Unassigned'}</td>
                      <td className="px-4 py-3 font-mono text-xs text-soc-dim">{formatTimestamp(inc.updatedAt)}</td>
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
