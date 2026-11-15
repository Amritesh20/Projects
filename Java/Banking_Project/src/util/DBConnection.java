
package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
//amri1234#
public final class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3308/banking_system";

    private DBConnection() {
    }

    public static Connection getConnection()
            throws SQLException {

        String user = System.getenv()
                .getOrDefault("BANK_DB_USER", "root");

        String password =
                System.getenv("BANK_DB_PASSWORD");

        if (password == null || password.isBlank()) {
            throw new SQLException(
                    "BANK_DB_PASSWORD is not configured");
        }

        return DriverManager.getConnection(
                URL, user, password);
    }
}
