
USE drivedesk_db;


INSERT INTO candidates (
    instructor_id,
    first_name,
    last_name,
    jmbg,
    date_of_birth,
    address,
    phone,
    email,
    training_status,
    total_price
)
SELECT
    i.instructor_id,
    'Emir',
    'Hadžić',
    '0000000000001',
    '2003-05-12',
    'Kakanj',
    '0600000001',
    'emir.test@example.com',
    'ACTIVE',
    1200.00
FROM instructors i
WHERE i.first_name = 'Amila'
  AND i.last_name = 'Čehajić'
  AND NOT EXISTS (
    SELECT 1 FROM candidates
    WHERE jmbg = '0000000000001'
);


INSERT INTO candidates (
    instructor_id,
    first_name,
    last_name,
    jmbg,
    date_of_birth,
    address,
    phone,
    email,
    training_status,
    total_price
)
SELECT
    i.instructor_id,
    'Lejla',
    'Karić',
    '0000000000002',
    '2004-08-21',
    'Kakanj',
    '0600000002',
    'lejla.test@example.com',
    'ACTIVE',
    1500.00
FROM instructors i
WHERE i.first_name = 'Amila'
  AND i.last_name = 'Čehajić'
  AND NOT EXISTS (
    SELECT 1 FROM candidates
    WHERE jmbg = '0000000000002'
);


INSERT INTO candidates (
    instructor_id,
    first_name,
    last_name,
    jmbg,
    date_of_birth,
    address,
    phone,
    email,
    training_status,
    total_price
)
SELECT
    i.instructor_id,
    'Adnan',
    'Kovač',
    '0000000000003',
    '2002-11-03',
    'Visoko',
    '0600000003',
    'adnan.test@example.com',
    'ACTIVE',
    1800.00
FROM instructors i
WHERE i.first_name = 'Demo'
  AND i.last_name = 'Instruktor'
  AND NOT EXISTS (
    SELECT 1 FROM candidates
    WHERE jmbg = '0000000000003'
);


INSERT INTO candidate_categories (
    candidate_id, category_id, enrollment_date, status
)
SELECT c.candidate_id, cat.category_id, '2026-11-01', 'ACTIVE'
FROM candidates c
         JOIN categories cat ON cat.category_code = 'B'
WHERE c.jmbg = '0000000000001'
  AND NOT EXISTS (
    SELECT 1 FROM candidate_categories cc
    WHERE cc.candidate_id = c.candidate_id
      AND cc.category_id = cat.category_id
);



INSERT INTO candidate_categories (
    candidate_id, category_id, enrollment_date, status
)
SELECT c.candidate_id, cat.category_id, '2026-11-05', 'ACTIVE'
FROM candidates c
         JOIN categories cat ON cat.category_code IN ('A', 'B')
WHERE c.jmbg = '0000000000002'
  AND NOT EXISTS (
    SELECT 1 FROM candidate_categories cc
    WHERE cc.candidate_id = c.candidate_id
      AND cc.category_id = cat.category_id
);



INSERT INTO candidate_categories (
    candidate_id, category_id, enrollment_date, status
)
SELECT c.candidate_id, cat.category_id, '2026-11-10', 'ACTIVE'
FROM candidates c
         JOIN categories cat ON cat.category_code = 'C'
WHERE c.jmbg = '0000000000003'
  AND NOT EXISTS (
    SELECT 1 FROM candidate_categories cc
    WHERE cc.candidate_id = c.candidate_id
      AND cc.category_id = cat.category_id
);