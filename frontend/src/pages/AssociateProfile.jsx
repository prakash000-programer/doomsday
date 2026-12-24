import React, { useCallback, useEffect, useState } from 'react';
import AssociateForm from '../components/associate/AssociateForm';
import SkillForm from '../components/associate/SkillForm';
import SkillList from '../components/associate/SkillList';
import associateService from '../services/associateService';
import { getEmploymentStatusLabel } from '../utils/proficiency';
import '../styles/associate.css';

/**
 * Page displaying an associate's personal and professional profile, client account
 * selection, profile editing/deletion, and technical skill management.
 */
export default function AssociateProfile({
    associateId: propAssociateId = null,
    userId: propUserId = null,
    profile: propProfile = null,
    availableAccounts: providedAccounts,
    onFetchAccounts,
    onProfileUpdated,
    onProfileDeleted,
}) {
    const [profile, setProfile] = useState(propProfile);
    const [skills, setSkills] = useState(propProfile?.skills || []);
    const [accounts, setAccounts] = useState(providedAccounts || []);
    const [accountsMessage, setAccountsMessage] = useState('');

    const [loading, setLoading] = useState(false);
    const [loadError, setLoadError] = useState('');
    const [notice, setNotice] = useState('');

    const [editingProfile, setEditingProfile] = useState(false);
    const [savingProfile, setSavingProfile] = useState(false);
    const [profileError, setProfileError] = useState('');
    const [profileFieldErrors, setProfileFieldErrors] = useState(null);

    const [confirmingDeleteProfile, setConfirmingDeleteProfile] = useState(false);
    const [deletingProfile, setDeletingProfile] = useState(false);

    const [accountSelectValue, setAccountSelectValue] = useState(
        propProfile?.selectedAccountId ?? ''
    );
    const [savingAccount, setSavingAccount] = useState(false);

    const [editingSkill, setEditingSkill] = useState(null);
    const [savingSkill, setSavingSkill] = useState(false);
    const [deletingSkillId, setDeletingSkillId] = useState(null);
    const [skillError, setSkillError] = useState('');
    const [skillFieldErrors, setSkillFieldErrors] = useState(null);

    const syncProfileState = useCallback((loaded) => {
        setProfile(loaded);
        setSkills(loaded?.skills || []);
        setAccountSelectValue(loaded?.selectedAccountId ?? '');
    }, []);

    useEffect(() => {
        if (propProfile) {
            syncProfileState(propProfile);
        }
    }, [propProfile, syncProfileState]);

    useEffect(() => {
        if (Array.isArray(providedAccounts)) {
            setAccounts(providedAccounts);
            return undefined;
        }

        let cancelled = false;
        const loadAccounts = async () => {
            try {
                const fetcher = onFetchAccounts || associateService.getAvailableAccounts;
                const result = await fetcher();
                if (!cancelled) {
                    setAccounts(Array.isArray(result) ? result : []);
                    setAccountsMessage('');
                }
            } catch (error) {
                if (!cancelled) {
                    setAccounts([]);
                    setAccountsMessage(
                        'Client account list unavailable until Account Configuration (/api/v1/accounts) is integrated.'
                    );
                }
            }
        };

        loadAccounts();
        return () => {
            cancelled = true;
        };
    }, [providedAccounts, onFetchAccounts]);

    const loadProfile = useCallback(async () => {
        if (propProfile && !propAssociateId && !propUserId) {
            return;
        }
        if (!propAssociateId && !propUserId) {
            return;
        }

        setLoading(true);
        setLoadError('');
        try {
            const loaded = propAssociateId
                ? await associateService.getProfileById(propAssociateId)
                : await associateService.getProfileByUserId(propUserId);
            syncProfileState(loaded);
        } catch (error) {
            setLoadError(error.message || 'Unable to load associate profile.');
        } finally {
            setLoading(false);
        }
    }, [propAssociateId, propUserId, propProfile, syncProfileState]);

    useEffect(() => {
        if (!propProfile && (propAssociateId || propUserId)) {
            loadProfile();
        }
    }, [propProfile, propAssociateId, propUserId, loadProfile]);

    const handleUpdateProfile = async (payload) => {
        if (!profile?.id) {
            return;
        }
        setSavingProfile(true);
        setProfileError('');
        setProfileFieldErrors(null);
        setNotice('');

        try {
            const updated = await associateService.updateProfile(profile.id, payload);
            syncProfileState(updated);
            setEditingProfile(false);
            setNotice('Associate profile updated successfully.');
            if (onProfileUpdated) {
                onProfileUpdated(updated);
            }
        } catch (error) {
            setProfileError(error.message || 'Failed to update profile.');
            setProfileFieldErrors(error.fieldErrors || null);
        } finally {
            setSavingProfile(false);
        }
    };

    const handleAccountSelectionSubmit = async (event) => {
        event.preventDefault();
        if (!profile?.id) {
            return;
        }
        setSavingAccount(true);
        setProfileError('');
        setNotice('');
        try {
            const nextAccountId = accountSelectValue === '' ? null : Number(accountSelectValue);
            const updated = await associateService.selectClientAccount(profile.id, nextAccountId);
            syncProfileState(updated);
            setNotice(
                nextAccountId === null
                    ? 'Target client account selection cleared.'
                    : 'Target client account updated successfully.'
            );
            if (onProfileUpdated) {
                onProfileUpdated(updated);
            }
        } catch (error) {
            setProfileError(error.message || 'Failed to update selected client account.');
        } finally {
            setSavingAccount(false);
        }
    };

    const handleDeleteProfile = async () => {
        if (!profile?.id) {
            return;
        }
        setDeletingProfile(true);
        setProfileError('');
        try {
            await associateService.deleteProfile(profile.id);
            setConfirmingDeleteProfile(false);
            if (onProfileDeleted) {
                onProfileDeleted(profile.id);
            }
            setProfile(null);
            setSkills([]);
            setNotice('Associate profile deleted successfully.');
        } catch (error) {
            setProfileError(error.message || 'Failed to delete associate profile.');
        } finally {
            setDeletingProfile(false);
        }
    };

    const handleSkillSubmit = async (skillPayload) => {
        if (!profile?.id) {
            return;
        }
        setSavingSkill(true);
        setSkillError('');
        setSkillFieldErrors(null);
        setNotice('');

        try {
            if (editingSkill?.id) {
                const updatedSkill = await associateService.updateSkill(
                    profile.id,
                    editingSkill.id,
                    skillPayload
                );
                const nextSkills = skills
                    .map((item) => (item.id === updatedSkill.id ? updatedSkill : item))
                    .sort((a, b) => a.skillName.localeCompare(b.skillName));
                setSkills(nextSkills);
                setEditingSkill(null);
                setNotice(`Updated skill "${updatedSkill.skillName}".`);
                if (onProfileUpdated) {
                    onProfileUpdated({ ...profile, skills: nextSkills });
                }
            } else {
                const createdSkill = await associateService.addSkill(profile.id, skillPayload);
                const nextSkills = [...skills, createdSkill].sort((a, b) =>
                    a.skillName.localeCompare(b.skillName)
                );
                setSkills(nextSkills);
                setNotice(`Added skill "${createdSkill.skillName}".`);
                if (onProfileUpdated) {
                    onProfileUpdated({ ...profile, skills: nextSkills });
                }
            }
        } catch (error) {
            setSkillError(error.message || 'Failed to save skill.');
            setSkillFieldErrors(error.fieldErrors || null);
        } finally {
            setSavingSkill(false);
        }
    };

    const handleDeleteSkill = async (skillId) => {
        if (!profile?.id) {
            return;
        }
        setDeletingSkillId(skillId);
        setSkillError('');
        setNotice('');

        try {
            await associateService.removeSkill(profile.id, skillId);
            const nextSkills = skills.filter((item) => item.id !== skillId);
            setSkills(nextSkills);
            if (editingSkill?.id === skillId) {
                setEditingSkill(null);
            }
            setNotice('Technical skill removed successfully.');
            if (onProfileUpdated) {
                onProfileUpdated({ ...profile, skills: nextSkills });
            }
        } catch (error) {
            setSkillError(error.message || 'Failed to remove technical skill.');
        } finally {
            setDeletingSkillId(null);
        }
    };

    if (loading) {
        return (
            <div className="pd-assoc-shell">
                <div className="pd-assoc-card pd-assoc-loading">Loading associate profile...</div>
            </div>
        );
    }

    if (loadError) {
        return (
            <div className="pd-assoc-shell">
                <div className="pd-assoc-alert pd-assoc-alert-error" role="alert">
                    {loadError}
                </div>
            </div>
        );
    }

    if (!profile) {
        return (
            <div className="pd-assoc-shell">
                {notice && (
                    <div className="pd-assoc-alert pd-assoc-alert-success" role="status">
                        {notice}
                    </div>
                )}
                <div className="pd-assoc-card">
                    <div className="pd-assoc-empty">
                        No associate profile found. Register a profile first to manage details and skills.
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="pd-assoc-shell">
            <div className="pd-assoc-header">
                <div>
                    <h1 className="pd-assoc-title">{profile.fullName}</h1>
                    <p className="pd-assoc-subtitle">
                        {profile.designation || 'Associate'} ·{' '}
                        {profile.department || 'Unassigned Department'} ·{' '}
                        {getEmploymentStatusLabel(profile.employmentStatus)}
                    </p>
                </div>

                <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
                    <button
                        type="button"
                        className="pd-assoc-btn pd-assoc-btn-secondary"
                        onClick={() => setEditingProfile((prev) => !prev)}
                    >
                        {editingProfile ? 'Close Edit Form' : 'Edit Profile'}
                    </button>

                    {!confirmingDeleteProfile ? (
                        <button
                            type="button"
                            className="pd-assoc-btn pd-assoc-btn-danger"
                            onClick={() => setConfirmingDeleteProfile(true)}
                            disabled={deletingProfile}
                        >
                            Delete Profile
                        </button>
                    ) : (
                        <>
                            <button
                                type="button"
                                className="pd-assoc-btn pd-assoc-btn-danger"
                                onClick={handleDeleteProfile}
                                disabled={deletingProfile}
                            >
                                {deletingProfile ? 'Deleting...' : 'Confirm Delete'}
                            </button>
                            <button
                                type="button"
                                className="pd-assoc-btn pd-assoc-btn-secondary"
                                onClick={() => setConfirmingDeleteProfile(false)}
                                disabled={deletingProfile}
                            >
                                Cancel
                            </button>
                        </>
                    )}
                </div>
            </div>

            {notice && (
                <div className="pd-assoc-alert pd-assoc-alert-success" role="status">
                    {notice}
                </div>
            )}

            {profileError && !editingProfile && (
                <div className="pd-assoc-alert pd-assoc-alert-error" role="alert">
                    {profileError}
                </div>
            )}

            {editingProfile ? (
                <AssociateForm
                    mode="edit"
                    initialValues={profile}
                    availableAccounts={accounts}
                    accountsUnavailableMessage={accountsMessage}
                    submitting={savingProfile}
                    serverError={profileError}
                    serverFieldErrors={profileFieldErrors}
                    onSubmit={handleUpdateProfile}
                    onCancel={() => {
                        setEditingProfile(false);
                        setProfileError('');
                        setProfileFieldErrors(null);
                    }}
                />
            ) : (
                <div className="pd-assoc-grid-2" style={{ marginBottom: '20px' }}>
                    <div className="pd-assoc-card" style={{ marginBottom: 0 }}>
                        <h2 className="pd-assoc-section-title">Personal Information</h2>
                        <p>
                            <strong>Full Name:</strong> {profile.fullName}
                        </p>
                        <p>
                            <strong>Email:</strong> {profile.email}
                        </p>
                        <p>
                            <strong>Phone:</strong> {profile.phone || 'Not provided'}
                        </p>
                        <p style={{ marginBottom: 0 }}>
                            <strong>Location:</strong> {profile.location || 'Not provided'}
                        </p>
                    </div>

                    <div className="pd-assoc-card" style={{ marginBottom: 0 }}>
                        <h2 className="pd-assoc-section-title">Professional & Account Details</h2>
                        <p>
                            <strong>Designation:</strong> {profile.designation || 'Not provided'}
                        </p>
                        <p>
                            <strong>Department:</strong> {profile.department || 'Not provided'}
                        </p>
                        <p>
                            <strong>Education:</strong> {profile.education || 'Not provided'}
                        </p>
                        <p>
                            <strong>Experience:</strong> {profile.experienceYears ?? 0} years
                        </p>
                        <p>
                            <strong>Status:</strong>{' '}
                            {getEmploymentStatusLabel(profile.employmentStatus)}
                        </p>
                        <p style={{ marginBottom: '12px' }}>
                            <strong>Selected Client Account:</strong>{' '}
                            {profile.selectedAccountName ||
                                (profile.selectedAccountId
                                    ? `Account #${profile.selectedAccountId}`
                                    : 'None selected')}
                        </p>

                        <form onSubmit={handleAccountSelectionSubmit}>
                            <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
                                <select
                                    aria-label="Target Client Account"
                                    className="pd-assoc-select"
                                    style={{ flex: '1 1 200px' }}
                                    value={accountSelectValue}
                                    onChange={(e) => setAccountSelectValue(e.target.value)}
                                    disabled={savingAccount}
                                >
                                    <option value="">-- Clear Selected Account --</option>
                                    {profile.selectedAccountId &&
                                        !accounts.some(
                                            (a) => String(a.id) === String(profile.selectedAccountId)
                                        ) && (
                                            <option value={profile.selectedAccountId}>
                                                {profile.selectedAccountName ||
                                                    `Account #${profile.selectedAccountId}`}
                                            </option>
                                        )}
                                    {accounts.map((acc) => (
                                        <option key={acc.id} value={acc.id}>
                                            {acc.accountName || `Account #${acc.id}`}
                                        </option>
                                    ))}
                                </select>
                                <button
                                    type="submit"
                                    className="pd-assoc-btn pd-assoc-btn-primary pd-assoc-btn-sm"
                                    disabled={savingAccount}
                                >
                                    {savingAccount ? 'Updating...' : 'Update Account'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            <SkillForm
                initialSkill={editingSkill}
                submitting={savingSkill}
                serverError={skillError}
                serverFieldErrors={skillFieldErrors}
                onSubmit={handleSkillSubmit}
                onCancelEdit={() => {
                    setEditingSkill(null);
                    setSkillError('');
                    setSkillFieldErrors(null);
                }}
            />

            <SkillList
                skills={skills}
                deletingId={deletingSkillId}
                onEdit={(skill) => {
                    setEditingSkill(skill);
                    setSkillError('');
                    setSkillFieldErrors(null);
                }}
                onDelete={handleDeleteSkill}
            />
        </div>
    );
}
