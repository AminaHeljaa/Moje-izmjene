package ba.unze.drivedesk.drivedesk.model;

import java.util.Optional;

public enum ExamType {
    THEORY("Teorija (Testovi)", "Teorija", "THEORY", "exam-type-theory"),
    FIRST_AID("Prva pomoć", "Prva pomoć", "THEORY", "exam-type-first-aid"),
    PRACTICAL("Vožnja (Praktični dio)", "Vožnja", "PRACTICAL", "exam-type-practical");

    private final String displayName;
    private final String badgeLabel;
    private final String dbValue;
    private final String pillStyleClass;

    ExamType(String displayName, String badgeLabel, String dbValue, String pillStyleClass) {
        this.displayName = displayName;
        this.badgeLabel = badgeLabel;
        this.dbValue = dbValue;
        this.pillStyleClass = pillStyleClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeLabel() {
        return badgeLabel;
    }

    public String getDbValue() {
        return dbValue;
    }

    public String getPillStyleClass() {
        return pillStyleClass;
    }

    public static ExamType fromDatabaseValue(String value) {
        if (value == null) {
            return THEORY;
        }
        String normalized = value.trim().toUpperCase();
        return switch (normalized) {
            case "PRACTICAL" -> PRACTICAL;
            case "FIRST_AID" -> FIRST_AID;
            default -> THEORY;
        };
    }

    public static Optional<ExamType> fromDisplayName(String label) {
        if (label == null) {
            return Optional.empty();
        }
        for (ExamType type : values()) {
            if (type.displayName.equals(label) || type.badgeLabel.equals(label)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return displayName;
    }
}
