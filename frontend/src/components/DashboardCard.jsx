export function StatCard({ label, value, detail, tone }) {
  return (
    <article className={`dashboard-card${tone ? ` dashboard-card--${tone}` : ''}`}>
      <p className="dashboard-card__label">{label}</p>
      <strong className="dashboard-card__value">{value}</strong>
      {detail && <p className="dashboard-card__detail">{detail}</p>}
    </article>
  );
}

export function ComingSoonCard({ title, detail }) {
  return (
    <article className="dashboard-card dashboard-card--placeholder">
      <span className="tag tag--fair">Planned</span>
      <h2>{title}</h2>
      <p className="dashboard-card__detail">{detail}</p>
    </article>
  );
}
