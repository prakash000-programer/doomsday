-- Useful checks after using the app:
--   docker compose exec -T db psql -U prepdeploy -d prepdeploy < database/verification_queries.sql

\echo 'Questions by technology and topic'
SELECT technology, topic, count(*) AS questions, sum(marks) AS marks
FROM assessment_question GROUP BY technology, topic ORDER BY technology, topic;

\echo 'Latest results'
SELECT r.id, a.title, r.associate_id, r.marks_obtained, r.total_marks, r.score_percentage, r.submitted_at
FROM assessment_result r JOIN assessment a ON a.id = r.assessment_id
ORDER BY r.submitted_at DESC LIMIT 10;

\echo 'Weak topics'
SELECT r.associate_id, r.id AS result_id, t.technology, t.topic, t.score_percentage, t.recommendation
FROM assessment_topic_result t JOIN assessment_result r ON r.id = t.assessment_result_id
WHERE t.weak_topic ORDER BY r.id DESC, t.score_percentage;

\echo 'Topic marks must add up to the total of each result (expect 0 rows)'
SELECT r.id FROM assessment_result r JOIN assessment_topic_result t ON t.assessment_result_id = r.id
GROUP BY r.id HAVING sum(t.marks_obtained) <> r.marks_obtained OR sum(t.total_marks) <> r.total_marks;

\echo 'Skill gaps of associate 101 for account 201'
SELECT s.skill_name, s.required_level, COALESCE(a.current_level, 0) AS current_level,
       s.required_level - COALESCE(a.current_level, 0) AS skill_gap
FROM account_skill s
LEFT JOIN associate_skill a ON a.associate_id = 101 AND lower(a.skill_name) = lower(s.skill_name)
WHERE s.account_id = 201 ORDER BY skill_gap DESC;
