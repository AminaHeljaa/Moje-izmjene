package ba.unze.drivedesk.drivedesk.dao;

import ba.unze.drivedesk.drivedesk.model.User;

import java.util.Optional;

public interface UserDAO {

    Optional<User> findByUsername(String username);
}