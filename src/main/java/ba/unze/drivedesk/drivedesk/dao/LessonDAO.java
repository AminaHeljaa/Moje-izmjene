
package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.model.Lesson;

import java.util.List;
import java.util.Optional;

public interface LessonDAO {

    int insert(Lesson lesson);

    Optional<Lesson> findById(int lessonId);

    List<Lesson> findByCandidateId(int candidateId);

    List<Lesson> findByInstructorId(int instructorId);

    List<Lesson> findAll();

    boolean update(Lesson lesson);

    boolean deleteById(int lessonId);
}
