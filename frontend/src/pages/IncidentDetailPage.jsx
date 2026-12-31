import React, { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, ArrowUpRight, CheckCircle2 } from 'lucide-react';
import { incidentService } from '../services/incidentService';
import { SeverityBadge } from '../components/common/SeverityBadge';
import { LoadingSkeleton } from '../components/common/LoadingSkeleton';
import { useAuth } from '../hooks/useAuth';
import { useToast } from '../hooks/useToast';
import { ROLES } from '../constants/roles';
import { extractApiErrorMessage, formatTimestamp } from '../utils/formatters';

export function IncidentDetailPage() {
  const { id } = useParams();
  const { hasRole } = useAuth();
  const { showToast } = useToast();
  const canClose = hasRole([ROLES.SUPER_ADMIN, ROLES.SOC_ANALYST_L3]);

  const [incident, setIncident] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [findings, setFindings] = useState('');
  const [containment, setContainment] = useState('');
  const [noteText, setNoteText] = useState('');
  const [targetTier, setTargetTier] = useState('L2');
  const [escalateReason, setEscalateReason] = useState('');
  const [resolutionSummary, setResolutionSummary] = useState('');

  const loadIncident = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await incidentService.getById(id);
      setIncident(data);
      setFindings(data.investigationFindings || '');
      setContainment(data.containmentActions || '');
      setResolutionSummary(data.resolutionSummary || '');
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Failed to load incident details.'));
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    loadIncident();
  }, [loadIncident]);

  async function saveFindings() {
    try {
      const updated = await incidentService.update(incident.id, {
        investigationFindings: findings,
        containmentActions: containment,
      });
      setIncident(updated);
      showToast('Incident findings updated.', 'success');
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  async function handleEscalate(e) {
    e.preventDefault();
    if (!escalateReason.trim()) return;
    try {
      const updated = await incidentService.escalate(incident.id, {
        targetTier,
        reason: escalateReason.trim(),
      });
      setIncident(updated);
      setEscalateReason('');
      showToast(`Escalated to ${targetTier}.`, 'success');
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  async function handleClose(e) {
    e.preventDefault();
    if (!resolutionSummary.trim()) {
      showToast('Resolution summary is required.', 'error');
      return;
    }
    try {
      const updated = await incidentService.close(incident.id, resolutionSummary.trim());
      setIncident(updated);
      showToast('Incident closed.', 'success');
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  async function handleAddNote(e) {
    e.preventDefault();
    if (!noteText.trim()) return;
    try {
      await incidentService.addNote(incident.id, { content: noteText.trim(), noteType: 'UPDATE' });
      setNoteText('');
      showToast('Note added.', 'success');
      loadIncident();
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  if (loading) return <div className="soc-card"><LoadingSkeleton rows={8} /></div>;
  if (error || !incident) {
    return (
      <div className="space-y-3">
        <Link to="/incidents" className="inline-flex items-center gap-1 text-xs text-soc-accent hover:underline">
          <ArrowLeft className="h-3.5 w-3.5" /> Back to Incidents
        </Link>
        <div role="alert" className="rounded-lg border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">
          {error || 'Incident not found.'}
        </div>
      </div>
    );
  }

  const isClosed = incident.status === 'CLOSED';

  return (
    <div className="space-y-5">
      <div>
        <Link to="/incidents" className="mb-2 inline-flex items-center gap-1 text-xs text-soc-accent hover:underline">
          <ArrowLeft className="h-3.5 w-3.5" /> Back to Incidents
        </Link>
        <div className="flex flex-wrap items-center gap-2.5">
          <span className="font-mono text-sm font-semibold text-soc-accent">{incident.incidentNumber}</span>
          <SeverityBadge severity={incident.severity} />
          <span className="rounded border border-soc-border bg-soc-surface px-2 py-0.5 font-mono text-xs">
            {incident.status}
          </span>
          <span className="rounded border border-sky-500/30 bg-sky-500/10 px-2 py-0.5 font-mono text-xs text-sky-300">
            Tier {incident.escalatedToTier || 'L1'}
          </span>
        </div>
        <h1 className="mt-2 text-xl font-semibold text-soc-text">{incident.title}</h1>
        <p className="mt-1 text-sm text-soc-muted">{incident.description}</p>
      </div>

      <div className="grid gap-4 lg:grid-cols-3">
        <div className="space-y-4 lg:col-span-2">
          <div className="soc-card space-y-3 p-4">
            <h2 className="text-sm font-semibold text-soc-text">Investigation Findings &amp; Containment</h2>
            <div>
              <label className="mb-1 block text-xs text-soc-dim">Findings</label>
              <textarea
                rows={4}
                disabled={isClosed}
                value={findings}
                onChange={(e) => setFindings(e.target.value)}
                className="soc-input"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs text-soc-dim">Containment Actions</label>
              <textarea
                rows={3}
                disabled={isClosed}
                value={containment}
                onChange={(e) => setContainment(e.target.value)}
                className="soc-input"
              />
            </div>
            {!isClosed ? (
              <button type="button" onClick={saveFindings} className="soc-btn-secondary text-xs">
                Save Findings
              </button>
            ) : null}
          </div>

          <div className="soc-card p-4">
            <h2 className="mb-3 text-sm font-semibold text-soc-text">Incident Notes</h2>
            {!isClosed ? (
              <form onSubmit={handleAddNote} className="mb-3 flex gap-2">
                <input value={noteText} onChange={(e) => setNoteText(e.target.value)} placeholder="Add investigation update..." className="soc-input" />
                <button type="submit" className="soc-btn-secondary shrink-0 text-xs">Add</button>
              </form>
            ) : null}
            {incident.notes?.length ? (
              <div className="space-y-2">
                {incident.notes.map((n) => (
                  <div key={n.id} className="rounded border border-soc-border bg-soc-surface p-3 text-xs">
                    <div className="flex justify-between text-soc-dim">
                      <span className="font-medium text-soc-accent">{n.authorFullName}</span>
                      <span className="font-mono">{formatTimestamp(n.createdAt)}</span>
                    </div>
                    <p className="mt-1 text-sm text-soc-text">{n.content}</p>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-xs text-soc-dim">No notes recorded yet.</p>
            )}
          </div>
        </div>

        <div className="space-y-4">
          {!isClosed ? (
            <form onSubmit={handleEscalate} className="soc-card space-y-3 p-4">
              <h2 className="text-sm font-semibold text-soc-text">Escalate Incident</h2>
              <select value={targetTier} onChange={(e) => setTargetTier(e.target.value)} className="soc-input">
                <option value="L2">Escalate to L2</option>
                <option value="L3">Escalate to L3</option>
              </select>
              <textarea
                rows={2}
                placeholder="Reason for escalation..."
                value={escalateReason}
                onChange={(e) => setEscalateReason(e.target.value)}
                className="soc-input"
              />
              <button type="submit" className="soc-btn-secondary w-full text-xs">
                <ArrowUpRight className="h-3.5 w-3.5" /> Escalate
              </button>
            </form>
          ) : null}

          {!isClosed && canClose ? (
            <form onSubmit={handleClose} className="soc-card space-y-3 p-4">
              <h2 className="text-sm font-semibold text-soc-text">Close Incident (L3 / Admin)</h2>
              <textarea
                rows={3}
                placeholder="Final resolution summary..."
                value={resolutionSummary}
                onChange={(e) => setResolutionSummary(e.target.value)}
                className="soc-input"
              />
              <button type="submit" className="soc-btn-primary w-full text-xs">
                <CheckCircle2 className="h-3.5 w-3.5" /> Close Incident
              </button>
            </form>
          ) : isClosed ? (
            <div className="soc-card p-4 text-xs">
              <h2 className="mb-2 text-sm font-semibold text-emerald-400">Closed Summary</h2>
              <p className="text-soc-text">{incident.resolutionSummary}</p>
              <p className="mt-2 font-mono text-soc-dim">
                Closed by {incident.closedByName || '—'} · {formatTimestamp(incident.closedAt)}
              </p>
            </div>
          ) : null}

          <div className="soc-card p-4">
            <h2 className="mb-3 text-sm font-semibold text-soc-text">Escalation Timeline</h2>
            {incident.assignments?.length ? (
              <ul className="space-y-2.5 text-xs">
                {incident.assignments.map((a) => (
                  <li key={a.id} className="border-l-2 border-soc-accent/40 pl-3">
                    <p className="font-medium text-soc-text">
                      {a.previousTier ? `${a.previousTier} → ${a.newTier}` : `Created at ${a.newTier}`}
                    </p>
                    <p className="text-soc-muted">{a.reason}</p>
                    <p className="font-mono text-[11px] text-soc-dim">{formatTimestamp(a.assignedAt)}</p>
                  </li>
                ))}
              </ul>
            ) : (
              <p className="text-xs text-soc-dim">No history recorded.</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
