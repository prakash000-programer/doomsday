import { useState } from 'react';
import { createAssessment } from '../services/assessmentApi.js';
import FormField from './FormField.jsx';

/** Creates an empty assessment. Questions are added afterwards. */
export default function AssessmentForm({ onSaved, onCancel }) {
  const [form, setForm] = useState({ title: '', description: '', durationMinutes: 15 });
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);
  const fieldErrors = error?.fieldErrors ?? {};

  const bind = (name) => ({
    name,
    value: form[name],
    error: fieldErrors[name],
    onChange: (event) => setForm({ ...form, [name]: event.target.value }),
  });

  async function handleSubmit(event) {
    event.preventDefault();
    setSaving(true);
    try {
      onSaved(await createAssessment({ ...form, durationMinutes: Number(form.durationMinutes) }));
    } catch (failure) {
      setError(failure);
      setSaving(false);
    }
  }

  return (
    <form className="form" onSubmit={handleSubmit}>
      <h2>New assessment</h2>
      {error && <p className="form__error" role="alert">{error.message}</p>}
      <FormField label="Title" required maxLength={150} autoFocus {...bind('title')} />
      <FormField label="Description (optional)" maxLength={500} {...bind('description')} />
      <FormField label="Duration in minutes" type="number" min={1} max={300} required {...bind('durationMinutes')} />
      <div className="form__actions">
        <button type="submit" className="button" disabled={saving}>Create assessment</button>
        <button type="button" className="button button--quiet" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
