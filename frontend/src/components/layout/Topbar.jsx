import React from 'react';
import { LogOut, Menu, User } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { formatRoleLabel } from '../../utils/formatters';
import { StatusPill } from '../common/StatusPill';

export function Topbar({ onMenuClick, healthStatus }) {
  const { user, logout } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const primaryRole = user?.roles?.[0] ? formatRoleLabel(user.roles[0]) : 'Analyst';

  async function handleLogout() {
    await logout();
    showToast('You have been signed out safely.', 'info');
    navigate('/login', { replace: true });
  }

  return (
    <header className="sticky top-0 z-20 flex h-16 items-center justify-between border-b border-soc-border bg-soc-surface/95 px-4 backdrop-blur lg:px-6">
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={onMenuClick}
          className="rounded-md p-1.5 text-soc-muted hover:bg-soc-elevated hover:text-soc-text lg:hidden"
          aria-label="Open navigation menu"
        >
          <Menu className="h-5 w-5" />
        </button>

        <div className="hidden items-center gap-2 sm:flex">
          <span className="text-xs font-medium uppercase tracking-wider text-soc-dim">Wazuh:</span>
          <StatusPill status={healthStatus?.wazuh || 'UNKNOWN'} />
        </div>
      </div>

      <div className="flex items-center gap-4">
        <div className="hidden items-center gap-2.5 text-right md:flex">
          <div>
            <p className="text-sm font-medium text-soc-text">{user?.fullName || user?.username}</p>
            <p className="text-xs text-soc-accent">{primaryRole}</p>
          </div>
          <div className="flex h-8 w-8 items-center justify-center rounded-full border border-soc-border bg-soc-elevated text-soc-muted">
            <User className="h-4 w-4" />
          </div>
        </div>

        <button
          type="button"
          onClick={handleLogout}
          className="soc-btn-secondary py-1.5 text-xs"
          aria-label="Sign out"
        >
          <LogOut className="h-3.5 w-3.5" />
          <span>Sign Out</span>
        </button>
      </div>
    </header>
  );
}
