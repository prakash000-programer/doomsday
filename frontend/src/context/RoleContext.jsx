import { createContext, useContext, useState } from 'react';
import { DEVELOPMENT_ROLES, ROLE_LABELS } from '../services/mockRoleService.js';

const STORAGE_KEY = 'prepdeploy.developmentRole';
const RoleContext = createContext(null);

function isValidRole(role) {
  return DEVELOPMENT_ROLES.includes(role);
}

export function RoleProvider({ children }) {
  const [role, setRole] = useState(() => {
    const storedRole = localStorage.getItem(STORAGE_KEY);
    return isValidRole(storedRole) ? storedRole : 'ASSOCIATE';
  });

  function selectRole(nextRole) {
    if (!isValidRole(nextRole)) return;
    localStorage.setItem(STORAGE_KEY, nextRole);
    setRole(nextRole);
  }

  return (
    <RoleContext.Provider value={{ role, roleLabel: ROLE_LABELS[role], selectRole }}>
      {children}
    </RoleContext.Provider>
  );
}

export function useRole() {
  return useContext(RoleContext);
}
