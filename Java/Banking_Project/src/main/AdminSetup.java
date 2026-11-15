package main;

import util.DBConnection;
import util.PasswordUtil;

import java.io.Console;
import java.sql.*;
import java.util.Arrays;

public class AdminSetup {

    public static void main(String[] args)
            throws Exception {

        Console console = System.console();

        if (console == null) {
            System.out.println(
                    "Run this setup from a terminal " +
                            "to enter the password securely.");
            return;
        }

        String username =
                console.readLine("Admin username: ").trim();

        char[] password =
                console.readPassword("Admin password: ");

        if (username.isBlank() ||
                password == null ||
                password.length < 12) {
            System.out.println("Invalid admin credentials.");
            return;
        }

        try {
            String hash = PasswordUtil.hashPassword(
                    new String(password));

            String sql = """
                    INSERT INTO admins
                    (username, password_hash, role, status)
                    VALUES (?, ?, 'SUPER_ADMIN', 'ACTIVE')
                    """;

            try (Connection conn =
                         DBConnection.getConnection();
                 PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setString(1, username);
                ps.setString(2, hash);

                ps.executeUpdate();

                System.out.println(
                        "Initial admin created.");
            }
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
