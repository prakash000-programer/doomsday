package com.prepdeploy.integration;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * TEMPORARY read-only adapter over the shared tables. It uses SQL instead of JPA entities so
 * that this module does not duplicate the AccountSkill and AssociateSkill classes of the team.
 *
 * <p>If the team's column names differ from docs/DATABASE_SCHEMA.md, this is the only Java
 * class to edit.
 */
@Repository
public class JdbcSharedDataGateway implements SharedDataGateway {

    private static final String ASSOCIATE_SQL = """
            SELECT p.id, u.full_name AS name
            FROM associate_profile p JOIN app_user u ON u.id = p.user_id
            """;
    private static final String ACCOUNT_SQL = "SELECT id, account_name AS name FROM client_account ";

    private final JdbcClient jdbcClient;

    public JdbcSharedDataGateway(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Optional<NamedReference> findAssociate(Long associateId) {
        return jdbcClient.sql(ASSOCIATE_SQL + "WHERE p.id = :id")
                .param("id", associateId)
                .query(NamedReference.class)
                .optional();
    }

    @Override
    public Optional<NamedReference> findAccount(Long accountId) {
        return jdbcClient.sql(ACCOUNT_SQL + "WHERE id = :id")
                .param("id", accountId)
                .query(NamedReference.class)
                .optional();
    }

    @Override
    public List<NamedReference> findAllAssociates() {
        return jdbcClient.sql(ASSOCIATE_SQL + "ORDER BY u.full_name, p.id")
                .query(NamedReference.class)
                .list();
    }

    @Override
    public List<NamedReference> findAllAccounts() {
        return jdbcClient.sql(ACCOUNT_SQL + "ORDER BY account_name, id")
                .query(NamedReference.class)
                .list();
    }

    @Override
    public List<SkillLevel> findRequiredSkills(Long accountId) {
        return jdbcClient.sql("""
                        SELECT skill_name, required_level AS level
                        FROM account_skill WHERE account_id = :id ORDER BY skill_name
                        """)
                .param("id", accountId)
                .query(SkillLevel.class)
                .list();
    }

    @Override
    public List<SkillLevel> findAssociateSkills(Long associateId) {
        return jdbcClient.sql("""
                        SELECT skill_name, current_level AS level
                        FROM associate_skill WHERE associate_id = :id ORDER BY skill_name
                        """)
                .param("id", associateId)
                .query(SkillLevel.class)
                .list();
    }
}
