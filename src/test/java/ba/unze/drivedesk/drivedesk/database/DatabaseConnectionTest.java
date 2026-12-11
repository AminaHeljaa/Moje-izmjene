
package ba.unze.drivedesk.drivedesk.database;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @Test
    void shouldConnectToDatabase() {

        try (Connection connection = DatabaseConnection.getConnection()) {

            assertNotNull(connection, "Konekcija ne smije biti null.");
            assertTrue(connection.isValid(2), "Konekcija mora biti aktivna.");

            System.out.println("USPJESNO POVEZIVANJE S MYSQL BAZOM!");

        } catch (SQLException e) {
            fail("Neuspjesno povezivanje s bazom: " + e.getMessage());
        }
    }
}
