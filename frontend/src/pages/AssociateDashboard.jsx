import React, { useCallback, useEffect, useState } from 'react';
import SkillComparison from '../components/associate/SkillComparison';
import SkillForm from '../components/associate/SkillForm';
import SkillList from '../components/associate/SkillList';
import AssociateProfile from './AssociateProfile';
import AssociateRegistration from './AssociateRegistration';
import associateService from '../services/associateService';
import {
    compareAssociateAndAccountSkills,
    getEmploymentStatusLabel,
} from '../utils/proficiency';
import '../styles/associate.css';

/**
 * Unified Associate Dashboard combining profile registration/management,
 * technical skill CRUD (proficiency 1-5), and account skill gap comparison.
 */
export default function AssociateDashboard({
    userId = null,
    associateId: initialAssociateId = null,
    availableAccounts: providedAccounts,
    onFetchAccounts,
}) {
    const [activeTab, setActiveTab] = useState('profile');
    const [profilesList, setProfilesList] = useState([]);
    const [activeProfile, setActiveProfile] = useState(null);
    const [skills, setSkills] = useState([]);
    const [accounts, setAccounts] = useState(providedAccounts || []);

    const [loadingProfile, setLoadingProfile] = useState(true);
    const [profileError, setProfileError] = useState('');
    const [needsRegistration, setNeedsRegistration] = useState(false);

    const [editingSkill, setEditingSkill] = useState(null);
    const [savingSkill, setSavingSkill] = useState(false);
    const [deletingSkillId, setDeletingSkillId] = useState(null);
    const [skillError, setSkillError] = useState('');
    const [skillFieldErrors, setSkillFieldErrors] = useState(null);
    const [skillNotice, setSkillNotice] = useState('');

    const [compareAccountId, setCompareAccountId] = useState('');
    const [analysis, setAnalysis] = useState(null);
    const [loadingAnalysis, setLoadingAnalysis] = useState(false);
    const [analysisError, setAnalysisError] = useState('');
    const [analysisErrorStatus, setAnalysisErrorStatus] = useState(0);

    const setLoadedProfile = useCallback((loaded) => {
        setActiveProfile(loaded);
        setSkills(loaded?.skills || []);
        setNeedsRegistration(!loaded);
        setCompareAccountId(
            loaded?.selectedAccountId ? String(loaded.selectedAccountId) : ''
        );
    }, []);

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
                }
            } catch (error) {
                if (!cancelled) {
                    setAccounts([]);
                }
            }
        };
        loadAccounts();
        return () => {
            cancelled = true;
        };
    }, [providedAccounts, onFetchAccounts]);

    const loadInitialProfile = useCallback(async () => {
        setLoadingProfile(true);
        setProfileError('');

        try {
            if (initialAssociateId) {
                const loaded = await associateService.getProfileById(initialAssociateId);
                setLoadedProfile(loaded);
                return;
            }
            if (userId) {
                try {
                    const loaded = await associateService.getProfileByUserId(userId);
                    setLoadedProfile(loaded);
                } catch (error) {
                    if (error.status === 404) {
                        setLoadedProfile(null);
                    } else {
                        throw error;
                    }
                }
                return;
            }

            const all = await associateService.getAllProfiles();
            const list = Array.isArray(all) ? all : [];
            setProfilesList(list);
            setLoadedProfile(list[0] || null);
        } catch (error) {
            setProfileError(error.message || 'Unable to load associate data.');
        } finally {
            setLoadingProfile(false);
        }
    }, [initialAssociateId, userId, setLoadedProfile]);

    useEffect(() => {
        loadInitialProfile();
    }, [loadInitialProfile]);

    const loadAnalysis = useCallback(async () => {
        if (!activeProfile?.id) {
            setAnalysis(null);
            return;
        }
        const targetId = compareAccountId ? Number(compareAccountId) : activeProfile.selectedAccountId;
        if (!targetId) {
            setAnalysis(null);
            setAnalysisError('');
            setAnalysisErrorStatus(0);
            return;
        }

        setLoadingAnalysis(true);
        setAnalysisError('');
        setAnalysisErrorStatus(0);

        try {
            const result = await associateService.getSkillAnalysis(activeProfile.id, targetId);
            setAnalysis(result);
        } catch (error) {
            const matchedAccount = accounts.find((acc) => Number(acc.id) === Number(targetId));
            const fallbackRequired =
                matchedAccount?.requiredSkills || matchedAccount?.skills || null;

            if (error.status === 503 && Array.isArray(fallbackRequired)) {
                const clientComparison = compareAssociateAndAccountSkills(skills, fallbackRequired);
                setAnalysis({
                    associateId: activeProfile.id,
                    associateName: activeProfile.fullName,
                    accountId: matchedAccount.id,
                    accountName: matchedAccount.accountName,
                    ...clientComparison,
                });
                setAnalysisError('');
                setAnalysisErrorStatus(0);
            } else {
                setAnalysis(null);
                setAnalysisError(error.message || 'Failed to compute skill gap analysis.');
                setAnalysisErrorStatus(error.status || 0);
            }
        } finally {
            setLoadingAnalysis(false);
        }
    }, [activeProfile, compareAccountId, accounts, skills]);

    useEffect(() => {
        if (activeTab === 'comparison') {
            loadAnalysis();
        }
    }, [activeTab, loadAnalysis]);

    const handleRegistered = (created) => {
        setLoadedProfile(created);
        setProfilesList((prev) => [created, ...prev]);
        setActiveTab('skills');
    };

    const handleProfileUpdated = (updated) => {
        setLoadedProfile(updated);
        setProfilesList((prev) =>
            prev.map((item) => (item.id === updated.id ? updated : item))
        );
    };

    const handleProfileDeleted = (deletedId) => {
        const remaining = profilesList.filter((item) => item.id !== deletedId);
        setProfilesList(remaining);
        setLoadedProfile(remaining[0] || null);
    };

    const handleSwitchAssociate = async (event) => {
        const nextId = Number(event.target.value);
        if (!nextId) {
            return;
        }
        setLoadingProfile(true);
        try {
            const loaded = await associateService.getProfileById(nextId);
            setLoadedProfile(loaded);
            setEditingSkill(null);
            setSkillNotice('');
        } catch (error) {
            setProfileError(error.message || 'Failed to switch associate profile.');
        } finally {
            setLoadingProfile(false);
        }
    };

    const handleSkillSubmit = async (payload) => {
        if (!activeProfile?.id) {
            return;
        }
        setSavingSkill(true);
        setSkillError('');
        setSkillFieldErrors(null);
        setSkillNotice('');

        try {
            if (editingSkill?.id) {
                const updatedSkill = await associateService.updateSkill(
                    activeProfile.id,
                    editingSkill.id,
                    payload
                );
                const nextSkills = skills
                    .map((item) => (item.id === updatedSkill.id ? updatedSkill : item))
                    .sort((a, b) => a.skillName.localeCompare(b.skillName));
                setSkills(nextSkills);
                setActiveProfile((prev) => (prev ? { ...prev, skills: nextSkills } : prev));
                setEditingSkill(null);
                setSkillNotice(`Updated skill "${updatedSkill.skillName}".`);
            } else {
                const createdSkill = await associateService.addSkill(activeProfile.id, payload);
                const nextSkills = [...skills, createdSkill].sort((a, b) =>
                    a.skillName.localeCompare(b.skillName)
                );
                setSkills(nextSkills);
                setActiveProfile((prev) => (prev ? { ...prev, skills: nextSkills } : prev));
                setSkillNotice(`Added skill "${createdSkill.skillName}".`);
            }
        } catch (error) {
            setSkillError(error.message || 'Failed to save skill.');
            setSkillFieldErrors(error.fieldErrors || null);
        } finally {
            setSavingSkill(false);
        }
    };

    const handleDeleteSkill = async (skillId) => {
        if (!activeProfile?.id) {
            return;
        }
        setDeletingSkillId(skillId);
        setSkillError('');
        setSkillNotice('');

        try {
            await associateService.removeSkill(activeProfile.id, skillId);
            const nextSkills = skills.filter((item) => item.id !== skillId);
            setSkills(nextSkills);
            setActiveProfile((prev) => (prev ? { ...prev, skills: nextSkills } : prev));
            if (editingSkill?.id === skillId) {
                setEditingSkill(null);
            }
            setSkillNotice('Skill removed successfully.');
        } catch (error) {
            setSkillError(error.message || 'Failed to remove skill.');
        } finally {
            setDeletingSkillId(null);
        }
    };

    if (loadingProfile) {
        return (
            <div className="pd-assoc-shell">
                <div className="pd-assoc-card pd-assoc-loading">Loading Associate Portal...</div>
            </div>
        );
    }

    if (profileError) {
        return (
            <div className="pd-assoc-shell">
                <div className="pd-assoc-alert pd-assoc-alert-error" role="alert">
                    {profileError}
                </div>
            </div>
        );
    }

    return (
        <div className="pd-assoc-shell">
            <div className="pd-assoc-header">
                <div>
                    <h1 className="pd-assoc-title">Associate Readiness Profile</h1>
                    {activeProfile ? (
                        <p className="pd-assoc-subtitle">
                            {activeProfile.fullName} · {activeProfile.email} ·{' '}
                            {getEmploymentStatusLabel(activeProfile.employmentStatus)} ·{' '}
                            <strong>{skills.length}</strong> skills
                        </p>
                    ) : (
                        <p className="pd-assoc-subtitle">
                            Register an associate profile to track skills and account skill gaps.
                        </p>
                    )}
                </div>

                {!userId && !initialAssociateId && profilesList.length > 0 && (
                    <div style={{ display: 'flex', gap: '8px', alignItems: 'center', flexWrap: 'wrap' }}>
                        <select
                            aria-label="Select Associate"
                            className="pd-assoc-select"
                            style={{ width: 'auto', minWidth: '220px' }}
                            value={activeProfile?.id || ''}
                            onChange={handleSwitchAssociate}
                        >
                            {profilesList.map((item) => (
                                <option key={item.id} value={item.id}>
                                    {item.fullName} (#{item.id})
                                </option>
                            ))}
                        </select>
                        <button
                            type="button"
                            className="pd-assoc-btn pd-assoc-btn-secondary pd-assoc-btn-sm"
                            onClick={() => {
                                setNeedsRegistration(true);
                                setActiveTab('register');
                            }}
                        >
                            + Register New
                        </button>
                    </div>
                )}
            </div>

            <nav className="pd-assoc-tabs" aria-label="Associate module sections">
                <button
                    type="button"
                    className={`pd-assoc-tab ${
                        activeTab === 'profile' || (needsRegistration && activeTab !== 'register')
                            ? 'is-active'
                            : ''
                    }`}
                    onClick={() => {
                        setNeedsRegistration(!activeProfile);
                        setActiveTab('profile');
                    }}
                >
                    {activeProfile ? 'Profile & Account' : 'Register Profile'}
                </button>
                <button
                    type="button"
                    className={`pd-assoc-tab ${activeTab === 'skills' ? 'is-active' : ''}`}
                    disabled={!activeProfile}
                    onClick={() => {
                        setNeedsRegistration(false);
                        setActiveTab('skills');
                    }}
                >
                    Technical Skills ({skills.length})
                </button>
                <button
                    type="button"
                    className={`pd-assoc-tab ${activeTab === 'comparison' ? 'is-active' : ''}`}
                    disabled={!activeProfile}
                    onClick={() => {
                        setNeedsRegistration(false);
                        setActiveTab('comparison');
                    }}
                >
                    Skill Gap Comparison
                </button>
            </nav>

            {(needsRegistration || !activeProfile || activeTab === 'register') && (
                <AssociateRegistration
                    defaultUserId={userId || ''}
                    lockUserId={Boolean(userId)}
                    availableAccounts={accounts}
                    onFetchAccounts={onFetchAccounts}
                    onRegistered={handleRegistered}
                />
            )}

            {!needsRegistration && activeProfile && activeTab === 'profile' && (
                <AssociateProfile
                    profile={activeProfile}
                    availableAccounts={accounts}
                    onFetchAccounts={onFetchAccounts}
                    onProfileUpdated={handleProfileUpdated}
                    onProfileDeleted={handleProfileDeleted}
                />
            )}

            {!needsRegistration && activeProfile && activeTab === 'skills' && (
                <div>
                    {skillNotice && (
                        <div className="pd-assoc-alert pd-assoc-alert-success" role="status">
                            {skillNotice}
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
            )}

            {!needsRegistration && activeProfile && activeTab === 'comparison' && (
                <div>
                    <div className="pd-assoc-card">
                        <div className="pd-assoc-card-header" style={{ marginBottom: 0 }}>
                            <div>
                                <h2 className="pd-assoc-card-title">Comparison Target Account</h2>
                                <p className="pd-assoc-subtitle">
                                    Uses the associate's selected client account or an explicit preview account.
                                </p>
                            </div>
                            <div style={{ display: 'flex', gap: '8px', alignItems: 'center', flexWrap: 'wrap' }}>
                                <select
                                    aria-label="Comparison Client Account"
                                    className="pd-assoc-select"
                                    style={{ width: 'auto', minWidth: '220px' }}
                                    value={compareAccountId}
                                    onChange={(e) => setCompareAccountId(e.target.value)}
                                >
                                    <option value="">-- Use Profile Selected Account --</option>
                                    {accounts.map((acc) => (
                                        <option key={acc.id} value={acc.id}>
                                            {acc.accountName || `Account #${acc.id}`}
                                        </option>
                                    ))}
                                </select>
                                <button
                                    type="button"
                                    className="pd-assoc-btn pd-assoc-btn-primary pd-assoc-btn-sm"
                                    onClick={loadAnalysis}
                                    disabled={loadingAnalysis}
                                >
                                    Compare Skills
                                </button>
                            </div>
                        </div>
                    </div>

                    <SkillComparison
                        analysis={analysis}
                        loading={loadingAnalysis}
                        error={analysisError}
                        errorStatus={analysisErrorStatus}
                        onRefresh={loadAnalysis}
                    />
                </div>
            )}
        </div>
    );
}
