import React from 'react';

export function LoadingSkeleton({ rows = 5 }) {
  return (
    <div className="space-y-3 p-4" aria-label="Loading content">
      {Array.from({ length: rows }).map((_, i) => (
        <div key={i} className="h-10 w-full animate-pulse rounded-md bg-soc-elevated/70" />
      ))}
    </div>
  );
}
