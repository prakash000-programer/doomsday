function Header({ onMenuClick }) {
  return (
    <header className="app-header">
      <button
        type="button"
        className="menu-button"
        aria-label="Open navigation"
        onClick={onMenuClick}
      >
        <span />
        <span />
        <span />
      </button>

      <div className="header-content">
        <div>
          <p className="header-eyebrow">PrepDeploy</p>
          <p className="header-title">Dashboard</p>
        </div>
        <a className="logout-link" href="/login">Logout</a>
      </div>
    </header>
  );
}

export default Header;
