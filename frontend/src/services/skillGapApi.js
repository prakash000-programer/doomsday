import { request } from './api.js';

export const getSkillGapOptions = () => request('/skill-gaps/options');
export const getSkillGaps = (associateId, accountId) => request(`/skill-gaps/${associateId}/${accountId}`);
export const getWeakTopics = (associateId, accountId) =>
  request(`/skill-gaps/${associateId}/${accountId}/weak-topics`);
