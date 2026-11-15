
package model;

import java.math.BigDecimal;

public class AccountDetails {

    private final long accountNumber;
    private final String accountType;
    private final BigDecimal balance;
    private final String status;

    public AccountDetails(
            long accountNumber,
            String accountType,
            BigDecimal balance,
            String status) {

        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
    }

    public long getAccountNumber() {
        return accountNumber;
    }

    public String getAccountType() {
        return accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getStatus() {
        return status;
    }
}
