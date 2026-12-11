
package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.database.DatabaseConnection;
import ba.unze.drivedesk.drivedesk.model.Instructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLInstructorDAO implements InstructorDAO {

    private static final String INSERT =
            "INSERT INTO instructors " +
                    "(user_id, first_name, last_name, phone, email) " +
                    "VALUES (?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID =
            "SELECT * FROM instructors WHERE instructor_id = ?";

    private static final String SELECT_BY_USER_ID =
            "SELECT * FROM instructors WHERE user_id = ?";

    private static final String SELECT_ALL =
            "SELECT * FROM instructors ORDER BY instructor_id";

    private static final String UPDATE =
            "UPDATE instructors SET user_id = ?, first_name = ?, " +
                    "last_name = ?, phone = ?, email = ? " +
                    "WHERE instructor_id = ?";

    private static final String DELETE =
            "DELETE FROM instructors WHERE instructor_id = ?";

    @Override
    public int insert(Instructor instructor) {

        validateInstructor(instructor);

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            setInstructorParameters(statement, instructor);

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DAOException("Dodavanje instruktora nije uspjelo.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    instructor.setInstructorId(generatedId);
                    return generatedId;
                }

                throw new DAOException(
                        "Dodavanje instruktora nije vratilo generisani ID."
                );
            }

        } catch (SQLException e) {
            throw new DAOException(
                    "Greška prilikom dodavanja instruktora.", e
            );
        }
    }

    @Override
    public Optional<Instructor> findById(int instructorId) {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_BY_ID)) {

            statement.setInt(1, instructorId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(InstructorMapper.map(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DAOException(
                    "Greška prilikom pronalaska instruktora po ID-u.", e
            );
        }
    }

    @Override
    public Optional<Instructor> findByUserId(int userId) {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_BY_USER_ID)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(InstructorMapper.map(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DAOException(
                    "Greška prilikom pronalaska instruktora po user ID-u.", e
            );
        }
    }

    @Override
    public List<Instructor> findAll() {

        List<Instructor> instructors = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                instructors.add(InstructorMapper.map(resultSet));
            }

            return instructors;

        } catch (SQLException e) {
            throw new DAOException(
                    "Greška prilikom učitavanja instruktora.", e
            );
        }
    }

    @Override
    public boolean update(Instructor instructor) {

        validateInstructor(instructor);

        if (instructor.getInstructorId() <= 0) {
            throw new IllegalArgumentException(
                    "ID instruktora mora biti veći od nule."
            );
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE)) {

            setInstructorParameters(statement, instructor);
            statement.setInt(6, instructor.getInstructorId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DAOException(
                    "Greška prilikom izmjene instruktora.", e
            );
        }
    }

    @Override
    public boolean deleteById(int instructorId) {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE)) {

            statement.setInt(1, instructorId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                throw new DAOException(
                        "Instruktor se ne može obrisati jer postoje " +
                                "povezani zapisi u bazi.", e
                );
            }

            throw new DAOException(
                    "Greška prilikom brisanja instruktora.", e
            );
        }
    }

    private void setInstructorParameters(
            PreparedStatement statement,
            Instructor instructor
    ) throws SQLException {

        statement.setInt(1, instructor.getUserId());
        statement.setString(2, instructor.getFirstName());
        statement.setString(3, instructor.getLastName());
        statement.setString(4, instructor.getPhone());
        statement.setString(5, instructor.getEmail());
    }

    private void validateInstructor(Instructor instructor) {

        if (instructor == null) {
            throw new IllegalArgumentException(
                    "Instruktor ne smije biti null."
            );
        }

        if (instructor.getUserId() <= 0) {
            throw new IllegalArgumentException(
                    "User ID mora biti veći od nule."
            );
        }

        if (instructor.getFirstName() == null ||
                instructor.getFirstName().isBlank()) {
            throw new IllegalArgumentException(
                    "Ime instruktora je obavezno."
            );
        }

        if (instructor.getLastName() == null ||
                instructor.getLastName().isBlank()) {
            throw new IllegalArgumentException(
                    "Prezime instruktora je obavezno."
            );
        }
    }
}
