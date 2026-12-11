
package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.database.DatabaseConnection;
import ba.unze.drivedesk.drivedesk.model.Candidate;
import ba.unze.drivedesk.drivedesk.model.TrainingStatus;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

class CandidateDAOTest {

    private final CandidateDAO candidateDAO =
            new MySQLCandidateDAO();


    @Test
    void shouldFindExistingCandidates() {

        Optional<Candidate> emir =
                candidateDAO.findByJmbg("0000000000001");

        assertTrue(emir.isPresent());

        assertEquals("Emir", emir.get().getFirstName());
        assertEquals("Hadžić", emir.get().getLastName());

        List<Candidate> candidates = candidateDAO.findAll();

        assertFalse(candidates.isEmpty());

        System.out.println(
                "Broj pronađenih kandidata: " + candidates.size()
        );
    }


    @Test
    void shouldPerformCandidateCrudOperations()
            throws SQLException {

        int instructorId = findExistingInstructorId();

        String testJmbg = String.format(
                "%013d",
                ThreadLocalRandom.current().nextLong(
                        1_000_000_000_000L,
                        9_999_999_999_999L
                )
        );

        Candidate candidate = new Candidate();

        candidate.setInstructorId(instructorId);
        candidate.setFirstName("Testni");
        candidate.setLastName("Kandidat");
        candidate.setJmbg(testJmbg);
        candidate.setAddress("Testna adresa");
        candidate.setPhone("061000000");
        candidate.setEmail("test@example.com");
        candidate.setTrainingStatus(TrainingStatus.ACTIVE);
        candidate.setTotalPrice(new BigDecimal("1200.00"));

        int candidateId = 0;

        try {

            candidateId = candidateDAO.insert(candidate);

            assertTrue(candidateId > 0);

            System.out.println(
                    "Kandidat dodan. ID: " + candidateId
            );


            Optional<Candidate> foundById =
                    candidateDAO.findById(candidateId);

            assertTrue(foundById.isPresent());

            assertEquals(
                    "Testni",
                    foundById.get().getFirstName()
            );


            Optional<Candidate> foundByJmbg =
                    candidateDAO.findByJmbg(testJmbg);

            assertTrue(foundByJmbg.isPresent());


            candidate.setAddress("Izmijenjena testna adresa");

            boolean updated = candidateDAO.update(candidate);

            assertTrue(updated);

            Optional<Candidate> updatedCandidate =
                    candidateDAO.findById(candidateId);

            assertTrue(updatedCandidate.isPresent());

            assertEquals(
                    "Izmijenjena testna adresa",
                    updatedCandidate.get().getAddress()
            );

            System.out.println("Kandidat uspješno izmijenjen.");


            // DELETE
            boolean deleted =
                    candidateDAO.deleteById(candidateId);

            assertTrue(deleted);

            candidateId = 0;

            assertTrue(
                    candidateDAO.findById(
                            foundById.get().getCandidateId()
                    ).isEmpty()
            );

            System.out.println("Kandidat uspješno obrisan.");

        } finally {

            // Sigurnosno čišćenje ako test ne završi uspješno
            if (candidateId > 0) {
                candidateDAO.deleteById(candidateId);
            }
        }
    }


    private int findExistingInstructorId() throws SQLException {

        String sql = """
                SELECT instructor_id
                FROM instructors
                LIMIT 1
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt("instructor_id");
            }

            throw new SQLException(
                    "U bazi nije pronađen nijedan instruktor."
            );
        }
    }
}
