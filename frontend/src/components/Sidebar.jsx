import { NavLink } from 'react-router-dom';

const navigationItems = [
  { label: 'Admin', path: '/admin' },
  { label: 'Associate', path: '/associate' },
  { label: 'Trainer', path: '/trainer' },
];

function Sidebar({ open, onClose }) {
  return (
    <>
      {open && (
        <button
          type="button"
          className="sidebar-backdrop"
          aria-label="Close navigation"
          onClick={onClose}
        />
      )}
      <aside className={`sidebar${open ? ' sidebar--open' : ''}`}>
        <div className="sidebar-brand">
          <span className="brand-mark" aria-hidden="true">P</span>
          <span>PrepDeploy</span>
        </div>

        <nav className="sidebar-nav" aria-label="Dashboard navigation">
          {navigationItems.map((item) => (
            <NavLink
              key={item.path}
              to={item.path}
              className={({ isActive }) =>
                `sidebar-link${isActive ? ' sidebar-link--active' : ''}`
              }
              onClick={onClose}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>
    </>
  );
}

export default Sidebar;
