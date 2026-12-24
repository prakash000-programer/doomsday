function AssociateDashboardPage() {
  return (
    <section className="page-section">
      <div className="page-heading">
        <div>
          <p className="page-kicker">Personal workspace</p>
          <h1>Associate Dashboard</h1>
        </div>
      </div>
      <div className="foundation-grid">
        <article className="foundation-card">
          <p className="foundation-card-label">Profile</p>
          <h2>Readiness overview</h2>
          <p>Profile, skills, assessments, and recommendations will appear here.</p>
        </article>
        <article className="foundation-card">
          <p className="foundation-card-label">Learning</p>
          <h2>Progress</h2>
          <p>Learning progress and assigned recommendations will appear here.</p>
        </article>
      </div>
    </section>
  );
}

export default AssociateDashboardPage;
