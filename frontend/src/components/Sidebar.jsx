import { NavLink } from 'react-router-dom';
import { MOCK_NAVIGATION } from '../services/mockRoleService.js';
import { useRole } from '../context/RoleContext.jsx';

export default function Sidebar({ open, onNavigate }) {
  const { role } = useRole();

  return (
    <>
      <aside id="dashboard-navigation" className={`sidebar${open ? ' sidebar--open' : ''}`} aria-label="Primary">
        <NavLink to="/" className="brand sidebar__brand" onClick={onNavigate}>
          <span className="brand__mark" aria-hidden="true"><i /><i /></span>
          PrepDeploy
        </NavLink>
        <nav className="sidebar__nav" aria-label={`${role.toLowerCase()} navigation`}>
          {MOCK_NAVIGATION[role].map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              onClick={onNavigate}
              className={({ isActive }) => `sidebar__link${isActive ? ' sidebar__link--active' : ''}`}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>
      {open && <button type="button" className="sidebar__overlay" aria-label="Close navigation" onClick={onNavigate} />}
    </>
  );
}
