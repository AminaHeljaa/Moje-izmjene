
package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.database.DatabaseConnection;
import ba.unze.drivedesk.drivedesk.model.Lesson;
import ba.unze.drivedesk.drivedesk.model.LessonStatus;
import ba.unze.drivedesk.drivedesk.model.LessonType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLLessonDAO implements LessonDAO {

    private static final String INSERT =
            "INSERT INTO lessons " +
                    "(candidate_id, instructor_id, category_id, lesson_date, " +
                    "lesson_type, lesson_status) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID =
            "SELECT * FROM lessons WHERE lesson_id = ?";

    private static final String SELECT_BY_CANDIDATE_ID =
            "SELECT * FROM lessons WHERE candidate_id = ? " +
                    "ORDER BY lesson_date";

    private static final String SELECT_BY_INSTRUCTOR_ID =
            "SELECT * FROM lessons WHERE instructor_id = ? " +
                    "ORDER BY lesson_date";

    private static final String SELECT_ALL =
            "SELECT * FROM lessons ORDER BY lesson_date";

    private static final String UPDATE =
            "UPDATE lessons SET candidate_id = ?, instructor_id = ?, " +
                    "category_id = ?, lesson_date = ?, lesson_type = ?, " +
                    "lesson_status = ? WHERE lesson_id = ?";

    private static final String DELETE =
            "DELETE FROM lessons WHERE lesson_id = ?";

    @Override
    public int insert(Lesson lesson) {

        validateLesson(lesson);

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            setLessonParameters(statement, lesson);

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DAOException("Dodavanje časa nije uspjelo.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    lesson.setLessonId(generatedId);
                    return generatedId;
                }

                throw new DAOException(
                        "Dodavanje časa nije vratilo generisani ID."
                );
            }

        } catch (SQLException e) {
            throw new DAOException("Greška prilikom dodavanja časa.", e);
        }
    }

    @Override
    public Optional<Lesson> findById(int lessonId) {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_BY_ID)) {

            statement.setInt(1, lessonId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(LessonMapper.map(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DAOException("Greška prilikom pronalaska časa.", e);
        }
    }

    @Override
    public List<Lesson> findByCandidateId(int candidateId) {

        return findByForeignKey(SELECT_BY_CANDIDATE_ID, candidateId);
    }

    @Override
    public List<Lesson> findByInstructorId(int instructorId) {

        return findByForeignKey(SELECT_BY_INSTRUCTOR_ID, instructorId);
    }

    private List<Lesson> findByForeignKey(String sql, int foreignKeyId) {

        List<Lesson> lessons = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, foreignKeyId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    lessons.add(LessonMapper.map(resultSet));
                }

                return lessons;
            }

        } catch (SQLException e) {
            throw new DAOException("Greška prilikom pretrage časova.", e);
        }
    }

    @Override
    public List<Lesson> findAll() {

        List<Lesson> lessons = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                lessons.add(LessonMapper.map(resultSet));
            }

            return lessons;

        } catch (SQLException e) {
            throw new DAOException("Greška prilikom učitavanja časova.", e);
        }
    }

    @Override
    public boolean update(Lesson lesson) {

        validateLesson(lesson);

        if (lesson.getLessonId() <= 0) {
            throw new IllegalArgumentException(
                    "ID časa mora biti veći od nule."
            );
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE)) {

            setLessonParameters(statement, lesson);
            statement.setInt(7, lesson.getLessonId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DAOException("Greška prilikom izmjene časa.", e);
        }
    }

    @Override
    public boolean deleteById(int lessonId) {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE)) {

            statement.setInt(1, lessonId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                throw new DAOException(
                        "Čas se ne može obrisati zbog povezanih zapisa.",
                        e
                );
            }

            throw new DAOException("Greška prilikom brisanja časa.", e);
        }
    }

    private void setLessonParameters(
            PreparedStatement statement,
            Lesson lesson
    ) throws SQLException {

        statement.setInt(1, lesson.getCandidateId());
        statement.setInt(2, lesson.getInstructorId());
        statement.setInt(3, lesson.getCategoryId());
        statement.setTimestamp(
                4, Timestamp.valueOf(lesson.getLessonDate())
        );
        statement.setString(5, lesson.getLessonType().name());
        statement.setString(6, lesson.getLessonStatus().name());
    }

    private void validateLesson(Lesson lesson) {

        if (lesson == null) {
            throw new IllegalArgumentException("Čas ne smije biti null.");
        }

        if (lesson.getCandidateId() <= 0 ||
                lesson.getInstructorId() <= 0 ||
                lesson.getCategoryId() <= 0) {
            throw new IllegalArgumentException(
                    "ID kandidata, instruktora i kategorije mora biti veći od nule."
            );
        }

        if (lesson.getLessonDate() == null) {
            throw new IllegalArgumentException("Datum časa je obavezan.");
        }

        if (lesson.getLessonType() == null) {
            throw new IllegalArgumentException("Tip časa je obavezan.");
        }

        if (lesson.getLessonStatus() == null) {
            lesson.setLessonStatus(LessonStatus.SCHEDULED);
        }
    }
}
