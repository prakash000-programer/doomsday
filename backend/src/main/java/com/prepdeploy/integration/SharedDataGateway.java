package com.prepdeploy.integration;

import java.util.List;
import java.util.Optional;

/**
 * INTEGRATION BOUNDARY. Everything Member 3 needs from Members 1 and 2 goes through here.
 *
 * <p>The services depend on this interface only. When the shared JPA entities AccountSkill and
 * AssociateSkill are available, write a second implementation that calls the team's repositories
 * and delete {@link JdbcSharedDataGateway}. No other class in this module changes.
 */
public interface SharedDataGateway {

    Optional<NamedReference> findAssociate(Long associateId);

    Optional<NamedReference> findAccount(Long accountId);

    List<NamedReference> findAllAssociates();

    List<NamedReference> findAllAccounts();

    /** Skills and minimum levels an account asks for (Member 1). */
    List<SkillLevel> findRequiredSkills(Long accountId);

    /** Skills and current levels of an associate (Member 2). */
    List<SkillLevel> findAssociateSkills(Long associateId);
}
