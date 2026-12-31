import React from 'react';

export function EmptyState({ icon: Icon, title, description, action }) {
  return (
    <div className="soc-card flex flex-col items-center justify-center px-6 py-14 text-center">
      {Icon ? (
        <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-full border border-soc-border bg-soc-elevated text-soc-accent">
          <Icon className="h-6 w-6" />
        </div>
      ) : null}
      <h3 className="text-base font-semibold text-soc-text">{title}</h3>
      <p className="mt-1.5 max-w-md text-sm text-soc-muted">{description}</p>
      {action ? <div className="mt-5">{action}</div> : null}
    </div>
  );
}
