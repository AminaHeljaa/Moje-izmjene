
USE drivedesk_db;

INSERT INTO roles (role_name)
VALUES
    ('ADMIN'),
    ('EMPLOYEE')
    ON DUPLICATE KEY UPDATE
                         role_name = VALUES(role_name);


INSERT INTO categories (category_code, category_name)
VALUES
    ('A', 'Motocikli'),
    ('B', 'Putnicka vozila'),
    ('C', 'Teretna vozila'),
    ('D', 'Autobusi')
    ON DUPLICATE KEY UPDATE
                         category_name = VALUES(category_name);