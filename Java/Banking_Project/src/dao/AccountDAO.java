
package dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.AccountDetails;

public class AccountDAO {

    public long createAccount(Connection conn,
                              int customerId,
                              String accountType)
            throws SQLException {

        String sql = """
                INSERT INTO accounts
                (account_number, customer_id, account_type)
                VALUES (?, ?, ?)
                """;

        // Generate a random positive 12-digit account number.
        // UNIQUE constraint prevents duplicates.
        for (int attempt = 0; attempt < 5; attempt++) {

            long number = java.util.concurrent.ThreadLocalRandom
                    .current()
                    .nextLong(100000000000L, 1000000000000L);

            try (PreparedStatement ps =
                         conn.prepareStatement(sql)) {

                ps.setLong(1, number);
                ps.setInt(2, customerId);
                ps.setString(3, accountType);
                ps.executeUpdate();

                return number;

            } catch (SQLIntegrityConstraintViolationException e) {
                // Retry only account-number collisions.
                // Other integrity errors must be reported.
                if (e.getErrorCode() != 1062 ||
                        !e.getMessage().contains("account_number")) {
                    throw e;
                }
            }
        }

        throw new SQLException(
                "Unable to generate a unique account number");
    }

    public AccountRecord lockAccount(
            Connection conn, long accountNumber)
            throws SQLException {

        String sql = """
                SELECT account_id, account_number,
                       customer_id, balance, status
                FROM accounts
                WHERE account_number = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new AccountRecord(
                            rs.getInt("account_id"),
                            rs.getLong("account_number"),
                            rs.getInt("customer_id"),
                            rs.getBigDecimal("balance"),
                            rs.getString("status")
                    );
                }
            }
        }

        return null;
    }

    public void updateBalance(Connection conn,
                              int accountId,
                              BigDecimal newBalance)
            throws SQLException {

        String sql = """
                UPDATE accounts
                SET balance = ?
                WHERE account_id = ?
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, newBalance);
            ps.setInt(2, accountId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Balance update failed");
            }
        }
    }

    public BigDecimal getBalance(Connection conn,
                                 long accountNumber)
            throws SQLException {

        String sql = """
                SELECT balance FROM accounts
                WHERE account_number = ?
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? rs.getBigDecimal("balance")
                        : null;
            }
        }
    }

    public List<Long> getCustomerAccounts(
            Connection conn, int customerId)
            throws SQLException {

        List<Long> accounts = new ArrayList<>();

        String sql = """
                SELECT account_number
                FROM accounts
                WHERE customer_id = ?
                ORDER BY account_id
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(
                            rs.getLong("account_number"));
                }
            }
        }

        return accounts;
    }

    public static class AccountRecord {

        public final int accountId;
        public final long accountNumber;
        public final int customerId;
        public final BigDecimal balance;
        public final String status;

        public AccountRecord(int accountId,
                             long accountNumber,
                             int customerId,
                             BigDecimal balance,
                             String status) {

            this.accountId = accountId;
            this.accountNumber = accountNumber;
            this.customerId = customerId;
            this.balance = balance;
            this.status = status;
        }
    }


    public List<AccountDetails> findByCustomer(
            Connection conn, int customerId)
            throws SQLException {

        String sql = """
            SELECT account_number, account_type,
                   balance, status
            FROM accounts
            WHERE customer_id = ?
            ORDER BY account_id
            """;

        List<AccountDetails> accounts = new ArrayList<>();

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    accounts.add(new AccountDetails(
                            rs.getLong("account_number"),
                            rs.getString("account_type"),
                            rs.getBigDecimal("balance"),
                            rs.getString("status")
                    ));
                }
            }
        }

        return accounts;
    }

    public Integer findOwnedAccountId(
            Connection conn,
            int customerId,
            long accountNumber)
            throws SQLException {

        String sql = """
            SELECT account_id
            FROM accounts
            WHERE customer_id = ?
              AND account_number = ?
            """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ps.setLong(2, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? rs.getInt("account_id")
                        : null;
            }
        }
    }

}
