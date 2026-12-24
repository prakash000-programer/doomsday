// Keeps an unfinished attempt in this browser tab, so a page refresh does not lose the answers
// or restart the clock.

const keyFor = (associateId, assessmentId) => `prepdeploy.attempt.${associateId}.${assessmentId}`;

export function loadAttempt(associateId, assessmentId, durationMinutes) {
  try {
    const saved = JSON.parse(sessionStorage.getItem(keyFor(associateId, assessmentId)));
    if (saved?.deadline && saved.answers) {
      return saved;
    }
  } catch {
    // Damaged data: start a new attempt.
  }
  const attempt = { deadline: Date.now() + durationMinutes * 60_000, answers: {} };
  saveAttempt(associateId, assessmentId, attempt);
  return attempt;
}

export function saveAttempt(associateId, assessmentId, attempt) {
  sessionStorage.setItem(keyFor(associateId, assessmentId), JSON.stringify(attempt));
}

export function clearAttempt(associateId, assessmentId) {
  sessionStorage.removeItem(keyFor(associateId, assessmentId));
}
