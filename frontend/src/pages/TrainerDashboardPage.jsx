import React, { useCallback, useEffect, useMemo, useState } from 'react';
import InterviewStatusBadge from '../components/InterviewStatusBadge';
import {
  evaluateMockInterview,
  getTrainerDashboardSummary,
  getTrainerInterviewById,
  getTrainerInterviews,
  startTrainerReview,
} from '../services/mockInterviewService';
import './TrainerDashboardPage.css';

// Placeholder trainer ID until shared Auth context is connected.
const DEFAULT_TRAINER_ID = 1;

function formatDate(value) {
  if (!value) {
    return '—';
  }
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? String(value) : date.toLocaleString();
}

export default function TrainerDashboardPage() {
  const [trainerId] = useState(DEFAULT_TRAINER_ID);
  const [summary, setSummary] = useState({
    totalAssigned: 0,
    submittedCount: 0,
    underReviewCount: 0,
    pendingCount: 0,
    evaluatedCount: 0,
  });
  const [interviews, setInterviews] = useState([]);
  const [activeTab, setActiveTab] = useState('PENDING');
  const [searchQuery, setSearchQuery] = useState('');
  const [technologyFilter, setTechnologyFilter] = useState('');

  const [selectedInterview, setSelectedInterview] = useState(null);
  const [marksMap, setMarksMap] = useState({});
  const [feedbackMap, setFeedbackMap] = useState({});
  const [overallFeedback, setOverallFeedback] = useState('');

  const [loadingList, setLoadingList] = useState(true);
  const [loadingDetail, setLoadingDetail] = useState(false);
  const [startingReview, setStartingReview] = useState(false);
  const [submittingEval, setSubmittingEval] = useState(false);
  const [error, setError] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  const hydrateEvaluationForm = useCallback((detail) => {
    setSelectedInterview(detail);
    const nextMarks = {};
    const nextFeedback = {};
    (detail.answers || []).forEach((ans) => {
      nextMarks[ans.answerId] =
        ans.marksAwarded !== null && ans.marksAwarded !== undefined ? String(ans.marksAwarded) : '';
      nextFeedback[ans.answerId] = ans.trainerFeedback || '';
    });
    setMarksMap(nextMarks);
    setFeedbackMap(nextFeedback);
    setOverallFeedback(detail.overallFeedback || '');
  }, []);

  const loadDashboard = useCallback(async () => {
    setLoadingList(true);
    setError('');
    try {
      const [summaryData, listData] = await Promise.all([
        getTrainerDashboardSummary(trainerId),
        getTrainerInterviews(trainerId),
      ]);
      setSummary(summaryData);
      setInterviews(Array.isArray(listData) ? listData : []);
    } catch (err) {
      setError(err.message || 'Unable to load trainer dashboard.');
    } finally {
      setLoadingList(false);
    }
  }, [trainerId]);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  const availableTechnologies = useMemo(() => {
    const unique = new Set(interviews.map((item) => item.technology).filter(Boolean));
    return Array.from(unique).sort();
  }, [interviews]);

  const filteredInterviews = useMemo(() => {
    const query = searchQuery.trim().toLowerCase();
    return interviews.filter((item) => {
      const matchesTab =
        activeTab === 'PENDING'
          ? item.status === 'SUBMITTED' || item.status === 'UNDER_REVIEW'
          : item.status === 'EVALUATED';
      if (!matchesTab) {
        return false;
      }
      if (technologyFilter && item.technology !== technologyFilter) {
        return false;
      }
      if (!query) {
        return true;
      }
      return (
        String(item.associateId).includes(query) ||
        String(item.id).includes(query) ||
        item.technology.toLowerCase().includes(query)
      );
    });
  }, [interviews, activeTab, searchQuery, technologyFilter]);

  const selectedAnswers = selectedInterview?.answers || [];
  const isEvaluated = selectedInterview?.status === 'EVALUATED';
  const canEvaluate =
    selectedInterview?.status === 'SUBMITTED' || selectedInterview?.status === 'UNDER_REVIEW';

  const scorePreview = useMemo(() => {
    const maxMarks = selectedAnswers.reduce((sum, ans) => sum + Number(ans.maxMarks || 0), 0);
    const obtained = selectedAnswers.reduce((sum, ans) => {
      const raw = marksMap[ans.answerId];
      const num = raw === '' || raw === undefined ? 0 : Number(raw);
      return Number.isNaN(num) ? sum : sum + num;
    }, 0);
    const percentage = maxMarks > 0 ? ((obtained / maxMarks) * 100).toFixed(2) : '0.00';
    return { obtained, maxMarks, percentage };
  }, [selectedAnswers, marksMap]);

  const handleOpenInterview = async (interviewId) => {
    setLoadingDetail(true);
    setError('');
    setSuccessMessage('');
    try {
      const detail = await getTrainerInterviewById(trainerId, interviewId);
      hydrateEvaluationForm(detail);
    } catch (err) {
      setError(err.message || 'Unable to open interview details.');
    } finally {
      setLoadingDetail(false);
    }
  };

  const handleBackToDashboard = () => {
    setSelectedInterview(null);
    setError('');
    setSuccessMessage('');
  };

  const handleStartReview = async () => {
    if (!selectedInterview || startingReview) {
      return;
    }
    setStartingReview(true);
    setError('');
    setSuccessMessage('');
    try {
      const updated = await startTrainerReview(trainerId, selectedInterview.id);
      hydrateEvaluationForm(updated);
      await loadDashboard();
    } catch (err) {
      setError(err.message || 'Failed to start interview review.');
    } finally {
      setStartingReview(false);
    }
  };

  const handleSubmitEvaluation = async (event) => {
    event.preventDefault();
    if (!selectedInterview || !canEvaluate || submittingEval) {
      return;
    }
    setError('');
    setSuccessMessage('');

    const answerEvaluations = [];
    for (let i = 0; i < selectedAnswers.length; i += 1) {
      const ans = selectedAnswers[i];
      const raw = marksMap[ans.answerId];
      if (raw === '' || raw === undefined) {
        setError(`Please enter marks for Question ${i + 1}.`);
        return;
      }
      const numericMarks = Number(raw);
      if (Number.isNaN(numericMarks) || numericMarks < 0 || numericMarks > ans.maxMarks) {
        setError(`Marks for Question ${i + 1} must be between 0 and ${ans.maxMarks}.`);
        return;
      }
      answerEvaluations.push({
        answerId: ans.answerId,
        marksAwarded: numericMarks,
        trainerFeedback: (feedbackMap[ans.answerId] || '').trim(),
      });
    }

    setSubmittingEval(true);
    try {
      const evaluated = await evaluateMockInterview(trainerId, selectedInterview.id, {
        answerEvaluations,
        overallFeedback: overallFeedback.trim(),
      });
      hydrateEvaluationForm(evaluated);
      setSuccessMessage(
        `Evaluation finalized for Interview #${evaluated.id}. Final score: ${evaluated.totalScore}%.`
      );
      await loadDashboard();
    } catch (err) {
      setError(err.message || 'Failed to submit evaluation.');
    } finally {
      setSubmittingEval(false);
    }
  };

  return (
    <div className="td-page">
      <header className="td-header">
        <div>
          <p className="td-eyebrow">PrepDeploy · Trainer Portal</p>
          <h1 className="td-title">Mock Interview Dashboard</h1>
        </div>
        {selectedInterview ? (
          <button
            type="button"
            className="mi-btn mi-btn--ghost"
            onClick={handleBackToDashboard}
            disabled={submittingEval}
          >
            Back to Dashboard
          </button>
        ) : (
          <button
            type="button"
            className="mi-btn mi-btn--ghost"
            onClick={loadDashboard}
            disabled={loadingList}
          >
            Refresh
          </button>
        )}
      </header>

      {error && (
        <div className="mi-alert mi-alert--error" role="alert">
          <span>{error}</span>
        </div>
      )}

      {successMessage && (
        <div className="mi-alert mi-alert--success" role="status">
          <span>{successMessage}</span>
        </div>
      )}

      {!selectedInterview && (
        <>
          <section className="td-summary-grid" aria-label="Interview summary">
            <article className="td-stat-card">
              <span className="mi-label">Pending Review</span>
              <strong className="td-stat-value">{summary.pendingCount}</strong>
              <span className="td-stat-note">
                {summary.submittedCount} submitted · {summary.underReviewCount} under review
              </span>
            </article>
            <article className="td-stat-card">
              <span className="mi-label">Evaluated</span>
              <strong className="td-stat-value td-stat-value--success">
                {summary.evaluatedCount}
              </strong>
              <span className="td-stat-note">Completed evaluations</span>
            </article>
            <article className="td-stat-card">
              <span className="mi-label">Total Assigned</span>
              <strong className="td-stat-value">{summary.totalAssigned}</strong>
              <span className="td-stat-note">Assigned to Trainer #{trainerId}</span>
            </article>
          </section>

          <section className="mi-card">
            <div className="td-toolbar">
              <div className="td-tabs" role="tablist">
                <button
                  type="button"
                  role="tab"
                  aria-selected={activeTab === 'PENDING'}
                  className={`td-tab ${activeTab === 'PENDING' ? 'td-tab--active' : ''}`}
                  onClick={() => setActiveTab('PENDING')}
                >
                  Pending Evaluations ({summary.pendingCount})
                </button>
                <button
                  type="button"
                  role="tab"
                  aria-selected={activeTab === 'EVALUATED'}
                  className={`td-tab ${activeTab === 'EVALUATED' ? 'td-tab--active' : ''}`}
                  onClick={() => setActiveTab('EVALUATED')}
                >
                  Evaluated ({summary.evaluatedCount})
                </button>
              </div>

              <div className="td-filters">
                <input
                  type="search"
                  className="td-input"
                  placeholder="Search by Associate ID, Interview #, or Tech"
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                />
                <select
                  className="td-select"
                  value={technologyFilter}
                  onChange={(e) => setTechnologyFilter(e.target.value)}
                  aria-label="Filter by technology"
                >
                  <option value="">All Technologies</option>
                  {availableTechnologies.map((tech) => (
                    <option key={tech} value={tech}>
                      {tech}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            {loadingList ? (
              <div className="mi-state">
                <div className="mi-spinner" aria-hidden="true" />
                <p>Loading assigned interviews...</p>
              </div>
            ) : filteredInterviews.length === 0 ? (
              <div className="mi-state">
                <p>
                  No {activeTab === 'PENDING' ? 'pending' : 'evaluated'} interviews match your
                  current filters.
                </p>
              </div>
            ) : (
              <div className="td-table-wrap">
                <table className="td-table">
                  <thead>
                    <tr>
                      <th>Interview #</th>
                      <th>Associate ID</th>
                      <th>Technology</th>
                      <th>Submitted</th>
                      <th>Status</th>
                      <th>Score</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredInterviews.map((item) => (
                      <tr key={item.id}>
                        <td>#{item.id}</td>
                        <td>Associate #{item.associateId}</td>
                        <td>{item.technology}</td>
                        <td>{formatDate(item.submittedAt)}</td>
                        <td>
                          <InterviewStatusBadge value={item.status} />
                        </td>
                        <td>
                          {item.totalScore !== null && item.totalScore !== undefined
                            ? `${item.totalScore}%`
                            : '—'}
                        </td>
                        <td>
                          <button
                            type="button"
                            className="mi-btn mi-btn--primary td-action-btn"
                            onClick={() => handleOpenInterview(item.id)}
                            disabled={loadingDetail}
                          >
                            {item.status === 'EVALUATED' ? 'View' : 'Evaluate'}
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

      {loadingDetail && (
        <div className="mi-card mi-state">
          <div className="mi-spinner" aria-hidden="true" />
          <p>Loading interview submission...</p>
        </div>
      )}

      {selectedInterview && !loadingDetail && (
        <form className="mi-card" onSubmit={handleSubmitEvaluation}>
          <div className="td-detail-head">
            <div className="mi-details__meta td-detail-meta">
              <div>
                <span className="mi-label">Interview</span>
                <strong>#{selectedInterview.id}</strong>
              </div>
              <div>
                <span className="mi-label">Associate</span>
                <strong>Associate #{selectedInterview.associateId}</strong>
              </div>
              <div>
                <span className="mi-label">Technology</span>
                <strong>{selectedInterview.technology}</strong>
              </div>
              <div>
                <span className="mi-label">Status</span>
                <div>
                  <InterviewStatusBadge value={selectedInterview.status} />
                </div>
              </div>
            </div>

            {selectedInterview.status === 'SUBMITTED' && (
              <button
                type="button"
                className="mi-btn mi-btn--ghost"
                onClick={handleStartReview}
                disabled={startingReview || submittingEval}
              >
                {startingReview ? 'Starting...' : 'Mark Under Review'}
              </button>
            )}
          </div>

          <div className="td-score-banner">
            <div>
              <span className="mi-label">
                {isEvaluated ? 'Final Persisted Score' : 'Live Score Preview (Calculated on Server)'}
              </span>
              <strong className="td-score-banner__value">
                {isEvaluated
                  ? `${selectedInterview.totalScore}%`
                  : `${scorePreview.percentage}%`}
              </strong>
            </div>
            <span className="td-score-banner__marks">
              {isEvaluated
                ? `${selectedInterview.obtainedMarks} / ${selectedInterview.maximumMarks} marks`
                : `${scorePreview.obtained.toFixed(2)} / ${scorePreview.maxMarks.toFixed(2)} marks`}
            </span>
          </div>

          <h2 className="td-answers-heading">Answer Evaluation</h2>
          <div className="td-answer-list">
            {selectedAnswers.map((ans, index) => (
              <article key={ans.answerId} className="td-answer-card">
                <div className="mi-question-panel__head">
                  <div className="mi-chip-group">
                    <span className="mi-chip">{ans.topic}</span>
                    <InterviewStatusBadge value={ans.difficulty} />
                  </div>
                  <span className="mi-marks">Max {ans.maxMarks} marks</span>
                </div>

                <h3 className="td-answer-question">
                  Q{index + 1}. {ans.questionText}
                </h3>

                <div className="td-answer-body">
                  <span className="mi-label">Associate Answer</span>
                  <p>{ans.answerText || 'No answer provided.'}</p>
                </div>

                {canEvaluate ? (
                  <div className="td-eval-inputs">
                    <div className="td-marks-field">
                      <label htmlFor={`marks-${ans.answerId}`} className="mi-label">
                        Marks Awarded (0–{ans.maxMarks})
                      </label>
                      <input
                        id={`marks-${ans.answerId}`}
                        type="number"
                        step="0.5"
                        min="0"
                        max={ans.maxMarks}
                        className="td-input td-marks-input"
                        value={marksMap[ans.answerId] ?? ''}
                        onChange={(e) =>
                          setMarksMap((prev) => ({
                            ...prev,
                            [ans.answerId]: e.target.value,
                          }))
                        }
                        disabled={submittingEval}
                        required
                      />
                    </div>
                    <div className="td-feedback-field">
                      <label htmlFor={`feedback-${ans.answerId}`} className="mi-label">
                        Question Feedback
                      </label>
                      <textarea
                        id={`feedback-${ans.answerId}`}
                        className="mi-textarea"
                        rows={2}
                        maxLength={2000}
                        placeholder="Provide constructive feedback for this answer..."
                        value={feedbackMap[ans.answerId] ?? ''}
                        onChange={(e) =>
                          setFeedbackMap((prev) => ({
                            ...prev,
                            [ans.answerId]: e.target.value,
                          }))
                        }
                        disabled={submittingEval}
                      />
                    </div>
                  </div>
                ) : (
                  <div className="td-eval-summary">
                    <span>
                      Marks Awarded: <strong>{ans.marksAwarded ?? '—'}/{ans.maxMarks}</strong>
                    </span>
                    {ans.trainerFeedback && <p>{ans.trainerFeedback}</p>}
                  </div>
                )}
              </article>
            ))}
          </div>

          <div className="td-overall-feedback">
            <label htmlFor="overall-feedback" className="mi-label">
              Overall Feedback
            </label>
            {canEvaluate ? (
              <textarea
                id="overall-feedback"
                className="mi-textarea"
                rows={4}
                maxLength={3000}
                placeholder="Summarize the associate's strengths, gaps, and next steps..."
                value={overallFeedback}
                onChange={(e) => setOverallFeedback(e.target.value)}
                disabled={submittingEval}
              />
            ) : (
              <p className="td-overall-readonly">
                {selectedInterview.overallFeedback || 'No overall feedback provided.'}
              </p>
            )}
          </div>

          {canEvaluate && (
            <div className="mi-actions">
              <button
                type="button"
                className="mi-btn mi-btn--ghost"
                onClick={handleBackToDashboard}
                disabled={submittingEval}
              >
                Cancel
              </button>
              <button
                type="submit"
                className="mi-btn mi-btn--submit"
                disabled={submittingEval}
              >
                {submittingEval ? 'Submitting Evaluation...' : 'Submit Evaluation'}
              </button>
            </div>
          )}
        </form>
      )}
    </div>
  );
}
