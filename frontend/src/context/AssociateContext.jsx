import { createContext, useContext, useState } from 'react';
import { useApi } from '../hooks/useApi.js';
import { getSkillGapOptions } from '../services/skillGapApi.js';

const STORAGE_KEY = 'prepdeploy.associateId';
const AssociateContext = createContext(null);

/**
 * Says which associate is using the app.
 *
 * INTEGRATION POINT: login is not part of Member 3's scope, so the header shows a picker.
 * When the team adds login, set `associate` from the signed-in user and remove the picker.
 */
export function AssociateProvider({ children }) {
  const { data, loading, error, reload } = useApi(getSkillGapOptions, []);
  const [selectedId, setSelectedId] = useState(() => Number(localStorage.getItem(STORAGE_KEY)));

  const associates = data?.associates ?? [];
  const associate = associates.find((item) => item.id === selectedId) ?? associates[0] ?? null;

  function selectAssociate(id) {
    localStorage.setItem(STORAGE_KEY, String(id));
    setSelectedId(id);
  }

  const noAssociates = data && !associate
    ? new Error('No associates were found in the database. Add a row to associate_profile, then try again.')
    : null;

  return (
    <AssociateContext.Provider
      value={{
        associate,
        associates,
        accounts: data?.accounts ?? [],
        loading: loading && !data,
        error: error ?? noAssociates,
        reload,
        selectAssociate,
      }}
    >
      {children}
    </AssociateContext.Provider>
  );
}

export function useAssociate() {
  return useContext(AssociateContext);
}
