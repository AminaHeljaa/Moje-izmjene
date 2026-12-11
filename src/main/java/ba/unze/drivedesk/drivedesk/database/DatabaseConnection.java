
package ba.unze.drivedesk.drivedesk.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            System.getenv().getOrDefault(
                    "DB_URL",
                    "jdbc:mysql://localhost:3306/drivedesk_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
            );

    private static final String USER =
            System.getenv("DB_USER");

    private static final String PASSWORD =
            System.getenv("DB_PASSWORD");

    private DatabaseConnection() {

    }

    public static Connection getConnection() throws SQLException {

        if (USER == null || PASSWORD == null) {
            throw new SQLException(
                    "Nedostaju DB_USER ili DB_PASSWORD environment varijable."
            );
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
