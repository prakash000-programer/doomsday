import { useState } from 'react';
import { createQuestion, updateQuestion } from '../services/assessmentApi.js';
import { ANSWER_OPTIONS, DIFFICULTIES } from '../utils/labels.js';
import FormField from './FormField.jsx';

const EMPTY = {
  questionText: '', technology: '', topic: '',
  optionA: '', optionB: '', optionC: '', optionD: '',
  correctAnswer: '', difficultyLevel: 'EASY', marks: 1,
};

/** Adds a question, or edits one when `question` is given. */
export default function QuestionForm({ question, assessments, assessmentId, onSaved, onCancel }) {
  const [form, setForm] = useState(() => ({
    ...EMPTY,
    assessmentId: assessmentId || assessments[0]?.assessmentId || '',
    ...question,
  }));
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);
  const fieldErrors = error?.fieldErrors ?? {};

  const bind = (name) => ({
    name,
    value: form[name],
    error: fieldErrors[name],
    required: true,
    onChange: (event) => setForm({ ...form, [name]: event.target.value }),
  });

  async function handleSubmit(event) {
    event.preventDefault();
    setSaving(true);
    // Send exactly the fields of QuestionRequest.java.
    const body = {
      assessmentId: Number(form.assessmentId),
      questionText: form.questionText,
      technology: form.technology,
      topic: form.topic,
      optionA: form.optionA,
      optionB: form.optionB,
      optionC: form.optionC,
      optionD: form.optionD,
      correctAnswer: form.correctAnswer,
      difficultyLevel: form.difficultyLevel,
      marks: Number(form.marks),
    };
    try {
      onSaved(question ? await updateQuestion(question.questionId, body) : await createQuestion(body));
    } catch (failure) {
      setError(failure);
      setSaving(false);
    }
  }

  return (
    <form className="form" onSubmit={handleSubmit}>
      <h2>{question ? `Edit question ${question.questionId}` : 'New question'}</h2>
      {error && <p className="form__error" role="alert">{error.message}</p>}
      <FormField label="Assessment" as="select" {...bind('assessmentId')}>
        {assessments.map((item) => (
          <option key={item.assessmentId} value={item.assessmentId}>{item.title}</option>
        ))}
      </FormField>
      <FormField label="Question" as="textarea" rows={3} maxLength={2000} autoFocus {...bind('questionText')} />
      <div className="form__pair">
        <FormField label="Technology" maxLength={100} {...bind('technology')} />
        <FormField label="Topic" maxLength={100} {...bind('topic')} />
      </div>
      <div className="form__pair">
        {ANSWER_OPTIONS.map((option) => (
          <FormField key={option} label={`Option ${option}`} maxLength={500} {...bind(`option${option}`)} />
        ))}
      </div>
      <div className="form__trio">
        <FormField label="Correct answer" as="select" {...bind('correctAnswer')}>
          <option value="">Choose</option>
          {ANSWER_OPTIONS.map((option) => <option key={option}>{option}</option>)}
        </FormField>
        <FormField label="Difficulty" as="select" {...bind('difficultyLevel')}>
          {Object.entries(DIFFICULTIES).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
        </FormField>
        <FormField label="Marks" type="number" min={1} max={100} {...bind('marks')} />
      </div>
      {question && (
        <p className="muted">
          The saved correct answer is never sent to the browser, so choose it again before saving.
        </p>
      )}
      <div className="form__actions">
        <button type="submit" className="button" disabled={saving}>Save question</button>
        <button type="button" className="button button--quiet" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
