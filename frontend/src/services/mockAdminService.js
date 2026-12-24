const ADMIN_DASHBOARD_DATA = {
  stats: {
    totalAssociates: 128,
    totalClientAccounts: 6,
    assessmentsPending: 14,
    associatesReady: 47,
  },
  recentActivities: [
    {
      id: 1,
      title: 'Priya Raman reached deployment-ready status',
      detail: 'Meridian Bank readiness increased to 92%',
      time: '18 minutes ago',
      tone: 'good',
    },
    {
      id: 2,
      title: 'Core Java assessment submitted',
      detail: 'Arjun Mehta scored 78% across 16 questions',
      time: '42 minutes ago',
      tone: 'fair',
    },
    {
      id: 3,
      title: 'Client account requirements updated',
      detail: 'Northstar Logistics added AWS and Docker skills',
      time: '1 hour ago',
      tone: 'good',
    },
    {
      id: 4,
      title: 'Skill gap report regenerated',
      detail: 'Prepared 9 associate reports for RetailPro',
      time: '3 hours ago',
      tone: 'fair',
    },
  ],
  accountReadiness: [
    { id: 201, name: 'Meridian Bank', required: 18, ready: 14, readiness: 78, status: 'On track' },
    { id: 202, name: 'Northstar Logistics', required: 24, ready: 15, readiness: 63, status: 'Needs attention' },
    { id: 203, name: 'RetailPro', required: 21, ready: 18, readiness: 86, status: 'Strong' },
    { id: 204, name: 'Aster Health', required: 16, ready: 8, readiness: 50, status: 'Needs attention' },
  ],
};

export async function getAdminDashboardData() {
  await new Promise((resolve) => window.setTimeout(resolve, 350));
  return structuredClone(ADMIN_DASHBOARD_DATA);
}
