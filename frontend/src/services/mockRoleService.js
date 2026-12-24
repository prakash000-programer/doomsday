export const DEVELOPMENT_ROLES = ['ADMIN', 'ASSOCIATE', 'TRAINER'];

export const ROLE_LABELS = {
  ADMIN: 'Admin',
  ASSOCIATE: 'Associate',
  TRAINER: 'Trainer',
};

export const ROLE_HOME = {
  ADMIN: '/admin',
  ASSOCIATE: '/',
  TRAINER: '/trainer',
};

export const MOCK_NAVIGATION = {
  ADMIN: [
    { to: '/admin', label: 'Overview', end: true },
    { to: '/admin/accounts', label: 'Accounts' },
    { to: '/admin/associates', label: 'Associates' },
    { to: '/admin/readiness', label: 'Readiness' },
  ],
  ASSOCIATE: [
    { to: '/', label: 'Assessments', end: true },
    { to: '/skill-gap', label: 'Skill gap' },
    { to: '/question-bank', label: 'Question bank' },
    { to: '/interviews', label: 'Mock interviews' },
  ],
  TRAINER: [
    { to: '/trainer', label: 'Overview', end: true },
    { to: '/trainer/associates', label: 'Associates' },
    { to: '/trainer/interviews', label: 'Interviews' },
    { to: '/trainer/evaluations', label: 'Evaluations' },
    { to: '/trainer/feedback', label: 'Feedback' },
    { to: '/trainer/question-bank', label: 'Question bank' },
  ],
};
