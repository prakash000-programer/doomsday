/**
 * Proficiency scale (1-5), employment status metadata, and skill gap helpers
 * aligned with com.prepdeploy.service.ProficiencyScale and SkillAnalysisService.
 */

export const PROFICIENCY_LEVELS = [
    { level: 1, label: 'Awareness', description: 'Basic conceptual understanding' },
    { level: 2, label: 'Beginner', description: 'Foundational syntax and guided usage' },
    { level: 3, label: 'Intermediate', description: 'Independent feature implementation' },
    { level: 4, label: 'Advanced', description: 'Production design and debugging' },
    { level: 5, label: 'Expert', description: 'Architecture mastery and mentoring' },
];

export const EMPLOYMENT_STATUSES = [
    { value: 'ACTIVE', label: 'Active' },
    { value: 'BENCH', label: 'Bench' },
    { value: 'IN_TRAINING', label: 'In Training' },
    { value: 'DEPLOYED', label: 'Deployed' },
    { value: 'INACTIVE', label: 'Inactive' },
];

export function getProficiencyLabel(level) {
    const numeric = Number(level);
    if (numeric === 0) {
        return 'Not Added';
    }
    const match = PROFICIENCY_LEVELS.find((item) => item.level === numeric);
    return match ? match.label : 'Unknown';
}

export function getEmploymentStatusLabel(status) {
    const match = EMPLOYMENT_STATUSES.find((item) => item.value === status);
    return match ? match.label : status || 'Active';
}

export function recommendationForGap(gap) {
    if (gap <= 0) {
        return 'Skill requirement satisfied.';
    }
    if (gap === 1) {
        return 'Intermediate revision recommended.';
    }
    if (gap === 2) {
        return 'Structured practice recommended.';
    }
    return 'Beginner-to-advanced learning path recommended.';
}

export function calculateCoveragePercentage(satisfiedCount, totalRequired) {
    if (!totalRequired || totalRequired <= 0) {
        return 0;
    }
    return Math.round(((satisfiedCount * 100) / totalRequired) * 100) / 100;
}

/**
 * Pure comparison helper matching SkillAnalysisService logic for UI previews
 * and client-side verification when backend analysis results are unavailable.
 */
export function compareAssociateAndAccountSkills(existingSkills = [], requiredSkills = []) {
    const skillMap = new Map();
    existingSkills.forEach((skill) => {
        if (skill?.skillName) {
            skillMap.set(skill.skillName.trim().toLowerCase(), skill);
        }
    });

    const sortedRequired = [...requiredSkills].sort((a, b) => {
        if (Boolean(a.critical) !== Boolean(b.critical)) {
            return a.critical ? -1 : 1;
        }
        return (a.skillName || '').localeCompare(b.skillName || '', undefined, {
            sensitivity: 'base',
        });
    });

    let satisfiedSkillsCount = 0;
    let weakSkillsCount = 0;
    const missingSkills = [];
    const criticalSkillGaps = [];

    const skills = sortedRequired.map((req) => {
        const key = (req.skillName || '').trim().toLowerCase();
        const existing = skillMap.get(key);
        const currentLevel = existing ? Number(existing.proficiencyLevel || 0) : 0;
        const requiredLevel = Number(req.requiredLevel || 1);
        const gap = requiredLevel - currentLevel;

        let status = 'WEAK';
        if (gap <= 0) {
            status = 'SATISFIED';
            satisfiedSkillsCount += 1;
        } else if (currentLevel === 0) {
            status = 'MISSING';
        } else {
            weakSkillsCount += 1;
        }

        const item = {
            skillName: req.skillName,
            requiredLevel,
            requiredLevelLabel: getProficiencyLabel(requiredLevel),
            currentLevel,
            currentLevelLabel: getProficiencyLabel(currentLevel),
            gap,
            critical: Boolean(req.critical),
            status,
            recommendation: recommendationForGap(gap),
        };

        if (status === 'MISSING') {
            missingSkills.push(item);
        }
        if (item.critical && gap > 0) {
            criticalSkillGaps.push(item);
        }

        return item;
    });

    return {
        totalRequiredSkills: sortedRequired.length,
        satisfiedSkillsCount,
        weakSkillsCount,
        missingSkillsCount: missingSkills.length,
        criticalGapsCount: criticalSkillGaps.length,
        skillCoveragePercentage: calculateCoveragePercentage(
            satisfiedSkillsCount,
            sortedRequired.length
        ),
        skills,
        existingSkills,
        missingSkills,
        criticalSkillGaps,
    };
}
