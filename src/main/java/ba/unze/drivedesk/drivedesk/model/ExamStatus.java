package ba.unze.drivedesk.drivedesk.model;

import java.util.Optional;

public enum ExamStatus {
    SCHEDULED("Zakazan", "● Zakazan", "SCHEDULED", "status-scheduled"),
    PASSED("Položio", "● Položio", "PASSED", "status-passed"),
    FAILED("Pao", "● Pao", "FAILED", "status-failed"),
    POSTPONED("Odgođen", "● Odgođen", "SCHEDULED", "status-postponed");

    private final String label;
    private final String badgeText;
    private final String dbValue;
    private final String styleClass;

    ExamStatus(String label, String badgeText, String dbValue, String styleClass) {
        this.label = label;
        this.badgeText = badgeText;
        this.dbValue = dbValue;
        this.styleClass = styleClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeText() {
        return badgeText;
    }

    public String getDbValue() {
        return dbValue;
    }

    public String getStyleClass() {
        return styleClass;
    }

    public static ExamStatus fromDatabaseValue(String value) {
        if (value == null) {
            return SCHEDULED;
        }
        String normalized = value.trim().toUpperCase();
        return switch (normalized) {
            case "PASSED" -> PASSED;
            case "FAILED" -> FAILED;
            case "POSTPONED" -> POSTPONED;
            default -> SCHEDULED;
        };
    }

    public static Optional<ExamStatus> fromLabel(String label) {
        if (label == null) {
            return Optional.empty();
        }
        for (ExamStatus status : values()) {
            if (status.label.equals(label)) {
                return Optional.of(status);
            }
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return label;
    }
}
