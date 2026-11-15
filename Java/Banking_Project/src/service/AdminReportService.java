
package service;

import dao.AdminDAO;
import model.Admin;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;

public class AdminReportService {

    private final AdminDAO adminDAO = new AdminDAO();

    // ==========================================
    // CHECK ADMIN AUTHORIZATION
    // ==========================================

    private void requireAdmin(Connection conn, Admin admin)
            throws SQLException {

        if (admin == null ||
                !adminDAO.isActiveAdmin(
                        conn, admin.getAdminId())) {

            throw new SecurityException(
                    "Administrator access denied.");
        }
    }

    // ==========================================
    // VIEW ALL CUSTOMERS
    // ==========================================

    public void viewAllCustomers(Admin admin)
            throws SQLException {

        try (Connection conn = DBConnection.getConnection()) {

            requireAdmin(conn, admin);

            String sql = """
                    SELECT customer_id, name, email,
                           phone, created_at
                    FROM customers
                    ORDER BY customer_id
                    """;

            try (PreparedStatement ps =
                         conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    printCustomer(rs);
                }

                if (!found) {
                    System.out.println("No customers found.");
                }
            }
        }
    }

    // ==========================================
    // SEARCH CUSTOMER BY ID
    // ==========================================

    public void searchCustomer(
            Admin admin, int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        try (Connection conn = DBConnection.getConnection()) {

            requireAdmin(conn, admin);

            String sql = """
                    SELECT customer_id, name, email,
                           phone, created_at
                    FROM customers
                    WHERE customer_id = ?
                    """;

            try (PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setInt(1, customerId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        printCustomer(rs);
                    } else {
                        System.out.println(
                                "Customer not found.");
                    }
                }
            }
        }
    }

    // ==========================================
    // VIEW CUSTOMER ACCOUNTS
    // ==========================================

    public void viewCustomerAccounts(
            Admin admin, int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        try (Connection conn = DBConnection.getConnection()) {

            requireAdmin(conn, admin);

            String sql = """
                    SELECT account_number,
                           account_type,
                           balance,
                           status,
                           created_at
                    FROM accounts
                    WHERE customer_id = ?
                    ORDER BY account_id
                    """;

            try (PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setInt(1, customerId);

                try (ResultSet rs = ps.executeQuery()) {

                    boolean found = false;

                    while (rs.next()) {
                        found = true;

                        System.out.println(
                                "\n--------------------------");
                        System.out.println(
                                "Account Number: " +
                                        rs.getLong("account_number"));
                        System.out.println(
                                "Account Type: " +
                                        rs.getString("account_type"));
                        System.out.println(
                                "Balance: " +
                                        rs.getBigDecimal("balance"));
                        System.out.println(
                                "Status: " +
                                        rs.getString("status"));
                        System.out.println(
                                "Created At: " +
                                        rs.getTimestamp("created_at"));
                    }

                    if (!found) {
                        System.out.println(
                                "No accounts found for customer.");
                    }
                }
            }
        }
    }

    // ==========================================
    // BANKING SUMMARY REPORT
    // ==========================================

    public void bankingSummary(Admin admin)
            throws SQLException {

        try (Connection conn = DBConnection.getConnection()) {

            requireAdmin(conn, admin);

            String sql = """
                    SELECT
                        (SELECT COUNT(*)
                         FROM customers) AS total_customers,

                        (SELECT COUNT(*)
                         FROM accounts) AS total_accounts,

                        (SELECT COUNT(*)
                         FROM accounts
                         WHERE status = 'ACTIVE')
                         AS active_accounts,

                        (SELECT COALESCE(SUM(balance), 0)
                         FROM accounts
                         WHERE status <> 'CLOSED')
                         AS total_account_balances,

                        (SELECT COALESCE(SUM(amount), 0)
                         FROM transactions
                         WHERE transaction_type = 'DEPOSIT')
                         AS total_deposits,

                        (SELECT COALESCE(SUM(amount), 0)
                         FROM transactions
                         WHERE transaction_type = 'WITHDRAW')
                         AS total_withdrawals
                    """;

            try (PreparedStatement ps =
                         conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println(
                            "\n===== BANKING SUMMARY =====");

                    System.out.println(
                            "Total Customers: " +
                                    rs.getLong("total_customers"));

                    System.out.println(
                            "Total Accounts: " +
                                    rs.getLong("total_accounts"));

                    System.out.println(
                            "Active Accounts: " +
                                    rs.getLong("active_accounts"));

                    System.out.println(
                            "Total Account Balances: " +
                                    rs.getBigDecimal(
                                            "total_account_balances"));

                    System.out.println(
                            "Total Deposits: " +
                                    rs.getBigDecimal("total_deposits"));

                    System.out.println(
                            "Total Withdrawals: " +
                                    rs.getBigDecimal("total_withdrawals"));
                }
            }
        }
    }

    // ==========================================
    // LOAN SUMMARY REPORT
    // ==========================================

    public void loanSummary(Admin admin)
            throws SQLException {

        try (Connection conn = DBConnection.getConnection()) {

            requireAdmin(conn, admin);

            String sql = """
                    SELECT
                        COUNT(*) AS total_loans,

                        COALESCE(SUM(
                            CASE WHEN status = 'PENDING'
                            THEN 1 ELSE 0 END
                        ), 0) AS pending_loans,

                        COALESCE(SUM(
                            CASE WHEN status = 'APPROVED'
                            THEN 1 ELSE 0 END
                        ), 0) AS approved_loans,

                        COALESCE(SUM(
                            CASE WHEN status = 'ACTIVE'
                            THEN 1 ELSE 0 END
                        ), 0) AS active_loans,

                        COALESCE(SUM(
                            CASE WHEN status = 'REJECTED'
                            THEN 1 ELSE 0 END
                        ), 0) AS rejected_loans,

                        COALESCE(SUM(
                            CASE WHEN status = 'CLOSED'
                            THEN 1 ELSE 0 END
                        ), 0) AS closed_loans,

                        COALESCE(SUM(
                            CASE WHEN status = 'ACTIVE'
                            THEN outstanding_balance
                            ELSE 0 END
                        ), 0) AS outstanding_amount

                    FROM loan_accounts
                    """;

            try (PreparedStatement ps =
                         conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println(
                            "\n===== LOAN SUMMARY =====");

                    System.out.println(
                            "Total Loans: " +
                                    rs.getLong("total_loans"));

                    System.out.println(
                            "Pending: " +
                                    rs.getLong("pending_loans"));

                    System.out.println(
                            "Approved: " +
                                    rs.getLong("approved_loans"));

                    System.out.println(
                            "Active: " +
                                    rs.getLong("active_loans"));

                    System.out.println(
                            "Rejected: " +
                                    rs.getLong("rejected_loans"));

                    System.out.println(
                            "Closed: " +
                                    rs.getLong("closed_loans"));

                    System.out.println(
                            "Outstanding Amount: " +
                                    rs.getBigDecimal(
                                            "outstanding_amount"));
                }
            }
        }
    }

    // ==========================================
    // CUSTOMER DISPLAY HELPER
    // ==========================================

    private void printCustomer(ResultSet rs)
            throws SQLException {

        System.out.println(
                "\n--------------------------");

        System.out.println(
                "Customer ID: " +
                        rs.getInt("customer_id"));

        System.out.println(
                "Name: " +
                        rs.getString("name"));

        System.out.println(
                "Email: " +
                        rs.getString("email"));

        System.out.println(
                "Phone: " +
                        rs.getString("phone"));

        System.out.println(
                "Registered: " +
                        rs.getTimestamp("created_at"));
    }
}
