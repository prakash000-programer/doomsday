import React, { useCallback, useEffect, useMemo, useState } from 'react';
import InterviewStatusBadge from '../components/InterviewStatusBadge';
import QuestionNavigator from '../components/QuestionNavigator';
import {
  getAssociateScoreSummary,
  getAvailableTechnologies,
  getMockInterviewById,
  getMyInterviewHistory,
  startMockInterview,
  submitMockInterview,
} from '../services/mockInterviewService';
import './MockInterviewPage.css';

// Placeholder associate ID until shared Auth context is connected.
const DEFAULT_ASSOCIATE_ID = 1;
const MAX_ANSWER_LENGTH = 5000;

function formatDate(value) {
  if (!value) {
    return '—';
  }
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? String(value) : date.toLocaleString();
}

export default function MockInterviewPage() {
  const [associateId] = useState(DEFAULT_ASSOCIATE_ID);
  const [technologies, setTechnologies] = useState([]);
  const [history, setHistory] = useState([]);
  const [scoreSummary, setScoreSummary] = useState(null);
  const [loadingTechnologies, setLoadingTechnologies] = useState(true);
  const [startingTech, setStartingTech] = useState('');
  const [loadingSession, setLoadingSession] = useState(false);

  const [interview, setInterview] = useState(null);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [answersMap, setAnswersMap] = useState({});

  const [showConfirmModal, setShowConfirmModal] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  const hydrateSession = useCallback((session) => {
    setInterview(session);
    const initialMap = {};
    (session.answers || []).forEach((item) => {
      initialMap[item.questionId] = item.answerText || '';
    });
    setAnswersMap(initialMap);
    setCurrentIndex(0);
  }, []);

  const loadDashboardData = useCallback(async () => {
    setLoadingTechnologies(true);
    setError('');
    try {
      const [techList, historyList, summaryData] = await Promise.all([
        getAvailableTechnologies(),
        getMyInterviewHistory(associateId).catch(() => []),
        getAssociateScoreSummary(associateId).catch(() => null),
      ]);
      setTechnologies(Array.isArray(techList) ? techList : []);
      setHistory(Array.isArray(historyList) ? historyList : []);
      setScoreSummary(summaryData);
    } catch (err) {
      setError(err.message || 'Unable to load available technologies.');
    } finally {
      setLoadingTechnologies(false);
    }
  }, [associateId]);

  useEffect(() => {
    loadDashboardData();
  }, [loadDashboardData]);

  // Restore persisted interview from PostgreSQL if URL has ?interviewId=<id>
  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const interviewIdParam = params.get('interviewId');
    if (!interviewIdParam) {
      return;
    }

    let cancelled = false;
    async function restoreFromServer() {
      setLoadingSession(true);
      setError('');
      try {
        const session = await getMockInterviewById(associateId, interviewIdParam);
        if (!cancelled) {
          hydrateSession(session);
        }
      } catch (err) {
        if (!cancelled) {
          setError(err.message || 'Unable to reload mock interview from server.');
        }
      } finally {
        if (!cancelled) {
          setLoadingSession(false);
        }
      }
    }

    restoreFromServer();
    return () => {
      cancelled = true;
    };
  }, [associateId, hydrateSession]);

  const updateUrlInterviewId = (id) => {
    const url = new URL(window.location.href);
    if (id) {
      url.searchParams.set('interviewId', String(id));
    } else {
      url.searchParams.delete('interviewId');
    }
    window.history.replaceState({}, '', url);
  };

  const handleStartInterview = async (technology) => {
    if (startingTech) {
      return;
    }
    setStartingTech(technology);
    setError('');
    setSuccessMessage('');
    try {
      const session = await startMockInterview(associateId, technology, 5);
      hydrateSession(session);
      updateUrlInterviewId(session.id);
    } catch (err) {
      setError(err.message || `Failed to start mock interview for ${technology}.`);
    } finally {
      setStartingTech('');
    }
  };

  const handleOpenHistoryItem = async (interviewId) => {
    setLoadingSession(true);
    setError('');
    setSuccessMessage('');
    try {
      const session = await getMockInterviewById(associateId, interviewId);
      hydrateSession(session);
      updateUrlInterviewId(session.id);
    } catch (err) {
      setError(err.message || 'Unable to open selected interview.');
    } finally {
      setLoadingSession(false);
    }
  };

  const handleBackToTechnologies = () => {
    setInterview(null);
    setAnswersMap({});
    setCurrentIndex(0);
    setShowConfirmModal(false);
    setSuccessMessage('');
    setError('');
    updateUrlInterviewId(null);
    loadDashboardData();
  };

  const questions = interview?.answers || [];
  const currentQuestion = questions[currentIndex] || null;
  const isEvaluated = interview?.status === 'EVALUATED';
  const isReadOnly = interview?.status && interview.status !== 'IN_PROGRESS';

  const answeredCount = useMemo(() => {
    return questions.filter((q) => (answersMap[q.questionId] || '').trim().length > 0).length;
  }, [questions, answersMap]);

  const progressPercent = questions.length > 0
    ? Math.round((answeredCount / questions.length) * 100)
    : 0;

  const handleAnswerChange = (questionId, value) => {
    setAnswersMap((prev) => ({
      ...prev,
      [questionId]: value,
    }));
  };

  const handleOpenSubmitConfirmation = () => {
    setError('');
    if (answeredCount < questions.length) {
      const unanswered = questions.length - answeredCount;
      setError(`Please answer all questions before submitting (${unanswered} remaining).`);
      return;
    }
    setShowConfirmModal(true);
  };

  const handleConfirmSubmit = async () => {
    if (submitting || !interview || isReadOnly) {
      return;
    }
    setSubmitting(true);
    setError('');
    try {
      const payload = questions.map((q) => ({
        questionId: q.questionId,
        answerText: (answersMap[q.questionId] || '').trim(),
      }));
      const updated = await submitMockInterview(associateId, interview.id, payload);
      hydrateSession(updated);
      setShowConfirmModal(false);
      setSuccessMessage(
        `Mock interview #${updated.id} submitted successfully! Status is now SUBMITTED and saved to PostgreSQL.`
      );
    } catch (err) {
      setShowConfirmModal(false);
      setError(err.message || 'Submission failed. Please check your connection and try again.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="mi-page">
      <header className="mi-header">
        <div>
          <p className="mi-eyebrow">PrepDeploy · Associate Portal</p>
          <h1 className="mi-title">Mock Interview</h1>
        </div>
        {interview && (
          <button
            type="button"
            className="mi-btn mi-btn--ghost"
            onClick={handleBackToTechnologies}
            disabled={submitting}
          >
            Back to Dashboard
          </button>
        )}
      </header>

      {error && (
        <div className="mi-alert mi-alert--error" role="alert">
          <span>{error}</span>
          {!interview && (
            <button type="button" className="mi-btn mi-btn--small" onClick={loadDashboardData}>
              Retry
            </button>
          )}
        </div>
      )}

      {successMessage && (
        <div className="mi-alert mi-alert--success" role="status">
          {successMessage}
        </div>
      )}

      {loadingSession && (
        <div className="mi-card mi-state">
          <div className="mi-spinner" aria-hidden="true" />
          <p>Loading mock interview session from server...</p>
        </div>
      )}

      {!loadingSession && !interview && (
        <>
          {scoreSummary && scoreSummary.evaluatedCount > 0 && (
            <section className="mi-score-summary" aria-label="Readiness interview score summary">
              <article className="mi-card mi-summary-card">
                <span className="mi-label">Evaluated Interviews</span>
                <strong className="mi-summary-value">{scoreSummary.evaluatedCount}</strong>
              </article>
              <article className="mi-card mi-summary-card">
                <span className="mi-label">Latest Interview Score</span>
                <strong className="mi-summary-value mi-summary-value--accent">
                  {scoreSummary.latestScore ?? '—'}%
                </strong>
              </article>
              <article className="mi-card mi-summary-card">
                <span className="mi-label">Average Score (Readiness)</span>
                <strong className="mi-summary-value">
                  {scoreSummary.averageScore ?? '—'}%
                </strong>
              </article>
            </section>
          )}

          <section className="mi-card">
            <div className="mi-section-head">
              <h2>Available Technologies</h2>
              <p>Select a technology track to start a persisted mock interview session.</p>
            </div>

            {loadingTechnologies ? (
              <div className="mi-state">
                <div className="mi-spinner" aria-hidden="true" />
                <p>Loading interview technologies...</p>
              </div>
            ) : technologies.length === 0 ? (
              <div className="mi-state">
                <p>No active interview technologies are available yet.</p>
                <p className="mi-muted">
                  Ask your trainer to add active questions in the interview question bank.
                </p>
              </div>
            ) : (
              <div className="mi-tech-grid">
                {technologies.map((tech) => {
                  const isStarting = startingTech === tech;
                  return (
                    <article key={tech} className="mi-tech-card">
                      <h3>{tech}</h3>
                      <p className="mi-muted">Up to 5 active technical questions</p>
                      <button
                        type="button"
                        className="mi-btn mi-btn--primary"
                        onClick={() => handleStartInterview(tech)}
                        disabled={Boolean(startingTech)}
                      >
                        {isStarting ? 'Starting...' : 'Start Interview'}
                      </button>
                    </article>
                  );
                })}
              </div>
            )}
          </section>

          <section className="mi-card mi-history-card">
            <div className="mi-section-head">
              <h2>Interview History</h2>
              <p>Review your past attempts, submitted answers, marks, and trainer feedback.</p>
            </div>

            {history.length === 0 ? (
              <div className="mi-state">
                <p className="mi-muted">No mock interviews started yet.</p>
              </div>
            ) : (
              <div className="mi-table-wrap">
                <table className="mi-table">
                  <thead>
                    <tr>
                      <th>Interview #</th>
                      <th>Technology</th>
                      <th>Status</th>
                      <th>Started</th>
                      <th>Score</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {history.map((item) => (
                      <tr key={item.id}>
                        <td>#{item.id}</td>
                        <td>{item.technology}</td>
                        <td>
                          <InterviewStatusBadge value={item.status} />
                        </td>
                        <td>{formatDate(item.startedAt)}</td>
                        <td>
                          {item.totalScore !== null && item.totalScore !== undefined
                            ? `${item.totalScore}%`
                            : '—'}
                        </td>
                        <td>
                          <button
                            type="button"
                            className="mi-btn mi-btn--ghost mi-history-btn"
                            onClick={() => handleOpenHistoryItem(item.id)}
                          >
                            {item.status === 'EVALUATED'
                              ? 'View Result'
                              : item.status === 'IN_PROGRESS'
                                ? 'Resume'
                                : 'View Submission'}
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </>
      )}

      {!loadingSession && interview && isEvaluated && (
        <section className="mi-card">
          <div className="mi-details__meta">
            <div>
              <span className="mi-label">Technology</span>
              <strong>{interview.technology}</strong>
            </div>
            <div>
              <span className="mi-label">Session ID</span>
              <strong>#{interview.id}</strong>
            </div>
            <div>
              <span className="mi-label">Evaluated</span>
              <strong>{formatDate(interview.evaluatedAt)}</strong>
            </div>
            <div>
              <span className="mi-label">Status</span>
              <div>
                <InterviewStatusBadge value={interview.status} />
              </div>
            </div>
          </div>

          <div className="mi-result-banner">
            <div>
              <span className="mi-label">Final Interview Score</span>
              <strong className="mi-result-banner__score">{interview.totalScore}%</strong>
            </div>
            <span className="mi-result-banner__marks">
              {interview.obtainedMarks} / {interview.maximumMarks} marks
            </span>
          </div>

          <div className="mi-overall-box">
            <span className="mi-label">Trainer Overall Feedback</span>
            <p>{interview.overallFeedback || 'No overall feedback provided.'}</p>
          </div>

          <h2 className="mi-result-heading">Question-wise Evaluation</h2>
          <div className="mi-result-list">
            {questions.map((q, index) => (
              <article key={q.questionId} className="mi-result-item">
                <div className="mi-question-panel__head">
                  <div className="mi-chip-group">
                    <span className="mi-chip">{q.topic}</span>
                    <InterviewStatusBadge value={q.difficulty} />
                  </div>
                  <span className="mi-marks">
                    <strong>{q.marksAwarded ?? '—'}</strong> / {q.maxMarks} marks
                  </span>
                </div>
                <h3 className="mi-result-question">
                  Q{index + 1}. {q.questionText}
                </h3>
                <div className="mi-result-answer">
                  <span className="mi-label">Your Answer</span>
                  <p>{q.answerText || 'No answer provided.'}</p>
                </div>
                <div className="mi-result-feedback">
                  <span className="mi-label">Trainer Feedback</span>
                  <p>{q.trainerFeedback || 'No specific feedback provided.'}</p>
                </div>
              </article>
            ))}
          </div>
        </section>
      )}

      {!loadingSession && interview && !isEvaluated && currentQuestion && (
        <>
          <section className="mi-card mi-details">
            <div className="mi-details__meta">
              <div>
                <span className="mi-label">Technology</span>
                <strong>{interview.technology}</strong>
              </div>
              <div>
                <span className="mi-label">Session ID</span>
                <strong>#{interview.id}</strong>
              </div>
              <div>
                <span className="mi-label">Total Marks</span>
                <strong>{interview.maximumMarks}</strong>
              </div>
              <div>
                <span className="mi-label">Status</span>
                <div>
                  <InterviewStatusBadge value={interview.status} />
                </div>
              </div>
            </div>

            <div className="mi-progress">
              <div className="mi-progress__text">
                <span>
                  Question {currentIndex + 1} of {questions.length}
                </span>
                <span>
                  {answeredCount}/{questions.length} answered ({progressPercent}%)
                </span>
              </div>
              <div
                className="mi-progress__track"
                role="progressbar"
                aria-valuenow={progressPercent}
                aria-valuemin={0}
                aria-valuemax={100}
              >
                <div className="mi-progress__fill" style={{ width: `${progressPercent}%` }} />
              </div>
            </div>
          </section>

          <div className="mi-workspace">
            <QuestionNavigator
              questions={questions}
              currentIndex={currentIndex}
              answersMap={answersMap}
              onSelect={setCurrentIndex}
              disabled={submitting}
            />

            <section className="mi-card mi-question-panel">
              <div className="mi-question-panel__head">
                <div className="mi-chip-group">
                  <span className="mi-chip">{currentQuestion.topic}</span>
                  <InterviewStatusBadge value={currentQuestion.difficulty} />
                </div>
                <span className="mi-marks">{currentQuestion.maxMarks} marks</span>
              </div>

              <h2 className="mi-question-text">
                Q{currentIndex + 1}. {currentQuestion.questionText}
              </h2>

              <label htmlFor={`answer-${currentQuestion.questionId}`} className="mi-label">
                Your Answer
              </label>
              <textarea
                id={`answer-${currentQuestion.questionId}`}
                className="mi-textarea"
                rows={7}
                maxLength={MAX_ANSWER_LENGTH}
                placeholder="Write a clear, structured technical answer..."
                value={answersMap[currentQuestion.questionId] || ''}
                onChange={(e) => handleAnswerChange(currentQuestion.questionId, e.target.value)}
                disabled={isReadOnly || submitting}
              />
              <div className="mi-textarea-meta">
                <span>
                  {(answersMap[currentQuestion.questionId] || '').length}/{MAX_ANSWER_LENGTH} characters
                </span>
                {isReadOnly && (
                  <span>Read-only: interview is {interview.status.replace('_', ' ')}</span>
                )}
              </div>

              <div className="mi-actions">
                <button
                  type="button"
                  className="mi-btn mi-btn--ghost"
                  onClick={() => setCurrentIndex((idx) => Math.max(0, idx - 1))}
                  disabled={currentIndex === 0 || submitting}
                >
                  Previous
                </button>

                <div className="mi-actions__right">
                  {currentIndex < questions.length - 1 ? (
                    <button
                      type="button"
                      className="mi-btn mi-btn--primary"
                      onClick={() => setCurrentIndex((idx) => Math.min(questions.length - 1, idx + 1))}
                      disabled={submitting}
                    >
                      Next
                    </button>
                  ) : !isReadOnly ? (
                    <button
                      type="button"
                      className="mi-btn mi-btn--submit"
                      onClick={handleOpenSubmitConfirmation}
                      disabled={submitting}
                    >
                      {submitting ? 'Submitting...' : 'Submit Interview'}
                    </button>
                  ) : null}
                </div>
              </div>
            </section>
          </div>
        </>
      )}

      {showConfirmModal && (
        <div className="mi-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="mi-confirm-title">
          <div className="mi-modal">
            <h2 id="mi-confirm-title">Confirm Interview Submission</h2>
            <p>
              You have answered <strong>{answeredCount} of {questions.length}</strong> questions for{' '}
              <strong>{interview?.technology}</strong>. Once submitted, your answers are locked and sent
              to your trainer for evaluation.
            </p>
            <div className="mi-modal__actions">
              <button
                type="button"
                className="mi-btn mi-btn--ghost"
                onClick={() => setShowConfirmModal(false)}
                disabled={submitting}
              >
                Cancel
              </button>
              <button
                type="button"
                className="mi-btn mi-btn--submit"
                onClick={handleConfirmSubmit}
                disabled={submitting}
              >
                {submitting ? 'Submitting...' : 'Confirm & Submit'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
