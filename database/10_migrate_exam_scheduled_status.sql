USE drivedesk_db;

SET @exam_result_enum = (
    SELECT COLUMN_TYPE
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'exams'
      AND COLUMN_NAME = 'result'
);

SET @exam_migration_sql = IF(
    @exam_result_enum IS NOT NULL AND LOCATE('SCHEDULED', @exam_result_enum) = 0,
    'ALTER TABLE exams MODIFY COLUMN result ENUM(''PASSED'', ''FAILED'', ''SCHEDULED'') NOT NULL',
    'SELECT 1'
);

PREPARE exam_migration_statement FROM @exam_migration_sql;
EXECUTE exam_migration_statement;
DEALLOCATE PREPARE exam_migration_statement;