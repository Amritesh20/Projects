
package service;

import dao.AdminDAO;
import model.Admin;
import util.DBConnection;
import util.PasswordUtil;

import java.math.BigDecimal;
import java.sql.*;

public class AdminService {

    private final AdminDAO adminDAO = new AdminDAO();

    // ==========================================
    // ADMIN LOGIN
    // ==========================================

    public Admin login(String username, String password)
            throws SQLException {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }

        try (Connection conn = DBConnection.getConnection()) {

            AdminDAO.AdminCredentials credentials =
                    adminDAO.findByUsername(
                            conn, username.trim());

            if (credentials == null) {
                return null;
            }

            if (!PasswordUtil.verifyPassword(
                    password, credentials.passwordHash)) {
                return null;
            }

            Admin admin = credentials.admin;

            if (!"ACTIVE".equals(admin.getStatus())) {
                return null;
            }

            return admin;
        }
    }

    // ==========================================
    // ADMIN AUTHORIZATION
    // ==========================================

    private void requireActiveAdmin(
            Connection conn, Admin admin)
            throws SQLException {

        if (admin == null
                || !adminDAO.isActiveAdmin(
                conn, admin.getAdminId())) {

            throw new SecurityException(
                    "Administrator is not authorized.");
        }
    }

    // ==========================================
    // BLOCK / UNBLOCK ACCOUNT
    // ==========================================

    public void changeAccountStatus(
            Admin admin,
            long accountNumber,
            String newStatus)
            throws SQLException {

        if (accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account number.");
        }

        if (!"ACTIVE".equals(newStatus)
                && !"BLOCKED".equals(newStatus)) {

            throw new IllegalArgumentException(
                    "Status must be ACTIVE or BLOCKED.");
        }

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                requireActiveAdmin(conn, admin);

                String sql = """
                        UPDATE accounts
                        SET status = ?
                        WHERE account_number = ?
                          AND status <> 'CLOSED'
                        """;

                int updated;

                try (PreparedStatement ps =
                             conn.prepareStatement(sql)) {

                    ps.setString(1, newStatus);
                    ps.setLong(2, accountNumber);

                    updated = ps.executeUpdate();
                }

                if (updated == 0) {
                    throw new SQLException(
                            "Account not found, closed, " +
                                    "or already has the requested status.");
                }

                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ==========================================
    // VIEW PENDING LOANS
    // ==========================================

    public void viewPendingLoans(Admin admin)
            throws SQLException {

        try (Connection conn = DBConnection.getConnection()) {

            requireActiveAdmin(conn, admin);

            String sql = """
                    SELECT loan_number,
                           customer_id,
                           loan_type,
                           principal_amount,
                           interest_rate,
                           tenure_months,
                           emi_amount,
                           status
                    FROM loan_accounts
                    WHERE status = 'PENDING'
                    ORDER BY loan_id
                    """;

            try (PreparedStatement ps =
                         conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println(
                            "\n------------------------------");
                    System.out.println(
                            "Loan Number: " +
                                    rs.getLong("loan_number"));
                    System.out.println(
                            "Customer ID: " +
                                    rs.getInt("customer_id"));
                    System.out.println(
                            "Loan Type: " +
                                    rs.getString("loan_type"));
                    System.out.println(
                            "Principal: " +
                                    rs.getBigDecimal("principal_amount"));
                    System.out.println(
                            "Annual Rate: " +
                                    rs.getBigDecimal("interest_rate") + "%");
                    System.out.println(
                            "Tenure: " +
                                    rs.getInt("tenure_months") + " months");
                    System.out.println(
                            "EMI: " +
                                    rs.getBigDecimal("emi_amount"));
                    System.out.println(
                            "Status: " +
                                    rs.getString("status"));
                }

                if (!found) {
                    System.out.println(
                            "No pending loan applications.");
                }
            }
        }
    }

    // ==========================================
    // APPROVE LOAN
    // ==========================================

    public void approveLoan(Admin admin, long loanNumber)
            throws SQLException {

        changeLoanStatus(
                admin,
                loanNumber,
                "PENDING",
                "APPROVED",
                "APPROVE");
    }

    // ==========================================
    // REJECT LOAN
    // ==========================================

    public void rejectLoan(Admin admin, long loanNumber)
            throws SQLException {

        changeLoanStatus(
                admin,
                loanNumber,
                "PENDING",
                "REJECTED",
                "REJECT");
    }

    private void changeLoanStatus(
            Admin admin,
            long loanNumber,
            String expectedStatus,
            String newStatus,
            String actionType)
            throws SQLException {

        if (loanNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid loan number.");
        }

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                requireActiveAdmin(conn, admin);

                long loanId;
                String currentStatus;

                String selectSql = """
                        SELECT loan_id, status
                        FROM loan_accounts
                        WHERE loan_number = ?
                        FOR UPDATE
                        """;

                try (PreparedStatement ps =
                             conn.prepareStatement(selectSql)) {

                    ps.setLong(1, loanNumber);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Loan not found.");
                        }

                        loanId = rs.getLong("loan_id");
                        currentStatus = rs.getString("status");
                    }
                }

                if (!expectedStatus.equals(currentStatus)) {
                    throw new SQLException(
                            "Loan must be " + expectedStatus +
                                    ". Current status: " + currentStatus);
                }

                updateLoanStatus(conn, loanId, newStatus);

                recordAdminAction(
                        conn,
                        loanId,
                        admin.getAdminId(),
                        actionType);

                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ==========================================
    // DISBURSE APPROVED LOAN
    // ==========================================

    public void disburseLoan(Admin admin, long loanNumber)
            throws SQLException {

        if (loanNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid loan number.");
        }

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                requireActiveAdmin(conn, admin);

                long loanId;
                int customerId;
                int accountId;
                BigDecimal principal;
                String loanStatus;

                String loanSql = """
                        SELECT loan_id,
                               customer_id,
                               disbursement_account_id,
                               principal_amount,
                               status
                        FROM loan_accounts
                        WHERE loan_number = ?
                        FOR UPDATE
                        """;

                try (PreparedStatement ps =
                             conn.prepareStatement(loanSql)) {

                    ps.setLong(1, loanNumber);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Loan not found.");
                        }

                        loanId = rs.getLong("loan_id");
                        customerId = rs.getInt("customer_id");
                        accountId = rs.getInt(
                                "disbursement_account_id");
                        principal = rs.getBigDecimal(
                                "principal_amount");
                        loanStatus = rs.getString("status");
                    }
                }

                if (!"APPROVED".equals(loanStatus)) {
                    throw new SQLException(
                            "Only APPROVED loans can be disbursed.");
                }

                if (principal == null
                        || principal.signum() <= 0) {
                    throw new SQLException(
                            "Invalid loan principal.");
                }

                BigDecimal oldBalance;

                String accountSql = """
                        SELECT customer_id, balance, status
                        FROM accounts
                        WHERE account_id = ?
                        FOR UPDATE
                        """;

                try (PreparedStatement ps =
                             conn.prepareStatement(accountSql)) {

                    ps.setInt(1, accountId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Disbursement account not found.");
                        }

                        if (rs.getInt("customer_id")
                                != customerId) {
                            throw new SQLException(
                                    "Disbursement account owner mismatch.");
                        }

                        if (!"ACTIVE".equals(
                                rs.getString("status"))) {
                            throw new SQLException(
                                    "Disbursement account is not active.");
                        }

                        oldBalance =
                                rs.getBigDecimal("balance");
                    }
                }

                BigDecimal newBalance =
                        oldBalance.add(principal);

                String balanceSql = """
                        UPDATE accounts
                        SET balance = ?
                        WHERE account_id = ?
                        """;

                try (PreparedStatement ps =
                             conn.prepareStatement(balanceSql)) {

                    ps.setBigDecimal(1, newBalance);
                    ps.setInt(2, accountId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Failed to credit loan principal.");
                    }
                }

                // Existing transactions schema permits DEPOSIT.
                // Record the credit while preserving the
                // current transaction table compatibility.
                String transactionSql = """
                        INSERT INTO transactions
                        (account_id, transaction_type,
                         amount, balance_after,
                         reference_account)
                        VALUES (?, 'DEPOSIT', ?, ?, NULL)
                        """;

                try (PreparedStatement ps =
                             conn.prepareStatement(transactionSql)) {

                    ps.setInt(1, accountId);
                    ps.setBigDecimal(2, principal);
                    ps.setBigDecimal(3, newBalance);

                    ps.executeUpdate();
                }

                updateLoanStatus(conn, loanId, "ACTIVE");

                recordAdminAction(
                        conn,
                        loanId,
                        admin.getAdminId(),
                        "DISBURSE");

                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ==========================================
    // HELPER: UPDATE LOAN STATUS
    // ==========================================

    private void updateLoanStatus(
            Connection conn,
            long loanId,
            String status)
            throws SQLException {

        String sql = """
                UPDATE loan_accounts
                SET status = ?
                WHERE loan_id = ?
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setLong(2, loanId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Failed to update loan status.");
            }
        }
    }

    // ==========================================
    // HELPER: RECORD ADMIN ACTION
    // ==========================================

    private void recordAdminAction(
            Connection conn,
            long loanId,
            int adminId,
            String actionType)
            throws SQLException {

        String sql = """
                INSERT INTO loan_admin_actions
                (loan_id, admin_id, action_type)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setLong(1, loanId);
            ps.setInt(2, adminId);
            ps.setString(3, actionType);

            ps.executeUpdate();
        }
    }
}
