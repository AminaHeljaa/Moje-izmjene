
package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.database.DatabaseConnection;
import ba.unze.drivedesk.drivedesk.model.Candidate;
import ba.unze.drivedesk.drivedesk.model.TrainingStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLCandidateDAO implements CandidateDAO {

    private static final String INSERT_SQL = """
            INSERT INTO candidates (
                instructor_id,
                first_name,
                last_name,
                jmbg,
                date_of_birth,
                address,
                phone,
                email,
                training_status,
                total_price
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_ID_SQL = """
            SELECT *
            FROM candidates
            WHERE candidate_id = ?
            """;

    private static final String SELECT_BY_JMBG_SQL = """
            SELECT *
            FROM candidates
            WHERE jmbg = ?
            """;

    private static final String SELECT_ALL_SQL = """
            SELECT *
            FROM candidates
            ORDER BY last_name, first_name
            """;

    private static final String UPDATE_SQL = """
            UPDATE candidates
            SET instructor_id = ?,
                first_name = ?,
                last_name = ?,
                jmbg = ?,
                date_of_birth = ?,
                address = ?,
                phone = ?,
                email = ?,
                training_status = ?,
                total_price = ?
            WHERE candidate_id = ?
            """;

    private static final String DELETE_SQL = """
            DELETE FROM candidates
            WHERE candidate_id = ?
            """;


    @Override
    public int insert(Candidate candidate) {

        validateCandidate(candidate);

        String sql = INSERT_SQL;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            setCandidateParameters(statement, candidate);

            statement.executeUpdate();

            try (ResultSet generatedKeys =
                         statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {

                    int candidateId = generatedKeys.getInt(1);

                    candidate.setCandidateId(candidateId);

                    return candidateId;
                }

                throw new DAOException(
                        "Kandidat je dodan, ali ID nije vraćen."
                );
            }

        } catch (SQLException e) {

            throw new DAOException(
                    "Greška prilikom dodavanja kandidata.",
                    e
            );
        }
    }


    @Override
    public Optional<Candidate> findById(int candidateId) {

        String sql = SELECT_BY_ID_SQL;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, candidateId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(
                            CandidateMapper.map(resultSet)
                    );
                }

                return Optional.empty();
            }

        } catch (SQLException e) {

            throw new DAOException(
                    "Greška prilikom pronalaženja kandidata.",
                    e
            );
        }
    }


    @Override
    public Optional<Candidate> findByJmbg(String jmbg) {

        String sql = SELECT_BY_JMBG_SQL;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, jmbg);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(
                            CandidateMapper.map(resultSet)
                    );
                }

                return Optional.empty();
            }

        } catch (SQLException e) {

            throw new DAOException(
                    "Greška prilikom pronalaženja kandidata po JMBG-u.",
                    e
            );
        }
    }


    @Override
    public List<Candidate> findAll() {

        List<Candidate> candidates = new ArrayList<>();

        String sql = SELECT_ALL_SQL;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                candidates.add(
                        CandidateMapper.map(resultSet)
                );
            }

            return candidates;

        } catch (SQLException e) {

            throw new DAOException(
                    "Greška prilikom učitavanja kandidata.",
                    e
            );
        }
    }


    @Override
    public boolean update(Candidate candidate) {

        validateCandidate(candidate);

        if (candidate.getCandidateId() <= 0) {
            throw new IllegalArgumentException(
                    "ID kandidata nije ispravan."
            );
        }

        String sql = UPDATE_SQL;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            setCandidateParameters(statement, candidate);

            statement.setInt(
                    11,
                    candidate.getCandidateId()
            );

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new DAOException(
                    "Greška prilikom izmjene kandidata.",
                    e
            );
        }
    }


    @Override
    public boolean deleteById(int candidateId) {

        if (candidateId <= 0) {
            throw new IllegalArgumentException(
                    "ID kandidata nije ispravan."
            );
        }

        String sql = DELETE_SQL;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, candidateId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {

                throw new DAOException(
                        "Kandidat se ne može obrisati jer postoje "
                                + "povezani zapisi u drugim tabelama.",
                        e
                );
            }

            throw new DAOException(
                    "Greška prilikom brisanja kandidata.",
                    e
            );
        }
    }


    private void setCandidateParameters(
            PreparedStatement statement,
            Candidate candidate
    ) throws SQLException {

        statement.setInt(
                1,
                candidate.getInstructorId()
        );

        statement.setString(
                2,
                candidate.getFirstName()
        );

        statement.setString(
                3,
                candidate.getLastName()
        );

        statement.setString(
                4,
                candidate.getJmbg()
        );

        if (candidate.getDateOfBirth() != null) {

            statement.setDate(
                    5,
                    Date.valueOf(candidate.getDateOfBirth())
            );

        } else {

            statement.setNull(5, Types.DATE);
        }

        statement.setString(
                6,
                candidate.getAddress()
        );

        statement.setString(
                7,
                candidate.getPhone()
        );

        statement.setString(
                8,
                candidate.getEmail()
        );

        TrainingStatus status = candidate.getTrainingStatus() == null
                ? TrainingStatus.ACTIVE
                : candidate.getTrainingStatus();

        candidate.setTrainingStatus(status);

        statement.setString(
                9,
                status.name()
        );

        BigDecimal totalPrice = candidate.getTotalPrice() == null
                ? BigDecimal.ZERO
                : candidate.getTotalPrice();

        candidate.setTotalPrice(totalPrice);

        statement.setBigDecimal(
                10,
                totalPrice
        );
    }


    private void validateCandidate(Candidate candidate) {

        if (candidate == null) {
            throw new IllegalArgumentException(
                    "Kandidat ne smije biti null."
            );
        }

        if (candidate.getInstructorId() <= 0) {
            throw new IllegalArgumentException(
                    "Kandidat mora imati ispravnog instruktora."
            );
        }

        if (candidate.getFirstName() == null
                || candidate.getFirstName().isBlank()) {

            throw new IllegalArgumentException(
                    "Ime kandidata je obavezno."
            );
        }

        if (candidate.getLastName() == null
                || candidate.getLastName().isBlank()) {

            throw new IllegalArgumentException(
                    "Prezime kandidata je obavezno."
            );
        }

        if (candidate.getJmbg() == null
                || candidate.getJmbg().isBlank()) {

            throw new IllegalArgumentException(
                    "JMBG kandidata je obavezan."
            );
        }
    }
}
