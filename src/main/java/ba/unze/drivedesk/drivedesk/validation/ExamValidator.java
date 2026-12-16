package ba.unze.drivedesk.drivedesk.validation;

import ba.unze.drivedesk.drivedesk.model.Candidate;
import ba.unze.drivedesk.drivedesk.model.ExamStatus;
import ba.unze.drivedesk.drivedesk.model.ExamType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Direktno testabilna validacija ispita bez zavisnosti od JavaFX-a ili baze podataka.
 */
public final class ExamValidator {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("H:mm");

    private ExamValidator() {
    }

    public static LocalTime parseTime(String timeText) {
        if (timeText == null || timeText.isBlank()) {
            throw new IllegalArgumentException("Vrijeme ispita je obavezno.");
        }
        try {
            return LocalTime.parse(timeText.trim(), TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Neispravan format vremena.", e);
        }
    }

    public static int parseAttemptNumber(String attemptText) {
        if (attemptText == null || attemptText.isBlank()) {
            throw new NumberFormatException("Attempt number is required");
        }
        int parsed = Integer.parseInt(attemptText.trim());
        if (parsed < 1 || parsed > 20) {
            throw new IllegalArgumentException("Attempt out of range");
        }
        return parsed;
    }

    public static BigDecimal parseScore(String scoreText) {
        if (scoreText == null || scoreText.isBlank()) {
            return null;
        }
        String normalized = scoreText.trim().replace(',', '.');
        if (!normalized.matches("\\d{1,3}(\\.\\d{1,2})?")) {
            throw new NumberFormatException("Invalid score format");
        }
        BigDecimal value = new BigDecimal(normalized).setScale(2, RoundingMode.UNNECESSARY);
        if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(new BigDecimal("100.00")) > 0) {
            throw new IllegalArgumentException("Score out of range");
        }
        return value;
    }

    public static String validateExam(Candidate candidate,
                                      ExamType examType,
                                      LocalDate date,
                                      String timeText,
                                      ExamStatus status,
                                      String attemptText,
                                      String scoreText,
                                      String notes) {
        if (candidate == null) {
            return "Odaberite kandidata.";
        }
        if (examType == null) {
            return "Odaberite tip ispita.";
        }
        if (date == null) {
            return "Odaberite datum ispita.";
        }
        try {
            parseTime(timeText);
        } catch (IllegalArgumentException e) {
            return "Unesite ispravno vrijeme ispita u formatu HH:mm (npr. 09:30).";
        }
        if (status == null) {
            return "Odaberite status ispita.";
        }
        try {
            parseAttemptNumber(attemptText);
        } catch (IllegalArgumentException e) {
            return "Broj pokušaja mora biti cijeli broj između 1 i 20.";
        }
        try {
            parseScore(scoreText);
        } catch (IllegalArgumentException e) {
            return "Bodovi moraju biti broj između 0 i 100 (najviše 2 decimale).";
        }
        if (notes != null && notes.trim().length() > 255) {
            return "Napomena može sadržavati najviše 255 znakova.";
        }
        return null;
    }
}
