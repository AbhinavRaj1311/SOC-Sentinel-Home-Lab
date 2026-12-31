import React, { useEffect, useState } from 'react';
import { Outlet } from 'react-router-dom';
import { Sidebar } from '../components/layout/Sidebar';
import { Topbar } from '../components/layout/Topbar';
import { systemService } from '../services/systemService';

export function AppLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [healthStatus, setHealthStatus] = useState(null);

  useEffect(() => {
    let active = true;
    async function loadHealth() {
      try {
        const health = await systemService.getHealth();
        if (active) setHealthStatus(health);
      } catch {
        if (active) setHealthStatus({ status: 'ERROR', database: 'DISCONNECTED', wazuh: 'UNKNOWN' });
      }
    }
    loadHealth();
    return () => {
      active = false;
    };
  }, []);

  return (
    <div className="flex min-h-screen bg-soc-bg text-soc-text">
      <Sidebar open={sidebarOpen} onClose={() => setSidebarOpen(false)} />

      <div className="flex min-w-0 flex-1 flex-col">
        <Topbar onMenuClick={() => setSidebarOpen(true)} healthStatus={healthStatus} />
        <main className="flex-1 p-4 lg:p-6">
          <Outlet context={{ healthStatus }} />
        </main>
      </div>
    </div>
  );
}
