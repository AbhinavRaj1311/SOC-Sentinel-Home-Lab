import React, { useEffect, useState } from 'react';
import { authService } from '../services/authService';
import { socResourceService } from '../services/socResourceService';
import { StatusPill } from '../components/common/StatusPill';
import { useAuth } from '../hooks/useAuth';
import { useToast } from '../hooks/useToast';
import { extractApiErrorMessage, formatRoleLabel } from '../utils/formatters';

export function SettingsPage() {
  const { user, refreshUser } = useAuth();
  const { showToast } = useToast();

  const [profile, setProfile] = useState({
    fullName: user?.fullName || '',
    email: user?.email || '',
    jobTitle: user?.jobTitle || '',
  });
  const [passwords, setPasswords] = useState({ currentPassword: '', newPassword: '' });
  const [wazuhStatus, setWazuhStatus] = useState(null);

  useEffect(() => {
    socResourceService.getWazuhStatus()
      .then(setWazuhStatus)
      .catch(() => setWazuhStatus({ status: 'UNKNOWN', message: 'Unable to query Wazuh integration status.' }));
  }, []);

  async function saveProfile(e) {
    e.preventDefault();
    try {
      await authService.updateProfile(profile);
      await refreshUser();
      showToast('Profile updated successfully.', 'success');
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  async function savePassword(e) {
    e.preventDefault();
    try {
      await authService.changePassword(passwords);
      setPasswords({ currentPassword: '', newPassword: '' });
      showToast('Password updated successfully.', 'success');
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-semibold tracking-tight text-soc-text">Settings</h1>
        <p className="text-sm text-soc-muted">Manage your analyst profile, password, and inspect SIEM integration status.</p>
      </div>

      <div className="grid gap-4 lg:grid-cols-2">
        <form onSubmit={saveProfile} className="soc-card space-y-3 p-5">
          <h2 className="text-sm font-semibold text-soc-text">Analyst Profile</h2>
          <p className="text-xs text-soc-dim">
            Username: <span className="font-mono text-soc-text">{user?.username}</span> · Role:{' '}
            <span className="text-soc-accent">{user?.roles?.map(formatRoleLabel).join(', ')}</span>
          </p>
          <div>
            <label className="mb-1 block text-xs text-soc-dim">Full Name</label>
            <input value={profile.fullName} onChange={(e) => setProfile({ ...profile, fullName: e.target.value })} className="soc-input" required />
          </div>
          <div>
            <label className="mb-1 block text-xs text-soc-dim">Email</label>
            <input type="email" value={profile.email} onChange={(e) => setProfile({ ...profile, email: e.target.value })} className="soc-input" required />
          </div>
          <div>
            <label className="mb-1 block text-xs text-soc-dim">Job Title</label>
            <input value={profile.jobTitle} onChange={(e) => setProfile({ ...profile, jobTitle: e.target.value })} className="soc-input" />
          </div>
          <button type="submit" className="soc-btn-primary text-xs">Save Profile</button>
        </form>

        <div className="space-y-4">
          <form onSubmit={savePassword} className="soc-card space-y-3 p-5">
            <h2 className="text-sm font-semibold text-soc-text">Change Password</h2>
            <div>
              <label className="mb-1 block text-xs text-soc-dim">Current Password</label>
              <input type="password" value={passwords.currentPassword} onChange={(e) => setPasswords({ ...passwords, currentPassword: e.target.value })} className="soc-input" required />
            </div>
            <div>
              <label className="mb-1 block text-xs text-soc-dim">New Password (min 8 characters)</label>
              <input type="password" minLength={8} value={passwords.newPassword} onChange={(e) => setPasswords({ ...passwords, newPassword: e.target.value })} className="soc-input" required />
            </div>
            <button type="submit" className="soc-btn-secondary text-xs">Update Password</button>
          </form>

          <div className="soc-card p-5 text-xs">
            <div className="flex items-center justify-between">
              <h2 className="text-sm font-semibold text-soc-text">Wazuh SIEM Integration</h2>
              <StatusPill status={wazuhStatus?.status || 'UNKNOWN'} />
            </div>
            <p className="mt-2 text-soc-muted">{wazuhStatus?.message || 'Loading status...'}</p>
            <p className="mt-2 text-soc-dim">
              Wazuh credentials are configured exclusively on the Spring Boot backend via environment variables.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
