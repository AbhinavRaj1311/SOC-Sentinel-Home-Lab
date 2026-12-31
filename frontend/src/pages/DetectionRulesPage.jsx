import React, { useCallback, useEffect, useState } from 'react';
import { socResourceService } from '../services/socResourceService';
import { SeverityBadge } from '../components/common/SeverityBadge';
import { LoadingSkeleton } from '../components/common/LoadingSkeleton';
import { useAuth } from '../hooks/useAuth';
import { useToast } from '../hooks/useToast';
import { ROLES } from '../constants/roles';
import { extractApiErrorMessage } from '../utils/formatters';

export function DetectionRulesPage() {
  const { hasRole } = useAuth();
  const { showToast } = useToast();
  const isAdmin = hasRole([ROLES.SUPER_ADMIN]);

  const [rules, setRules] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadRules = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      setRules(await socResourceService.listRules());
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Failed to load detection rules.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadRules();
  }, [loadRules]);

  async function toggleEnabled(rule) {
    try {
      const updated = await socResourceService.updateRule(rule.id, { enabled: !rule.enabled });
      setRules((prev) => prev.map((r) => (r.id === updated.id ? updated : r)));
      showToast(`Rule ${rule.ruleId} ${updated.enabled ? 'enabled' : 'disabled'} in catalog.`, 'success');
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-semibold tracking-tight text-soc-text">Detection Rules Catalog</h1>
        <p className="text-sm text-soc-muted">
          Application-level documentation for Scenarios 1–8 (matches <code>wazuh/detection-rules/local_rules.xml</code>). Live Wazuh server configs are not altered from the UI.
        </p>
      </div>

      {error ? (
        <div role="alert" className="rounded-lg border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">{error}</div>
      ) : null}

      <div className="soc-card overflow-hidden">
        {loading ? (
          <LoadingSkeleton rows={6} />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-soc-border bg-soc-surface text-[11px] uppercase tracking-wider text-soc-dim">
                <tr>
                  <th className="px-4 py-3">Rule ID</th>
                  <th className="px-4 py-3">Rule &amp; Description</th>
                  <th className="px-4 py-3">Severity</th>
                  <th className="px-4 py-3">Category / Source</th>
                  <th className="px-4 py-3">MITRE</th>
                  <th className="px-4 py-3">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-soc-border">
                {rules.map((r) => (
                  <tr key={r.id} className="hover:bg-soc-elevated/40">
                    <td className="px-4 py-3 font-mono text-xs text-soc-accent">{r.ruleId}</td>
                    <td className="px-4 py-3">
                      <p className="font-medium text-soc-text">{r.title}</p>
                      <p className="mt-0.5 text-xs text-soc-dim">{r.description}</p>
                    </td>
                    <td className="px-4 py-3"><SeverityBadge severity={r.severity} /></td>
                    <td className="px-4 py-3 text-xs text-soc-muted">
                      <p>{r.category}</p>
                      <p className="text-[11px] text-soc-dim">{r.detectionSource}</p>
                    </td>
                    <td className="px-4 py-3 font-mono text-xs text-sky-300">{r.mitreTechnique || '—'}</td>
                    <td className="px-4 py-3">
                      {isAdmin ? (
                        <button
                          type="button"
                          onClick={() => toggleEnabled(r)}
                          className={`rounded-full border px-2.5 py-0.5 text-xs font-medium ${
                            r.enabled
                              ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-300'
                              : 'border-slate-500/30 bg-slate-500/10 text-slate-400'
                          }`}
                        >
                          {r.enabled ? 'ENABLED' : 'DISABLED'}
                        </button>
                      ) : (
                        <span className="font-mono text-xs text-soc-muted">{r.enabled ? 'ENABLED' : 'DISABLED'}</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
