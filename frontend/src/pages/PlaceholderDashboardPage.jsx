import { ComingSoonCard, StatCard } from '../components/DashboardCard.jsx';

export default function PlaceholderDashboardPage({
  title,
  description,
  cards = [],
}) {
  return (
    <div>
      <div className="page-head">
        <div>
          <h1>{title}</h1>
          <p className="lead">{description}</p>
        </div>
      </div>

      {cards.length > 0 && (
        <div className="dashboard-grid dashboard-grid--stats" aria-label={`${title} summary`}>
          {cards.map((card) => (
            <StatCard
              key={card.label}
              label={card.label}
              value={card.value}
              detail={card.detail}
            />
          ))}
        </div>
      )}

      <h2 className="section-title">Module readiness</h2>
      <div className="dashboard-grid">
        <ComingSoonCard
          title="Backend contract"
          detail="Waiting for the owning module to publish a verified REST API contract."
        />
        <ComingSoonCard
          title="Real data state"
          detail="Loading, success, empty, error, and retry states will use the actual API service."
        />
        <ComingSoonCard
          title="Role permissions"
          detail="Development role switching is available now; authentication and authorization remain separate work."
        />
      </div>
    </div>
  );
}
