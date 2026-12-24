import React, { useEffect, useState } from 'react';
import { PROFICIENCY_LEVELS } from '../../utils/proficiency';

function buildSkillState(initialSkill) {
    return {
        skillName: initialSkill?.skillName ?? '',
        proficiencyLevel: String(initialSkill?.proficiencyLevel ?? 3),
        yearsOfExperience: String(initialSkill?.yearsOfExperience ?? '1'),
    };
}

/**
 * Form for adding or updating an associate's technical skill and proficiency level (1-5).
 */
export default function SkillForm({
    initialSkill = null,
    submitting = false,
    serverError = '',
    serverFieldErrors = null,
    onSubmit,
    onCancelEdit,
}) {
    const isEditing = Boolean(initialSkill?.id);
    const [form, setForm] = useState(() => buildSkillState(initialSkill));
    const [errors, setErrors] = useState({});

    useEffect(() => {
        setForm(buildSkillState(initialSkill));
        setErrors({});
    }, [initialSkill]);

    const mergedError = (field) => errors[field] || serverFieldErrors?.[field] || '';

    const handleChange = (event) => {
        const { name, value } = event.target;
        setForm((prev) => ({ ...prev, [name]: value }));
        if (errors[name]) {
            setErrors((prev) => ({ ...prev, [name]: '' }));
        }
    };

    const validate = () => {
        const nextErrors = {};
        const skillName = form.skillName.trim();
        if (!skillName) {
            nextErrors.skillName = 'Skill name is required.';
        } else if (skillName.length > 100) {
            nextErrors.skillName = 'Skill name must not exceed 100 characters.';
        }

        const level = Number(form.proficiencyLevel);
        if (!Number.isInteger(level) || level < 1 || level > 5) {
            nextErrors.proficiencyLevel = 'Proficiency level must be between 1 and 5.';
        }

        const years = form.yearsOfExperience === '' ? 0 : Number(form.yearsOfExperience);
        if (Number.isNaN(years) || years < 0 || years > 60) {
            nextErrors.yearsOfExperience = 'Years of experience must be between 0 and 60.';
        }

        setErrors(nextErrors);
        return Object.keys(nextErrors).length === 0;
    };

    const handleSubmit = (event) => {
        event.preventDefault();
        if (!validate() || !onSubmit) {
            return;
        }
        onSubmit({
            skillName: form.skillName.trim(),
            proficiencyLevel: Number(form.proficiencyLevel),
            yearsOfExperience:
                form.yearsOfExperience === '' ? 0 : Number(form.yearsOfExperience),
        });
    };

    const selectedLevelMeta = PROFICIENCY_LEVELS.find(
        (item) => String(item.level) === String(form.proficiencyLevel)
    );

    return (
        <form className="pd-assoc-card" onSubmit={handleSubmit} noValidate>
            <div className="pd-assoc-card-header">
                <h2 className="pd-assoc-card-title">
                    {isEditing ? `Update Skill: ${initialSkill.skillName}` : 'Add Technical Skill'}
                </h2>
            </div>

            {serverError && (
                <div className="pd-assoc-alert pd-assoc-alert-error" role="alert">
                    {serverError}
                </div>
            )}

            <div className="pd-assoc-grid-3">
                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="skill-name-input">
                        Skill Name <span className="pd-assoc-required">*</span>
                    </label>
                    <input
                        id="skill-name-input"
                        name="skillName"
                        type="text"
                        className={`pd-assoc-input ${mergedError('skillName') ? 'has-error' : ''}`}
                        value={form.skillName}
                        onChange={handleChange}
                        disabled={submitting}
                        placeholder="e.g. Spring Boot"
                    />
                    {mergedError('skillName') && (
                        <span className="pd-assoc-field-error">{mergedError('skillName')}</span>
                    )}
                </div>

                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="skill-proficiency-select">
                        Proficiency Level (1-5) <span className="pd-assoc-required">*</span>
                    </label>
                    <select
                        id="skill-proficiency-select"
                        name="proficiencyLevel"
                        className={`pd-assoc-select ${mergedError('proficiencyLevel') ? 'has-error' : ''}`}
                        value={form.proficiencyLevel}
                        onChange={handleChange}
                        disabled={submitting}
                    >
                        {PROFICIENCY_LEVELS.map((item) => (
                            <option key={item.level} value={item.level}>
                                {item.level} - {item.label}
                            </option>
                        ))}
                    </select>
                    {mergedError('proficiencyLevel') ? (
                        <span className="pd-assoc-field-error">
                            {mergedError('proficiencyLevel')}
                        </span>
                    ) : (
                        selectedLevelMeta && (
                            <span className="pd-assoc-hint">{selectedLevelMeta.description}</span>
                        )
                    )}
                </div>

                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="skill-years-input">
                        Years of Experience
                    </label>
                    <input
                        id="skill-years-input"
                        name="yearsOfExperience"
                        type="number"
                        min="0"
                        max="60"
                        step="0.5"
                        className={`pd-assoc-input ${mergedError('yearsOfExperience') ? 'has-error' : ''}`}
                        value={form.yearsOfExperience}
                        onChange={handleChange}
                        disabled={submitting}
                    />
                    {mergedError('yearsOfExperience') && (
                        <span className="pd-assoc-field-error">
                            {mergedError('yearsOfExperience')}
                        </span>
                    )}
                </div>
            </div>

            <div className="pd-assoc-actions">
                <button
                    type="submit"
                    className="pd-assoc-btn pd-assoc-btn-primary"
                    disabled={submitting}
                >
                    {submitting
                        ? isEditing
                            ? 'Updating Skill...'
                            : 'Adding Skill...'
                        : isEditing
                          ? 'Update Skill'
                          : 'Add Skill'}
                </button>
                {isEditing && onCancelEdit && (
                    <button
                        type="button"
                        className="pd-assoc-btn pd-assoc-btn-secondary"
                        onClick={onCancelEdit}
                        disabled={submitting}
                    >
                        Cancel Edit
                    </button>
                )}
            </div>
        </form>
    );
}
