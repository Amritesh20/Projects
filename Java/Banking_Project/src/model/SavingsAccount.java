
package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class SavingsAccount extends BankAccount {

    private BigDecimal interestRate;

    public SavingsAccount(long accountNumber,int customerId,BigDecimal balance,String status,BigDecimal interestRate) {

        super(accountNumber, customerId, balance, status);

        if (interestRate == null ||
                interestRate.signum() < 0) {
            throw new IllegalArgumentException(
                    "Invalid interest rate");
        }

        this.interestRate = interestRate;
    }

    @Override
    public String getAccountType() {

        return "SAVINGS";
    }

    @Override
    public BigDecimal calculateInterest() {
        return getBalance().multiply(interestRate).divide(new BigDecimal("100"),2, RoundingMode.HALF_UP);
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }
}
