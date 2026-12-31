import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useLocation, useNavigate } from 'react-router-dom';
import { AlertCircle, Lock, Shield } from 'lucide-react';
import { useAuth } from '../hooks/useAuth';
import { useToast } from '../hooks/useToast';
import { extractApiErrorMessage } from '../utils/formatters';
import { Spinner } from '../components/common/Spinner';

const loginSchema = z.object({
  username: z.string().trim().min(1, 'Username is required'),
  password: z.string().min(1, 'Password is required'),
});

export function LoginPage() {
  const { login } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const location = useLocation();
  const [serverError, setServerError] = useState('');

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm({
    resolver: zodResolver(loginSchema),
    defaultValues: { username: '', password: '' },
  });

  const redirectTo = location.state?.from?.pathname || '/';

  async function onSubmit(values) {
    setServerError('');
    try {
      const user = await login(values);
      showToast(`Welcome back, ${user.fullName || user.username}.`, 'success');
      navigate(redirectTo, { replace: true });
    } catch (error) {
      setServerError(extractApiErrorMessage(error, 'Invalid username or password.'));
    }
  }

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-soc-bg px-4 py-12">
      <div className="w-full max-w-md">
        <div className="mb-8 flex flex-col items-center text-center">
          <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-xl border border-soc-accent/30 bg-soc-accent/15 text-soc-accent">
            <Shield className="h-7 w-7" />
          </div>
          <h1 className="text-2xl font-semibold tracking-tight text-soc-text">SOC Sentinel</h1>
          <p className="mt-1 text-sm text-soc-muted">
            Security Monitoring &amp; Incident Management Platform
          </p>
        </div>

        <div className="soc-card p-6 sm:p-8">
          <div className="mb-6 flex items-center gap-2 text-xs font-medium uppercase tracking-wider text-soc-dim">
            <Lock className="h-3.5 w-3.5 text-soc-accent" />
            <span>Authorized Analyst Sign In</span>
          </div>

          {serverError ? (
            <div
              role="alert"
              className="mb-5 flex items-start gap-2.5 rounded-md border border-red-500/40 bg-red-500/10 px-3.5 py-2.5 text-sm text-red-200"
            >
              <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
              <span>{serverError}</span>
            </div>
          ) : null}

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
            <div>
              <label htmlFor="username" className="mb-1.5 block text-sm font-medium text-soc-text">
                Username
              </label>
              <input
                id="username"
                type="text"
                autoComplete="username"
                placeholder="Enter your username"
                className="soc-input"
                {...register('username')}
              />
              {errors.username ? (
                <p className="mt-1 text-xs text-red-400">{errors.username.message}</p>
              ) : null}
            </div>

            <div>
              <label htmlFor="password" className="mb-1.5 block text-sm font-medium text-soc-text">
                Password
              </label>
              <input
                id="password"
                type="password"
                autoComplete="current-password"
                placeholder="Enter your password"
                className="soc-input"
                {...register('password')}
              />
              {errors.password ? (
                <p className="mt-1 text-xs text-red-400">{errors.password.message}</p>
              ) : null}
            </div>

            <button
              type="submit"
              disabled={isSubmitting}
              className="soc-btn-primary mt-2 w-full py-2.5"
            >
              {isSubmitting ? <Spinner size="sm" label="Signing in..." /> : 'Sign In'}
            </button>
          </form>

          <p className="mt-6 border-t border-soc-border pt-4 text-center text-xs text-soc-dim">
            Access is restricted to authorized SOC personnel. All authentication attempts are audited.
          </p>
        </div>
      </div>
    </div>
  );
}
