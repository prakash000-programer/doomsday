import { describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen } from '@testing-library/react';
import AssociateForm from './AssociateForm';
import SkillForm from './SkillForm';
import SkillList from './SkillList';
import SkillComparison from './SkillComparison';

describe('Member 2 Associate React Components', () => {
    it('validates required registration fields in AssociateForm', () => {
        const onSubmit = vi.fn();
        render(<AssociateForm mode="create" onSubmit={onSubmit} />);

        fireEvent.click(screen.getByRole('button', { name: /register profile/i }));

        expect(onSubmit).not.toHaveBeenCalled();
        expect(screen.getByText(/valid numeric user id is required/i)).toBeInTheDocument();
        expect(screen.getByText(/full name is required/i)).toBeInTheDocument();
        expect(screen.getByText(/email is required/i)).toBeInTheDocument();
    });

    it('submits SkillForm with skillName and proficiency 1-5', () => {
        const onSubmit = vi.fn();
        render(<SkillForm onSubmit={onSubmit} />);

        fireEvent.change(screen.getByLabelText(/skill name/i), {
            target: { value: 'Spring Boot' },
        });
        fireEvent.change(screen.getByLabelText(/proficiency level/i), {
            target: { value: '4' },
        });
        fireEvent.change(screen.getByLabelText(/years of experience/i), {
            target: { value: '2.5' },
        });

        fireEvent.click(screen.getByRole('button', { name: /add skill/i }));

        expect(onSubmit).toHaveBeenCalledWith({
            skillName: 'Spring Boot',
            proficiencyLevel: 4,
            yearsOfExperience: 2.5,
        });
    });

    it('requires inline confirmation before removing a skill in SkillList', () => {
        const onDelete = vi.fn();
        render(
            <SkillList
                skills={[
                    {
                        id: 9,
                        skillName: 'PostgreSQL',
                        proficiencyLevel: 3,
                        yearsOfExperience: 1.5,
                    },
                ]}
                onDelete={onDelete}
            />
        );

        fireEvent.click(screen.getByRole('button', { name: /^remove$/i }));
        expect(onDelete).not.toHaveBeenCalled();

        fireEvent.click(screen.getByRole('button', { name: /confirm remove/i }));
        expect(onDelete).toHaveBeenCalledWith(9);
    });

    it('renders and filters required vs existing comparison in SkillComparison', () => {
        const analysis = {
            associateId: 1,
            associateName: 'Aarav Sharma',
            accountId: 2,
            accountName: 'FinTech Core',
            totalRequiredSkills: 2,
            satisfiedSkillsCount: 1,
            weakSkillsCount: 0,
            missingSkillsCount: 1,
            criticalGapsCount: 1,
            skillCoveragePercentage: 50,
            existingSkills: [
                { id: 1, skillName: 'Java', proficiencyLevel: 4, proficiencyLabel: 'Advanced' },
            ],
            missingSkills: [
                {
                    skillName: 'Kafka',
                    requiredLevel: 4,
                    requiredLevelLabel: 'Advanced',
                    currentLevel: 0,
                    currentLevelLabel: 'Not Added',
                    gap: 4,
                    critical: true,
                    status: 'MISSING',
                    recommendation: 'Beginner-to-advanced learning path recommended.',
                },
            ],
            criticalSkillGaps: [{ skillName: 'Kafka' }],
            skills: [
                {
                    skillName: 'Java',
                    requiredLevel: 4,
                    requiredLevelLabel: 'Advanced',
                    currentLevel: 4,
                    currentLevelLabel: 'Advanced',
                    gap: 0,
                    critical: true,
                    status: 'SATISFIED',
                    recommendation: 'Skill requirement satisfied.',
                },
                {
                    skillName: 'Kafka',
                    requiredLevel: 4,
                    requiredLevelLabel: 'Advanced',
                    currentLevel: 0,
                    currentLevelLabel: 'Not Added',
                    gap: 4,
                    critical: true,
                    status: 'MISSING',
                    recommendation: 'Beginner-to-advanced learning path recommended.',
                },
            ],
        };

        render(<SkillComparison analysis={analysis} />);

        expect(screen.getByText(/50%/)).toBeInTheDocument();
        expect(screen.getByText(/skill requirement satisfied\./i)).toBeInTheDocument();

        fireEvent.click(screen.getByRole('button', { name: /^missing$/i }));
        expect(
            screen.getByText(/beginner-to-advanced learning path recommended\./i)
        ).toBeInTheDocument();
        expect(screen.queryByText(/skill requirement satisfied\./i)).not.toBeInTheDocument();
    });
});
