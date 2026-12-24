import React, { useState } from 'react';
import { getProficiencyLabel } from '../../utils/proficiency';

function ProficiencyMeter({ level }) {
    const numeric = Number(level || 0);
    return (
        <span style={{ display: 'inline-flex', alignItems: 'center' }}>
            <span className="pd-assoc-meter" aria-hidden="true">
                {[1, 2, 3, 4, 5].map((pip) => (
                    <span
                        key={pip}
                        className={`pd-assoc-meter-pip ${pip <= numeric ? 'is-filled' : ''}`}
                    />
                ))}
            </span>
            <span className="pd-assoc-badge pd-assoc-badge-level">
                {numeric}/5 · {getProficiencyLabel(numeric)}
            </span>
        </span>
    );
}

/**
 * Displays an associate's existing technical skills with edit and confirmed delete actions.
 */
export default function SkillList({
    skills = [],
    loading = false,
    deletingId = null,
    onEdit,
    onDelete,
}) {
    const [confirmingId, setConfirmingId] = useState(null);

    if (loading) {
        return <div className="pd-assoc-card pd-assoc-loading">Loading technical skills...</div>;
    }

    if (!skills || skills.length === 0) {
        return (
            <div className="pd-assoc-card">
                <div className="pd-assoc-empty">
                    No technical skills added yet. Use the form above to add skills and set proficiency levels (1–5).
                </div>
            </div>
        );
    }

    const handleConfirmDelete = (skillId) => {
        setConfirmingId(null);
        if (onDelete) {
            onDelete(skillId);
        }
    };

    return (
        <div className="pd-assoc-card">
            <div className="pd-assoc-card-header">
                <h2 className="pd-assoc-card-title">Existing Technical Skills ({skills.length})</h2>
            </div>

            <div className="pd-assoc-table-wrap">
                <table className="pd-assoc-table">
                    <thead>
                        <tr>
                            <th>Skill</th>
                            <th>Proficiency (1–5)</th>
                            <th>Experience</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        {skills.map((skill) => {
                            const isConfirming = confirmingId === skill.id;
                            const isDeleting = deletingId === skill.id;
                            return (
                                <tr key={skill.id}>
                                    <td>
                                        <strong>{skill.skillName}</strong>
                                    </td>
                                    <td>
                                        <ProficiencyMeter level={skill.proficiencyLevel} />
                                    </td>
                                    <td>{skill.yearsOfExperience ?? 0} yrs</td>
                                    <td>
                                        <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
                                            {onEdit && (
                                                <button
                                                    type="button"
                                                    className="pd-assoc-btn pd-assoc-btn-secondary pd-assoc-btn-sm"
                                                    onClick={() => onEdit(skill)}
                                                    disabled={isDeleting}
                                                >
                                                    Edit
                                                </button>
                                            )}

                                            {onDelete && !isConfirming && (
                                                <button
                                                    type="button"
                                                    className="pd-assoc-btn pd-assoc-btn-danger pd-assoc-btn-sm"
                                                    onClick={() => setConfirmingId(skill.id)}
                                                    disabled={isDeleting}
                                                >
                                                    Remove
                                                </button>
                                            )}

                                            {onDelete && isConfirming && (
                                                <>
                                                    <button
                                                        type="button"
                                                        className="pd-assoc-btn pd-assoc-btn-danger pd-assoc-btn-sm"
                                                        onClick={() => handleConfirmDelete(skill.id)}
                                                        disabled={isDeleting}
                                                    >
                                                        {isDeleting ? 'Removing...' : 'Confirm Remove'}
                                                    </button>
                                                    <button
                                                        type="button"
                                                        className="pd-assoc-btn pd-assoc-btn-secondary pd-assoc-btn-sm"
                                                        onClick={() => setConfirmingId(null)}
                                                        disabled={isDeleting}
                                                    >
                                                        Cancel
                                                    </button>
                                                </>
                                            )}
                                        </div>
                                    </td>
                                </tr>
                            );
                        })}
                    </tbody>
                </table>
            </div>
        </div>
    );
}
