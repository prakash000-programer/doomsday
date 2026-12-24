import { useState } from 'react';
import AppHeader from '../components/AppHeader.jsx';
import Sidebar from '../components/Sidebar.jsx';

export default function DashboardLayout({ children }) {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="dashboard-shell">
      <a className="skip-link" href="#main">Skip to content</a>
      <Sidebar open={sidebarOpen} onNavigate={() => setSidebarOpen(false)} />
      <div className="dashboard-workspace">
        <AppHeader onMenuToggle={() => setSidebarOpen((current) => !current)} />
        <main id="main" className="dashboard-main">
          <div className="page">{children}</div>
        </main>
      </div>
    </div>
  );
}
