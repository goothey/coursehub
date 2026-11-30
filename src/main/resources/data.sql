INSERT INTO course (title, category, difficulty, duration_hours, price, description, created_at)
SELECT title, category, difficulty, duration_hours, price, description, CURRENT_TIMESTAMP
FROM (VALUES
    ('Intro to Java Programming', 'PROGRAMMING', 'BEGINNER', 40, 99.00, 'Learn variables, loops, and classes from scratch.'),
    ('Spring Boot Web Apps', 'PROGRAMMING', 'INTERMEDIATE', 60, 149.00, 'Build full web applications with Spring Boot and Thymeleaf.'),
    ('Advanced Microservices', 'PROGRAMMING', 'ADVANCED', 80, 219.00, 'Design REST APIs and distributed systems.'),
    ('UI Design Fundamentals', 'DESIGN', 'BEGINNER', 20, 49.00, 'Colour, spacing, and typography for clean interfaces.'),
    ('Figma for Prototyping', 'DESIGN', 'INTERMEDIATE', 30, 89.00, 'Turn ideas into interactive prototypes.'),
    ('Responsive Layout Design', 'DESIGN', 'ADVANCED', 45, 129.00, 'Design layouts that work on every screen size.'),
    ('Startup Basics', 'BUSINESS', 'BEGINNER', 15, 0.00, 'Validate an idea and plan your first steps.'),
    ('Marketing Strategy', 'BUSINESS', 'INTERMEDIATE', 35, 119.00, 'Plan campaigns and measure what works.'),
    ('Financial Planning for Teams', 'BUSINESS', 'ADVANCED', 50, 179.00, 'Budgets, forecasting, and cost control.'),
    ('Algebra Refresher', 'MATH', 'BEGINNER', 25, 39.00, 'Review equations, functions, and graphs.'),
    ('Statistics for Data Work', 'MATH', 'INTERMEDIATE', 40, 109.00, 'Probability, distributions, and hypothesis testing.'),
    ('Linear Algebra in Practice', 'MATH', 'ADVANCED', 55, 169.00, 'Vectors, matrices, and applications to real data.')
) AS seed(title, category, difficulty, duration_hours, price, description)
WHERE NOT EXISTS (SELECT 1 FROM course);
