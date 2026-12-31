import React from 'react';
import { ChevronLeft, ChevronRight } from 'lucide-react';

export function Pagination({ page, totalPages, totalElements, onPageChange }) {
  if (!totalPages || totalPages <= 1) {
    return totalElements > 0 ? (
      <div className="px-4 py-3 text-xs text-soc-dim">Showing {totalElements} record(s)</div>
    ) : null;
  }

  return (
    <div className="flex items-center justify-between border-t border-soc-border px-4 py-3 text-xs text-soc-muted">
      <span>
        Page <strong className="text-soc-text">{page + 1}</strong> of{' '}
        <strong className="text-soc-text">{totalPages}</strong> ({totalElements} total)
      </span>
      <div className="flex items-center gap-1.5">
        <button
          type="button"
          onClick={() => onPageChange(page - 1)}
          disabled={page <= 0}
          className="soc-btn-secondary px-2.5 py-1 text-xs"
        >
          <ChevronLeft className="h-3.5 w-3.5" />
          Prev
        </button>
        <button
          type="button"
          onClick={() => onPageChange(page + 1)}
          disabled={page + 1 >= totalPages}
          className="soc-btn-secondary px-2.5 py-1 text-xs"
        >
          Next
          <ChevronRight className="h-3.5 w-3.5" />
        </button>
      </div>
    </div>
  );
}
