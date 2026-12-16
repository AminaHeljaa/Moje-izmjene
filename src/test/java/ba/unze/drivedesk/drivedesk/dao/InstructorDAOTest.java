
package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.database.DatabaseConnection;
import ba.unze.drivedesk.drivedesk.model.Instructor;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InstructorDAOTest {

    private final InstructorDAO instructorDAO = new MySQLInstructorDAO();

    @Test
    void shouldFindExistingInstructors() {

        List<Instructor> instructors = instructorDAO.findAll();

        assertFalse(
                instructors.isEmpty(),
                "Barem jedan instruktor treba postojati u bazi."
        );

        Instructor firstInstructor = instructors.get(0);

        Optional<Instructor> found =
                instructorDAO.findById(firstInstructor.getInstructorId());

        assertTrue(found.isPresent());

        Optional<Instructor> foundByUserId =
                instructorDAO.findByUserId(firstInstructor.getUserId());

        assertTrue(foundByUserId.isPresent());

        System.out.println(
                "Pronađeno instruktora: " + instructors.size()
        );
    }

    @Test
    void shouldPerformInstructorCrudOperations() throws SQLException {

        int availableUserId = findAvailableUserId();

        assertTrue(
                availableUserId > 0,
                "Nije pronađen korisnički račun koji nije povezan s instruktorom."
        );

        Instructor instructor = new Instructor(
                0,
                availableUserId,
                "Testni",
                "Instruktor",
                "061123456",
                "testni.instruktor@example.com"
        );

        int instructorId = 0;

        try {
            instructorId = instructorDAO.insert(instructor);

            assertTrue(instructorId > 0);
            assertEquals(instructorId, instructor.getInstructorId());

            Optional<Instructor> found =
                    instructorDAO.findById(instructorId);

            assertTrue(found.isPresent());
            assertEquals("Testni", found.get().getFirstName());

            Optional<Instructor> foundByUser =
                    instructorDAO.findByUserId(availableUserId);

            assertTrue(foundByUser.isPresent());
            assertEquals(instructorId,
                    foundByUser.get().getInstructorId());

            instructor.setFirstName("Izmijenjeni");

            assertTrue(instructorDAO.update(instructor));

            Optional<Instructor> updated =
                    instructorDAO.findById(instructorId);

            assertTrue(updated.isPresent());
            assertEquals("Izmijenjeni", updated.get().getFirstName());

            assertTrue(instructorDAO.deleteById(instructorId));

            instructorId = 0;

            assertTrue(
                    instructorDAO.findById(instructor.getInstructorId())
                            .isEmpty()
            );

            System.out.println("Instructor CRUD test uspješan!");

        } finally {

            if (instructorId > 0) {
                instructorDAO.deleteById(instructorId);
            }
        }
    }

    private int findAvailableUserId() throws SQLException {

        String sql =
                "SELECT u.user_id " +
                        "FROM users u " +
                        "LEFT JOIN instructors i ON u.user_id = i.user_id " +
                        "WHERE i.instructor_id IS NULL " +
                        "AND u.is_active = 1 " +
                        "LIMIT 1";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt("user_id");
            }

            return 0;
        }
    }
}
