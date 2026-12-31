import React, { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, CheckSquare, Flame, Plus, SearchCode, Square } from 'lucide-react';
import { alertService } from '../services/alertService';
import { incidentService } from '../services/incidentService';
import { socResourceService } from '../services/socResourceService';
import { INVESTIGATION_STEPS } from '../constants/investigation';
import { SeverityBadge } from '../components/common/SeverityBadge';
import { LoadingSkeleton } from '../components/common/LoadingSkeleton';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../hooks/useToast';
import { extractApiErrorMessage, formatTimestamp } from '../utils/formatters';

export function InvestigationCenterPage() {
  const { alertId } = useParams();
  const navigate = useNavigate();
  const { showToast } = useToast();

  const [alert, setAlert] = useState(null);
  const [analysts, setAnalysts] = useState([]);
  const [loading, setLoading] = useState(Boolean(alertId));
  const [error, setError] = useState('');
  const [noteText, setNoteText] = useState('');
  const [evTitle, setEvTitle] = useState('');
  const [evType, setEvType] = useState('EVENT_LOG');
  const [evRef, setEvRef] = useState('');
  const [checklist, setChecklist] = useState({});
  const [classification, setClassification] = useState('');
  const [saving, setSaving] = useState(false);

  const loadAlert = useCallback(async () => {
    if (!alertId) return;
    setLoading(true);
    setError('');
    try {
      const [detail, analystList] = await Promise.all([
        alertService.getById(alertId),
        socResourceService.listAnalysts(),
      ]);
      setAlert(detail);
      setChecklist(detail.checklistState || {});
      setClassification(detail.classification || '');
      setAnalysts(analystList || []);
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to load alert investigation.'));
    } finally {
      setLoading(false);
    }
  }, [alertId]);

  useEffect(() => {
    loadAlert();
  }, [loadAlert]);

  if (!alertId) {
    return (
      <div className="space-y-5">
        <div>
          <h1 className="text-xl font-semibold tracking-tight text-soc-text">SOC L1 Investigation Center</h1>
          <p className="text-sm text-soc-muted">Structured 9-step triage workflow for security alerts.</p>
        </div>
        <EmptyState
          icon={SearchCode}
          title="Select an Alert to Investigate"
          description="Open any alert from Security Alerts to launch the 9-step investigation checklist, inspect raw logs, record evidence, and escalate to an incident."
          action={<Link to="/alerts" className="soc-btn-primary">Browse Security Alerts</Link>}
        />
      </div>
    );
  }

  async function saveChecklist() {
    setSaving(true);
    try {
      const updated = await alertService.updateInvestigation(alert.id, {
        checklistState: checklist,
        classification: classification || null,
      });
      setAlert(updated);
      showToast('Investigation checklist saved.', 'success');
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  }

  async function handleAssign(e) {
    const analystId = Number(e.target.value);
    if (!analystId) return;
    try {
      const updated = await alertService.assign(alert.id, analystId);
      setAlert(updated);
      showToast('Alert assignment updated.', 'success');
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  async function handleStatusChange(e) {
    const nextStatus = e.target.value;
    if (!nextStatus) return;
    try {
      const updated = await alertService.updateStatus(alert.id, {
        status: nextStatus,
        classification: classification || null,
      });
      setAlert(updated);
      showToast(`Alert status changed to ${nextStatus}.`, 'success');
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  async function handleAddNote(e) {
    e.preventDefault();
    if (!noteText.trim()) return;
    try {
      await alertService.addNote(alert.id, { content: noteText.trim(), noteType: 'OBSERVATION' });
      setNoteText('');
      showToast('Investigation note recorded.', 'success');
      loadAlert();
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  async function handleAddEvidence(e) {
    e.preventDefault();
    if (!evTitle.trim()) return;
    try {
      await alertService.addEvidence(alert.id, {
        title: evTitle.trim(),
        evidenceType: evType,
        referenceUri: evRef.trim() || null,
      });
      setEvTitle('');
      setEvRef('');
      showToast('Evidence reference added.', 'success');
      loadAlert();
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  async function handleCreateIncident() {
    try {
      const inc = await incidentService.create({
        title: alert.title,
        description: `Created from alert ${alert.sourceEventId}: ${alert.description}`,
        severity: alert.severity,
        priority: alert.severity === 'CRITICAL' ? 'P1_CRITICAL' : alert.severity === 'HIGH' ? 'P2_HIGH' : 'P3_MEDIUM',
        endpointId: alert.endpointId || null,
        alertIds: [alert.id],
      });
      showToast(`Incident ${inc.incidentNumber} created.`, 'success');
      navigate(`/incidents/${inc.id}`);
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  if (loading) return <div className="soc-card"><LoadingSkeleton rows={8} /></div>;
  if (error || !alert) {
    return (
      <div className="space-y-4">
        <Link to="/alerts" className="inline-flex items-center gap-1.5 text-sm text-soc-accent hover:underline">
          <ArrowLeft className="h-4 w-4" /> Back to Alerts
        </Link>
        <div role="alert" className="rounded-lg border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">
          {error || 'Alert not found.'}
        </div>
      </div>
    );
  }

  const completedCount = INVESTIGATION_STEPS.filter((s) => checklist[s.key]).length;

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <Link to="/alerts" className="mb-2 inline-flex items-center gap-1 text-xs text-soc-accent hover:underline">
            <ArrowLeft className="h-3.5 w-3.5" /> Back to Security Alerts
          </Link>
          <div className="flex flex-wrap items-center gap-2.5">
            <SeverityBadge severity={alert.severity} />
            <h1 className="text-xl font-semibold text-soc-text">{alert.title}</h1>
          </div>
          <p className="mt-1 font-mono text-xs text-soc-dim">
            Event ID: {alert.sourceEventId} · Rule: {alert.ruleId || '—'} · Source: {alert.detectionSource}
          </p>
        </div>

        <button type="button" onClick={handleCreateIncident} className="soc-btn-primary text-xs">
          <Flame className="h-4 w-4" />
          Escalate to Incident
        </button>
      </div>

      <div className="grid gap-4 lg:grid-cols-3">
        <div className="space-y-4 lg:col-span-2">
          <div className="soc-card p-4">
            <h2 className="mb-3 text-sm font-semibold text-soc-text">Alert Overview</h2>
            <p className="text-sm text-soc-muted">{alert.description}</p>
            <dl className="mt-4 grid gap-3 text-xs sm:grid-cols-2 md:grid-cols-3">
              <div><dt className="text-soc-dim">Endpoint</dt><dd className="font-mono text-soc-text">{alert.affectedHost || '—'}</dd></div>
              <div><dt className="text-soc-dim">Affected User</dt><dd className="font-mono text-soc-text">{alert.affectedUser || '—'}</dd></div>
              <div><dt className="text-soc-dim">Detected At</dt><dd className="font-mono text-soc-text">{formatTimestamp(alert.detectedAt)}</dd></div>
              <div><dt className="text-soc-dim">Source IP</dt><dd className="font-mono text-soc-text">{alert.sourceIp || '—'}</dd></div>
              <div><dt className="text-soc-dim">Destination IP</dt><dd className="font-mono text-soc-text">{alert.destinationIp || '—'}</dd></div>
              <div><dt className="text-soc-dim">MITRE Technique</dt><dd className="font-mono text-soc-accent">{alert.mitreTechnique || '—'}</dd></div>
            </dl>
          </div>

          <div className="soc-card p-4">
            <h2 className="mb-2 text-sm font-semibold text-soc-text">Relevant Event Logs</h2>
            <pre className="max-h-56 overflow-auto rounded-md border border-soc-border bg-soc-bg p-3 font-mono text-xs text-slate-300">
              {alert.rawEventLog || 'No raw event log payload attached.'}
            </pre>
          </div>

          <div className="soc-card p-4">
            <h2 className="mb-3 text-sm font-semibold text-soc-text">Analyst Observations &amp; Timeline</h2>
            <form onSubmit={handleAddNote} className="mb-4 flex gap-2">
              <input
                value={noteText}
                onChange={(e) => setNoteText(e.target.value)}
                placeholder="Document findings, queries run, or triage notes..."
                className="soc-input"
              />
              <button type="submit" className="soc-btn-secondary shrink-0 text-xs">
                <Plus className="h-3.5 w-3.5" /> Add Note
              </button>
            </form>
            {alert.notes?.length ? (
              <div className="space-y-2.5">
                {alert.notes.map((n) => (
                  <div key={n.id} className="rounded-md border border-soc-border bg-soc-surface p-3 text-sm">
                    <div className="flex items-center justify-between text-xs text-soc-dim">
                      <span className="font-medium text-soc-accent">{n.authorFullName}</span>
                      <span className="font-mono">{formatTimestamp(n.createdAt)}</span>
                    </div>
                    <p className="mt-1.5 text-soc-text">{n.content}</p>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-xs text-soc-dim">No investigation notes added yet.</p>
            )}
          </div>

          <div className="soc-card p-4">
            <h2 className="mb-3 text-sm font-semibold text-soc-text">Evidence References</h2>
            <form onSubmit={handleAddEvidence} className="mb-4 grid gap-2 sm:grid-cols-4">
              <input value={evTitle} onChange={(e) => setEvTitle(e.target.value)} placeholder="Evidence title" className="soc-input sm:col-span-2" />
              <select value={evType} onChange={(e) => setEvType(e.target.value)} className="soc-input">
                <option value="EVENT_LOG">EVENT_LOG</option>
                <option value="PCAP">PCAP</option>
                <option value="SCREENSHOT">SCREENSHOT</option>
                <option value="HASH">HASH</option>
              </select>
              <button type="submit" className="soc-btn-secondary text-xs">Attach</button>
              <input value={evRef} onChange={(e) => setEvRef(e.target.value)} placeholder="URI / file path reference (optional)" className="soc-input sm:col-span-4" />
            </form>
            {alert.evidence?.length ? (
              <ul className="space-y-2 text-xs">
                {alert.evidence.map((ev) => (
                  <li key={ev.id} className="rounded-md border border-soc-border bg-soc-surface p-2.5">
                    <div className="flex justify-between">
                      <span className="font-semibold text-soc-text">{ev.title}</span>
                      <span className="font-mono text-soc-accent">{ev.evidenceType}</span>
                    </div>
                    {ev.referenceUri ? <p className="mt-1 font-mono text-soc-dim">{ev.referenceUri}</p> : null}
                  </li>
                ))}
              </ul>
            ) : (
              <p className="text-xs text-soc-dim">No evidence references attached yet.</p>
            )}
          </div>
        </div>

        <div className="space-y-4">
          <div className="soc-card space-y-3 p-4">
            <h2 className="text-sm font-semibold text-soc-text">Triage Controls</h2>
            <div>
              <label className="mb-1 block text-xs text-soc-dim">Alert Status</label>
              <select value={alert.status} onChange={handleStatusChange} className="soc-input">
                <option value="NEW">NEW</option>
                <option value="IN_PROGRESS">IN_PROGRESS</option>
                <option value="INVESTIGATING">INVESTIGATING</option>
                <option value="ESCALATED">ESCALATED</option>
                <option value="RESOLVED">RESOLVED</option>
                <option value="FALSE_POSITIVE">FALSE_POSITIVE</option>
              </select>
            </div>
            <div>
              <label className="mb-1 block text-xs text-soc-dim">Assigned Analyst</label>
              <select value={alert.assignedAnalystId || ''} onChange={handleAssign} className="soc-input">
                <option value="">Unassigned</option>
                {analysts.map((a) => (
                  <option key={a.id} value={a.id}>{a.fullName} ({a.username})</option>
                ))}
              </select>
            </div>
            <div>
              <label className="mb-1 block text-xs text-soc-dim">Classification</label>
              <select value={classification} onChange={(e) => setClassification(e.target.value)} className="soc-input">
                <option value="">Pending classification</option>
                <option value="TRUE_POSITIVE">TRUE_POSITIVE</option>
                <option value="FALSE_POSITIVE">FALSE_POSITIVE</option>
                <option value="INCONCLUSIVE">INCONCLUSIVE</option>
              </select>
            </div>
          </div>

          <div className="soc-card p-4">
            <div className="mb-3 flex items-center justify-between">
              <h2 className="text-sm font-semibold text-soc-text">9-Step SOC L1 Checklist</h2>
              <span className="font-mono text-xs text-soc-accent">{completedCount}/9</span>
            </div>
            <ul className="space-y-2">
              {INVESTIGATION_STEPS.map((step) => {
                const checked = Boolean(checklist[step.key]);
                return (
                  <li key={step.key}>
                    <button
                      type="button"
                      onClick={() => setChecklist((prev) => ({ ...prev, [step.key]: !prev[step.key] }))}
                      className="flex w-full items-start gap-2.5 rounded-md px-2 py-1.5 text-left text-xs hover:bg-soc-elevated/60"
                    >
                      {checked ? (
                        <CheckSquare className="mt-0.5 h-4 w-4 shrink-0 text-emerald-400" />
                      ) : (
                        <Square className="mt-0.5 h-4 w-4 shrink-0 text-soc-dim" />
                      )}
                      <span className={checked ? 'text-soc-text line-through opacity-75' : 'text-soc-muted'}>
                        {step.label}
                      </span>
                    </button>
                  </li>
                );
              })}
            </ul>
            <button
              type="button"
              onClick={saveChecklist}
              disabled={saving}
              className="soc-btn-primary mt-4 w-full text-xs"
            >
              {saving ? 'Saving...' : 'Save Investigation Progress'}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
