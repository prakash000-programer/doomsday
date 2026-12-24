import { Link, NavLink, useLocation } from 'react-router-dom';
import { useAssociate } from '../context/AssociateContext.jsx';

export default function AppHeader() {
  const { associate, associates, selectAssociate } = useAssociate();
  // Changing the associate in the middle of an attempt would submit it for the wrong person.
  const takingAssessment = useLocation().pathname.endsWith('/take');

  return (
    <header className="app-header">
      <div className="app-header__inner">
        <Link to="/" className="brand">
          <span className="brand__mark" aria-hidden="true"><i /><i /></span>
          PrepDeploy
        </Link>
        <nav className="nav" aria-label="Main">
          <NavLink to="/" end>Assessments</NavLink>
          <NavLink to="/skill-gap">Skill gap</NavLink>
          <NavLink to="/question-bank">Question bank</NavLink>
        </nav>
        {associate && (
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
      </div>
    </header>
  );
}
