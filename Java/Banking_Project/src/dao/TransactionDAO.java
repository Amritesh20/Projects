package dao;

import java.math.BigDecimal;
import java.sql.*;
import model.TransactionRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class TransactionDAO {
    public void recordTransaction(Connection conn, int accountID,String Type, BigDecimal amount,BigDecimal balanceAfter, Long referenceAccount) throws SQLException {
        String sql = """
                INSERT INTO transactions
                (account_id, transaction_type,
                 amount, balance_after, reference_account)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountID);
            ps.setString(2, Type);
            ps.setBigDecimal(3, amount);
            ps.setBigDecimal(4, balanceAfter);
            if (referenceAccount == null) {
                ps.setNull(5, Types.BIGINT);
            } else {
                ps.setLong(5, referenceAccount);
            }
            ps.executeUpdate();

        }
    }

    public List<TransactionRecord> findRecent(
            Connection conn,
            int accountId,
            int limit)
            throws SQLException {

        String sql = """
            SELECT transaction_id, transaction_type,
                   amount, balance_after,
                   reference_account, transaction_date
            FROM transactions
            WHERE account_id = ?
            ORDER BY transaction_date DESC,
                     transaction_id DESC
            LIMIT ?
            """;

        List<TransactionRecord> records = new ArrayList<>();

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setInt(1, accountId);
            ps.setInt(2, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapTransaction(rs));
                }
            }
        }

        return records;
    }

    public List<TransactionRecord> findByDateRange(
            Connection conn,
            int accountId,
            LocalDate startDate,
            LocalDate endDate,
            int limit,
            int offset)
            throws SQLException {

        String sql = """
            SELECT transaction_id, transaction_type,
                   amount, balance_after,
                   reference_account, transaction_date
            FROM transactions
            WHERE account_id = ?
              AND transaction_date >= ?
              AND transaction_date < ?
            ORDER BY transaction_date DESC,
                     transaction_id DESC
            LIMIT ? OFFSET ?
            """;

        List<TransactionRecord> records = new ArrayList<>();

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setInt(1, accountId);
            ps.setTimestamp(
                    2, Timestamp.valueOf(startDate.atStartOfDay()));
            ps.setTimestamp(
                    3, Timestamp.valueOf(
                            endDate.plusDays(1).atStartOfDay()));
            ps.setInt(4, limit);
            ps.setInt(5, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapTransaction(rs));
                }
            }
        }

        return records;
    }

    private TransactionRecord mapTransaction(ResultSet rs)
            throws SQLException {

        long reference = rs.getLong("reference_account");

        Long referenceAccount = rs.wasNull()
                ? null : reference;

        return new TransactionRecord(
                rs.getLong("transaction_id"),
                rs.getString("transaction_type"),
                rs.getBigDecimal("amount"),
                rs.getBigDecimal("balance_after"),
                referenceAccount,
                rs.getTimestamp("transaction_date")
                        .toLocalDateTime()
        );
    }

}
