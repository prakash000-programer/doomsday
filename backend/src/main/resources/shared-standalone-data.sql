-- Demo people, accounts and skills (fictional). "standalone" profile only.

INSERT INTO app_user (id, full_name, email) VALUES
    (1, 'Priya Raman',   'priya.raman@example.com'),
    (2, 'Arjun Mehta',   'arjun.mehta@example.com'),
    (3, 'Sara Thomas',   'sara.thomas@example.com')
ON CONFLICT DO NOTHING;

INSERT INTO associate_profile (id, user_id) VALUES (101, 1), (102, 2), (103, 3)
ON CONFLICT DO NOTHING;

INSERT INTO client_account (id, account_name) VALUES
    (201, 'Meridian Bank'),
    (202, 'Northline Retail')
ON CONFLICT DO NOTHING;

INSERT INTO account_skill (account_id, skill_name, required_level) VALUES
    (201, 'Java', 4), (201, 'Spring Boot', 3), (201, 'SQL', 3), (201, 'React', 2), (201, 'Docker', 2),
    (202, 'React', 4), (202, 'Java', 2), (202, 'SQL', 2), (202, 'Git', 3)
ON CONFLICT DO NOTHING;

-- Priya has no Spring Boot or Docker skill on record: the service treats that as level 0.
INSERT INTO associate_skill (associate_id, skill_name, current_level) VALUES
    (101, 'Java', 2), (101, 'SQL', 4), (101, 'React', 1), (101, 'Git', 3),
    (102, 'Java', 4), (102, 'Spring Boot', 3), (102, 'SQL', 3), (102, 'React', 2), (102, 'Docker', 2),
    (103, 'React', 3), (103, 'SQL', 1)
ON CONFLICT DO NOTHING;

-- Rows above use fixed ids, so move the id counters past them.
SELECT setval('app_user_id_seq', GREATEST((SELECT max(id) FROM app_user), (SELECT last_value FROM app_user_id_seq)));
SELECT setval('associate_profile_id_seq', GREATEST((SELECT max(id) FROM associate_profile), (SELECT last_value FROM associate_profile_id_seq)));
SELECT setval('client_account_id_seq', GREATEST((SELECT max(id) FROM client_account), (SELECT last_value FROM client_account_id_seq)));
