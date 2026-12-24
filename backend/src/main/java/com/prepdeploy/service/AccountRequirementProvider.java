package com.prepdeploy.service;

import java.util.List;
import java.util.Optional;

/**
 * Integration port allowing Member 2 (Associate Profile & Skill Analysis) to read
 * client account metadata and required skills from Member 1's Client Account module
 * without creating duplicate entities or repositories.
 *
 * <p>When Member 1 merges {@code ClientAccountRepository} and
 * {@code AccountSkillRepository}, register a {@code @Component} implementing this
 * interface. {@link UnconfiguredAccountRequirementProvider} backs off automatically.</p>
 */
public interface AccountRequirementProvider {

    /**
     * Checks whether a client account with the given ID exists.
     */
    boolean accountExists(Long accountId);

    /**
     * Returns summary details for the client account, if present.
     */
    Optional<AccountSummary> getAccountSummary(Long accountId);

    /**
     * Returns all technical skill requirements configured for the client account.
     */
    List<RequiredSkill> getRequiredSkills(Long accountId);

    /**
     * Read-only view of a client account.
     */
    record AccountSummary(Long id, String accountName, String description, Double passMark) {
    }

    /**
     * Read-only view of a required skill configured on a client account.
     */
    record RequiredSkill(Long id, String skillName, int requiredLevel, boolean critical) {
    }
}
