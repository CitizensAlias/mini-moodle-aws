-- AI Generated for system tests.
-- Test data for BackendSystemIT. Runs before every test against the throwaway test container,
-- so each test starts from exactly this state. Never run it against a real database.
DELETE
FROM user_material_access;
DELETE
FROM materials;
DELETE
FROM users;

-- Passwords (BCrypt): system-admin / admin-password, system-student / student-password
INSERT INTO users (user_id, user_name, password_hash, is_admin)
VALUES ('00000000-0000-0000-0000-000000000001', 'system-admin',
        '$2a$10$E1oGV.QwGq822xzP58D00e4B6u7g7ZlKimJ8uaSsn.gzhnoYfC3ZS', TRUE),
       ('00000000-0000-0000-0000-000000000002', 'system-student',
        '$2a$10$HZ0Yrq/TU9dBP1/WJcQBvOz8Bv9OTO0tsMYMoqEHxTRdkO8J9.KZC', FALSE);

-- A text material that nobody has been granted access to yet
INSERT INTO materials (material_id, type, display_name, description)
VALUES ('00000000-0000-0000-0000-000000000011', 'TEXT', 'Cloud Computing Script', 'Lecture 1');

INSERT INTO text_materials (text_id, content)
VALUES ('00000000-0000-0000-0000-000000000011', 'Introduction to cloud computing');
