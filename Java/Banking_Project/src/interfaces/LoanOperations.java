
package interfaces;

import exception.InvalidInputException;
import exception.InvalidAmountException;
import exception.InsufficientBalanceException;

import java.math.BigDecimal;
import java.sql.SQLException;

public interface LoanOperations {

    long applyForLoan(
            int customerId,
            long disbursementAccountNumber,
            String loanType,
            BigDecimal amount,
            BigDecimal annualInterestRate,
            int tenureMonths
    ) throws SQLException, InvalidInputException,
            InvalidAmountException;

    void approveLoan(long loanNumber)
            throws SQLException, InvalidInputException;

    void rejectLoan(long loanNumber)
            throws SQLException, InvalidInputException;

    void disburseLoan(long loanNumber)
            throws SQLException, InvalidInputException;

    void repayLoan(
            int customerId,
            long loanNumber,
            BigDecimal amount
    ) throws SQLException, InvalidInputException,
            InvalidAmountException,
            InsufficientBalanceException;

    BigDecimal getOutstandingBalance(
            int customerId,
            long loanNumber
    ) throws SQLException, InvalidInputException;
}
