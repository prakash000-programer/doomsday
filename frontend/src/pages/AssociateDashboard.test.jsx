import { beforeEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import AssociateDashboard from './AssociateDashboard';
import associateService from '../services/associateService';

vi.mock('../services/associateService', () => ({
    default: {
        createProfile: vi.fn(),
        getAllProfiles: vi.fn(),
        getProfileById: vi.fn(),
        getProfileByUserId: vi.fn(),
        updateProfile: vi.fn(),
        selectClientAccount: vi.fn(),
        deleteProfile: vi.fn(),
        getSkills: vi.fn(),
        addSkill: vi.fn(),
        updateSkill: vi.fn(),
        removeSkill: vi.fn(),
        getSkillAnalysis: vi.fn(),
        getAvailableAccounts: vi.fn(),
    },
}));

describe('AssociateDashboard Page', () => {
    beforeEach(() => {
        vi.clearAllMocks();
        associateService.getAvailableAccounts.mockResolvedValue([
            { id: 5, accountName: 'Enterprise Cloud' },
        ]);
    });

    it('renders registration view when userId has no profile (404)', async () => {
        const notFound = new Error('Associate profile not found');
        notFound.status = 404;
        associateService.getProfileByUserId.mockRejectedValue(notFound);

        render(<AssociateDashboard userId={42} />);

        await waitFor(() => {
            expect(
                screen.getByRole('heading', { name: /associate registration/i })
            ).toBeInTheDocument();
        });
        expect(screen.getByLabelText(/app user id/i)).toHaveValue(42);
    });

    it('loads profile and fetches backend skill gap analysis on tab switch', async () => {
        associateService.getProfileByUserId.mockResolvedValue({
            id: 1,
            userId: 42,
            selectedAccountId: 5,
            selectedAccountName: 'Enterprise Cloud',
            fullName: 'Neha Kulkarni',
            email: 'neha@example.com',
            employmentStatus: 'ACTIVE',
            experienceYears: 3,
            skills: [
                {
                    id: 11,
                    skillName: 'Java',
                    proficiencyLevel: 4,
                    proficiencyLabel: 'Advanced',
                    yearsOfExperience: 3,
                },
            ],
        });

        associateService.getSkillAnalysis.mockResolvedValue({
            associateId: 1,
            associateName: 'Neha Kulkarni',
            accountId: 5,
            accountName: 'Enterprise Cloud',
            totalRequiredSkills: 1,
            satisfiedSkillsCount: 1,
            weakSkillsCount: 0,
            missingSkillsCount: 0,
            criticalGapsCount: 0,
            skillCoveragePercentage: 100,
            existingSkills: [
                { id: 11, skillName: 'Java', proficiencyLevel: 4, proficiencyLabel: 'Advanced' },
            ],
            missingSkills: [],
            criticalSkillGaps: [],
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
            ],
        });

        render(<AssociateDashboard userId={42} />);

        await waitFor(() => {
            expect(screen.getByText('Neha Kulkarni')).toBeInTheDocument();
        });

        fireEvent.click(screen.getByRole('button', { name: /skill gap comparison/i }));

        await waitFor(() => {
            expect(associateService.getSkillAnalysis).toHaveBeenCalledWith(1, 5);
            expect(screen.getByText(/100%/)).toBeInTheDocument();
        });
    });

    it('shows 503 integration dependency notice when account provider is unconfigured', async () => {
        associateService.getProfileByUserId.mockResolvedValue({
            id: 1,
            userId: 42,
            selectedAccountId: 5,
            fullName: 'Neha Kulkarni',
            email: 'neha@example.com',
            employmentStatus: 'ACTIVE',
            skills: [],
        });

        const serviceUnavailable = new Error(
            'Client account integration unavailable until Member 1 AccountRequirementProvider bean is registered.'
        );
        serviceUnavailable.status = 503;
        associateService.getSkillAnalysis.mockRejectedValue(serviceUnavailable);

        render(<AssociateDashboard userId={42} />);

        await waitFor(() => {
            expect(screen.getByText('Neha Kulkarni')).toBeInTheDocument();
        });

        fireEvent.click(screen.getByRole('button', { name: /skill gap comparison/i }));

        await waitFor(() => {
            expect(
                screen.getByText(/client account integration pending:/i)
            ).toBeInTheDocument();
        });
    });
});
