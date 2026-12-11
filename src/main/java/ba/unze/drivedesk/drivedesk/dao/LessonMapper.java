
package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.model.Lesson;
import ba.unze.drivedesk.drivedesk.model.LessonStatus;
import ba.unze.drivedesk.drivedesk.model.LessonType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class LessonMapper {

    private LessonMapper() {
    }

    public static Lesson map(ResultSet resultSet) throws SQLException {

        Lesson lesson = new Lesson();

        lesson.setLessonId(resultSet.getInt("lesson_id"));
        lesson.setCandidateId(resultSet.getInt("candidate_id"));
        lesson.setInstructorId(resultSet.getInt("instructor_id"));
        lesson.setCategoryId(resultSet.getInt("category_id"));

        Timestamp timestamp = resultSet.getTimestamp("lesson_date");

        if (timestamp != null) {
            lesson.setLessonDate(timestamp.toLocalDateTime());
        }

        lesson.setLessonType(
                LessonType.valueOf(resultSet.getString("lesson_type"))
        );

        lesson.setLessonStatus(
                LessonStatus.valueOf(resultSet.getString("lesson_status"))
        );

        return lesson;
    }
}
