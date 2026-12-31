import React from 'react';
import { AlertCircle, CheckCircle2, Info, X } from 'lucide-react';
import { useToast } from '../../hooks/useToast';

const VARIANT_CONFIG = {
  success: {
    icon: CheckCircle2,
    classes: 'border-emerald-500/40 bg-soc-surface text-emerald-200',
  },
  error: {
    icon: AlertCircle,
    classes: 'border-red-500/40 bg-soc-surface text-red-200',
  },
  info: {
    icon: Info,
    classes: 'border-sky-500/40 bg-soc-surface text-sky-200',
  },
};

export function ToastContainer() {
  const { toasts, dismissToast } = useToast();

  if (toasts.length === 0) return null;

  return (
    <div
      className="fixed bottom-4 right-4 z-50 flex w-full max-w-sm flex-col gap-2"
      aria-live="polite"
    >
      {toasts.map((toast) => {
        const config = VARIANT_CONFIG[toast.variant] || VARIANT_CONFIG.info;
        const Icon = config.icon;
        return (
          <div
            key={toast.id}
            className={`flex items-start gap-3 rounded-lg border px-4 py-3 text-sm shadow-lg ${config.classes}`}
          >
            <Icon className="mt-0.5 h-4 w-4 shrink-0" />
            <p className="flex-1">{toast.message}</p>
            <button
              type="button"
              onClick={() => dismissToast(toast.id)}
              className="text-soc-dim hover:text-soc-text"
              aria-label="Dismiss notification"
            >
              <X className="h-4 w-4" />
            </button>
          </div>
        );
      })}
    </div>
  );
}
