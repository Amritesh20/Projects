
package dao;

import model.Customer;
import util.DBConnection;

import java.sql.*;

public class CustomerDAO {

    public boolean emailExists(String email)
            throws SQLException {

        String sql =
                "SELECT 1 FROM customers WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean phoneExists(String phone)
            throws SQLException {

        String sql =
                "SELECT 1 FROM customers WHERE phone = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(1, phone);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int registerCustomer(
            String name,
            String email,
            String phone,
            String passwordHash) throws SQLException {

        String sql = """
                INSERT INTO customers
                (name, email, phone, password)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, passwordHash);

            int rows = ps.executeUpdate();

            if (rows != 1) {
                throw new SQLException(
                        "Customer registration failed");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getInt(1);
                }

                throw new SQLException(
                        "Customer ID not generated");
            }
        }
    }

    public Customer findByEmail(String email)
            throws SQLException {

        String sql = """
                SELECT customer_id, name, email,
                       phone, password
                FROM customers
                WHERE email = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Customer(
                            rs.getInt("customer_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("password")
                    );
                }
            }
        }

        return null;
    }
}
