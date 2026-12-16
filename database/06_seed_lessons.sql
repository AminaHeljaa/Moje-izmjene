
USE drivedesk_db;


INSERT INTO lessons (
    candidate_id, instructor_id, category_id,
    lesson_date, lesson_type, lesson_status
)
SELECT
    c.candidate_id,
    c.instructor_id,
    cc.category_id,
    '2026-12-01 09:00:00',
    'THEORY',
    'COMPLETED'
FROM candidates c
         JOIN candidate_categories cc
              ON cc.candidate_id = c.candidate_id
         JOIN categories cat
              ON cat.category_id = cc.category_id
WHERE c.jmbg = '0000000000001'
  AND cat.category_code = 'B'
  AND NOT EXISTS (
    SELECT 1 FROM lessons l
    WHERE l.candidate_id = c.candidate_id
      AND l.lesson_date = '2026-12-01 09:00:00'
);


INSERT INTO lessons (
    candidate_id, instructor_id, category_id,
    lesson_date, lesson_type, lesson_status
)
SELECT
    c.candidate_id,
    c.instructor_id,
    cc.category_id,
    '2026-12-03 10:00:00',
    'PRACTICAL',
    'COMPLETED'
FROM candidates c
         JOIN candidate_categories cc
              ON cc.candidate_id = c.candidate_id
         JOIN categories cat
              ON cat.category_id = cc.category_id
WHERE c.jmbg = '0000000000001'
  AND cat.category_code = 'B'
  AND NOT EXISTS (
    SELECT 1 FROM lessons l
    WHERE l.candidate_id = c.candidate_id
      AND l.lesson_date = '2026-12-03 10:00:00'
);



INSERT INTO lessons (
    candidate_id, instructor_id, category_id,
    lesson_date, lesson_type, lesson_status
)
SELECT
    c.candidate_id,
    c.instructor_id,
    cc.category_id,
    '2026-12-05 11:00:00',
    'THEORY',
    'COMPLETED'
FROM candidates c
         JOIN candidate_categories cc
              ON cc.candidate_id = c.candidate_id
         JOIN categories cat
              ON cat.category_id = cc.category_id
WHERE c.jmbg = '0000000000002'
  AND cat.category_code = 'A'
  AND NOT EXISTS (
    SELECT 1 FROM lessons l
    WHERE l.candidate_id = c.candidate_id
      AND l.lesson_date = '2026-12-05 11:00:00'
);


INSERT INTO lessons (
    candidate_id, instructor_id, category_id,
    lesson_date, lesson_type, lesson_status
)
SELECT
    c.candidate_id,
    c.instructor_id,
    cc.category_id,
    '2026-12-15 12:00:00',
    'PRACTICAL',
    'SCHEDULED'
FROM candidates c
         JOIN candidate_categories cc
              ON cc.candidate_id = c.candidate_id
         JOIN categories cat
              ON cat.category_id = cc.category_id
WHERE c.jmbg = '0000000000002'
  AND cat.category_code = 'B'
  AND NOT EXISTS (
    SELECT 1 FROM lessons l
    WHERE l.candidate_id = c.candidate_id
      AND l.lesson_date = '2026-12-15 12:00:00'
);


INSERT INTO lessons (
    candidate_id, instructor_id, category_id,
    lesson_date, lesson_type, lesson_status
)
SELECT
    c.candidate_id,
    c.instructor_id,
    cc.category_id,
    '2026-12-08 14:00:00',
    'PRACTICAL',
    'CANCELLED'
FROM candidates c
         JOIN candidate_categories cc
              ON cc.candidate_id = c.candidate_id
         JOIN categories cat
              ON cat.category_id = cc.category_id
WHERE c.jmbg = '0000000000003'
  AND cat.category_code = 'C'
  AND NOT EXISTS (
    SELECT 1 FROM lessons l
    WHERE l.candidate_id = c.candidate_id
      AND l.lesson_date = '2026-12-08 14:00:00'
);