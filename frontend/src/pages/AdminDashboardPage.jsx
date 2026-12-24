import { StatCard } from '../components/DashboardCard.jsx';
import StatusMessage from '../components/StatusMessage.jsx';
import { useApi } from '../hooks/useApi.js';
import { getAdminDashboardData } from '../services/mockAdminService.js';

function readinessTone(value) {
  if (value >= 75) return 'good';
  if (value >= 60) return 'fair';
  return 'weak';
}

export default function AdminDashboardPage() {
  const { data, loading, error, reload } = useApi(getAdminDashboardData, []);

  if (loading) return <StatusMessage>Loading admin dashboard…</StatusMessage>;
  if (error) return <StatusMessage error={error} onRetry={reload} />;
  if (!data) return <StatusMessage>No dashboard data is available yet.</StatusMessage>;

  const { stats, recentActivities, accountReadiness } = data;
  const hasActivities = recentActivities?.length > 0;
  const hasReadiness = accountReadiness?.length > 0;

  return (
    <div aria-busy={loading}>
      <div className="page-head">
        <div>
          <h1>Admin overview</h1>
          <p className="lead">Monitor associates, client accounts, assessments, and deployment readiness.</p>
        </div>
        <span className="tag tag--fair">Development data</span>
      </div>

      <div className="dashboard-grid dashboard-grid--stats" aria-label="Admin summary">
        <StatCard
          label="Total associates"
          value={stats.totalAssociates}
          detail="Active associate profiles"
        />
        <StatCard
          label="Client accounts"
          value={stats.totalClientAccounts}
          detail="Configured client accounts"
        />
        <StatCard
          label="Assessments pending"
          value={stats.assessmentsPending}
          detail="Submitted assessments awaiting review"
        />
        <StatCard
          label="Ready for deployment"
          value={stats.associatesReady}
          detail="Associates meeting readiness criteria"
          tone="good"
        />
      </div>

      <div className="admin-dashboard__sections">
        <section aria-labelledby="readiness-heading" className="admin-panel">
          <div className="admin-panel__head">
            <div>
              <h2 id="readiness-heading">Client account readiness</h2>
              <p className="muted">Associate readiness by client requirement.</p>
            </div>
          </div>

          {!hasReadiness ? (
            <StatusMessage>No client account readiness data is available yet.</StatusMessage>
          ) : (
            <div className="readiness-list">
              {accountReadiness.map((account) => {
                const tone = readinessTone(account.readiness);
                return (
                  <article key={account.id} className="readiness-row">
                    <div className="readiness-row__name">
                      <strong>{account.name}</strong>
                      <span className="muted">{account.ready} of {account.required} associates ready</span>
                    </div>
                    <div className="readiness-track" aria-label={`${account.readiness}% readiness`}>
                      <span
                        className={`readiness-track__bar readiness-track__bar--${tone}`}
                        style={{ width: `${account.readiness}%` }}
                      />
                    </div>
                    <span className={`tag tag--${tone}`}>{account.status}</span>
                    <strong className="readiness-row__score">{account.readiness}%</strong>
                  </article>
                );
              })}
            </div>
          )}
        </section>

        <section aria-labelledby="activities-heading" className="admin-panel">
          <div className="admin-panel__head">
            <div>
              <h2 id="activities-heading">Recent activities</h2>
              <p className="muted">Latest platform updates and associate events.</p>
            </div>
          </div>

          {!hasActivities ? (
            <StatusMessage>No recent activity to show.</StatusMessage>
          ) : (
            <ol className="activity-list">
              {recentActivities.map((activity) => (
                <li key={activity.id} className="activity-item">
                  <span
                    className={`activity-item__marker activity-item__marker--${activity.tone}`}
                    aria-hidden="true"
                  />
                  <div>
                    <strong>{activity.title}</strong>
                    <p className="muted">{activity.detail}</p>
                    <time className="activity-item__time">{activity.time}</time>
                  </div>
                </li>
              ))}
            </ol>
          )}
        </section>
      </div>
    </div>
  );
}
