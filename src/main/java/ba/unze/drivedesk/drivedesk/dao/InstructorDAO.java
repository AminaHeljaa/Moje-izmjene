
package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.model.Instructor;

import java.util.List;
import java.util.Optional;

public interface InstructorDAO {

    int insert(Instructor instructor);

    Optional<Instructor> findById(int instructorId);

    Optional<Instructor> findByUserId(int userId);

    List<Instructor> findAll();

    boolean update(Instructor instructor);

    boolean deleteById(int instructorId);
}
