
USE drivedesk_db;

INSERT INTO document_types (document_name)
VALUES
    ('Ljekarsko uvjerenje'),
    ('Lična karta'),
    ('Ugovor o obuci'),
    ('Prijava za polaganje ispita'),
    ('Potvrda o završenoj obuci')
    ON DUPLICATE KEY UPDATE
                         document_name = VALUES(document_name);