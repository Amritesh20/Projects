
package interfaces;

import exception.AccountNotFoundException;
import exception.InsufficientBalanceException;
import exception.InvalidAmountException;
import exception.InvalidInputException;

import java.math.BigDecimal;
import java.sql.SQLException;

public interface BankingOperations {

    // Deposit money
    void deposit(int customerId,long accountNumber,BigDecimal amount)
            throws SQLException,AccountNotFoundException,InvalidAmountException,InvalidInputException;

    // Withdraw money
    void withdraw(int customerId,long accountNumber,BigDecimal amount)
            throws SQLException,AccountNotFoundException,InvalidAmountException,InsufficientBalanceException,InvalidInputException;

    // Transfer money
    void transfer(int customerId,long fromAccount,long toAccount,BigDecimal amount)
            throws SQLException,AccountNotFoundException,InvalidAmountException,InsufficientBalanceException,InvalidInputException;

    // Check account balance
    BigDecimal checkBalance(int customerId,long accountNumber)
            throws SQLException,AccountNotFoundException,InvalidInputException;
}
