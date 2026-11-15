
package service;

import dao.AccountDAO;
import dao.TransactionDAO;
import exception.*;
import interfaces.BankingOperations;
import util.DBConnection;
import util.InputValidator;

import java.math.BigDecimal;
import java.sql.*;

public class BankingService
        implements BankingOperations {

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    public long createAccount(int customerId, String type)
            throws SQLException, InvalidInputException {

        type = InputValidator.validateAccountType(type);

        if (customerId <= 0) {
            throw new InvalidInputException(
                    "Invalid customer ID");
        }

        try (Connection conn = DBConnection.getConnection()) {
            return accountDAO.createAccount(conn, customerId, type);
        }
    }

    private void requireActive(AccountDAO.AccountRecord account)throws InvalidInputException {

        if (!"ACTIVE".equals(account.status)) {
            throw new InvalidInputException(
                    "Account is not active");
        }
    }

    private void requireOwner(AccountDAO.AccountRecord account,int customerId)throws AccountNotFoundException {

        if (account == null ||
                account.customerId != customerId) {
            throw new AccountNotFoundException(
                    "Account not found");
        }
    }

    @Override
    public void deposit(int customerId,long accountNumber,BigDecimal amount)throws SQLException, AccountNotFoundException, InvalidAmountException, InvalidInputException {

        amount = InputValidator.validateAmount(amount);

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                AccountDAO.AccountRecord account =
                        accountDAO.lockAccount(
                                conn, accountNumber);

                requireOwner(account, customerId);
                requireActive(account);

                BigDecimal newBalance =
                        account.balance.add(amount);

                accountDAO.updateBalance(
                        conn, account.accountId, newBalance);

                transactionDAO.recordTransaction(
                        conn, account.accountId,
                        "DEPOSIT", amount, newBalance, null);

                conn.commit();

            } catch (SQLException | AccountNotFoundException |
                     InvalidInputException e) {
                conn.rollback();
                throw e;

            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void withdraw(int customerId,
                         long accountNumber,
                         BigDecimal amount)
            throws SQLException, AccountNotFoundException,
            InvalidAmountException,
            InsufficientBalanceException,
            InvalidInputException {

        amount = InputValidator.validateAmount(amount);

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                AccountDAO.AccountRecord account =
                        accountDAO.lockAccount(
                                conn, accountNumber);

                requireOwner(account, customerId);
                requireActive(account);

                if (account.balance.compareTo(amount) < 0) {
                    throw new InsufficientBalanceException(
                            "Insufficient balance");
                }

                BigDecimal newBalance =
                        account.balance.subtract(amount);

                accountDAO.updateBalance(
                        conn, account.accountId, newBalance);

                transactionDAO.recordTransaction(
                        conn, account.accountId,
                        "WITHDRAW", amount, newBalance, null);

                conn.commit();

            } catch (SQLException | AccountNotFoundException |
                     InvalidInputException |
                     InsufficientBalanceException e) {
                conn.rollback();
                throw e;

            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void transfer(int customerId,
                         long fromAccount,
                         long toAccount,
                         BigDecimal amount)
            throws SQLException, AccountNotFoundException,
            InvalidAmountException,
            InsufficientBalanceException,
            InvalidInputException {

        amount = InputValidator.validateAmount(amount);

        if (fromAccount == toAccount) {
            throw new InvalidInputException(
                    "Cannot transfer to the same account");
        }

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // Lock in a consistent order to reduce deadlocks.
                long first = Math.min(fromAccount, toAccount);
                long second = Math.max(fromAccount, toAccount);

                AccountDAO.AccountRecord firstRecord =
                        accountDAO.lockAccount(conn, first);

                AccountDAO.AccountRecord secondRecord =
                        accountDAO.lockAccount(conn, second);

                if (firstRecord == null || secondRecord == null) {
                    throw new AccountNotFoundException(
                            "Source or destination account not found");
                }

                AccountDAO.AccountRecord source =
                        fromAccount == first
                                ? firstRecord : secondRecord;

                AccountDAO.AccountRecord destination =
                        toAccount == first
                                ? firstRecord : secondRecord;

                requireOwner(source, customerId);
                requireActive(source);
                requireActive(destination);

                if (source.balance.compareTo(amount) < 0) {
                    throw new InsufficientBalanceException(
                            "Insufficient balance");
                }

                BigDecimal sourceBalance =
                        source.balance.subtract(amount);

                BigDecimal destinationBalance =
                        destination.balance.add(amount);

                accountDAO.updateBalance(
                        conn, source.accountId, sourceBalance);

                accountDAO.updateBalance(
                        conn, destination.accountId,
                        destinationBalance);

                transactionDAO.recordTransaction(
                        conn, source.accountId,
                        "TRANSFER_OUT", amount,
                        sourceBalance, toAccount);

                transactionDAO.recordTransaction(
                        conn, destination.accountId,
                        "TRANSFER_IN", amount,
                        destinationBalance, fromAccount);

                conn.commit();

            } catch (SQLException | AccountNotFoundException |
                     InvalidInputException |
                     InsufficientBalanceException e) {
                conn.rollback();
                throw e;

            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public BigDecimal checkBalance(
            int customerId, long accountNumber)
            throws SQLException, AccountNotFoundException,
            InvalidInputException {

        try (Connection conn = DBConnection.getConnection()) {

            // Read account details to verify ownership.
            // FOR UPDATE is used here for consistency
            // with the existing DAO method.
            conn.setAutoCommit(false);

            try {
                AccountDAO.AccountRecord account =
                        accountDAO.lockAccount(
                                conn, accountNumber);

                requireOwner(account, customerId);

                BigDecimal balance = account.balance;
                conn.commit();

                return balance;

            } catch (SQLException | AccountNotFoundException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
