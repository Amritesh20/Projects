// ============================================================
// DBConnection.java
// ============================================================

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3308/db_shopping_cart";

    private static final String USER = "root";

    // Change according to your MySQL password
    private static final String PASSWORD = "amri1234#";

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }
}