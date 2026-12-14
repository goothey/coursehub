INSERT INTO grade (student_name, course_id, course_title, score, semester, created_at)
SELECT student_name, course_id, course_title, score, semester, CURRENT_TIMESTAMP
FROM (VALUES
    ('Amina Yusuf', 1, 'Intro to Java Programming', 88, 'Fall 2026'),
    ('Ben Carter', 1, 'Intro to Java Programming', 72, 'Fall 2026'),
    ('Chloe Park', 1, 'Intro to Java Programming', 45, 'Fall 2026'),
    ('Daniel Ortiz', 2, 'Spring Boot Web Apps', 95, 'Fall 2026'),
    ('Esther Kim', 2, 'Spring Boot Web Apps', 67, 'Fall 2026'),
    ('Farid Hassan', 2, 'Spring Boot Web Apps', 81, 'Fall 2026'),
    ('Grace Lin', 3, 'Advanced Microservices', 59, 'Fall 2026'),
    ('Hugo Martin', 3, 'Advanced Microservices', 91, 'Fall 2026'),
    ('Ines Rossi', 3, 'Advanced Microservices', 76, 'Fall 2026'),
    ('Jamal Brooks', 1, 'Intro to Java Programming', 84, 'Spring 2026')
) AS seed(student_name, course_id, course_title, score, semester)
WHERE NOT EXISTS (SELECT 1 FROM grade);
