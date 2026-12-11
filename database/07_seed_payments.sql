
USE drivedesk_db;

INSERT INTO payments (candidate_id, amount, payment_date, description)
SELECT candidate_id, 400.00, '2026-11-20 10:00:00', 'Prva rata'
FROM candidates c
WHERE c.jmbg = '0000000000001'
  AND NOT EXISTS (
    SELECT 1 FROM payments p
    WHERE p.candidate_id = c.candidate_id
      AND p.description = 'Prva rata'
);

INSERT INTO payments (candidate_id, amount, payment_date, description)
SELECT candidate_id, 300.00, '2026-12-01 10:00:00', 'Druga rata'
FROM candidates c
WHERE c.jmbg = '0000000000001'
  AND NOT EXISTS (
    SELECT 1 FROM payments p
    WHERE p.candidate_id = c.candidate_id
      AND p.description = 'Druga rata'
);

INSERT INTO payments (candidate_id, amount, payment_date, description)
SELECT candidate_id, 500.00, '2026-11-25 11:00:00', 'Prva rata'
FROM candidates c
WHERE c.jmbg = '0000000000002'
  AND NOT EXISTS (
    SELECT 1 FROM payments p
    WHERE p.candidate_id = c.candidate_id
      AND p.description = 'Prva rata'
);

INSERT INTO payments (candidate_id, amount, payment_date, description)
SELECT candidate_id, 250.00, '2026-12-05 11:00:00', 'Druga rata'
FROM candidates c
WHERE c.jmbg = '0000000000002'
  AND NOT EXISTS (
    SELECT 1 FROM payments p
    WHERE p.candidate_id = c.candidate_id
      AND p.description = 'Druga rata'
);

INSERT INTO payments (candidate_id, amount, payment_date, description)
SELECT candidate_id, 600.00, '2026-12-08 12:00:00', 'Prva rata'
FROM candidates c
WHERE c.jmbg = '0000000000003'
  AND NOT EXISTS (
    SELECT 1 FROM payments p
    WHERE p.candidate_id = c.candidate_id
      AND p.description = 'Prva rata'
);