import React from 'react';

const LABELS = {
  IN_PROGRESS: 'In Progress',
  SUBMITTED: 'Submitted',
  UNDER_REVIEW: 'Under Review',
  EVALUATED: 'Evaluated',
  EASY: 'Easy',
  MEDIUM: 'Medium',
  HARD: 'Hard',
};

export default function InterviewStatusBadge({ value }) {
  if (!value) {
    return null;
  }
  const normalized = String(value).toLowerCase().replace(/_/g, '-');
  return (
    <span className={`mi-badge mi-badge--${normalized}`}>
      {LABELS[value] || value}
    </span>
  );
}
