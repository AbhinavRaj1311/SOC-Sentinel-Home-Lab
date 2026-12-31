import React from 'react';

const SEVERITY_MAP = {
  CRITICAL: 'border-red-500/40 bg-red-500/15 text-red-300',
  HIGH: 'border-orange-500/40 bg-orange-500/15 text-orange-300',
  MEDIUM: 'border-yellow-500/40 bg-yellow-500/15 text-yellow-300',
  LOW: 'border-emerald-500/40 bg-emerald-500/15 text-emerald-300',
  INFO: 'border-slate-500/40 bg-slate-500/15 text-slate-300',
};

export function SeverityBadge({ severity }) {
  const key = String(severity || 'INFO').toUpperCase();
  const classes = SEVERITY_MAP[key] || SEVERITY_MAP.INFO;
  return (
    <span className={`inline-flex items-center rounded border px-2 py-0.5 font-mono text-[11px] font-semibold ${classes}`}>
      {key}
    </span>
  );
}
