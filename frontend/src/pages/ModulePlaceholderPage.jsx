import React from 'react';
import { Construction } from 'lucide-react';
import { EmptyState } from '../components/common/EmptyState';

export function ModulePlaceholderPage({ title, description, phase = 'Phase 6' }) {
  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-xl font-semibold tracking-tight text-soc-text">{title}</h1>
        <p className="text-sm text-soc-muted">{description}</p>
      </div>
      <EmptyState
        icon={Construction}
        title={`${title} — Scheduled for ${phase}`}
        description="Navigation and role-based route protection are active. Backend REST endpoints and live UI views will be wired here next."
      />
    </div>
  );
}
