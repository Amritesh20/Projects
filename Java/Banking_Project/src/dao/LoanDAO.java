
package dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.concurrent.ThreadLocalRandom;

public class LoanDAO {

    public static class LoanRecord {

        public long loanId;
        public long loanNumber;
        public int customerId;
        public int accountId;
        public BigDecimal principal;
        public BigDecimal interestRate;
        public BigDecimal emi;
        public BigDecimal outstanding;
        public String status;
    }

    public long createLoan(
            Connection conn,
            int customerId,
            int accountId,
            String loanType,
            BigDecimal principal,
            BigDecimal rate,
            int months,
            BigDecimal emi)
            throws SQLException {

        String sql = """
                INSERT INTO loan_accounts
                (loan_number, customer_id,
                 disbursement_account_id,
                 loan_type, principal_amount,
                 interest_rate, tenure_months,
                 emi_amount, outstanding_balance, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')
                """;

        for (int attempt = 0; attempt < 5; attempt++) {

            long loanNumber = ThreadLocalRandom.current()
                    .nextLong(100000000000L, 1000000000000L);

            try (PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setLong(1, loanNumber);
                ps.setInt(2, customerId);
                ps.setInt(3, accountId);
                ps.setString(4, loanType);
                ps.setBigDecimal(5, principal);
                ps.setBigDecimal(6, rate);
                ps.setInt(7, months);
                ps.setBigDecimal(8, emi);
                ps.setBigDecimal(9, principal);

                ps.executeUpdate();
                return loanNumber;

            } catch (SQLIntegrityConstraintViolationException e) {
                if (e.getErrorCode() != 1062 ||
                        !e.getMessage().contains("loan_number")) {
                    throw e;
                }
            }
        }

        throw new SQLException(
                "Unable to generate loan number");
    }

    public LoanRecord lockLoan(
            Connection conn, long loanNumber)
            throws SQLException {

        String sql = """
                SELECT loan_id, loan_number, customer_id,
                       disbursement_account_id,
                       principal_amount, interest_rate,
                       emi_amount, outstanding_balance, status
                FROM loan_accounts
                WHERE loan_number = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setLong(1, loanNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                LoanRecord loan = new LoanRecord();

                loan.loanId = rs.getLong("loan_id");
                loan.loanNumber = rs.getLong("loan_number");
                loan.customerId = rs.getInt("customer_id");
                loan.accountId =
                        rs.getInt("disbursement_account_id");
                loan.principal =
                        rs.getBigDecimal("principal_amount");
                loan.interestRate =
                        rs.getBigDecimal("interest_rate");
                loan.emi = rs.getBigDecimal("emi_amount");
                loan.outstanding =
                        rs.getBigDecimal("outstanding_balance");
                loan.status = rs.getString("status");

                return loan;
            }
        }
    }

    public void updateStatus(
            Connection conn, long loanId, String status)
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
                        "Loan status update failed");
            }
        }
    }

    public void updateOutstanding(
            Connection conn,
            long loanId,
            BigDecimal outstanding,
            String status)
            throws SQLException {

        String sql = """
                UPDATE loan_accounts
                SET outstanding_balance = ?, status = ?
                WHERE loan_id = ?
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, outstanding);
            ps.setString(2, status);
            ps.setLong(3, loanId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Loan balance update failed");
            }
        }
    }

    public void recordPayment(
            Connection conn,
            long loanId,
            BigDecimal amount,
            BigDecimal principalPaid,
            BigDecimal interestPaid)
            throws SQLException {

        String sql = """
                INSERT INTO loan_payments
                (loan_id, amount, principal_paid, interest_paid)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setLong(1, loanId);
            ps.setBigDecimal(2, amount);
            ps.setBigDecimal(3, principalPaid);
            ps.setBigDecimal(4, interestPaid);

            ps.executeUpdate();
        }
    }


    public void recordAdminAction(
            Connection conn,
            long loanId,
            int adminId,
            String actionType) throws SQLException {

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

    public void printPendingLoans(Connection conn)
            throws SQLException {

        String sql = """
            SELECT loan_number, customer_id,
                   loan_type, principal_amount,
                   interest_rate, tenure_months,
                   emi_amount, status
            FROM loan_accounts
            WHERE status = 'PENDING'
            ORDER BY created_at
            """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("\nLoan Number: " +
                        rs.getLong("loan_number"));

                System.out.println("Customer ID: " +
                        rs.getInt("customer_id"));

                System.out.println("Loan Type: " +
                        rs.getString("loan_type"));

                System.out.println("Principal: ₹" +
                        rs.getBigDecimal("principal_amount"));

                System.out.println("Interest Rate: " +
                        rs.getBigDecimal("interest_rate") + "%");

                System.out.println("Tenure: " +
                        rs.getInt("tenure_months") + " months");

                System.out.println("EMI: ₹" +
                        rs.getBigDecimal("emi_amount"));

                System.out.println("Status: " +
                        rs.getString("status"));
            }

            if (!found) {
                System.out.println(
                        "No pending loan applications.");
            }
        }
    }

}
