package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.model.Exam;
import ba.unze.drivedesk.drivedesk.model.ExamStatus;
import ba.unze.drivedesk.drivedesk.model.ExamType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public final class ExamMapper {

    private ExamMapper() {
    }

    public static Exam map(ResultSet resultSet) throws SQLException {
        Exam exam = new Exam();
        exam.setExamId(resultSet.getInt("exam_id"));
        exam.setCandidateId(resultSet.getInt("candidate_id"));
        exam.setCandidateName(resultSet.getString("candidate_name"));
        exam.setCandidateJmbg(resultSet.getString("candidate_jmbg"));
        exam.setInstructorId(resultSet.getInt("instructor_id"));
        exam.setInstructorName(resultSet.getString("instructor_name"));
        exam.setCategoryId(resultSet.getInt("category_id"));
        exam.setCategoryCode(resultSet.getString("category_code"));
        exam.setExamType(ExamType.fromDatabaseValue(resultSet.getString("exam_type")));

        Timestamp examDate = resultSet.getTimestamp("exam_date");
        exam.setExamDate(examDate == null ? null : examDate.toLocalDateTime());

        exam.setStatus(ExamStatus.fromDatabaseValue(resultSet.getString("result")));
        exam.setScore(resultSet.getBigDecimal("score"));
        return exam;
    }
}
