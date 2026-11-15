
package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionRecord {

    private final long transactionId;
    private final String type;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final Long referenceAccount;
    private final LocalDateTime date;

    public TransactionRecord(
            long transactionId,
            String type,
            BigDecimal amount,
            BigDecimal balanceAfter,
            Long referenceAccount,
            LocalDateTime date) {

        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.referenceAccount = referenceAccount;
        this.date = date;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public Long getReferenceAccount() {
        return referenceAccount;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
