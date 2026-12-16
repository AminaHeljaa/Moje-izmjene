package ba.unze.drivedesk.drivedesk.security;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordHasher {

    private static final int LOG_ROUNDS = 12;

    private PasswordHasher() {
    }

    public static String hashPassword(String password) {

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Lozinka ne smije biti prazna."
            );
        }

        return BCrypt.hashpw(password, BCrypt.gensalt(LOG_ROUNDS));
    }

    public static boolean verifyPassword(
            String password,
            String passwordHash
    ) {

        if (password == null || passwordHash == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(password, passwordHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}