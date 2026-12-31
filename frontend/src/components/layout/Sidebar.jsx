import React from 'react';
import { NavLink } from 'react-router-dom';
import { Shield, X } from 'lucide-react';
import { NAV_ITEMS } from '../../constants/navigation';
import { useAuth } from '../../hooks/useAuth';

export function Sidebar({ open, onClose }) {
  const { hasRole } = useAuth();
  const visibleItems = NAV_ITEMS.filter((item) => hasRole(item.roles));

  return (
    <>
      {open ? (
        <div
          className="fixed inset-0 z-30 bg-black/60 lg:hidden"
          onClick={onClose}
          aria-hidden="true"
        />
      ) : null}

      <aside
        className={`fixed inset-y-0 left-0 z-40 flex w-64 flex-col border-r border-soc-border bg-soc-surface transition-transform duration-200 lg:static lg:translate-x-0 ${
          open ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex h-16 items-center justify-between border-b border-soc-border px-5">
          <div className="flex items-center gap-2.5">
            <div className="flex h-8 w-8 items-center justify-center rounded-md bg-soc-accent/15 text-soc-accent">
              <Shield className="h-5 w-5" />
            </div>
            <div>
              <p className="text-sm font-semibold tracking-tight text-soc-text">SOC Sentinel</p>
              <p className="text-[11px] uppercase tracking-wider text-soc-dim">SecOps Platform</p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="text-soc-muted hover:text-soc-text lg:hidden"
            aria-label="Close navigation"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <nav className="flex-1 overflow-y-auto px-3 py-4" aria-label="Primary navigation">
          <ul className="space-y-1">
            {visibleItems.map((item) => {
              const Icon = item.icon;
              return (
                <li key={item.path}>
                  <NavLink
                    to={item.path}
                    end={item.path === '/'}
                    onClick={onClose}
                    className={({ isActive }) =>
                      `flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition-colors ${
                        isActive
                          ? 'bg-soc-accent/15 text-soc-accent'
                          : 'text-soc-muted hover:bg-soc-elevated hover:text-soc-text'
                      }`
                    }
                  >
                    <Icon className="h-4 w-4 shrink-0" />
                    <span>{item.label}</span>
                  </NavLink>
                </li>
              );
            })}
          </ul>
        </nav>

        <div className="border-t border-soc-border px-4 py-3 text-xs text-soc-dim">
          <p className="font-mono">API: /api/v1</p>
          <p className="mt-0.5">Client v0.1.0</p>
        </div>
      </aside>
    </>
  );
}
