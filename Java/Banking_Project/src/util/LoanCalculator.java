
package util;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public final class LoanCalculator {

    private static final MathContext MC =
            new MathContext(24, RoundingMode.HALF_EVEN);

    private LoanCalculator() {
    }

    public static BigDecimal calculateEMI(BigDecimal principal, BigDecimal annualRate, int months) {

        if (principal == null ||principal.signum() <= 0 ||annualRate == null ||annualRate.signum() < 0 ||months <= 0) {
            throw new IllegalArgumentException(
                    "Invalid loan parameters");
        }

        if (annualRate.signum() == 0) {
            return principal.divide(BigDecimal.valueOf(months),2,RoundingMode.HALF_UP);
        }

        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(1200), MC);

        BigDecimal factor = BigDecimal.ONE.add(monthlyRate).pow(months, MC);

        BigDecimal emi = principal.multiply(monthlyRate, MC).multiply(factor, MC).divide(factor.subtract(BigDecimal.ONE),MC);

        return emi.setScale(2, RoundingMode.HALF_UP);
    }
}
