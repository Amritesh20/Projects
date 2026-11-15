
package dao;

import model.Admin;

import java.sql.*;

public class AdminDAO {

    public static class AdminCredentials {

        public final Admin admin;
        public final String passwordHash;

        public AdminCredentials(
                Admin admin,
                String passwordHash) {

            this.admin = admin;
            this.passwordHash = passwordHash;
        }
    }

    public AdminCredentials findByUsername(
            Connection conn,
            String username) throws SQLException {

        String sql = """
                SELECT admin_id, username,
                       password_hash, role, status
                FROM admins
                WHERE username = ?
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                Admin admin = new Admin(
                        rs.getInt("admin_id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("status")
                );

                return new AdminCredentials(
                        admin,
                        rs.getString("password_hash")
                );
            }
        }
    }

    public boolean isActiveAdmin(
            Connection conn, int adminId)
            throws SQLException {

        String sql = """
                SELECT 1
                FROM admins
                WHERE admin_id = ?
                  AND status = 'ACTIVE'
                  AND role IN ('ADMIN', 'SUPER_ADMIN')
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setInt(1, adminId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
