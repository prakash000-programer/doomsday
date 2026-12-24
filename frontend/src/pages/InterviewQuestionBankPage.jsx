import React, { useCallback, useEffect, useState } from 'react';
import InterviewStatusBadge from '../components/InterviewStatusBadge';
import {
  createInterviewQuestion,
  getInterviewQuestions,
  updateInterviewQuestion,
  updateInterviewQuestionStatus,
} from '../services/mockInterviewService';
import './InterviewQuestionBankPage.css';

const EMPTY_FORM = {
  technology: '',
  topic: '',
  difficulty: 'MEDIUM',
  questionText: '',
  maxMarks: 10,
  active: true,
};

const SUGGESTED_TECHNOLOGIES = [
  'Java',
  'Spring Boot',
  'PostgreSQL',
  'SQL',
  'Docker',
  'Data Structures and Algorithms',
];

export default function InterviewQuestionBankPage() {
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  const [filterTechnology, setFilterTechnology] = useState('');
  const [filterDifficulty, setFilterDifficulty] = useState('');
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);

  const loadQuestions = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await getInterviewQuestions({
        technology: filterTechnology.trim(),
        difficulty: filterDifficulty,
      });
      setQuestions(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message || 'Unable to load interview questions.');
    } finally {
      setLoading(false);
    }
  }, [filterTechnology, filterDifficulty]);

  useEffect(() => {
    loadQuestions();
  }, [loadQuestions]);

  const resetForm = () => {
    setEditingId(null);
    setForm(EMPTY_FORM);
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    if (saving) {
      return;
    }
    setSaving(true);
    setError('');
    setSuccessMessage('');

    const payload = {
      technology: form.technology.trim(),
      topic: form.topic.trim(),
      difficulty: form.difficulty,
      questionText: form.questionText.trim(),
      maxMarks: Number(form.maxMarks),
      active: Boolean(form.active),
    };

    try {
      if (editingId) {
        await updateInterviewQuestion(editingId, payload);
        setSuccessMessage(`Question #${editingId} updated successfully.`);
      } else {
        const created = await createInterviewQuestion(payload);
        setSuccessMessage(`Question #${created.id} added to the question bank.`);
      }
      resetForm();
      await loadQuestions();
    } catch (err) {
      setError(err.message || 'Failed to save interview question.');
    } finally {
      setSaving(false);
    }
  };

  const handleEdit = (q) => {
    setEditingId(q.id);
    setForm({
      technology: q.technology,
      topic: q.topic,
      difficulty: q.difficulty,
      questionText: q.questionText,
      maxMarks: q.maxMarks,
      active: q.active,
    });
    setError('');
    setSuccessMessage('');
  };

  const handleDeactivate = async (id) => {
    setError('');
    setSuccessMessage('');
    try {
      await updateInterviewQuestionStatus(id, false);
      setSuccessMessage(`Question #${id} deactivated and hidden from active interviews.`);
      await loadQuestions();
    } catch (err) {
      setError(err.message || 'Failed to deactivate question.');
    }
  };

  return (
    <div className="qb-page">
      <header className="qb-header">
        <div>
          <p className="qb-eyebrow">PrepDeploy · Trainer Portal</p>
          <h1 className="qb-title">Interview Question Bank</h1>
        </div>
        <button type="button" className="mi-btn mi-btn--ghost" onClick={loadQuestions} disabled={loading}>
          Refresh
        </button>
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

      <div className="qb-layout">
        <form className="mi-card qb-form" onSubmit={handleSubmit}>
          <h2>{editingId ? `Edit Question #${editingId}` : 'Add New Question'}</h2>

          <label className="mi-label" htmlFor="qb-tech">Technology</label>
          <input
            id="qb-tech"
            list="qb-tech-options"
            className="td-input qb-full-input"
            value={form.technology}
            onChange={(e) => setForm((prev) => ({ ...prev, technology: e.target.value }))}
            placeholder="e.g., Java"
            required
          />
          <datalist id="qb-tech-options">
            {SUGGESTED_TECHNOLOGIES.map((tech) => (
              <option key={tech} value={tech} />
            ))}
          </datalist>

          <label className="mi-label" htmlFor="qb-topic">Topic</label>
          <input
            id="qb-topic"
            className="td-input qb-full-input"
            value={form.topic}
            onChange={(e) => setForm((prev) => ({ ...prev, topic: e.target.value }))}
            placeholder="e.g., Collections"
            required
          />

          <div className="qb-row">
            <div>
              <label className="mi-label" htmlFor="qb-difficulty">Difficulty</label>
              <select
                id="qb-difficulty"
                className="td-select qb-full-input"
                value={form.difficulty}
                onChange={(e) => setForm((prev) => ({ ...prev, difficulty: e.target.value }))}
              >
                <option value="EASY">Easy</option>
                <option value="MEDIUM">Medium</option>
                <option value="HARD">Hard</option>
              </select>
            </div>
            <div>
              <label className="mi-label" htmlFor="qb-marks">Max Marks (1–100)</label>
              <input
                id="qb-marks"
                type="number"
                min="1"
                max="100"
                className="td-input qb-full-input"
                value={form.maxMarks}
                onChange={(e) => setForm((prev) => ({ ...prev, maxMarks: e.target.value }))}
                required
              />
            </div>
          </div>

          <label className="mi-label" htmlFor="qb-text">Question Text</label>
          <textarea
            id="qb-text"
            className="mi-textarea"
            rows={4}
            maxLength={2000}
            value={form.questionText}
            onChange={(e) => setForm((prev) => ({ ...prev, questionText: e.target.value }))}
            placeholder="Write a clear technical interview question..."
            required
          />

          <div className="qb-form-actions">
            {editingId && (
              <button type="button" className="mi-btn mi-btn--ghost" onClick={resetForm} disabled={saving}>
                Cancel Edit
              </button>
            )}
            <button type="submit" className="mi-btn mi-btn--primary" disabled={saving}>
              {saving ? 'Saving...' : editingId ? 'Update Question' : 'Add Question'}
            </button>
          </div>
        </form>

        <section className="mi-card">
          <div className="qb-list-head">
            <h2>Active Questions ({questions.length})</h2>
            <div className="td-filters">
              <input
                type="search"
                className="td-input qb-filter-input"
                placeholder="Filter by technology"
                value={filterTechnology}
                onChange={(e) => setFilterTechnology(e.target.value)}
              />
              <select
                className="td-select"
                value={filterDifficulty}
                onChange={(e) => setFilterDifficulty(e.target.value)}
                aria-label="Filter by difficulty"
              >
                <option value="">All Difficulties</option>
                <option value="EASY">Easy</option>
                <option value="MEDIUM">Medium</option>
                <option value="HARD">Hard</option>
              </select>
            </div>
          </div>

          {loading ? (
            <div className="mi-state">
              <div className="mi-spinner" aria-hidden="true" />
              <p>Loading questions...</p>
            </div>
          ) : questions.length === 0 ? (
            <div className="mi-state">
              <p className="mi-muted">No active questions found for the selected filters.</p>
            </div>
          ) : (
            <div className="qb-list">
              {questions.map((q) => (
                <article key={q.id} className="qb-item">
                  <div className="mi-question-panel__head">
                    <div className="mi-chip-group">
                      <span className="mi-chip">{q.technology}</span>
                      <span className="mi-chip">{q.topic}</span>
                      <InterviewStatusBadge value={q.difficulty} />
                    </div>
                    <span className="mi-marks">{q.maxMarks} marks</span>
                  </div>
                  <p className="qb-question-text">{q.questionText}</p>
                  <div className="qb-item-actions">
                    <button type="button" className="mi-btn mi-btn--ghost qb-sm-btn" onClick={() => handleEdit(q)}>
                      Edit
                    </button>
                    <button
                      type="button"
                      className="mi-btn mi-btn--small"
                      onClick={() => handleDeactivate(q.id)}
                    >
                      Deactivate
                    </button>
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
