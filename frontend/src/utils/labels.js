// Turns backend codes into words for people. The codes themselves come from the Java enums.

export const ANSWER_OPTIONS = ['A', 'B', 'C', 'D'];

export const RECOMMENDATIONS = {
  TOPIC_REVISION: { label: 'Revise this topic', tone: 'weak' },
  PRACTICE_QUESTIONS: { label: 'Try practice questions', tone: 'fair' },
  ADVANCED_EXERCISES: { label: 'Move to advanced exercises', tone: 'good' },
};

export const GAP_CATEGORIES = {
  REQUIREMENT_MET: { label: 'Requirement met', tone: 'good' },
  INTERMEDIATE_REVISION: { label: 'Intermediate revision', tone: 'fair' },
  STRUCTURED_PRACTICE: { label: 'Structured practice', tone: 'weak' },
  BEGINNER_TO_ADVANCED_PATH: { label: 'Beginner-to-advanced learning path', tone: 'weak' },
};

export const SKILL_LEVELS = ['Not recorded', 'Awareness', 'Beginner', 'Intermediate', 'Advanced', 'Expert'];

export const DIFFICULTIES = { EASY: 'Easy', MEDIUM: 'Medium', HARD: 'Hard' };

export const formatPercent = (value) => `${Number(value.toFixed(2))}%`;

export const plural = (count, word) => `${count} ${word}${count === 1 ? '' : 's'}`;

const dateFormat = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' });
export const formatDate = (isoDate) => dateFormat.format(new Date(isoDate));
