import { useLocation, useNavigate } from 'react-router-dom';
import { useAssociate } from '../context/AssociateContext.jsx';
import { useRole } from '../context/RoleContext.jsx';
import {
  DEVELOPMENT_ROLES,
  ROLE_HOME,
  ROLE_LABELS,
} from '../services/mockRoleService.js';

export default function AppHeader({ onMenuToggle }) {
  const { associate, associates, selectAssociate } = useAssociate();
  const { role, selectRole } = useRole();
  const navigate = useNavigate();
  // Changing the associate in the middle of an attempt would submit it for the wrong person.
  const takingAssessment = useLocation().pathname.endsWith('/take');

  function changeRole(nextRole) {
    selectRole(nextRole);
    navigate(ROLE_HOME[nextRole], { replace: true });
  }

  return (
    <header className="topbar">
      <button
        type="button"
        className="topbar__menu"
        aria-label="Open navigation"
        aria-controls="dashboard-navigation"
        onClick={onMenuToggle}
      >
        <span aria-hidden="true">Menu</span>
      </button>
      <div className="topbar__controls">
        {role === 'ASSOCIATE' && associate && (
          <label className="associate-picker">
            <span>Associate</span>
            <select
              value={associate.id}
              disabled={takingAssessment}
              onChange={(event) => selectAssociate(Number(event.target.value))}
            >
              {associates.map((item) => (
                <option key={item.id} value={item.id}>{item.name}</option>
              ))}
            </select>
          </label>
        )}
        <label className="role-picker">
          <span>Development role</span>
          <select value={role} onChange={(event) => changeRole(event.target.value)}>
            {DEVELOPMENT_ROLES.map((item) => (
              <option key={item} value={item}>{ROLE_LABELS[item]}</option>
            ))}
          </select>
        </label>
      </div>
    </header>
  );
}
