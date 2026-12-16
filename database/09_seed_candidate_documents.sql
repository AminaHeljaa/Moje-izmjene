
USE drivedesk_db;

INSERT INTO candidate_documents
(candidate_id, document_type_id, status, submission_date)
SELECT c.candidate_id, dt.document_type_id, 'SUBMITTED',
       '2026-11-20'
FROM candidates c
         JOIN document_types dt
WHERE c.jmbg = '0000000000001'
  AND dt.document_name = 'Ljekarsko uvjerenje'
  AND NOT EXISTS (
    SELECT 1 FROM candidate_documents cd
    WHERE cd.candidate_id = c.candidate_id
      AND cd.document_type_id = dt.document_type_id
);

INSERT INTO candidate_documents
(candidate_id, document_type_id, status, submission_date)
SELECT c.candidate_id, dt.document_type_id, 'SUBMITTED',
       '2026-11-20'
FROM candidates c
         JOIN document_types dt
WHERE c.jmbg = '0000000000001'
  AND dt.document_name = 'Lična karta'
  AND NOT EXISTS (
    SELECT 1 FROM candidate_documents cd
    WHERE cd.candidate_id = c.candidate_id
      AND cd.document_type_id = dt.document_type_id
);

INSERT INTO candidate_documents
(candidate_id, document_type_id, status, submission_date)
SELECT c.candidate_id, dt.document_type_id, 'MISSING', NULL
FROM candidates c
         JOIN document_types dt
WHERE c.jmbg = '0000000000001'
  AND dt.document_name = 'Ugovor o obuci'
  AND NOT EXISTS (
    SELECT 1 FROM candidate_documents cd
    WHERE cd.candidate_id = c.candidate_id
      AND cd.document_type_id = dt.document_type_id
);

INSERT INTO candidate_documents
(candidate_id, document_type_id, status, submission_date)
SELECT c.candidate_id, dt.document_type_id, 'SUBMITTED',
       '2026-11-25'
FROM candidates c
         JOIN document_types dt
WHERE c.jmbg = '0000000000002'
  AND dt.document_name = 'Ljekarsko uvjerenje'
  AND NOT EXISTS (
    SELECT 1 FROM candidate_documents cd
    WHERE cd.candidate_id = c.candidate_id
      AND cd.document_type_id = dt.document_type_id
);

INSERT INTO candidate_documents
(candidate_id, document_type_id, status, submission_date)
SELECT c.candidate_id, dt.document_type_id, 'MISSING', NULL
FROM candidates c
         JOIN document_types dt
WHERE c.jmbg = '0000000000002'
  AND dt.document_name = 'Lična karta'
  AND NOT EXISTS (
    SELECT 1 FROM candidate_documents cd
    WHERE cd.candidate_id = c.candidate_id
      AND cd.document_type_id = dt.document_type_id
);

INSERT INTO candidate_documents
(candidate_id, document_type_id, status, submission_date)
SELECT c.candidate_id, dt.document_type_id, 'SUBMITTED',
       '2026-12-01'
FROM candidates c
         JOIN document_types dt
WHERE c.jmbg = '0000000000003'
  AND dt.document_name = 'Ljekarsko uvjerenje'
  AND NOT EXISTS (
    SELECT 1 FROM candidate_documents cd
    WHERE cd.candidate_id = c.candidate_id
      AND cd.document_type_id = dt.document_type_id
);