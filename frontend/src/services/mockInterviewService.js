import { apiRequest } from './api';

function buildAssociateHeaders(associateId) {
  return {
    'X-Associate-Id': String(associateId),
  };
}

function buildTrainerHeaders(trainerId) {
  return {
    'X-Trainer-Id': String(trainerId),
  };
}

// Associate APIs
export function getAvailableTechnologies() {
  return apiRequest('/interview-questions/technologies');
}

export function startMockInterview(associateId, technology, questionCount = 5) {
  return apiRequest('/mock-interviews', {
    method: 'POST',
    headers: buildAssociateHeaders(associateId),
    body: { technology, questionCount },
  });
}

export function getMockInterviewById(associateId, interviewId) {
  return apiRequest(`/mock-interviews/${interviewId}`, {
    headers: buildAssociateHeaders(associateId),
  });
}

export function submitMockInterview(associateId, interviewId, answers) {
  return apiRequest(`/mock-interviews/${interviewId}/submit`, {
    method: 'POST',
    headers: buildAssociateHeaders(associateId),
    body: { answers },
  });
}

export function getMyInterviewHistory(associateId) {
  return apiRequest('/mock-interviews/my-history', {
    headers: buildAssociateHeaders(associateId),
  });
}

export function getAssociateScoreSummary(associateId) {
  return apiRequest(`/mock-interviews/associates/${associateId}/score-summary`);
}

// Trainer Dashboard APIs
export function getTrainerDashboardSummary(trainerId) {
  return apiRequest('/trainer/mock-interviews/summary', {
    headers: buildTrainerHeaders(trainerId),
  });
}

export function getTrainerInterviews(trainerId, { status = '', technology = '' } = {}) {
  const params = new URLSearchParams();
  if (status) {
    params.set('status', status);
  }
  if (technology) {
    params.set('technology', technology);
  }
  const query = params.toString();
  return apiRequest(`/trainer/mock-interviews${query ? `?${query}` : ''}`, {
    headers: buildTrainerHeaders(trainerId),
  });
}

export function getTrainerInterviewById(trainerId, interviewId) {
  return apiRequest(`/trainer/mock-interviews/${interviewId}`, {
    headers: buildTrainerHeaders(trainerId),
  });
}

export function startTrainerReview(trainerId, interviewId) {
  return apiRequest(`/trainer/mock-interviews/${interviewId}/start-review`, {
    method: 'PATCH',
    headers: buildTrainerHeaders(trainerId),
  });
}

export function evaluateMockInterview(trainerId, interviewId, payload) {
  return apiRequest(`/trainer/mock-interviews/${interviewId}/evaluate`, {
    method: 'POST',
    headers: buildTrainerHeaders(trainerId),
    body: payload,
  });
}

// Question Bank APIs
export function getInterviewQuestions({ technology = '', topic = '', difficulty = '' } = {}) {
  const params = new URLSearchParams();
  if (technology) {
    params.set('technology', technology);
  }
  if (topic) {
    params.set('topic', topic);
  }
  if (difficulty) {
    params.set('difficulty', difficulty);
  }
  const query = params.toString();
  return apiRequest(`/interview-questions${query ? `?${query}` : ''}`);
}

export function createInterviewQuestion(payload) {
  return apiRequest('/interview-questions', {
    method: 'POST',
    body: payload,
  });
}

export function updateInterviewQuestion(id, payload) {
  return apiRequest(`/interview-questions/${id}`, {
    method: 'PUT',
    body: payload,
  });
}

export function updateInterviewQuestionStatus(id, active) {
  return apiRequest(`/interview-questions/${id}/status`, {
    method: 'PATCH',
    body: { active },
  });
}
