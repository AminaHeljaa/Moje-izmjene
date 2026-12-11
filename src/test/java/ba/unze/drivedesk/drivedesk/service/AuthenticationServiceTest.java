package ba.unze.drivedesk.drivedesk.service;

import ba.unze.drivedesk.drivedesk.dao.UserDAO;
import ba.unze.drivedesk.drivedesk.model.User;
import ba.unze.drivedesk.drivedesk.security.PasswordHasher;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationServiceTest {

    private UserDAO userDAO;
    private AuthenticationService authenticationService;

    private final String password = "DriveDeskTest123!";

    @BeforeEach
    void setUp() {

        userDAO = username -> {
            if ("test.user".equals(username)) {
                return Optional.of(
                        new User(
                                1,
                                "test.user",
                                PasswordHasher.hashPassword(password),
                                "EMPLOYEE",
                                true
                        )
                );
            }

            if ("inactive.user".equals(username)) {
                return Optional.of(
                        new User(
                                2,
                                "inactive.user",
                                PasswordHasher.hashPassword(password),
                                "EMPLOYEE",
                                false
                        )
                );
            }

            return Optional.empty();
        };

        authenticationService = new AuthenticationService(userDAO);
    }

    @Test
    void shouldAuthenticateWithCorrectCredentials() {

        Optional<User> result =
                authenticationService.authenticate("test.user", password);

        assertTrue(result.isPresent());
        assertEquals("test.user", result.get().getUsername());
        assertEquals("EMPLOYEE", result.get().getRoleName());
    }

    @Test
    void shouldRejectIncorrectPassword() {

        Optional<User> result =
                authenticationService.authenticate(
                        "test.user",
                        "WrongPassword123!"
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectUnknownUsername() {

        Optional<User> result =
                authenticationService.authenticate(
                        "unknown.user",
                        password
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectInactiveUser() {

        Optional<User> result =
                authenticationService.authenticate(
                        "inactive.user",
                        password
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectEmptyCredentials() {

        assertTrue(
                authenticationService.authenticate("", password).isEmpty()
        );

        assertTrue(
                authenticationService.authenticate("test.user", "").isEmpty()
        );
    }

    @Test
    void shouldRejectNullCredentials() {

        assertTrue(
                authenticationService.authenticate(null, password).isEmpty()
        );

        assertTrue(
                authenticationService.authenticate("test.user", null).isEmpty()
        );
    }
}