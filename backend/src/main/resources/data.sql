-- Demo assessments and questions for Member 3 (standalone profile only).
-- Loaded only when the tables are empty, so your own edits and deletions are kept.

INSERT INTO assessment (id, title, description, duration_minutes)
SELECT v.id, v.title, v.description, v.duration_minutes
FROM (VALUES
    (1, 'Core Java', 'Object-oriented design, collections, exceptions and threads.', 20),
    (2, 'Spring Boot Essentials', 'REST endpoints, dependency injection and data access.', 15),
    (3, 'SQL Fundamentals', 'Joins, aggregation and transactions.', 12),
    (4, 'React Basics', 'Components, state and hooks.', 12)
) AS v (id, title, description, duration_minutes)
WHERE NOT EXISTS (SELECT 1 FROM assessment);

INSERT INTO assessment_question
    (id, assessment_id, question_text, technology, topic, option_a, option_b, option_c, option_d, correct_answer, difficulty_level, marks)
SELECT v.*
FROM (VALUES
    (1, 1, 'Which OOP principle hides an object''s internal state and exposes it only through methods?', 'Java', 'OOP', 'Inheritance', 'Encapsulation', 'Polymorphism', 'Abstraction by inheritance', 'B', 'EASY', 1),
    (2, 1, 'Which keyword does a class use to inherit from another class?', 'Java', 'OOP', 'implements', 'inherits', 'extends', 'super', 'C', 'EASY', 1),
    (3, 1, E'A Dog class overrides Animal.speak(). What runs for this code?\n\nAnimal a = new Dog();\na.speak();', 'Java', 'OOP', 'Dog''s speak(), chosen at runtime', 'Animal''s speak(), because the variable type is Animal', 'Both methods, Animal''s first', 'Nothing, it does not compile', 'A', 'MEDIUM', 2),
    (4, 1, 'Which statement about Java interfaces (Java 8 and later) is true?', 'Java', 'OOP', 'They can have constructors', 'A class can implement only one interface', 'They cannot contain any method bodies', 'They can contain default methods with a body', 'D', 'MEDIUM', 2),
    (5, 1, 'Which collection does not allow duplicate elements?', 'Java', 'Collections', 'ArrayList', 'LinkedList', 'HashSet', 'Vector', 'C', 'EASY', 1),
    (6, 1, 'Which Map implementation keeps its keys in sorted order?', 'Java', 'Collections', 'HashMap', 'TreeMap', 'LinkedHashMap', 'Hashtable', 'B', 'MEDIUM', 2),
    (7, 1, 'You use a custom class as a HashMap key. Which methods must be overridden consistently?', 'Java', 'Collections', 'toString() and clone()', 'compareTo() and finalize()', 'wait() and notify()', 'equals() and hashCode()', 'D', 'MEDIUM', 2),
    (8, 1, 'What happens when you call list.remove(x) directly on an ArrayList inside a for-each loop over the same list?', 'Java', 'Collections', 'It usually throws ConcurrentModificationException on the next iteration', 'The loop always skips to the end safely', 'The code does not compile', 'The list is copied automatically', 'A', 'HARD', 3),
    (9, 1, 'Which block runs whether or not an exception is thrown?', 'Java', 'Exception Handling', 'catch', 'finally', 'throw', 'throws', 'B', 'EASY', 1),
    (10, 1, 'Which of these is a checked exception?', 'Java', 'Exception Handling', 'NullPointerException', 'ArithmeticException', 'IOException', 'IllegalArgumentException', 'C', 'MEDIUM', 2),
    (11, 1, 'What must a resource implement to be used in try-with-resources?', 'Java', 'Exception Handling', 'AutoCloseable', 'Serializable', 'Cloneable', 'Runnable', 'A', 'MEDIUM', 2),
    (12, 1, 'A try block has catch (Exception e) followed by catch (IOException e). What is the result?', 'Java', 'Exception Handling', 'IOException is handled by the second block', 'Both blocks run for an IOException', 'The program compiles with a warning only', 'Compilation fails because the second block is unreachable', 'D', 'HARD', 3),
    (13, 1, 'Which method starts a new thread of execution?', 'Java', 'Multithreading', 'run()', 'execute()', 'start()', 'begin()', 'C', 'EASY', 1),
    (14, 1, 'What does the synchronized keyword on an instance method lock?', 'Java', 'Multithreading', 'The whole JVM', 'The object the method is called on', 'Every object of the class', 'Only the method''s local variables', 'B', 'MEDIUM', 2),
    (15, 1, 'What does the volatile keyword guarantee for a field?', 'Java', 'Multithreading', 'Changes are visible to other threads', 'Compound operations like count++ are atomic', 'Only one thread can read it', 'The value can never change', 'A', 'MEDIUM', 2),
    (16, 1, 'Thread 1 holds lock A and waits for lock B. Thread 2 holds lock B and waits for lock A. What is this called?', 'Java', 'Multithreading', 'Starvation', 'Livelock', 'Race condition', 'Deadlock', 'D', 'HARD', 3),
    (17, 2, 'Which annotation combines @Controller and @ResponseBody?', 'Spring Boot', 'REST APIs', '@RestController', '@RequestBody', '@Service', '@EnableWebMvc', 'A', 'EASY', 1),
    (18, 2, 'Which status code best describes a successful POST that created a resource?', 'Spring Boot', 'REST APIs', '200 OK', '204 No Content', '201 Created', '302 Found', 'C', 'EASY', 1),
    (19, 2, 'Which annotation reads the 7 from the URL /assessments/7?', 'Spring Boot', 'REST APIs', '@RequestParam', '@PathVariable', '@RequestHeader', '@ModelAttribute', 'B', 'MEDIUM', 2),
    (20, 2, 'What is the default scope of a Spring bean?', 'Spring Boot', 'Dependency Injection', 'prototype', 'request', 'session', 'singleton', 'D', 'EASY', 1),
    (21, 2, 'Why is constructor injection usually preferred over field injection?', 'Spring Boot', 'Dependency Injection', 'It is the only kind Spring supports', 'Dependencies can be final and are easy to supply in tests', 'It makes every bean a prototype', 'It removes the need for a container', 'B', 'MEDIUM', 2),
    (22, 2, 'Two beans implement the same interface. Which annotation picks one by name at the injection point?', 'Spring Boot', 'Dependency Injection', '@Bean', '@Autowired', '@Qualifier', '@ComponentScan', 'C', 'MEDIUM', 2),
    (23, 2, 'Which interface gives a repository ready-made save, findById and delete methods?', 'Spring Boot', 'Spring Data JPA', 'JpaRepository', 'EntityManagerFactory', 'DataSource', 'JdbcOperations', 'A', 'EASY', 1),
    (24, 2, 'What does the repository method findByTopicAndDifficulty(...) need in order to work?', 'Spring Boot', 'Spring Data JPA', 'A handwritten SQL query', 'A stored procedure', 'An @Service implementation', 'Nothing more: Spring Data builds the query from the name', 'D', 'MEDIUM', 2),
    (25, 2, 'Loading 50 orders triggers 1 query, then 50 more to load each customer. How do you fix this N+1 problem?', 'Spring Boot', 'Spring Data JPA', 'Increase the connection pool size', 'Call flush() after each order', 'Use a fetch join or an entity graph', 'Mark the entity as @Immutable', 'C', 'HARD', 3),
    (26, 3, 'Which join returns only rows that match in both tables?', 'SQL', 'Joins', 'LEFT JOIN', 'INNER JOIN', 'FULL OUTER JOIN', 'CROSS JOIN', 'B', 'EASY', 1),
    (27, 3, 'employees LEFT JOIN departments: what appears for an employee without a department?', 'SQL', 'Joins', 'The row is dropped', 'An error is raised', 'The row repeats for each department', 'The row appears with NULL department columns', 'D', 'MEDIUM', 2),
    (28, 3, 'Table A has 4 rows and table B has 5. How many rows does A CROSS JOIN B return?', 'SQL', 'Joins', '20', '9', '5', '4', 'A', 'MEDIUM', 2),
    (29, 3, 'Which function counts every row, including rows with NULL values?', 'SQL', 'Aggregation', 'COUNT(column)', 'SUM(1, column)', 'COUNT(*)', 'MAX(*)', 'C', 'EASY', 1),
    (30, 3, 'Which clause filters groups after GROUP BY?', 'SQL', 'Aggregation', 'HAVING', 'WHERE', 'ORDER BY', 'LIMIT', 'A', 'MEDIUM', 2),
    (31, 3, 'A salary column holds 100, NULL and 200. What does AVG(salary) return?', 'SQL', 'Aggregation', '100', '150', '300', 'NULL', 'B', 'MEDIUM', 2),
    (32, 3, 'Which command undoes the changes of the current transaction?', 'SQL', 'Transactions', 'COMMIT', 'SAVEPOINT', 'GRANT', 'ROLLBACK', 'D', 'EASY', 1),
    (33, 3, 'In ACID, which property means a transaction happens completely or not at all?', 'SQL', 'Transactions', 'Atomicity', 'Consistency', 'Isolation', 'Durability', 'A', 'MEDIUM', 2),
    (34, 3, 'Transaction 1 reads data that Transaction 2 changed but has not committed. What is this called?', 'SQL', 'Transactions', 'Phantom read', 'Non-repeatable read', 'Dirty read', 'Lost index', 'C', 'HARD', 3),
    (35, 4, 'How does a parent component pass data to a child?', 'React', 'Components and Props', 'Through props', 'Through the child''s state', 'With document.getElementById', 'By importing the child''s variables', 'A', 'EASY', 1),
    (36, 4, 'Why should list items have a stable, unique key?', 'React', 'Components and Props', 'It is required for CSS styling', 'It encrypts the item data', 'It sorts the list', 'It lets React match items between renders', 'D', 'MEDIUM', 2),
    (37, 4, 'What should a component do with the props it receives?', 'React', 'Components and Props', 'Change them directly to update the parent', 'Treat them as read-only', 'Copy them to window', 'Delete them after use', 'B', 'MEDIUM', 2),
    (38, 4, 'What does useState return?', 'React', 'State', 'Only the current value', 'A Promise', 'An array with the current value and a setter', 'An object with get and set', 'C', 'EASY', 1),
    (39, 4, 'count is 0. A click handler calls setCount(count + 1) twice. What is count on the next render?', 'React', 'State', '0', '1', '2', 'undefined', 'B', 'MEDIUM', 2),
    (40, 4, 'Which is the correct way to add an item to an array held in state?', 'React', 'State', 'items.push(x)', 'items[items.length] = x; setItems(items)', 'setItems([...items, x])', 'setItems(items.push(x))', 'C', 'MEDIUM', 2),
    (41, 4, 'Where can hooks be called?', 'React', 'Hooks', 'At the top level of a function component or custom hook', 'Inside loops only', 'Inside any if statement', 'In any JavaScript function', 'A', 'EASY', 1),
    (42, 4, 'When does useEffect(fn, []) run fn in a production build?', 'React', 'Hooks', 'Before every render', 'On every state change', 'Never', 'Once, after the component first mounts', 'D', 'MEDIUM', 2),
    (43, 4, 'What is the function returned from a useEffect callback for?', 'React', 'Hooks', 'It replaces the component''s return value', 'It cleans up before the effect runs again or the component unmounts', 'It forces a re-render', 'It caches the effect''s result', 'B', 'HARD', 3)
) AS v
WHERE NOT EXISTS (SELECT 1 FROM assessment_question)
  AND (SELECT count(*) FROM assessment WHERE id BETWEEN 1 AND 4) = 4;

-- Rows above use fixed ids, so move the id counters past them.
SELECT setval('assessment_id_seq', GREATEST((SELECT max(id) FROM assessment), (SELECT last_value FROM assessment_id_seq)));
SELECT setval('assessment_question_id_seq', GREATEST((SELECT max(id) FROM assessment_question), (SELECT last_value FROM assessment_question_id_seq)));
