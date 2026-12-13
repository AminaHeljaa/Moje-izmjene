USE drivedesk_db;

INSERT INTO lessons (
    candidate_id,
    instructor_id,
    category_id,
    lesson_date,
    lesson_type,
    lesson_status
)
SELECT
    c.candidate_id,
    c.instructor_id,
    cat.category_id,
    seed.lesson_date,
    seed.lesson_type,
    seed.lesson_status
FROM (
    SELECT '0000000000004' AS jmbg, 'B' AS category_code, '2026-11-25 09:00:00' AS lesson_date,
           'THEORY' AS lesson_type, 'COMPLETED' AS lesson_status
    UNION ALL SELECT '0000000000004', 'B', '2026-12-13 10:00:00', 'PRACTICAL', 'COMPLETED'
    UNION ALL SELECT '0000000000005', 'B', '2026-12-14 11:00:00', 'PRACTICAL', 'SCHEDULED'
    UNION ALL SELECT '0000000000006', 'A', '2026-11-27 09:00:00', 'THEORY', 'COMPLETED'
    UNION ALL SELECT '0000000000006', 'B', '2026-12-04 10:00:00', 'PRACTICAL', 'COMPLETED'
    UNION ALL SELECT '0000000000007', 'B', '2026-11-28 11:00:00', 'PRACTICAL', 'COMPLETED'
    UNION ALL SELECT '0000000000007', 'B', '2026-12-18 12:00:00', 'PRACTICAL', 'SCHEDULED'
    UNION ALL SELECT '0000000000008', 'C', '2026-12-02 09:00:00', 'THEORY', 'COMPLETED'
    UNION ALL SELECT '0000000000008', 'C', '2026-12-09 10:00:00', 'PRACTICAL', 'CANCELLED'
    UNION ALL SELECT '0000000000009', 'B', '2026-12-06 09:00:00', 'THEORY', 'COMPLETED'
    UNION ALL SELECT '0000000000009', 'B', '2026-12-16 10:00:00', 'PRACTICAL', 'SCHEDULED'
    UNION ALL SELECT '0000000000010', 'B', '2026-12-08 11:00:00', 'THEORY', 'COMPLETED'
    UNION ALL SELECT '0000000000010', 'B', '2026-12-14 12:00:00', 'PRACTICAL', 'SCHEDULED'
    UNION ALL SELECT '0000000000010', 'D', '2026-12-19 13:00:00', 'PRACTICAL', 'SCHEDULED'
    UNION ALL SELECT '0000000000011', 'C', '2026-12-10 09:00:00', 'PRACTICAL', 'CANCELLED'
    UNION ALL SELECT '0000000000011', 'C', '2026-12-12 10:00:00', 'PRACTICAL', 'COMPLETED'
    UNION ALL SELECT '0000000000012', 'A', '2026-12-11 11:00:00', 'THEORY', 'COMPLETED'
    UNION ALL SELECT '0000000000012', 'A', '2026-12-17 12:00:00', 'PRACTICAL', 'SCHEDULED'
) AS seed
JOIN candidates c ON c.jmbg = seed.jmbg
JOIN categories cat ON cat.category_code = seed.category_code
JOIN candidate_categories cc
    ON cc.candidate_id = c.candidate_id
   AND cc.category_id = cat.category_id
WHERE NOT EXISTS (
    SELECT 1
    FROM lessons existing_lesson
    WHERE existing_lesson.candidate_id = c.candidate_id
      AND existing_lesson.lesson_date = seed.lesson_date
);

INSERT INTO payments (candidate_id, amount, payment_date, description)
SELECT c.candidate_id, seed.amount, seed.payment_date, seed.description
FROM (
    SELECT '0000000000004' AS jmbg, 400.00 AS amount, '2026-11-20 10:00:00' AS payment_date,
           'Demo uplata 1 - rata 1' AS description
    UNION ALL SELECT '0000000000004', 1000.00, '2026-12-02 10:00:00', 'Demo uplata 1 - rata 2'
    UNION ALL SELECT '0000000000005', 500.00, '2026-10-25 11:00:00', 'Demo uplata 2 - rata 1'
    UNION ALL SELECT '0000000000005', 350.00, '2026-12-05 11:00:00', 'Demo uplata 2 - rata 2'
    UNION ALL SELECT '0000000000006', 600.00, '2026-11-02 12:00:00', 'Demo uplata 3 - rata 1'
    UNION ALL SELECT '0000000000006', 750.00, '2026-12-07 12:00:00', 'Demo uplata 3 - rata 2'
    UNION ALL SELECT '0000000000007', 800.00, '2026-10-18 09:00:00', 'Demo uplata 4 - rata 1'
    UNION ALL SELECT '0000000000007', 500.00, '2026-12-08 09:00:00', 'Demo uplata 4 - rata 2'
    UNION ALL SELECT '0000000000008', 300.00, '2026-11-04 10:00:00', 'Demo uplata 5 - rata 1'
    UNION ALL SELECT '0000000000008', 250.00, '2026-12-09 10:00:00', 'Demo uplata 5 - rata 2'
    UNION ALL SELECT '0000000000009', 700.00, '2026-11-06 11:00:00', 'Demo uplata 6 - rata 1'
    UNION ALL SELECT '0000000000009', 500.00, '2026-12-10 11:00:00', 'Demo uplata 6 - rata 2'
    UNION ALL SELECT '0000000000010', 850.00, '2026-11-08 12:00:00', 'Demo uplata 7 - rata 1'
    UNION ALL SELECT '0000000000010', 400.00, '2026-12-11 12:00:00', 'Demo uplata 7 - rata 2'
    UNION ALL SELECT '0000000000011', 900.00, '2026-10-12 09:00:00', 'Demo uplata 8 - rata 1'
    UNION ALL SELECT '0000000000011', 900.00, '2026-11-12 09:00:00', 'Demo uplata 8 - rata 2'
    UNION ALL SELECT '0000000000012', 450.00, '2026-11-14 10:00:00', 'Demo uplata 9 - rata 1'
    UNION ALL SELECT '0000000000012', 400.00, '2026-12-12 10:00:00', 'Demo uplata 9 - rata 2'
) AS seed
JOIN candidates c ON c.jmbg = seed.jmbg
WHERE NOT EXISTS (
    SELECT 1
    FROM payments existing_payment
    WHERE existing_payment.candidate_id = c.candidate_id
      AND existing_payment.description = seed.description
);

INSERT INTO exams (candidate_id, category_id, exam_type, exam_date, result, score)
SELECT
    c.candidate_id,
    cat.category_id,
    seed.exam_type,
    seed.exam_date,
    seed.result,
    seed.score
FROM (
    SELECT '0000000000001' AS jmbg, 'B' AS category_code, 'PRACTICAL' AS exam_type,
           '2026-11-28 09:00:00' AS exam_date, 'PASSED' AS result, 84.00 AS score
    UNION ALL SELECT '0000000000001', 'B', 'THEORY', '2026-12-20 10:00:00', 'SCHEDULED', NULL
    UNION ALL SELECT '0000000000002', 'B', 'THEORY', '2026-11-30 09:00:00', 'FAILED', 48.00
    UNION ALL SELECT '0000000000002', 'A', 'PRACTICAL', '2026-12-21 10:00:00', 'SCHEDULED', NULL
    UNION ALL SELECT '0000000000003', 'C', 'PRACTICAL', '2026-12-03 11:00:00', 'PASSED', 91.00
    UNION ALL SELECT '0000000000003', 'C', 'THEORY', '2026-12-22 09:00:00', 'SCHEDULED', NULL
    UNION ALL SELECT '0000000000004', 'B', 'THEORY', '2026-12-01 10:00:00', 'PASSED', 87.00
    UNION ALL SELECT '0000000000004', 'B', 'PRACTICAL', '2026-12-23 11:00:00', 'SCHEDULED', NULL
    UNION ALL SELECT '0000000000005', 'B', 'THEORY', '2026-12-02 09:00:00', 'FAILED', 52.00
    UNION ALL SELECT '0000000000005', 'B', 'PRACTICAL', '2026-12-24 10:00:00', 'SCHEDULED', NULL
    UNION ALL SELECT '0000000000006', 'A', 'THEORY', '2026-12-03 10:00:00', 'PASSED', 78.00
    UNION ALL SELECT '0000000000006', 'A', 'PRACTICAL', '2026-12-26 09:00:00', 'SCHEDULED', NULL
    UNION ALL SELECT '0000000000007', 'B', 'THEORY', '2026-11-29 11:00:00', 'FAILED', 43.00
    UNION ALL SELECT '0000000000007', 'B', 'PRACTICAL', '2026-12-27 10:00:00', 'SCHEDULED', NULL
    UNION ALL SELECT '0000000000008', 'C', 'THEORY', '2026-12-04 09:00:00', 'PASSED', 82.00
    UNION ALL SELECT '0000000000008', 'C', 'PRACTICAL', '2026-12-11 11:00:00', 'FAILED', 39.00
    UNION ALL SELECT '0000000000009', 'B', 'THEORY', '2026-12-05 10:00:00', 'PASSED', 89.00
    UNION ALL SELECT '0000000000009', 'B', 'PRACTICAL', '2026-12-29 09:00:00', 'SCHEDULED', NULL
    UNION ALL SELECT '0000000000010', 'B', 'THEORY', '2026-12-06 11:00:00', 'FAILED', 55.00
    UNION ALL SELECT '0000000000010', 'B', 'PRACTICAL', '2026-12-30 10:00:00', 'SCHEDULED', NULL
    UNION ALL SELECT '0000000000010', 'D', 'PRACTICAL', '2026-12-28 11:00:00', 'SCHEDULED', NULL
    UNION ALL SELECT '0000000000011', 'C', 'THEORY', '2026-12-07 09:00:00', 'PASSED', 94.00
    UNION ALL SELECT '0000000000012', 'A', 'THEORY', '2026-12-31 10:00:00', 'SCHEDULED', NULL
) AS seed
JOIN candidates c ON c.jmbg = seed.jmbg
JOIN categories cat ON cat.category_code = seed.category_code
JOIN candidate_categories cc
    ON cc.candidate_id = c.candidate_id
   AND cc.category_id = cat.category_id
WHERE NOT EXISTS (
    SELECT 1
    FROM exams existing_exam
    WHERE existing_exam.candidate_id = c.candidate_id
      AND existing_exam.category_id = cat.category_id
      AND existing_exam.exam_type = seed.exam_type
      AND existing_exam.exam_date = seed.exam_date
);

INSERT INTO candidate_documents (candidate_id, document_type_id, status, submission_date)
SELECT
    c.candidate_id,
    dt.document_type_id,
    CASE
        WHEN MOD(CAST(RIGHT(c.jmbg, 1) AS UNSIGNED) + dt.document_type_id, 3) = 0 THEN 'MISSING'
        ELSE 'SUBMITTED'
    END,
    CASE
        WHEN MOD(CAST(RIGHT(c.jmbg, 1) AS UNSIGNED) + dt.document_type_id, 3) = 0 THEN NULL
        ELSE DATE_ADD('2026-11-15', INTERVAL CAST(RIGHT(c.jmbg, 1) AS UNSIGNED) DAY)
    END
FROM candidates c
CROSS JOIN document_types dt
WHERE dt.document_name IN (
    'Ljekarsko uvjerenje',
    'Lična karta',
    'Ugovor o obuci',
    'Prijava za polaganje ispita',
    'Potvrda o završenoj obuci'
)
  AND NOT EXISTS (
      SELECT 1
      FROM candidate_documents existing_document
      WHERE existing_document.candidate_id = c.candidate_id
        AND existing_document.document_type_id = dt.document_type_id
  );

UPDATE candidate_documents cd
JOIN candidates c ON c.candidate_id = cd.candidate_id
JOIN document_types dt ON dt.document_type_id = cd.document_type_id
SET cd.status = 'SUBMITTED',
    cd.submission_date = '2026-12-10'
WHERE c.jmbg = '0000000000011'
  AND dt.document_name IN (
      'Ljekarsko uvjerenje',
      'Lična karta',
      'Ugovor o obuci',
      'Prijava za polaganje ispita',
      'Potvrda o završenoj obuci'
  );

SELECT 'Uloge' AS podatak, COUNT(*) AS ukupno FROM roles
UNION ALL SELECT 'Korisnici', COUNT(*) FROM users
UNION ALL SELECT 'Instruktori', COUNT(*) FROM instructors
UNION ALL SELECT 'Kategorije', COUNT(*) FROM categories
UNION ALL SELECT 'Kandidati', COUNT(*) FROM candidates
UNION ALL SELECT 'Kategorije kandidata', COUNT(*) FROM candidate_categories
UNION ALL SELECT 'Časovi', COUNT(*) FROM lessons
UNION ALL SELECT 'Uplate', COUNT(*) FROM payments
UNION ALL SELECT 'Ispiti', COUNT(*) FROM exams
UNION ALL SELECT 'Tipovi dokumentacije', COUNT(*) FROM document_types
UNION ALL SELECT 'Dokumenti kandidata', COUNT(*) FROM candidate_documents;

SELECT
    u.username AS instruktor,
    COUNT(c.candidate_id) AS kandidati,
    COALESCE(SUM(c.training_status = 'ACTIVE'), 0) AS aktivni,
    COALESCE(SUM(c.training_status = 'COMPLETED'), 0) AS zavrseni,
    COALESCE(SUM(c.training_status = 'DROPPED'), 0) AS odustali
FROM instructors i
JOIN users u ON u.user_id = i.user_id
LEFT JOIN candidates c ON c.instructor_id = i.instructor_id
WHERE u.username IN ('amila.cehajic', 'demo.instruktor')
GROUP BY u.username
ORDER BY u.username;

SELECT 'Kandidati - ACTIVE' AS pregled, COUNT(*) AS ukupno
FROM candidates WHERE training_status = 'ACTIVE'
UNION ALL SELECT 'Kandidati - COMPLETED', COUNT(*)
FROM candidates WHERE training_status = 'COMPLETED'
UNION ALL SELECT 'Kandidati - DROPPED', COUNT(*)
FROM candidates WHERE training_status = 'DROPPED'
UNION ALL SELECT 'Časovi - SCHEDULED', COUNT(*)
FROM lessons WHERE lesson_status = 'SCHEDULED'
UNION ALL SELECT 'Časovi - COMPLETED', COUNT(*)
FROM lessons WHERE lesson_status = 'COMPLETED'
UNION ALL SELECT 'Časovi - CANCELLED', COUNT(*)
FROM lessons WHERE lesson_status = 'CANCELLED'
UNION ALL SELECT 'Ispiti - SCHEDULED', COUNT(*)
FROM exams WHERE result = 'SCHEDULED'
UNION ALL SELECT 'Ispiti - PASSED', COUNT(*)
FROM exams WHERE result = 'PASSED'
UNION ALL SELECT 'Ispiti - FAILED', COUNT(*)
FROM exams WHERE result = 'FAILED'
UNION ALL SELECT 'Dokumenti - SUBMITTED', COUNT(*)
FROM candidate_documents WHERE status = 'SUBMITTED'
UNION ALL SELECT 'Dokumenti - MISSING', COUNT(*)
FROM candidate_documents WHERE status = 'MISSING';

SELECT
    CONCAT(c.first_name, ' ', c.last_name) AS kandidat,
    CASE
        WHEN COUNT(cd.candidate_document_id) = 0 THEN 'NEMA EVIDENCIJE'
        WHEN SUM(cd.status = 'MISSING') = 0 THEN 'KOMPLETNA'
        ELSE 'NEDOSTAJE DOKUMENTACIJA'
    END AS status_dokumentacije,
    SUM(cd.status = 'SUBMITTED') AS predano,
    SUM(cd.status = 'MISSING') AS nedostaje
FROM candidates c
LEFT JOIN candidate_documents cd ON cd.candidate_id = c.candidate_id
GROUP BY c.candidate_id, c.first_name, c.last_name
ORDER BY c.last_name, c.first_name;