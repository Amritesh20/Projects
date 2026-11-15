
package model;

import java.math.BigDecimal;

public abstract class BankAccount {

    private long accountNumber;
    private int customerId;
    private BigDecimal balance;
    private String status;

    public BankAccount(long accountNumber,
                       int customerId,
                       BigDecimal balance,
                       String status) {

        if (accountNumber <= 0 || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account or customer ID");
        }

        if (balance == null || balance.signum() < 0) {
            throw new IllegalArgumentException(
                    "Invalid opening balance");
        }

        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.balance = balance;
        this.status = status;
    }

    public abstract String getAccountType();

    public abstract BigDecimal calculateInterest();

    public long getAccountNumber() {
        return accountNumber;
    }

    public int getCustomerId() {
        return customerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getStatus() {
        return status;
    }

    public void displayAccountDetails() {
        System.out.println("Account: " + accountNumber);
        System.out.println("Type: " + getAccountType());
        System.out.println("Balance: " + balance);
        System.out.println("Status: " + status);
    }
}
