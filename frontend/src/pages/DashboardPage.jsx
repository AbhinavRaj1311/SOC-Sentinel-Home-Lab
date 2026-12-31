import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import {
  AlertTriangle,
  Flame,
  RefreshCw,
  Server,
  ShieldAlert,
  WifiOff,
} from 'lucide-react';
import { dashboardService } from '../services/dashboardService';
import { StatusPill } from '../components/common/StatusPill';
import { SeverityBadge } from '../components/common/SeverityBadge';
import { LoadingSkeleton } from '../components/common/LoadingSkeleton';
import { extractApiErrorMessage, formatTimestamp } from '../utils/formatters';

const SEVERITY_COLORS = {
  CRITICAL: '#EF4444',
  HIGH: '#F97316',
  MEDIUM: '#EAB308',
  LOW: '#22C55E',
  INFO: '#64748B',
};

function MetricCard({ label, value, accent = 'text-soc-text', icon: Icon }) {
  return (
    <div className="soc-card p-4">
      <div className="flex items-center justify-between">
        <span className="text-[11px] font-medium uppercase tracking-wider text-soc-dim">{label}</span>
        {Icon ? <Icon className="h-4 w-4 text-soc-accent" /> : null}
      </div>
      <p className={`mt-2 font-mono text-2xl font-semibold ${accent}`}>{value ?? 0}</p>
    </div>
  );
}

export function DashboardPage() {
  const [summary, setSummary] = useState(null);
  const [breakdown, setBreakdown] = useState(null);
  const [trends, setTrends] = useState([]);
  const [activity, setActivity] = useState(null);
  const [days, setDays] = useState(7);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadDashboard = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [sumRes, brkRes, trendRes, actRes] = await Promise.all([
        dashboardService.getSummary(),
        dashboardService.getBreakdown(),
        dashboardService.getTrends(days),
        dashboardService.getRecentActivity(),
      ]);
      setSummary(sumRes);
      setBreakdown(brkRes);
      setTrends(trendRes || []);
      setActivity(actRes);
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Failed to load SOC dashboard metrics.'));
    } finally {
      setLoading(false);
    }
  }, [days]);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  const severityData = breakdown?.bySeverity
    ? Object.entries(breakdown.bySeverity).map(([name, count]) => ({ name, count }))
    : [];

  const incidentStatusData = breakdown?.incidentsByStatus
    ? Object.entries(breakdown.incidentsByStatus).map(([name, count]) => ({ name, count }))
    : [];

  return (
    <div className="space-y-6">
      <div className="flex flex-col justify-between gap-3 sm:flex-row sm:items-center">
        <div>
          <h1 className="text-xl font-semibold tracking-tight text-soc-text">SOC Dashboard</h1>
          <p className="text-sm text-soc-muted">
            Live metrics aggregated from MySQL and connected security telemetry sources.
          </p>
        </div>
        <div className="flex items-center gap-2">
          <select
            value={days}
            onChange={(e) => setDays(Number(e.target.value))}
            className="soc-input w-auto py-1.5 text-xs"
            aria-label="Trend time range"
          >
            <option value={7}>Last 7 days</option>
            <option value={14}>Last 14 days</option>
            <option value={30}>Last 30 days</option>
          </select>
          <button
            type="button"
            onClick={loadDashboard}
            className="soc-btn-secondary py-1.5 text-xs"
            disabled={loading}
          >
            <RefreshCw className={`h-3.5 w-3.5 ${loading ? 'animate-spin' : ''}`} />
            Refresh
          </button>
        </div>
      </div>

      {error ? (
        <div role="alert" className="rounded-lg border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">
          {error}
        </div>
      ) : null}

      {summary && summary.wazuhStatus !== 'CONNECTED' ? (
        <div className="flex items-center gap-3 rounded-lg border border-slate-700 bg-soc-surface px-4 py-2.5 text-xs text-soc-muted">
          <WifiOff className="h-4 w-4 shrink-0 text-amber-400" />
          <span>
            Wazuh SIEM is currently <StatusPill status={summary.wazuhStatus} /> — metrics reflect only
            records persisted in MySQL. No fake Wazuh events are generated.
          </span>
        </div>
      ) : null}

      {loading && !summary ? (
        <div className="soc-card"><LoadingSkeleton rows={6} /></div>
      ) : (
        <>
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4 xl:grid-cols-6">
            <MetricCard label="Total Alerts" value={summary?.totalAlerts} icon={ShieldAlert} />
            <MetricCard label="Critical Alerts" value={summary?.criticalAlerts} accent="text-red-400" icon={AlertTriangle} />
            <MetricCard label="High Alerts" value={summary?.highAlerts} accent="text-orange-400" />
            <MetricCard label="Open Incidents" value={summary?.openIncidents} accent="text-sky-400" icon={Flame} />
            <MetricCard label="Escalated Incidents" value={summary?.escalatedIncidents} accent="text-amber-400" />
            <MetricCard label="Active Endpoints" value={summary?.activeEndpoints} accent="text-emerald-400" icon={Server} />
          </div>

          <div className="grid gap-4 lg:grid-cols-2">
            <div className="soc-card p-4">
              <h2 className="mb-4 text-sm font-semibold text-soc-text">Alerts Over Time</h2>
              <div className="h-64">
                <ResponsiveContainer width="100%" height="100%">
                  <LineChart data={trends}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#1E293B" />
                    <XAxis dataKey="date" stroke="#64748B" tick={{ fontSize: 11 }} />
                    <YAxis allowDecimals={false} stroke="#64748B" tick={{ fontSize: 11 }} />
                    <Tooltip
                      contentStyle={{ backgroundColor: '#0F172A', border: '1px solid #1E293B', borderRadius: 6 }}
                    />
                    <Line type="monotone" dataKey="total" name="Total" stroke="#0EA5E9" strokeWidth={2} dot={false} />
                    <Line type="monotone" dataKey="critical" name="Critical" stroke="#EF4444" strokeWidth={2} dot={false} />
                    <Line type="monotone" dataKey="high" name="High" stroke="#F97316" strokeWidth={2} dot={false} />
                  </LineChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="soc-card p-4">
              <h2 className="mb-4 text-sm font-semibold text-soc-text">Security Alerts by Severity</h2>
              <div className="h-64">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={severityData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#1E293B" />
                    <XAxis dataKey="name" stroke="#64748B" tick={{ fontSize: 11 }} />
                    <YAxis allowDecimals={false} stroke="#64748B" tick={{ fontSize: 11 }} />
                    <Tooltip
                      contentStyle={{ backgroundColor: '#0F172A', border: '1px solid #1E293B', borderRadius: 6 }}
                    />
                    <Bar dataKey="count" radius={[4, 4, 0, 0]}>
                      {severityData.map((entry) => (
                        <Cell key={entry.name} fill={SEVERITY_COLORS[entry.name] || '#64748B'} />
                      ))}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="soc-card p-4">
              <h2 className="mb-4 text-sm font-semibold text-soc-text">Incidents by Status</h2>
              <div className="h-60">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={incidentStatusData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#1E293B" />
                    <XAxis dataKey="name" stroke="#64748B" tick={{ fontSize: 10 }} />
                    <YAxis allowDecimals={false} stroke="#64748B" tick={{ fontSize: 11 }} />
                    <Tooltip
                      contentStyle={{ backgroundColor: '#0F172A', border: '1px solid #1E293B', borderRadius: 6 }}
                    />
                    <Bar dataKey="count" fill="#38BDF8" radius={[4, 4, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="soc-card p-4">
              <h2 className="mb-3 text-sm font-semibold text-soc-text">Top Affected Endpoints &amp; Categories</h2>
              <div className="grid gap-4 sm:grid-cols-2">
                <div>
                  <p className="mb-2 text-xs uppercase tracking-wider text-soc-dim">Endpoints</p>
                  {breakdown?.topEndpoints?.length ? (
                    <ul className="space-y-1.5 text-sm">
                      {breakdown.topEndpoints.map((item) => (
                        <li key={item.label} className="flex items-center justify-between rounded bg-soc-surface px-2.5 py-1.5">
                          <span className="truncate font-mono text-xs text-soc-text">{item.label}</span>
                          <span className="font-mono text-xs text-soc-accent">{item.count}</span>
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <p className="text-xs text-soc-dim">No alerts recorded yet.</p>
                  )}
                </div>
                <div>
                  <p className="mb-2 text-xs uppercase tracking-wider text-soc-dim">Categories</p>
                  {breakdown?.topCategories?.length ? (
                    <ul className="space-y-1.5 text-sm">
                      {breakdown.topCategories.map((item) => (
                        <li key={item.label} className="flex items-center justify-between rounded bg-soc-surface px-2.5 py-1.5">
                          <span className="truncate text-xs text-soc-text">{item.label}</span>
                          <span className="font-mono text-xs text-soc-accent">{item.count}</span>
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <p className="text-xs text-soc-dim">No categories recorded yet.</p>
                  )}
                </div>
              </div>
            </div>
          </div>

          <div className="grid gap-4 xl:grid-cols-2">
            <div className="soc-card overflow-hidden">
              <div className="flex items-center justify-between border-b border-soc-border px-4 py-3">
                <h2 className="text-sm font-semibold text-soc-text">Recent Security Alerts</h2>
                <Link to="/alerts" className="text-xs text-soc-accent hover:underline">View all</Link>
              </div>
              {activity?.recentAlerts?.length ? (
                <div className="divide-y divide-soc-border">
                  {activity.recentAlerts.map((a) => (
                    <Link
                      key={a.id}
                      to={`/investigations/${a.id}`}
                      className="flex items-center justify-between gap-3 px-4 py-2.5 text-sm hover:bg-soc-elevated/50"
                    >
                      <div className="min-w-0">
                        <p className="truncate font-medium text-soc-text">{a.title}</p>
                        <p className="truncate font-mono text-[11px] text-soc-dim">
                          {a.affectedHost || 'Unknown host'} · {formatTimestamp(a.detectedAt)}
                        </p>
                      </div>
                      <SeverityBadge severity={a.severity} />
                    </Link>
                  ))}
                </div>
              ) : (
                <p className="px-4 py-8 text-center text-xs text-soc-dim">
                  No security alerts ingested yet.
                </p>
              )}
            </div>

            <div className="soc-card overflow-hidden">
              <div className="flex items-center justify-between border-b border-soc-border px-4 py-3">
                <h2 className="text-sm font-semibold text-soc-text">Recent Analyst Actions</h2>
              </div>
              {activity?.recentAnalystActions?.length ? (
                <div className="divide-y divide-soc-border">
                  {activity.recentAnalystActions.map((log) => (
                    <div key={log.id} className="flex items-center justify-between gap-3 px-4 py-2.5 text-xs">
                      <div className="min-w-0">
                        <span className="font-mono text-soc-accent">{log.action}</span>
                        <span className="text-soc-muted"> by {log.actorUsername}</span>
                        <p className="text-[11px] text-soc-dim">{log.targetResource} {log.targetId ? `#${log.targetId}` : ''}</p>
                      </div>
                      <span className="shrink-0 font-mono text-[11px] text-soc-dim">
                        {formatTimestamp(log.createdAt)}
                      </span>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="px-4 py-8 text-center text-xs text-soc-dim">No audit activity yet.</p>
              )}
            </div>
          </div>
        </>
      )}
    </div>
  );
}
