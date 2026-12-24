package com.prepdeploy.service;

import com.prepdeploy.exception.AccountIntegrationUnavailableException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Fail-fast fallback registered only when Member 1 has not yet supplied a live
 * {@link AccountRequirementProvider} implementation bean.
 *
 * <p>No mock data is returned; callers receive HTTP 503 with an actionable message
 * identifying the missing integration adapter.</p>
 */
@Component
@ConditionalOnMissingBean(AccountRequirementProvider.class)
public class UnconfiguredAccountRequirementProvider implements AccountRequirementProvider {

    private static final String ERROR_MESSAGE =
        "Client Account module integration is not configured yet. "
            + "Member 1 must register a Spring bean implementing AccountRequirementProvider.";

    @Override
    public boolean accountExists(Long accountId) {
        throw new AccountIntegrationUnavailableException(ERROR_MESSAGE);
    }

    @Override
    public Optional<AccountSummary> getAccountSummary(Long accountId) {
        throw new AccountIntegrationUnavailableException(ERROR_MESSAGE);
    }

    @Override
    public List<RequiredSkill> getRequiredSkills(Long accountId) {
        throw new AccountIntegrationUnavailableException(ERROR_MESSAGE);
    }
}
