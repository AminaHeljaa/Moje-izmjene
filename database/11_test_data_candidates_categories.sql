USE drivedesk_db;

UPDATE instructors i
JOIN users u ON u.user_id = i.user_id
SET i.phone = COALESCE(i.phone, '061 111 111'),
    i.email = COALESCE(i.email, 'amila.cehajic@drivedesk.demo')
WHERE u.username = 'amila.cehajic';

UPDATE instructors i
JOIN users u ON u.user_id = i.user_id
SET i.phone = COALESCE(i.phone, '061 222 222'),
    i.email = COALESCE(i.email, 'demo.instruktor@drivedesk.demo')
WHERE u.username = 'demo.instruktor';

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
    seed.first_name,
    seed.last_name,
    seed.jmbg,
    seed.date_of_birth,
    seed.address,
    seed.phone,
    seed.email,
    seed.training_status,
    seed.total_price
FROM (
    SELECT '0000000000004' AS jmbg, 'Sara' AS first_name, 'Delić' AS last_name,
           '2004-02-14' AS date_of_birth, 'Kakanj' AS address, '0600000004' AS phone,
           'sara.test@example.com' AS email, 'ACTIVE' AS training_status, 1400.00 AS total_price,
           'amila.cehajic' AS instructor_username
    UNION ALL SELECT '0000000000005', 'Faruk', 'Bašić', '2003-09-11', 'Visoko', '0600000005',
           'faruk.test@example.com', 'ACTIVE', 1500.00, 'amila.cehajic'
    UNION ALL SELECT '0000000000006', 'Ajla', 'Hadžić', '2005-01-23', 'Kakanj', '0600000006',
           'ajla.test@example.com', 'ACTIVE', 1350.00, 'amila.cehajic'
    UNION ALL SELECT '0000000000007', 'Hana', 'Omerović', '2002-06-08', 'Breza', '0600000007',
           'hana.test@example.com', 'ACTIVE', 1600.00, 'amila.cehajic'
    UNION ALL SELECT '0000000000008', 'Tarik', 'Begić', '2001-12-17', 'Kakanj', '0600000008',
           'tarik.test@example.com', 'DROPPED', 1200.00, 'amila.cehajic'
    UNION ALL SELECT '0000000000009', 'Ena', 'Smajić', '2004-07-30', 'Visoko', '0600000009',
           'ena.test@example.com', 'ACTIVE', 1450.00, 'amila.cehajic'
    UNION ALL SELECT '0000000000010', 'Danis', 'Kapić', '2003-03-19', 'Kakanj', '0600000010',
           'danis.test@example.com', 'ACTIVE', 1700.00, 'demo.instruktor'
    UNION ALL SELECT '0000000000011', 'Faris', 'Čengić', '2002-10-25', 'Visoko', '0600000011',
           'faris.test@example.com', 'COMPLETED', 1800.00, 'demo.instruktor'
    UNION ALL SELECT '0000000000012', 'Iva', 'Ramić', '2005-04-04', 'Breza', '0600000012',
           'iva.test@example.com', 'ACTIVE', 1300.00, 'demo.instruktor'
) AS seed
JOIN users u ON u.username = seed.instructor_username
JOIN instructors i ON i.user_id = u.user_id
WHERE NOT EXISTS (
    SELECT 1
    FROM candidates existing_candidate
    WHERE existing_candidate.jmbg = seed.jmbg
);

INSERT INTO candidate_categories (candidate_id, category_id, enrollment_date, status)
SELECT
    c.candidate_id,
    cat.category_id,
    seed.enrollment_date,
    seed.category_status
FROM (
    SELECT '0000000000001' AS jmbg, 'B' AS category_code, '2026-11-01' AS enrollment_date,
           'ACTIVE' AS category_status
    UNION ALL SELECT '0000000000002', 'A', '2026-11-05', 'ACTIVE'
    UNION ALL SELECT '0000000000002', 'B', '2026-11-05', 'ACTIVE'
    UNION ALL SELECT '0000000000003', 'C', '2026-11-10', 'ACTIVE'
    UNION ALL SELECT '0000000000004', 'B', '2026-11-12', 'ACTIVE'
    UNION ALL SELECT '0000000000005', 'B', '2026-11-13', 'ACTIVE'
    UNION ALL SELECT '0000000000006', 'A', '2026-11-14', 'ACTIVE'
    UNION ALL SELECT '0000000000006', 'B', '2026-11-14', 'ACTIVE'
    UNION ALL SELECT '0000000000007', 'B', '2026-10-20', 'ACTIVE'
    UNION ALL SELECT '0000000000008', 'C', '2026-10-22', 'DROPPED'
    UNION ALL SELECT '0000000000009', 'B', '2026-11-16', 'ACTIVE'
    UNION ALL SELECT '0000000000010', 'B', '2026-11-17', 'ACTIVE'
    UNION ALL SELECT '0000000000010', 'D', '2026-11-19', 'ACTIVE'
    UNION ALL SELECT '0000000000011', 'C', '2026-09-15', 'COMPLETED'
    UNION ALL SELECT '0000000000012', 'A', '2026-11-18', 'ACTIVE'
) AS seed
JOIN candidates c ON c.jmbg = seed.jmbg
JOIN categories cat ON cat.category_code = seed.category_code
WHERE NOT EXISTS (
    SELECT 1
    FROM candidate_categories existing_category
    WHERE existing_category.candidate_id = c.candidate_id
      AND existing_category.category_id = cat.category_id
);