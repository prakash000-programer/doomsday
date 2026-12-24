import React, { useEffect, useState } from 'react';
import { EMPLOYMENT_STATUSES } from '../../utils/proficiency';

const PHONE_REGEX = /^[0-9+()\-\s]{7,30}$/;
const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function buildInitialState(initialValues, defaultUserId) {
    return {
        userId: initialValues?.userId ?? defaultUserId ?? '',
        selectedAccountId: initialValues?.selectedAccountId ?? '',
        fullName: initialValues?.fullName ?? '',
        email: initialValues?.email ?? '',
        phone: initialValues?.phone ?? '',
        location: initialValues?.location ?? '',
        designation: initialValues?.designation ?? '',
        department: initialValues?.department ?? '',
        education: initialValues?.education ?? '',
        experienceYears: initialValues?.experienceYears ?? '0',
        employmentStatus: initialValues?.employmentStatus ?? 'ACTIVE',
    };
}

/**
 * Reusable registration and profile edit form for Associate personal,
 * professional, and target client account fields.
 */
export default function AssociateForm({
    initialValues = null,
    mode = 'create',
    defaultUserId = '',
    lockUserId = false,
    availableAccounts = [],
    accountsUnavailableMessage = '',
    submitting = false,
    serverError = '',
    serverFieldErrors = null,
    onSubmit,
    onCancel,
}) {
    const isCreate = mode === 'create';
    const [form, setForm] = useState(() => buildInitialState(initialValues, defaultUserId));
    const [errors, setErrors] = useState({});

    useEffect(() => {
        setForm(buildInitialState(initialValues, defaultUserId));
        setErrors({});
    }, [initialValues, defaultUserId, mode]);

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

        if (isCreate) {
            const parsedUserId = Number(form.userId);
            if (form.userId === '' || !Number.isInteger(parsedUserId) || parsedUserId <= 0) {
                nextErrors.userId = 'Valid numeric User ID is required.';
            }
        }

        const fullName = form.fullName.trim();
        if (!fullName) {
            nextErrors.fullName = 'Full name is required.';
        } else if (fullName.length > 150) {
            nextErrors.fullName = 'Full name must not exceed 150 characters.';
        }

        const email = form.email.trim();
        if (!email) {
            nextErrors.email = 'Email is required.';
        } else if (!EMAIL_REGEX.test(email) || email.length > 150) {
            nextErrors.email = 'Please enter a valid email address.';
        }

        const phone = form.phone.trim();
        if (phone && !PHONE_REGEX.test(phone)) {
            nextErrors.phone = 'Phone must be 7-30 valid characters (digits, +, -, (), space).';
        }

        if (form.location.trim().length > 120) {
            nextErrors.location = 'Location must not exceed 120 characters.';
        }
        if (form.designation.trim().length > 120) {
            nextErrors.designation = 'Designation must not exceed 120 characters.';
        }
        if (form.department.trim().length > 120) {
            nextErrors.department = 'Department must not exceed 120 characters.';
        }
        if (form.education.trim().length > 200) {
            nextErrors.education = 'Education must not exceed 200 characters.';
        }

        const exp = form.experienceYears === '' ? 0 : Number(form.experienceYears);
        if (Number.isNaN(exp) || exp < 0 || exp > 60) {
            nextErrors.experienceYears = 'Experience years must be between 0 and 60.';
        }

        setErrors(nextErrors);
        return Object.keys(nextErrors).length === 0;
    };

    const handleSubmit = (event) => {
        event.preventDefault();
        if (!validate() || !onSubmit) {
            return;
        }

        const selectedAccountValue =
            form.selectedAccountId !== '' && form.selectedAccountId !== null
                ? Number(form.selectedAccountId)
                : null;

        const payload = {
            selectedAccountId: selectedAccountValue,
            fullName: form.fullName.trim(),
            email: form.email.trim(),
            phone: form.phone.trim(),
            location: form.location.trim(),
            designation: form.designation.trim(),
            department: form.department.trim(),
            education: form.education.trim(),
            experienceYears: form.experienceYears === '' ? 0 : Number(form.experienceYears),
            employmentStatus: form.employmentStatus || 'ACTIVE',
        };

        if (isCreate) {
            payload.userId = Number(form.userId);
        }

        onSubmit(payload);
    };

    const selectedMissingFromList =
        form.selectedAccountId !== '' &&
        form.selectedAccountId !== null &&
        !availableAccounts.some((acc) => String(acc.id) === String(form.selectedAccountId));

    return (
        <form className="pd-assoc-card" onSubmit={handleSubmit} noValidate>
            <div className="pd-assoc-card-header">
                <h2 className="pd-assoc-card-title">
                    {isCreate ? 'Register Associate Profile' : 'Edit Associate Profile'}
                </h2>
            </div>

            {serverError && (
                <div className="pd-assoc-alert pd-assoc-alert-error" role="alert">
                    {serverError}
                </div>
            )}

            <h3 className="pd-assoc-section-title">Account Mapping</h3>
            <div className="pd-assoc-grid-2" style={{ marginBottom: '20px' }}>
                {isCreate && (
                    <div className="pd-assoc-field">
                        <label className="pd-assoc-label" htmlFor="assoc-user-id">
                            App User ID <span className="pd-assoc-required">*</span>
                        </label>
                        <input
                            id="assoc-user-id"
                            name="userId"
                            type="number"
                            min="1"
                            step="1"
                            className={`pd-assoc-input ${mergedError('userId') ? 'has-error' : ''}`}
                            value={form.userId}
                            onChange={handleChange}
                            disabled={lockUserId || submitting}
                            placeholder="e.g. 1"
                        />
                        {mergedError('userId') ? (
                            <span className="pd-assoc-field-error">{mergedError('userId')}</span>
                        ) : (
                            <span className="pd-assoc-hint">
                                Links 1-to-1 with authenticated user (app_user.id).
                            </span>
                        )}
                    </div>
                )}

                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="assoc-selected-account">
                        Target Client Account
                    </label>
                    <select
                        id="assoc-selected-account"
                        name="selectedAccountId"
                        className={`pd-assoc-select ${mergedError('selectedAccountId') ? 'has-error' : ''}`}
                        value={form.selectedAccountId}
                        onChange={handleChange}
                        disabled={submitting}
                    >
                        <option value="">-- Not Selected --</option>
                        {selectedMissingFromList && (
                            <option value={form.selectedAccountId}>
                                Account #{form.selectedAccountId} (currently selected)
                            </option>
                        )}
                        {availableAccounts.map((account) => (
                            <option key={account.id} value={account.id}>
                                {account.accountName || `Account #${account.id}`}
                            </option>
                        ))}
                    </select>
                    {mergedError('selectedAccountId') ? (
                        <span className="pd-assoc-field-error">
                            {mergedError('selectedAccountId')}
                        </span>
                    ) : accountsUnavailableMessage ? (
                        <span className="pd-assoc-hint">{accountsUnavailableMessage}</span>
                    ) : (
                        <span className="pd-assoc-hint">
                            Client accounts are supplied by the Account Configuration module (/api/v1/accounts).
                        </span>
                    )}
                </div>
            </div>

            <h3 className="pd-assoc-section-title">Personal Information</h3>
            <div className="pd-assoc-grid-2" style={{ marginBottom: '20px' }}>
                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="assoc-full-name">
                        Full Name <span className="pd-assoc-required">*</span>
                    </label>
                    <input
                        id="assoc-full-name"
                        name="fullName"
                        type="text"
                        className={`pd-assoc-input ${mergedError('fullName') ? 'has-error' : ''}`}
                        value={form.fullName}
                        onChange={handleChange}
                        disabled={submitting}
                        placeholder="e.g. Aarav Sharma"
                    />
                    {mergedError('fullName') && (
                        <span className="pd-assoc-field-error">{mergedError('fullName')}</span>
                    )}
                </div>

                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="assoc-email">
                        Email <span className="pd-assoc-required">*</span>
                    </label>
                    <input
                        id="assoc-email"
                        name="email"
                        type="email"
                        className={`pd-assoc-input ${mergedError('email') ? 'has-error' : ''}`}
                        value={form.email}
                        onChange={handleChange}
                        disabled={submitting}
                        placeholder="e.g. aarav@example.com"
                    />
                    {mergedError('email') && (
                        <span className="pd-assoc-field-error">{mergedError('email')}</span>
                    )}
                </div>

                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="assoc-phone">
                        Phone
                    </label>
                    <input
                        id="assoc-phone"
                        name="phone"
                        type="text"
                        className={`pd-assoc-input ${mergedError('phone') ? 'has-error' : ''}`}
                        value={form.phone}
                        onChange={handleChange}
                        disabled={submitting}
                        placeholder="e.g. +91 9876543210"
                    />
                    {mergedError('phone') && (
                        <span className="pd-assoc-field-error">{mergedError('phone')}</span>
                    )}
                </div>

                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="assoc-location">
                        Location
                    </label>
                    <input
                        id="assoc-location"
                        name="location"
                        type="text"
                        className={`pd-assoc-input ${mergedError('location') ? 'has-error' : ''}`}
                        value={form.location}
                        onChange={handleChange}
                        disabled={submitting}
                        placeholder="e.g. Bengaluru"
                    />
                    {mergedError('location') && (
                        <span className="pd-assoc-field-error">{mergedError('location')}</span>
                    )}
                </div>
            </div>

            <h3 className="pd-assoc-section-title">Professional Information</h3>
            <div className="pd-assoc-grid-3">
                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="assoc-designation">
                        Designation
                    </label>
                    <input
                        id="assoc-designation"
                        name="designation"
                        type="text"
                        className={`pd-assoc-input ${mergedError('designation') ? 'has-error' : ''}`}
                        value={form.designation}
                        onChange={handleChange}
                        disabled={submitting}
                        placeholder="e.g. Software Engineer"
                    />
                    {mergedError('designation') && (
                        <span className="pd-assoc-field-error">{mergedError('designation')}</span>
                    )}
                </div>

                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="assoc-department">
                        Department
                    </label>
                    <input
                        id="assoc-department"
                        name="department"
                        type="text"
                        className={`pd-assoc-input ${mergedError('department') ? 'has-error' : ''}`}
                        value={form.department}
                        onChange={handleChange}
                        disabled={submitting}
                        placeholder="e.g. Cloud & Java Practice"
                    />
                    {mergedError('department') && (
                        <span className="pd-assoc-field-error">{mergedError('department')}</span>
                    )}
                </div>

                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="assoc-education">
                        Education
                    </label>
                    <input
                        id="assoc-education"
                        name="education"
                        type="text"
                        className={`pd-assoc-input ${mergedError('education') ? 'has-error' : ''}`}
                        value={form.education}
                        onChange={handleChange}
                        disabled={submitting}
                        placeholder="e.g. B.Tech Computer Science"
                    />
                    {mergedError('education') && (
                        <span className="pd-assoc-field-error">{mergedError('education')}</span>
                    )}
                </div>

                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="assoc-experience">
                        Experience (Years)
                    </label>
                    <input
                        id="assoc-experience"
                        name="experienceYears"
                        type="number"
                        min="0"
                        max="60"
                        step="0.5"
                        className={`pd-assoc-input ${mergedError('experienceYears') ? 'has-error' : ''}`}
                        value={form.experienceYears}
                        onChange={handleChange}
                        disabled={submitting}
                    />
                    {mergedError('experienceYears') && (
                        <span className="pd-assoc-field-error">
                            {mergedError('experienceYears')}
                        </span>
                    )}
                </div>

                <div className="pd-assoc-field">
                    <label className="pd-assoc-label" htmlFor="assoc-status">
                        Employment Status
                    </label>
                    <select
                        id="assoc-status"
                        name="employmentStatus"
                        className="pd-assoc-select"
                        value={form.employmentStatus}
                        onChange={handleChange}
                        disabled={submitting}
                    >
                        {EMPLOYMENT_STATUSES.map((item) => (
                            <option key={item.value} value={item.value}>
                                {item.label}
                            </option>
                        ))}
                    </select>
                </div>
            </div>

            <div className="pd-assoc-actions">
                <button
                    type="submit"
                    className="pd-assoc-btn pd-assoc-btn-primary"
                    disabled={submitting}
                >
                    {submitting
                        ? isCreate
                            ? 'Registering...'
                            : 'Saving Changes...'
                        : isCreate
                          ? 'Register Profile'
                          : 'Save Profile'}
                </button>
                {onCancel && (
                    <button
                        type="button"
                        className="pd-assoc-btn pd-assoc-btn-secondary"
                        onClick={onCancel}
                        disabled={submitting}
                    >
                        Cancel
                    </button>
                )}
            </div>
        </form>
    );
}
