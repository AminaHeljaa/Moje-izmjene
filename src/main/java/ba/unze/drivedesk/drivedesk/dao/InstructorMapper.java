
package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.model.Instructor;

import java.sql.ResultSet;
import java.sql.SQLException;

public class InstructorMapper {

    private InstructorMapper() {
    }

    public static Instructor map(ResultSet resultSet) throws SQLException {

        Instructor instructor = new Instructor();

        instructor.setInstructorId(resultSet.getInt("instructor_id"));
        instructor.setUserId(resultSet.getInt("user_id"));
        instructor.setFirstName(resultSet.getString("first_name"));
        instructor.setLastName(resultSet.getString("last_name"));
        instructor.setPhone(resultSet.getString("phone"));
        instructor.setEmail(resultSet.getString("email"));

        return instructor;
    }
}
