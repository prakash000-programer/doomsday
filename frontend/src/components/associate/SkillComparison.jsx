import React, { useMemo, useState } from 'react';
import { getProficiencyLabel } from '../../utils/proficiency';

function StatusBadge({ status }) {
    if (status === 'SATISFIED') {
        return <span className="pd-assoc-badge pd-assoc-badge-satisfied">Satisfied</span>;
    }
    if (status === 'MISSING') {
        return <span className="pd-assoc-badge pd-assoc-badge-missing">Missing</span>;
    }
    return <span className="pd-assoc-badge pd-assoc-badge-weak">Weak</span>;
}

function LevelCell({ level, label }) {
    const resolvedLabel = label || getProficiencyLabel(level);
    return (
        <span>
            <strong>{level}</strong>/5 ({resolvedLabel})
        </span>
    );
}

/**
 * Displays skill gap comparison between an associate's existing skills
 * and the selected client account's required skills (proficiency scale 1-5).
 */
export default function SkillComparison({
    analysis = null,
    loading = false,
    error = '',
    errorStatus = 0,
    onRefresh,
}) {
    const [statusFilter, setStatusFilter] = useState('ALL');

    const filteredSkills = useMemo(() => {
        const items = analysis?.skills || [];
        if (statusFilter === 'ALL') {
            return items;
        }
        return items.filter((item) => item.status === statusFilter);
    }, [analysis, statusFilter]);

    if (loading) {
        return <div className="pd-assoc-card pd-assoc-loading">Analyzing skill gaps...</div>;
    }

    if (error) {
        const isIntegrationMissing = errorStatus === 503;
        return (
            <div
                className={`pd-assoc-alert ${
                    isIntegrationMissing ? 'pd-assoc-alert-warning' : 'pd-assoc-alert-error'
                }`}
                role="alert"
            >
                <strong>
                    {isIntegrationMissing
                        ? 'Client Account Integration Pending:'
                        : 'Skill Analysis Notice:'}
                </strong>{' '}
                {error}
                {onRefresh && (
                    <div className="pd-assoc-actions">
                        <button
                            type="button"
                            className="pd-assoc-btn pd-assoc-btn-secondary pd-assoc-btn-sm"
                            onClick={onRefresh}
                        >
                            Retry Analysis
                        </button>
                    </div>
                )}
            </div>
        );
    }

    if (!analysis) {
        return (
            <div className="pd-assoc-card">
                <div className="pd-assoc-empty">
                    Select a client account on the associate profile to compare required vs. existing skills.
                </div>
            </div>
        );
    }

    const coverage = Number(analysis.skillCoveragePercentage ?? 0);
    const missingSkills = analysis.missingSkills || [];
    const criticalGaps = analysis.criticalSkillGaps || [];
    const existingSkills = analysis.existingSkills || [];

    return (
        <div>
            <div className="pd-assoc-card">
                <div className="pd-assoc-card-header">
                    <div>
                        <h2 className="pd-assoc-card-title">
                            Skill Gap Analysis — {analysis.accountName || `Account #${analysis.accountId}`}
                        </h2>
                        <p className="pd-assoc-subtitle">
                            Comparing existing skills for {analysis.associateName || `Associate #${analysis.associateId}`} against required proficiency (1–5).
                        </p>
                    </div>
                    {onRefresh && (
                        <button
                            type="button"
                            className="pd-assoc-btn pd-assoc-btn-secondary pd-assoc-btn-sm"
                            onClick={onRefresh}
                        >
                            Refresh Analysis
                        </button>
                    )}
                </div>

                <div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', fontWeight: 600 }}>
                        <span>Skill Coverage</span>
                        <span>{coverage}%</span>
                    </div>
                    <div
                        className="pd-assoc-progress-track"
                        role="progressbar"
                        aria-valuenow={coverage}
                        aria-valuemin={0}
                        aria-valuemax={100}
                    >
                        <div
                            className="pd-assoc-progress-fill"
                            style={{ width: `${Math.min(Math.max(coverage, 0), 100)}%` }}
                        />
                    </div>
                </div>
            </div>

            <div className="pd-assoc-kpi-grid">
                <div className="pd-assoc-kpi">
                    <span className="pd-assoc-kpi-label">Required Skills</span>
                    <span className="pd-assoc-kpi-value">{analysis.totalRequiredSkills ?? 0}</span>
                </div>
                <div className="pd-assoc-kpi">
                    <span className="pd-assoc-kpi-label">Satisfied</span>
                    <span className="pd-assoc-kpi-value">{analysis.satisfiedSkillsCount ?? 0}</span>
                </div>
                <div className="pd-assoc-kpi">
                    <span className="pd-assoc-kpi-label">Weak Skills</span>
                    <span className="pd-assoc-kpi-value">{analysis.weakSkillsCount ?? 0}</span>
                </div>
                <div className="pd-assoc-kpi">
                    <span className="pd-assoc-kpi-label">Missing Skills</span>
                    <span className="pd-assoc-kpi-value">{analysis.missingSkillsCount ?? 0}</span>
                </div>
                <div className="pd-assoc-kpi">
                    <span className="pd-assoc-kpi-label">Critical Gaps</span>
                    <span className="pd-assoc-kpi-value">{analysis.criticalGapsCount ?? 0}</span>
                </div>
            </div>

            {criticalGaps.length > 0 && (
                <div className="pd-assoc-alert pd-assoc-alert-warning" role="status">
                    <strong>Critical Skill Gaps ({criticalGaps.length}):</strong>{' '}
                    {criticalGaps.map((item) => item.skillName).join(', ')}
                </div>
            )}

            <div className="pd-assoc-grid-2" style={{ marginBottom: '20px' }}>
                <div className="pd-assoc-card" style={{ marginBottom: 0 }}>
                    <h3 className="pd-assoc-section-title">
                        Associate Existing Skills ({existingSkills.length})
                    </h3>
                    {existingSkills.length === 0 ? (
                        <p className="pd-assoc-hint">No skills recorded on associate profile yet.</p>
                    ) : (
                        <div className="pd-assoc-chips">
                            {existingSkills.map((skill) => (
                                <span key={skill.id || skill.skillName} className="pd-assoc-chip">
                                    <strong>{skill.skillName}</strong>
                                    <span>
                                        {skill.proficiencyLevel}/5 (
                                        {skill.proficiencyLabel || getProficiencyLabel(skill.proficiencyLevel)})
                                    </span>
                                </span>
                            ))}
                        </div>
                    )}
                </div>

                <div className="pd-assoc-card" style={{ marginBottom: 0 }}>
                    <h3 className="pd-assoc-section-title">
                        Missing Account Skills ({missingSkills.length})
                    </h3>
                    {missingSkills.length === 0 ? (
                        <p className="pd-assoc-hint">No completely missing skills for this account.</p>
                    ) : (
                        <div className="pd-assoc-chips">
                            {missingSkills.map((skill) => (
                                <span
                                    key={skill.skillName}
                                    className="pd-assoc-badge pd-assoc-badge-missing"
                                >
                                    {skill.skillName} (Needs {skill.requiredLevel}/5)
                                </span>
                            ))}
                        </div>
                    )}
                </div>
            </div>

            <div className="pd-assoc-card">
                <div className="pd-assoc-card-header">
                    <h3 className="pd-assoc-card-title">Required vs. Existing Skill Matrix</h3>
                    <div style={{ display: 'flex', gap: '6px', flexWrap: 'wrap' }}>
                        {['ALL', 'SATISFIED', 'WEAK', 'MISSING'].map((filter) => (
                            <button
                                key={filter}
                                type="button"
                                className={`pd-assoc-btn pd-assoc-btn-sm ${
                                    statusFilter === filter
                                        ? 'pd-assoc-btn-primary'
                                        : 'pd-assoc-btn-secondary'
                                }`}
                                onClick={() => setStatusFilter(filter)}
                            >
                                {filter === 'ALL'
                                    ? 'All'
                                    : filter.charAt(0) + filter.slice(1).toLowerCase()}
                            </button>
                        ))}
                    </div>
                </div>

                {filteredSkills.length === 0 ? (
                    <div className="pd-assoc-empty">
                        {(analysis.skills || []).length === 0
                            ? 'This client account has no required skills configured yet.'
                            : 'No skills match the selected status filter.'}
                    </div>
                ) : (
                    <div className="pd-assoc-table-wrap">
                        <table className="pd-assoc-table">
                            <thead>
                                <tr>
                                    <th>Skill Name</th>
                                    <th>Current Proficiency</th>
                                    <th>Required Proficiency</th>
                                    <th>Gap</th>
                                    <th>Critical</th>
                                    <th>Status</th>
                                    <th>Recommendation</th>
                                </tr>
                            </thead>
                            <tbody>
                                {filteredSkills.map((item) => (
                                    <tr key={item.skillName}>
                                        <td>
                                            <strong>{item.skillName}</strong>
                                        </td>
                                        <td>
                                            <LevelCell
                                                level={item.currentLevel}
                                                label={item.currentLevelLabel}
                                            />
                                        </td>
                                        <td>
                                            <LevelCell
                                                level={item.requiredLevel}
                                                label={item.requiredLevelLabel}
                                            />
                                        </td>
                                        <td>
                                            <strong>{item.gap}</strong>
                                        </td>
                                        <td>
                                            {item.critical ? (
                                                <span className="pd-assoc-badge pd-assoc-badge-critical">
                                                    Critical
                                                </span>
                                            ) : (
                                                <span className="pd-assoc-hint">Standard</span>
                                            )}
                                        </td>
                                        <td>
                                            <StatusBadge status={item.status} />
                                        </td>
                                        <td>{item.recommendation}</td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>
        </div>
    );
}
