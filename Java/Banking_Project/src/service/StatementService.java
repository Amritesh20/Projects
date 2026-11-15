
package service;

import dao.AccountDAO;
import dao.TransactionDAO;
import exception.AccountNotFoundException;
import exception.InvalidInputException;
import model.AccountDetails;
import model.TransactionRecord;
import util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class StatementService {

    private final AccountDAO accountDAO =
            new AccountDAO();

    private final TransactionDAO transactionDAO =
            new TransactionDAO();

    public List<AccountDetails> getAccounts(
            int customerId)
            throws SQLException, InvalidInputException {

        validateCustomer(customerId);

        try (Connection conn = DBConnection.getConnection()) {
            return accountDAO.findByCustomer(conn, customerId);
        }
    }

    public List<TransactionRecord> getMiniStatement(
            int customerId,
            long accountNumber)
            throws SQLException, InvalidInputException,
            AccountNotFoundException {

        return getRecentTransactions(
                customerId, accountNumber, 5);
    }

    public List<TransactionRecord> getRecentTransactions(
            int customerId,
            long accountNumber,
            int limit)
            throws SQLException, InvalidInputException,
            AccountNotFoundException {

        validateCustomer(customerId);

        if (limit < 1 || limit > 100) {
            throw new InvalidInputException(
                    "Limit must be between 1 and 100");
        }

        try (Connection conn = DBConnection.getConnection()) {

            int accountId = requireOwnedAccount(
                    conn, customerId, accountNumber);

            return transactionDAO.findRecent(
                    conn, accountId, limit);
        }
    }

    public List<TransactionRecord> getTransactionsByDate(
            int customerId,
            long accountNumber,
            LocalDate startDate,
            LocalDate endDate,
            int page,
            int pageSize)
            throws SQLException, InvalidInputException,
            AccountNotFoundException {

        validateCustomer(customerId);

        if (startDate == null || endDate == null ||
                startDate.isAfter(endDate)) {
            throw new InvalidInputException(
                    "Invalid date range");
        }

        if (page < 1 || pageSize < 1 || pageSize > 100) {
            throw new InvalidInputException(
                    "Invalid page or page size");
        }

        long offset = ((long) page - 1) * pageSize;

        if (offset > Integer.MAX_VALUE) {
            throw new InvalidInputException(
                    "Page number is too large");
        }

        try (Connection conn = DBConnection.getConnection()) {

            int accountId = requireOwnedAccount(
                    conn, customerId, accountNumber);

            return transactionDAO.findByDateRange(
                    conn, accountId,
                    startDate, endDate,
                    pageSize, (int) offset);
        }
    }

    private int requireOwnedAccount(
            Connection conn,
            int customerId,
            long accountNumber)
            throws SQLException, AccountNotFoundException {

        Integer accountId = accountDAO.findOwnedAccountId(
                conn, customerId, accountNumber);

        if (accountId == null) {
            throw new AccountNotFoundException(
                    "Account not found or access denied");
        }

        return accountId;
    }

    private void validateCustomer(int customerId)
            throws InvalidInputException {

        if (customerId <= 0) {
            throw new InvalidInputException(
                    "Invalid customer ID");
        }
    }
}
