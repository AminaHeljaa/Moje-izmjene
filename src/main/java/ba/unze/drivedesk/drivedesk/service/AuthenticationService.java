package ba.unze.drivedesk.drivedesk.service;

import ba.unze.drivedesk.drivedesk.dao.UserDAO;
import ba.unze.drivedesk.drivedesk.model.User;
import ba.unze.drivedesk.drivedesk.security.PasswordHasher;

import java.util.Optional;

public class AuthenticationService {

    private final UserDAO userDAO;

    public AuthenticationService(UserDAO userDAO) {
        if (userDAO == null) {
            throw new IllegalArgumentException(
                    "UserDAO ne smije biti null."
            );
        }

        this.userDAO = userDAO;
    }

    public Optional<User> authenticate(String username, String password) {

        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {
            return Optional.empty();
        }

        Optional<User> optionalUser =
                userDAO.findByUsername(username.trim());

        if (optionalUser.isEmpty()) {
            return Optional.empty();
        }

        User user = optionalUser.get();

        if (!user.isActive()) {
            return Optional.empty();
        }

        boolean passwordCorrect = PasswordHasher.verifyPassword(
                password,
                user.getPasswordHash()
        );

        if (!passwordCorrect) {
            return Optional.empty();
        }

        return Optional.of(user);
    }
}