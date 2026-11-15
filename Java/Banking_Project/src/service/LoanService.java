
package service;

import dao.AccountDAO;
import dao.LoanDAO;
import dao.TransactionDAO;
import exception.*;
import interfaces.LoanOperations;
import util.DBConnection;
import util.InputValidator;
import util.LoanCalculator;

import java.math.BigDecimal;
import java.sql.*;

public class LoanService implements LoanOperations {

    private final LoanDAO loanDAO = new LoanDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO =
            new TransactionDAO();

    @Override
    public long applyForLoan(
            int customerId,
            long accountNumber,
            String loanType,
            BigDecimal amount,
            BigDecimal annualRate,
            int months)
            throws SQLException, InvalidInputException,
            InvalidAmountException {

        loanType = InputValidator.validateLoanType(loanType);
        amount = InputValidator.validateAmount(amount);
        annualRate =
                InputValidator.validateInterestRate(annualRate);
        months = InputValidator.validateTenure(months);

        if (customerId <= 0) {
            throw new InvalidInputException(
                    "Invalid customer ID");
        }

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                AccountDAO.AccountRecord account =
                        accountDAO.lockAccount(
                                conn, accountNumber);

                if (account == null ||
                        account.customerId != customerId ||
                        !"ACTIVE".equals(account.status)) {
                    throw new InvalidInputException(
                            "Invalid disbursement account");
                }

                BigDecimal emi =
                        LoanCalculator.calculateEMI(
                                amount, annualRate, months);

                long number = loanDAO.createLoan(
                        conn, customerId, account.accountId,
                        loanType, amount, annualRate,
                        months, emi);

                conn.commit();
                return number;

            } catch (SQLException | InvalidInputException e) {
                conn.rollback();
                throw e;

            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void approveLoan(long loanNumber)
            throws SQLException, InvalidInputException {

        changePendingStatus(loanNumber, "APPROVED");
    }

    @Override
    public void rejectLoan(long loanNumber)
            throws SQLException, InvalidInputException {

        changePendingStatus(loanNumber, "REJECTED");
    }

    private void changePendingStatus(
            long loanNumber, String newStatus)
            throws SQLException, InvalidInputException {

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                LoanDAO.LoanRecord loan =
                        loanDAO.lockLoan(conn, loanNumber);

                if (loan == null ||
                        !"PENDING".equals(loan.status)) {
                    throw new InvalidInputException(
                            "Loan not found or not pending");
                }

                loanDAO.updateStatus(
                        conn, loan.loanId, newStatus);

                conn.commit();

            } catch (SQLException | InvalidInputException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void disburseLoan(long loanNumber)
            throws SQLException, InvalidInputException {

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                LoanDAO.LoanRecord loan =
                        loanDAO.lockLoan(conn, loanNumber);

                if (loan == null ||
                        !"APPROVED".equals(loan.status)) {
                    throw new InvalidInputException(
                            "Loan must be approved");
                }

                AccountDAO.AccountRecord account =
                        lockAccountById(conn, loan.accountId);

                if (account == null ||
                        account.customerId != loan.customerId ||
                        !"ACTIVE".equals(account.status)) {
                    throw new InvalidInputException(
                            "Disbursement account is invalid");
                }

                BigDecimal newBalance =
                        account.balance.add(loan.principal);

                accountDAO.updateBalance(
                        conn, account.accountId, newBalance);

                // Record as a deposit using the existing schema.
                transactionDAO.recordTransaction(
                        conn, account.accountId,
                        "DEPOSIT", loan.principal,
                        newBalance, null);

                loanDAO.updateStatus(
                        conn, loan.loanId, "ACTIVE");

                conn.commit();

            } catch (SQLException | InvalidInputException e) {
                conn.rollback();
                throw e;

            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void repayLoan(
            int customerId,
            long loanNumber,
            BigDecimal amount)
            throws SQLException, InvalidInputException,
            InvalidAmountException,
            InsufficientBalanceException {

        amount = InputValidator.validateAmount(amount);

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                LoanDAO.LoanRecord loan =
                        loanDAO.lockLoan(conn, loanNumber);

                if (loan == null ||
                        loan.customerId != customerId ||
                        !"ACTIVE".equals(loan.status)) {
                    throw new InvalidInputException(
                            "Active loan not found");
                }

                if (amount.compareTo(loan.outstanding) > 0) {
                    throw new InvalidInputException(
                            "Payment exceeds outstanding balance");
                }

                AccountDAO.AccountRecord account =
                        lockAccountById(conn, loan.accountId);

                if (account == null ||
                        account.customerId != customerId ||
                        !"ACTIVE".equals(account.status)) {
                    throw new InvalidInputException(
                            "Repayment account is invalid");
                }

                if (account.balance.compareTo(amount) < 0) {
                    throw new InsufficientBalanceException(
                            "Insufficient bank balance");
                }

                BigDecimal newBankBalance =
                        account.balance.subtract(amount);

                BigDecimal newOutstanding =
                        loan.outstanding.subtract(amount);

                accountDAO.updateBalance(
                        conn, account.accountId, newBankBalance);

                transactionDAO.recordTransaction(
                        conn, account.accountId,
                        "WITHDRAW", amount,
                        newBankBalance, null);

                // Simplified repayment: principal only.
                loanDAO.recordPayment(
                        conn, loan.loanId, amount,
                        amount, BigDecimal.ZERO);

                loanDAO.updateOutstanding(
                        conn, loan.loanId,
                        newOutstanding,
                        newOutstanding.signum() == 0
                                ? "CLOSED" : "ACTIVE");

                conn.commit();

            } catch (SQLException | InvalidInputException |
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
    public BigDecimal getOutstandingBalance(
            int customerId, long loanNumber)
            throws SQLException, InvalidInputException {

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                LoanDAO.LoanRecord loan =
                        loanDAO.lockLoan(conn, loanNumber);

                if (loan == null ||
                        loan.customerId != customerId) {
                    throw new InvalidInputException(
                            "Loan not found");
                }

                BigDecimal outstanding = loan.outstanding;
                conn.commit();
                return outstanding;

            } catch (SQLException | InvalidInputException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private AccountDAO.AccountRecord lockAccountById(
            Connection conn, int accountId)
            throws SQLException {

        String sql = """
                SELECT account_id, account_number,
                       customer_id, balance, status
                FROM accounts
                WHERE account_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new AccountDAO.AccountRecord(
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
}
