
USE drivedesk_db;

INSERT INTO exams (candidate_id, category_id, exam_type, exam_date, result)
SELECT c.candidate_id, cat.category_id, 'THEORY',
       '2026-12-02 09:00:00', 'PASSED'
FROM candidates c
         JOIN candidate_categories cc
              ON cc.candidate_id = c.candidate_id
         JOIN categories cat
              ON cat.category_id = cc.category_id
WHERE c.jmbg = '0000000000001'
  AND cat.category_code = 'B'
  AND NOT EXISTS (
    SELECT 1 FROM exams e
    WHERE e.candidate_id = c.candidate_id
      AND e.category_id = cat.category_id
      AND e.exam_type = 'THEORY'
      AND e.exam_date = '2026-12-02 09:00:00'
);

INSERT INTO exams (candidate_id, category_id, exam_type, exam_date, result)
SELECT c.candidate_id, cat.category_id, 'PRACTICAL',
       '2026-12-06 10:00:00', 'FAILED'
FROM candidates c
         JOIN candidate_categories cc
              ON cc.candidate_id = c.candidate_id
         JOIN categories cat
              ON cat.category_id = cc.category_id
WHERE c.jmbg = '0000000000001'
  AND cat.category_code = 'B'
  AND NOT EXISTS (
    SELECT 1 FROM exams e
    WHERE e.candidate_id = c.candidate_id
      AND e.category_id = cat.category_id
      AND e.exam_type = 'PRACTICAL'
      AND e.exam_date = '2026-12-06 10:00:00'
);
INSERT INTO exams (candidate_id, category_id, exam_type, exam_date, result)
SELECT c.candidate_id, cat.category_id, 'THEORY',
       '2026-12-07 11:00:00', 'PASSED'
FROM candidates c
         JOIN candidate_categories cc
              ON cc.candidate_id = c.candidate_id
         JOIN categories cat
              ON cat.category_id = cc.category_id
WHERE c.jmbg = '0000000000002'
  AND cat.category_code = 'A'
  AND NOT EXISTS (
    SELECT 1 FROM exams e
    WHERE e.candidate_id = c.candidate_id
      AND e.category_id = cat.category_id
      AND e.exam_type = 'THEORY'
      AND e.exam_date = '2026-12-07 11:00:00'
);

INSERT INTO exams (candidate_id, category_id, exam_type, exam_date, result)
SELECT c.candidate_id, cat.category_id, 'THEORY',
       '2026-12-09 09:00:00', 'FAILED'
FROM candidates c
         JOIN candidate_categories cc
              ON cc.candidate_id = c.candidate_id
         JOIN categories cat
              ON cat.category_id = cc.category_id
WHERE c.jmbg = '0000000000003'
  AND cat.category_code = 'C'
  AND NOT EXISTS (
    SELECT 1 FROM exams e
    WHERE e.candidate_id = c.candidate_id
      AND e.category_id = cat.category_id
      AND e.exam_type = 'THEORY'
      AND e.exam_date = '2026-12-09 09:00:00'
);