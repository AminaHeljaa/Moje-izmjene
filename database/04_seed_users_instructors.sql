
USE drivedesk_db;


INSERT INTO users (username, password_hash, role_id)
SELECT
    'admin',
    'TEMPORARY_HASH_NOT_FOR_LOGIN',
    role_id
FROM roles
WHERE role_name = 'ADMIN'
  AND NOT EXISTS (
    SELECT 1 FROM users WHERE username = 'admin'
);


INSERT INTO users (username, password_hash, role_id)
SELECT
    'amila.cehajic',
    'TEMPORARY_HASH_NOT_FOR_LOGIN',
    role_id
FROM roles
WHERE role_name = 'EMPLOYEE'
  AND NOT EXISTS (
    SELECT 1 FROM users WHERE username = 'amila.cehajic'
);


INSERT INTO users (username, password_hash, role_id)
SELECT
    'demo.instruktor',
    'TEMPORARY_HASH_NOT_FOR_LOGIN',
    role_id
FROM roles
WHERE role_name = 'EMPLOYEE'
  AND NOT EXISTS (
    SELECT 1 FROM users WHERE username = 'demo.instruktor'
);


INSERT INTO instructors (user_id, first_name, last_name)
SELECT
    user_id,
    'Amila',
    'Čehajić'
FROM users
WHERE username = 'amila.cehajic'
  AND NOT EXISTS (
    SELECT 1 FROM instructors
    WHERE user_id = users.user_id
);



INSERT INTO instructors (user_id, first_name, last_name)
SELECT
    user_id,
    'Demo',
    'Instruktor'
FROM users
WHERE username = 'demo.instruktor'
  AND NOT EXISTS (
    SELECT 1 FROM instructors
    WHERE user_id = users.user_id
);