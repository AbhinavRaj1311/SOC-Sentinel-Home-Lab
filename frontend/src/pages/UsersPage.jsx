import React, { useCallback, useEffect, useState } from 'react';
import { Plus, X } from 'lucide-react';
import { socResourceService } from '../services/socResourceService';
import { Pagination } from '../components/common/Pagination';
import { LoadingSkeleton } from '../components/common/LoadingSkeleton';
import { useToast } from '../hooks/useToast';
import { ROLES } from '../constants/roles';
import { extractApiErrorMessage, formatRoleLabel, formatTimestamp } from '../utils/formatters';

export function UsersPage() {
  const { showToast } = useToast();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [showCreate, setShowCreate] = useState(false);

  const [form, setForm] = useState({
    username: '',
    email: '',
    fullName: '',
    jobTitle: '',
    password: '',
    role: ROLES.SOC_ANALYST_L1,
  });

  const loadUsers = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      setData(await socResourceService.listUsers({ page, size: 15 }));
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Failed to fetch users.'));
    } finally {
      setLoading(false);
    }
  }, [page]);

  useEffect(() => {
    loadUsers();
  }, [loadUsers]);

  async function handleCreate(e) {
    e.preventDefault();
    try {
      await socResourceService.createUser({
        username: form.username.trim(),
        email: form.email.trim(),
        fullName: form.fullName.trim(),
        jobTitle: form.jobTitle.trim() || null,
        password: form.password,
        roles: [form.role],
      });
      showToast(`User '${form.username}' created.`, 'success');
      setShowCreate(false);
      setForm({ username: '', email: '', fullName: '', jobTitle: '', password: '', role: ROLES.SOC_ANALYST_L1 });
      loadUsers();
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  async function handleToggleActive(user) {
    try {
      await socResourceService.updateUser(user.id, { active: !user.active });
      showToast(`Account ${user.username} ${user.active ? 'deactivated' : 'activated'}.`, 'success');
      loadUsers();
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  async function handleRoleChange(user, newRole) {
    try {
      await socResourceService.updateUser(user.id, { roles: [newRole] });
      showToast(`Role updated for ${user.username}.`, 'success');
      loadUsers();
    } catch (err) {
      showToast(extractApiErrorMessage(err), 'error');
    }
  }

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-xl font-semibold tracking-tight text-soc-text">User Management</h1>
          <p className="text-sm text-soc-muted">Create SOC accounts, assign RBAC roles, and manage activation status.</p>
        </div>
        <button type="button" onClick={() => setShowCreate((v) => !v)} className="soc-btn-primary text-xs">
          {showCreate ? <X className="h-4 w-4" /> : <Plus className="h-4 w-4" />}
          {showCreate ? 'Cancel' : 'Create User'}
        </button>
      </div>

      {showCreate ? (
        <form onSubmit={handleCreate} className="soc-card grid gap-3 p-4 sm:grid-cols-2">
          <input required placeholder="Username" value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} className="soc-input" />
          <input required type="email" placeholder="Email address" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} className="soc-input" />
          <input required placeholder="Full name" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} className="soc-input" />
          <input placeholder="Job title" value={form.jobTitle} onChange={(e) => setForm({ ...form, jobTitle: e.target.value })} className="soc-input" />
          <input required minLength={8} type="password" placeholder="Temporary password (min 8 chars)" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} className="soc-input" />
          <select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })} className="soc-input">
            {Object.values(ROLES).map((role) => (
              <option key={role} value={role}>{formatRoleLabel(role)}</option>
            ))}
          </select>
          <div className="flex justify-end sm:col-span-2">
            <button type="submit" className="soc-btn-primary text-xs">Create Account</button>
          </div>
        </form>
      ) : null}

      {error ? (
        <div role="alert" className="rounded-lg border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-200">{error}</div>
      ) : null}

      <div className="soc-card overflow-hidden">
        {loading ? (
          <LoadingSkeleton rows={5} />
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead className="border-b border-soc-border bg-soc-surface text-[11px] uppercase tracking-wider text-soc-dim">
                  <tr>
                    <th className="px-4 py-3">User</th>
                    <th className="px-4 py-3">Email</th>
                    <th className="px-4 py-3">Role</th>
                    <th className="px-4 py-3">Status</th>
                    <th className="px-4 py-3">Last Login</th>
                    <th className="px-4 py-3 text-right">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-soc-border">
                  {(data?.content || []).map((u) => (
                    <tr key={u.id} className="hover:bg-soc-elevated/40">
                      <td className="px-4 py-3">
                        <p className="font-medium text-soc-text">{u.fullName}</p>
                        <p className="font-mono text-[11px] text-soc-dim">{u.username}</p>
                      </td>
                      <td className="px-4 py-3 text-xs text-soc-muted">{u.email}</td>
                      <td className="px-4 py-3">
                        <select
                          value={u.roles?.[0] || ROLES.SOC_ANALYST_L1}
                          onChange={(e) => handleRoleChange(u, e.target.value)}
                          className="soc-input w-auto py-1 text-xs"
                        >
                          {Object.values(ROLES).map((role) => (
                            <option key={role} value={role}>{formatRoleLabel(role)}</option>
                          ))}
                        </select>
                      </td>
                      <td className="px-4 py-3">
                        <span className={`font-mono text-xs font-medium ${u.active ? 'text-emerald-400' : 'text-red-400'}`}>
                          {u.active ? 'ACTIVE' : 'DISABLED'}
                        </span>
                      </td>
                      <td className="px-4 py-3 font-mono text-xs text-soc-dim">{formatTimestamp(u.lastLoginAt)}</td>
                      <td className="px-4 py-3 text-right">
                        <button
                          type="button"
                          onClick={() => handleToggleActive(u)}
                          className="soc-btn-secondary px-2.5 py-1 text-xs"
                        >
                          {u.active ? 'Deactivate' : 'Activate'}
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination page={data?.page || 0} totalPages={data?.totalPages || 0} totalElements={data?.totalElements || 0} onPageChange={setPage} />
          </>
        )}
      </div>
    </div>
  );
}
