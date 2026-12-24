import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import AssessmentForm from '../components/AssessmentForm.jsx';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import FormField from '../components/FormField.jsx';
import QuestionForm from '../components/QuestionForm.jsx';
import StatusMessage from '../components/StatusMessage.jsx';
import { useApi } from '../hooks/useApi.js';
import { deleteQuestion, getAssessments, getQuestions } from '../services/assessmentApi.js';
import { ANSWER_OPTIONS, DIFFICULTIES, plural } from '../utils/labels.js';

const unique = (values) => [...new Set(values)].sort();

/** Question management: organise questions by assessment, technology and topic. */
export default function QuestionBankPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const filters = {
    assessmentId: searchParams.get('assessmentId') ?? '',
    technology: searchParams.get('technology') ?? '',
    topic: searchParams.get('topic') ?? '',
  };
  const { data, error, loading, reload } = useApi(
    () => Promise.all([getAssessments(), getQuestions(filters), getQuestions()]),
    [filters.assessmentId, filters.technology, filters.topic],
  );
  // editor: null | { type: 'assessment' } | { type: 'question', question? }
  const [editor, setEditor] = useState(null);
  const [deleting, setDeleting] = useState(null);
  const [deleteBusy, setDeleteBusy] = useState(false);
  const [deleteError, setDeleteError] = useState(null);
  const [notice, setNotice] = useState('');

  if (error) return <StatusMessage error={error} onRetry={reload} />;
  if (!data) return <StatusMessage>Loading questions…</StatusMessage>;

  const [assessments, questions, allQuestions] = data;
  const technologies = unique(allQuestions.map((question) => question.technology));
  const topics = unique(allQuestions
    .filter((question) => !filters.technology || question.technology === filters.technology)
    .map((question) => question.topic));

  function changeFilter(name, value) {
    const next = { ...filters, [name]: value };
    // A topic belongs to a technology, so it is cleared when the technology changes.
    if (name === 'technology') next.topic = '';
    setSearchParams(Object.fromEntries(Object.entries(next).filter(([, item]) => item)), { replace: true });
  }

  function openEditor(next) {
    setNotice('');
    setEditor(next);
    window.scrollTo({ top: 0 });
  }

  function handleSaved(message) {
    setEditor(null);
    setNotice(message);
    reload();
  }

  async function handleDelete() {
    setDeleteBusy(true);
    try {
      await deleteQuestion(deleting.questionId);
      setNotice(`Question ${deleting.questionId} deleted.`);
      setDeleteError(null);
      reload();
    } catch (failure) {
      setNotice('');
      setDeleteError(failure);
    }
    setDeleteBusy(false);
    setDeleting(null);
  }

  return (
    <div aria-busy={loading}>
      <div className="page-head">
        <div>
          <h1>Question bank</h1>
          <p className="lead">Add and organise questions by technology and topic.</p>
        </div>
        <div className="page-head__actions">
          <button
            type="button"
            className="button"
            disabled={assessments.length === 0}
            onClick={() => openEditor({ type: 'question' })}
          >
            New question
          </button>
          <button type="button" className="button button--quiet" onClick={() => openEditor({ type: 'assessment' })}>
            New assessment
          </button>
        </div>
      </div>

      <p className="notice" role="status">{notice}</p>
      {deleteError && <StatusMessage error={deleteError} />}

      {editor?.type === 'assessment' && (
        <AssessmentForm
          onCancel={() => setEditor(null)}
          onSaved={(saved) => {
            setSearchParams({ assessmentId: saved.assessmentId }, { replace: true });
            handleSaved(`${saved.title} created. Add its first question next.`);
          }}
        />
      )}
      {editor?.type === 'question' && (
        <QuestionForm
          key={editor.question?.questionId ?? 'new'}
          question={editor.question}
          assessments={assessments}
          assessmentId={filters.assessmentId}
          onCancel={() => setEditor(null)}
          onSaved={(saved) => handleSaved(`Question ${saved.questionId} saved.`)}
        />
      )}

      <div className="filters">
        <FormField
          label="Assessment"
          as="select"
          value={filters.assessmentId}
          onChange={(event) => changeFilter('assessmentId', event.target.value)}
        >
          <option value="">All assessments</option>
          {assessments.map((item) => <option key={item.assessmentId} value={item.assessmentId}>{item.title}</option>)}
        </FormField>
        <FormField
          label="Technology"
          as="select"
          value={filters.technology}
          onChange={(event) => changeFilter('technology', event.target.value)}
        >
          <option value="">All technologies</option>
          {technologies.map((item) => <option key={item}>{item}</option>)}
        </FormField>
        <FormField
          label="Topic"
          as="select"
          value={filters.topic}
          onChange={(event) => changeFilter('topic', event.target.value)}
        >
          <option value="">All topics</option>
          {topics.map((item) => <option key={item}>{item}</option>)}
        </FormField>
        <p className="filters__count">{plural(questions.length, 'question')}</p>
      </div>

      {questions.length === 0 ? (
        <StatusMessage>No questions here yet. Use New question to add one.</StatusMessage>
      ) : (
        <ul className="bank">
          {questions.map((question) => (
            <li key={question.questionId} className="bank__item">
              <details>
                <summary>
                  <span className="bank__text">{question.questionText}</span>
                  <span className="muted">
                    {question.technology}, {question.topic}, {DIFFICULTIES[question.difficultyLevel].toLowerCase()},{' '}
                    {plural(question.marks, 'mark')}
                  </span>
                </summary>
                <ol className="bank__options">
                  {ANSWER_OPTIONS.map((option) => (
                    <li key={option}>
                      <span className="bubble bubble--small" aria-hidden="true">{option}</span>
                      {question[`option${option}`]}
                    </li>
                  ))}
                </ol>
                <div className="bank__actions">
                  <button type="button" className="button button--quiet" onClick={() => openEditor({ type: 'question', question })}>
                    Edit
                  </button>
                  <button type="button" className="button button--quiet" onClick={() => setDeleting(question)}>
                    Delete
                  </button>
                </div>
              </details>
            </li>
          ))}
        </ul>
      )}

      {deleting && (
        <ConfirmDialog
          title={`Delete question ${deleting.questionId}?`}
          confirmLabel="Delete question"
          cancelLabel="Keep it"
          danger
          busy={deleteBusy}
          onConfirm={handleDelete}
          onCancel={() => setDeleting(null)}
        >
          <p>It is removed from the assessment. Results that were already submitted do not change.</p>
        </ConfirmDialog>
      )}
    </div>
  );
}
