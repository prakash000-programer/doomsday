import { request } from './api.js';

// ----- Assessments -----
export const getAssessments = () => request('/assessments');
export const getAssessment = (assessmentId) => request(`/assessments/${assessmentId}`);
export const createAssessment = (assessment) => request('/assessments', { method: 'POST', body: assessment });

// ----- Taking an assessment -----
export const getAssessmentQuestions = (assessmentId) => request(`/assessments/${assessmentId}/questions`);

/** @param answers list of { questionId, selectedAnswer } */
export const submitAssessment = (assessmentId, associateId, answers) =>
  request(`/assessments/${assessmentId}/submit`, { method: 'POST', body: { associateId, answers } });

// ----- Results -----
export const getResult = (resultId) => request(`/assessments/results/${resultId}`);
export const getResultsOfAssociate = (associateId) => request(`/assessments/results?associateId=${associateId}`);

// ----- Question bank -----
export function getQuestions(filters = {}) {
  const used = Object.entries(filters).filter(([, value]) => value);
  const query = new URLSearchParams(used).toString();
  return request(`/assessment-questions${query ? `?${query}` : ''}`);
}
export const createQuestion = (question) => request('/assessment-questions', { method: 'POST', body: question });
export const updateQuestion = (questionId, question) =>
  request(`/assessment-questions/${questionId}`, { method: 'PUT', body: question });
export const deleteQuestion = (questionId) =>
  request(`/assessment-questions/${questionId}`, { method: 'DELETE' });
