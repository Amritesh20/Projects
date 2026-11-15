
package model;

import java.math.BigDecimal;

public class CurrentAccount extends BankAccount {

    private BigDecimal overdraftLimit;

    public CurrentAccount(long accountNumber,
                          int customerId,
                          BigDecimal balance,
                          String status,
                          BigDecimal overdraftLimit) {

        super(accountNumber, customerId, balance, status);

        if (overdraftLimit == null ||
                overdraftLimit.signum() < 0) {
            throw new IllegalArgumentException(
                    "Invalid overdraft limit");
        }

        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }

    @Override
    public BigDecimal calculateInterest() {
        return BigDecimal.ZERO;
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }
}
