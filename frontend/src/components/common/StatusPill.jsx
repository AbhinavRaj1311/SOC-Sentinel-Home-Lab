import React from 'react';

const STYLES = {
  CONNECTED: 'border-emerald-500/30 bg-emerald-500/10 text-emerald-300',
  UP: 'border-emerald-500/30 bg-emerald-500/10 text-emerald-300',
  ACTIVE: 'border-emerald-500/30 bg-emerald-500/10 text-emerald-300',
  DISCONNECTED: 'border-amber-500/30 bg-amber-500/10 text-amber-300',
  DEGRADED: 'border-amber-500/30 bg-amber-500/10 text-amber-300',
  DISABLED: 'border-slate-500/30 bg-slate-500/10 text-slate-300',
  UNKNOWN: 'border-slate-500/30 bg-slate-500/10 text-slate-300',
  ERROR: 'border-red-500/30 bg-red-500/10 text-red-300',
};

const DOTS = {
  CONNECTED: 'bg-emerald-400',
  UP: 'bg-emerald-400',
  ACTIVE: 'bg-emerald-400',
  DISCONNECTED: 'bg-amber-400',
  DEGRADED: 'bg-amber-400',
  DISABLED: 'bg-slate-400',
  UNKNOWN: 'bg-slate-400',
  ERROR: 'bg-red-400',
};

export function StatusPill({ status = 'UNKNOWN', label }) {
  const key = String(status).toUpperCase();
  const style = STYLES[key] || STYLES.UNKNOWN;
  const dot = DOTS[key] || DOTS.UNKNOWN;

  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-xs font-medium ${style}`}
    >
      <span className={`h-1.5 w-1.5 rounded-full ${dot}`} />
      {label || key}
    </span>
  );
}
