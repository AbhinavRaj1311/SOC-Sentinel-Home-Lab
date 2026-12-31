import React from 'react';
import { describe, expect, it, vi } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { LoginPage } from '../pages/LoginPage';
import { AuthContext } from '../context/AuthContext';
import { ToastProvider } from '../context/ToastContext';

function renderLogin(loginMock = vi.fn()) {
  const authValue = {
    user: null,
    token: null,
    initializing: false,
    isAuthenticated: false,
    login: loginMock,
    logout: vi.fn(),
    refreshUser: vi.fn(),
    hasRole: () => false,
  };

  return render(
    <MemoryRouter initialEntries={['/login']}>
      <ToastProvider>
        <AuthContext.Provider value={authValue}>
          <LoginPage />
        </AuthContext.Provider>
      </ToastProvider>
    </MemoryRouter>
  );
}

describe('LoginPage', () => {
  it('shows Zod validation errors when submitting empty form', async () => {
    const user = userEvent.setup();
    const loginMock = vi.fn();
    renderLogin(loginMock);

    await user.click(screen.getByRole('button', { name: /sign in/i }));

    expect(await screen.findByText('Username is required')).toBeInTheDocument();
    expect(await screen.findByText('Password is required')).toBeInTheDocument();
    expect(loginMock).not.toHaveBeenCalled();
  });

  it('submits valid credentials and displays backend error on rejection', async () => {
    const user = userEvent.setup();
    const loginMock = vi.fn().mockRejectedValue({
      response: { data: { message: 'Invalid username or password.' } },
    });
    renderLogin(loginMock);

    await user.type(screen.getByLabelText(/username/i), 'analyst1');
    await user.type(screen.getByLabelText(/password/i), 'WrongPass123');
    await user.click(screen.getByRole('button', { name: /sign in/i }));

    await waitFor(() => {
      expect(loginMock).toHaveBeenCalledWith({
        username: 'analyst1',
        password: 'WrongPass123',
      });
    });
    expect(await screen.findByRole('alert')).toHaveTextContent('Invalid username or password.');
  });
});
