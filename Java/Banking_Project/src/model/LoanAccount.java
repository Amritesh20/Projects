
package model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class LoanAccount {

    private long loanNumber;
    private int customerId;
    private String loanType;
    private BigDecimal principalAmount;
    private BigDecimal interestRate;
    private int tenureMonths;
    private BigDecimal outstandingBalance;
    private String status;

    public LoanAccount(long loanNumber,int customerId,String loanType,BigDecimal principalAmount,BigDecimal interestRate,int tenureMonths,String status) {

        if (loanNumber <= 0 || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid loan or customer ID");
        }

        if (principalAmount == null ||
                principalAmount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Loan amount must be positive");
        }

        if (interestRate == null ||
                interestRate.signum() < 0) {
            throw new IllegalArgumentException(
                    "Invalid interest rate");
        }

        if (tenureMonths <= 0) {
            throw new IllegalArgumentException(
                    "Tenure must be positive");
        }

        this.loanNumber = loanNumber;
        this.customerId = customerId;
        this.loanType = loanType;
        this.principalAmount = principalAmount;
        this.interestRate = interestRate;
        this.tenureMonths = tenureMonths;
        this.outstandingBalance = principalAmount;
        this.status = status;
    }

    public BigDecimal calculateEMI() {

        MathContext mc = new MathContext(20);

        BigDecimal monthlyRate = interestRate.divide(
                new BigDecimal("1200"), mc);

        if (monthlyRate.signum() == 0) {
            return principalAmount.divide(
                    BigDecimal.valueOf(tenureMonths),
                    2, RoundingMode.HALF_UP);
        }

        BigDecimal factor = BigDecimal.ONE
                .add(monthlyRate)
                .pow(tenureMonths, mc);

        return principalAmount
                .multiply(monthlyRate)
                .multiply(factor)
                .divide(
                        factor.subtract(BigDecimal.ONE),
                        2, RoundingMode.HALF_UP);
    }

    public long getLoanNumber() {
        return loanNumber;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getLoanType() {
        return loanType;
    }

    public BigDecimal getPrincipalAmount() {
        return principalAmount;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public int getTenureMonths() {
        return tenureMonths;
    }

    public BigDecimal getOutstandingBalance() {
        return outstandingBalance;
    }

    public String getStatus() {
        return status;
    }

    public void displayLoanDetails() {
        System.out.println("Loan Number: " + loanNumber);
        System.out.println("Loan Type: " + loanType);
        System.out.println("Principal: " + principalAmount);
        System.out.println("Interest Rate: " + interestRate + "%");
        System.out.println("Tenure: " + tenureMonths + " months");
        System.out.println("EMI: " + calculateEMI());
        System.out.println("Outstanding: " + outstandingBalance);
        System.out.println("Status: " + status);
    }
}
