package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.database.DatabaseConnection;
import ba.unze.drivedesk.drivedesk.model.Exam;
import ba.unze.drivedesk.drivedesk.model.ExamStatus;
import ba.unze.drivedesk.drivedesk.model.ExamType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MySQLExamDAO implements ExamDAO {

    private record SupplementalMetadata(
            ExamType examType,
            ExamStatus status,
            Integer attemptNumber,
            String notes
    ) {
    }

    private static final Map<Integer, SupplementalMetadata> SUPPLEMENTAL_CACHE =
            new ConcurrentHashMap<>();

    private static final String BASE_SELECT_SQL = """
            SELECT e.exam_id,
                   e.candidate_id,
                   e.category_id,
                   e.exam_type,
                   e.exam_date,
                   e.result,
                   e.score,
                   CONCAT(c.first_name, ' ', c.last_name) AS candidate_name,
                   c.jmbg AS candidate_jmbg,
                   c.instructor_id,
                   CONCAT(i.first_name, ' ', i.last_name) AS instructor_name,
                   cat.category_code
            FROM exams e
            JOIN candidates c ON c.candidate_id = e.candidate_id
            JOIN categories cat ON cat.category_id = e.category_id
            LEFT JOIN instructors i ON i.instructor_id = c.instructor_id
            """;

    private static final String FIND_ALL_SQL =
            BASE_SELECT_SQL + " ORDER BY e.exam_date DESC, e.exam_id DESC";

    private static final String FIND_BY_ID_SQL =
            BASE_SELECT_SQL + " WHERE e.exam_id = ?";

    private static final String FIND_BY_CANDIDATE_SQL =
            BASE_SELECT_SQL + " WHERE e.candidate_id = ? ORDER BY e.exam_date DESC, e.exam_id DESC";

    private static final String FIND_BY_INSTRUCTOR_SQL =
            BASE_SELECT_SQL + " WHERE c.instructor_id = ? ORDER BY e.exam_date DESC, e.exam_id DESC";

    private static final String INSERT_SQL = """
            INSERT INTO exams (candidate_id, category_id, exam_type, exam_date, result, score)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE exams
            SET candidate_id = ?,
                category_id = ?,
                exam_type = ?,
                exam_date = ?,
                result = ?,
                score = ?
            WHERE exam_id = ?
            """;

    private static final String DELETE_SQL =
            "DELETE FROM exams WHERE exam_id = ?";

    private static final String FIND_ALL_CATEGORIES_SQL = """
            SELECT category_id, category_code, category_name
            FROM categories
            ORDER BY category_code
            """;

    private static final String FIND_CANDIDATE_CATEGORIES_SQL = """
            SELECT cc.candidate_id, cat.category_id, cat.category_code, cat.category_name
            FROM candidate_categories cc
            JOIN categories cat ON cat.category_id = cc.category_id
            ORDER BY cc.candidate_id, cat.category_code
            """;

    @Override
    public List<Exam> findAll() {
        List<Exam> exams = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                exams.add(ExamMapper.map(resultSet));
            }
            enrichExams(exams);
            return exams;
        } catch (SQLException e) {
            throw new DAOException("Greška prilikom učitavanja ispita.", e);
        }
    }

    @Override
    public Optional<Exam> findById(int examId) {
        if (examId <= 0) {
            return Optional.empty();
        }
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_SQL)) {
            statement.setInt(1, examId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Exam exam = ExamMapper.map(resultSet);
                    List<Exam> single = List.of(exam);
                    enrichExams(single);
                    return Optional.of(exam);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DAOException("Greška prilikom pronalaska ispita.", e);
        }
    }

    @Override
    public List<Exam> findByCandidateId(int candidateId) {
        return findByForeignKey(FIND_BY_CANDIDATE_SQL, candidateId);
    }

    @Override
    public List<Exam> findByInstructorId(int instructorId) {
        return findByForeignKey(FIND_BY_INSTRUCTOR_SQL, instructorId);
    }

    private List<Exam> findByForeignKey(String sql, int id) {
        List<Exam> exams = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    exams.add(ExamMapper.map(resultSet));
                }
            }
            enrichExams(exams);
            return exams;
        } catch (SQLException e) {
            throw new DAOException("Greška prilikom pretrage ispita.", e);
        }
    }

    @Override
    public int insert(Exam exam) {
        validateExamEntity(exam);
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            setExamParameters(statement, exam);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    int examId = keys.getInt(1);
                    exam.setExamId(examId);
                    saveSupplementalMetadata(exam);
                    return examId;
                }
                throw new DAOException("Ispit je dodan, ali ID nije vraćen.");
            }
        } catch (SQLException e) {
            throw new DAOException("Greška prilikom zakazivanja ispita.", e);
        }
    }

    @Override
    public boolean update(Exam exam) {
        validateExamEntity(exam);
        if (exam.getExamId() <= 0) {
            throw new IllegalArgumentException("ID ispita mora biti veći od nule.");
        }
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
            setExamParameters(statement, exam);
            statement.setInt(7, exam.getExamId());
            boolean updated = statement.executeUpdate() > 0;
            if (updated) {
                saveSupplementalMetadata(exam);
            }
            return updated;
        } catch (SQLException e) {
            throw new DAOException("Greška prilikom ažuriranja ispita.", e);
        }
    }

    @Override
    public boolean deleteById(int examId) {
        if (examId <= 0) {
            throw new IllegalArgumentException("ID ispita nije ispravan.");
        }
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
            statement.setInt(1, examId);
            boolean deleted = statement.executeUpdate() > 0;
            if (deleted) {
                SUPPLEMENTAL_CACHE.remove(examId);
            }
            return deleted;
        } catch (SQLException e) {
            throw new DAOException("Greška prilikom brisanja ispita.", e);
        }
    }

    @Override
    public List<CategoryOption> findAllCategories() {
        List<CategoryOption> categories = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_ALL_CATEGORIES_SQL);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                categories.add(new CategoryOption(
                        rs.getInt("category_id"),
                        rs.getString("category_code"),
                        rs.getString("category_name")
                ));
            }
            return categories;
        } catch (SQLException e) {
            throw new DAOException("Greška prilikom učitavanja kategorija.", e);
        }
    }

    @Override
    public Map<Integer, List<CategoryOption>> findCandidateCategories() {
        Map<Integer, List<CategoryOption>> result = new HashMap<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_CANDIDATE_CATEGORIES_SQL);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                int candidateId = rs.getInt("candidate_id");
                CategoryOption option = new CategoryOption(
                        rs.getInt("category_id"),
                        rs.getString("category_code"),
                        rs.getString("category_name")
                );
                result.computeIfAbsent(candidateId, ignored -> new ArrayList<>()).add(option);
            }
            return result;
        } catch (SQLException e) {
            throw new DAOException("Greška prilikom učitavanja kategorija kandidata.", e);
        }
    }

    private void setExamParameters(PreparedStatement statement, Exam exam) throws SQLException {
        statement.setInt(1, exam.getCandidateId());
        statement.setInt(2, exam.getCategoryId());
        statement.setString(3, exam.getExamType().getDbValue());
        statement.setTimestamp(4, Timestamp.valueOf(exam.getExamDate()));
        statement.setString(5, exam.getStatus().getDbValue());
        if (exam.getScore() != null) {
            statement.setBigDecimal(6, exam.getScore());
        } else {
            statement.setNull(6, Types.DECIMAL);
        }
    }

    private void saveSupplementalMetadata(Exam exam) {
        String cleanNotes = exam.getNotes() == null ? null : exam.getNotes().trim();
        if (cleanNotes != null && cleanNotes.isEmpty()) {
            cleanNotes = null;
        }
        boolean hasCustomType = exam.getExamType() == ExamType.FIRST_AID;
        boolean hasCustomStatus = exam.getStatus() == ExamStatus.POSTPONED;
        Integer customAttempt = exam.getAttemptNumber() > 0 ? exam.getAttemptNumber() : null;

        if (hasCustomType || hasCustomStatus || customAttempt != null || cleanNotes != null) {
            SUPPLEMENTAL_CACHE.put(exam.getExamId(), new SupplementalMetadata(
                    exam.getExamType(),
                    exam.getStatus(),
                    customAttempt,
                    cleanNotes
            ));
        } else {
            SUPPLEMENTAL_CACHE.remove(exam.getExamId());
        }
    }

    private void enrichExams(List<Exam> exams) {
        Map<String, List<Exam>> grouped = new HashMap<>();
        for (Exam exam : exams) {
            SupplementalMetadata extra = SUPPLEMENTAL_CACHE.get(exam.getExamId());
            if (extra != null) {
                if (extra.examType() != null) {
                    exam.setExamType(extra.examType());
                }
                if (extra.status() != null && exam.getStatus() == ExamStatus.SCHEDULED) {
                    exam.setStatus(extra.status());
                }
                if (extra.notes() != null) {
                    exam.setNotes(extra.notes());
                }
            }
            String key = exam.getCandidateId() + ":" + exam.getCategoryId() + ":"
                    + (exam.getExamType() == null ? "THEORY" : exam.getExamType().name());
            grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(exam);
        }

        for (List<Exam> group : grouped.values()) {
            group.sort(Comparator
                    .comparing(Exam::getExamDate, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparingInt(Exam::getExamId));
            for (int i = 0; i < group.size(); i++) {
                Exam exam = group.get(i);
                SupplementalMetadata extra = SUPPLEMENTAL_CACHE.get(exam.getExamId());
                if (extra != null && extra.attemptNumber() != null && extra.attemptNumber() > 0) {
                    exam.setAttemptNumber(extra.attemptNumber());
                } else {
                    exam.setAttemptNumber(i + 1);
                }
            }
        }
    }

    private void validateExamEntity(Exam exam) {
        if (exam == null) {
            throw new IllegalArgumentException("Podaci o ispitu ne smiju biti null.");
        }
        if (exam.getCandidateId() <= 0 || exam.getCategoryId() <= 0) {
            throw new IllegalArgumentException("Kandidat i kategorija su obavezni.");
        }
        if (exam.getExamType() == null) {
            throw new IllegalArgumentException("Tip ispita je obavezan.");
        }
        if (exam.getExamDate() == null) {
            throw new IllegalArgumentException("Datum i vrijeme ispita su obavezni.");
        }
        if (exam.getStatus() == null) {
            exam.setStatus(ExamStatus.SCHEDULED);
        }
    }
}
