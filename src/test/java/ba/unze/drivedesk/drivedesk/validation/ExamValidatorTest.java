package ba.unze.drivedesk.drivedesk.validation;

import ba.unze.drivedesk.drivedesk.model.Candidate;
import ba.unze.drivedesk.drivedesk.model.ExamStatus;
import ba.unze.drivedesk.drivedesk.model.ExamType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class ExamValidatorTest {

    private Candidate candidate() {
        Candidate c = new Candidate();
        c.setCandidateId(1);
        c.setFirstName("Amila");
        c.setLastName("Kovač");
        c.setJmbg("1203999155012");
        return c;
    }

    @Test
    void shouldAcceptValidExamInput() {
        String error = ExamValidator.validateExam(
                candidate(),
                ExamType.THEORY,
                LocalDate.of(2026, 12, 20),
                "09:30",
                ExamStatus.PASSED,
                "1",
                "92,50",
                "Uredno položen teoretski ispit"
        );
        assertNull(error);
    }

    @Test
    void shouldAcceptBlankScoreForScheduledExam() {
        String error = ExamValidator.validateExam(
                candidate(),
                ExamType.PRACTICAL,
                LocalDate.of(2026, 12, 22),
                "14:00",
                ExamStatus.SCHEDULED,
                "2",
                "",
                null
        );
        assertNull(error);
        assertNull(ExamValidator.parseScore("   "));
    }

    @Test
    void shouldRejectMissingRequiredFields() {
        assertEquals("Odaberite kandidata.",
                ExamValidator.validateExam(null, ExamType.THEORY, LocalDate.now(), "09:00", ExamStatus.SCHEDULED, "1", "", null));
        assertEquals("Odaberite tip ispita.",
                ExamValidator.validateExam(candidate(), null, LocalDate.now(), "09:00", ExamStatus.SCHEDULED, "1", "", null));
        assertEquals("Odaberite datum ispita.",
                ExamValidator.validateExam(candidate(), ExamType.FIRST_AID, null, "09:00", ExamStatus.SCHEDULED, "1", "", null));
        assertEquals("Odaberite status ispita.",
                ExamValidator.validateExam(candidate(), ExamType.THEORY, LocalDate.now(), "09:00", null, "1", "", null));
    }

    @Test
    void shouldValidateTimeFormat() {
        assertEquals(LocalTime.of(9, 5), ExamValidator.parseTime("9:05"));
        assertEquals(LocalTime.of(16, 45), ExamValidator.parseTime("16:45"));

        assertNotNull(ExamValidator.validateExam(
                candidate(), ExamType.THEORY, LocalDate.now(), "25:99", ExamStatus.SCHEDULED, "1", "", null));
        assertNotNull(ExamValidator.validateExam(
                candidate(), ExamType.THEORY, LocalDate.now(), "", ExamStatus.SCHEDULED, "1", "", null));
    }

    @Test
    void shouldValidateAttemptNumberBounds() {
        assertEquals(1, ExamValidator.parseAttemptNumber("1"));
        assertEquals(20, ExamValidator.parseAttemptNumber("20"));

        assertThrows(IllegalArgumentException.class, () -> ExamValidator.parseAttemptNumber("0"));
        assertThrows(IllegalArgumentException.class, () -> ExamValidator.parseAttemptNumber("21"));
        assertThrows(NumberFormatException.class, () -> ExamValidator.parseAttemptNumber("abc"));

        assertNotNull(ExamValidator.validateExam(
                candidate(), ExamType.THEORY, LocalDate.now(), "09:00", ExamStatus.SCHEDULED, "0", "", null));
    }

    @Test
    void shouldNormalizeAndValidateScoreRange() {
        assertEquals(new BigDecimal("85.50"), ExamValidator.parseScore("85,5"));
        assertEquals(new BigDecimal("100.00"), ExamValidator.parseScore("100"));
        assertEquals(new BigDecimal("0.00"), ExamValidator.parseScore("0"));

        assertThrows(IllegalArgumentException.class, () -> ExamValidator.parseScore("100.01"));
        assertThrows(NumberFormatException.class, () -> ExamValidator.parseScore("88.123"));
        assertThrows(NumberFormatException.class, () -> ExamValidator.parseScore("-5"));
    }

    @Test
    void shouldRejectNotesOver255Characters() {
        String tooLong = "x".repeat(256);
        String error = ExamValidator.validateExam(
                candidate(), ExamType.THEORY, LocalDate.now(), "10:00", ExamStatus.SCHEDULED, "1", "", tooLong);
        assertEquals("Napomena može sadržavati najviše 255 znakova.", error);
    }
}
