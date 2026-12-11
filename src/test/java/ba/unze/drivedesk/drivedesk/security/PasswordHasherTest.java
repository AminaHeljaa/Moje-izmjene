package ba.unze.drivedesk.drivedesk.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void shouldHashPassword() {

        String password = "DriveDeskTest123!";

        String hash = PasswordHasher.hashPassword(password);

        assertNotNull(hash);
        assertNotEquals(password, hash);
        assertTrue(hash.startsWith("$2a$"));
    }

    @Test
    void shouldVerifyCorrectPassword() {

        String password = "DriveDeskTest123!";

        String hash = PasswordHasher.hashPassword(password);

        assertTrue(
                PasswordHasher.verifyPassword(password, hash)
        );
    }

    @Test
    void shouldRejectIncorrectPassword() {

        String hash = PasswordHasher.hashPassword(
                "DriveDeskTest123!"
        );

        assertFalse(
                PasswordHasher.verifyPassword("WrongPassword123!", hash)
        );
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {

        String password = "DriveDeskTest123!";

        String firstHash = PasswordHasher.hashPassword(password);
        String secondHash = PasswordHasher.hashPassword(password);

        assertNotEquals(firstHash, secondHash);

        assertTrue(PasswordHasher.verifyPassword(password, firstHash));
        assertTrue(PasswordHasher.verifyPassword(password, secondHash));
    }

    @Test
    void shouldRejectNullPassword() {

        assertFalse(
                PasswordHasher.verifyPassword(null, "$2a$invalid")
        );
    }

    @Test
    void shouldRejectEmptyPasswordWhenHashing() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordHasher.hashPassword("")
        );
    }
}