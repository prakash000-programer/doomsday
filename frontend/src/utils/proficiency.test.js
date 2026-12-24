import { describe, expect, it } from 'vitest';
import {
    calculateCoveragePercentage,
    compareAssociateAndAccountSkills,
    getEmploymentStatusLabel,
    getProficiencyLabel,
    recommendationForGap,
} from './proficiency';

describe('proficiency utilities', () => {
    it('maps levels 0 through 5 to expected labels', () => {
        expect(getProficiencyLabel(0)).toBe('Not Added');
        expect(getProficiencyLabel(1)).toBe('Awareness');
        expect(getProficiencyLabel(2)).toBe('Beginner');
        expect(getProficiencyLabel(3)).toBe('Intermediate');
        expect(getProficiencyLabel(4)).toBe('Advanced');
        expect(getProficiencyLabel(5)).toBe('Expert');
    });

    it('returns configured recommendation rules for gap values', () => {
        expect(recommendationForGap(0)).toBe('Skill requirement satisfied.');
        expect(recommendationForGap(-1)).toBe('Skill requirement satisfied.');
        expect(recommendationForGap(1)).toBe('Intermediate revision recommended.');
        expect(recommendationForGap(2)).toBe('Structured practice recommended.');
        expect(recommendationForGap(3)).toBe('Beginner-to-advanced learning path recommended.');
    });

    it('calculates coverage percentage safely', () => {
        expect(calculateCoveragePercentage(0, 0)).toBe(0);
        expect(calculateCoveragePercentage(1, 3)).toBe(33.33);
        expect(calculateCoveragePercentage(4, 4)).toBe(100);
    });

    it('compares existing associate skills with account requirements', () => {
        const result = compareAssociateAndAccountSkills(
            [
                { id: 1, skillName: 'java', proficiencyLevel: 4 },
                { id: 2, skillName: 'Docker', proficiencyLevel: 2 },
            ],
            [
                { id: 10, skillName: 'Java', requiredLevel: 4, critical: true },
                { id: 11, skillName: 'Docker', requiredLevel: 4, critical: false },
                { id: 12, skillName: 'PostgreSQL', requiredLevel: 3, critical: true },
            ]
        );

        expect(result.totalRequiredSkills).toBe(3);
        expect(result.satisfiedSkillsCount).toBe(1);
        expect(result.weakSkillsCount).toBe(1);
        expect(result.missingSkillsCount).toBe(1);
        expect(result.criticalGapsCount).toBe(1);
        expect(result.skillCoveragePercentage).toBe(33.33);
        expect(result.missingSkills[0].skillName).toBe('PostgreSQL');
        expect(result.criticalSkillGaps[0].skillName).toBe('PostgreSQL');
        expect(getEmploymentStatusLabel('IN_TRAINING')).toBe('In Training');
    });
});
