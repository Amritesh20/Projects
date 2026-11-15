
package thread;

import service.BankingService;

import java.math.BigDecimal;
import java.util.concurrent.Callable;

public class BankingTask implements Callable<String> {

    private final BankingService bankingService;
    private final TransactionType type;
    private final int customerId;
    private final long fromAccount;
    private final long toAccount;
    private final BigDecimal amount;

    public BankingTask(
            BankingService bankingService,
            TransactionType type,
            int customerId,
            long fromAccount,
            long toAccount,
            BigDecimal amount) {

        this.bankingService = bankingService;
        this.type = type;
        this.customerId = customerId;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
    }

    @Override
    public String call() {

        String threadName =
                Thread.currentThread().getName();

        try {

            switch (type) {

                case DEPOSIT:
                    bankingService.deposit(
                            customerId,
                            fromAccount,
                            amount);
                    break;

                case WITHDRAW:
                    bankingService.withdraw(
                            customerId,
                            fromAccount,
                            amount);
                    break;

                case TRANSFER:
                    bankingService.transfer(
                            customerId,
                            fromAccount,
                            toAccount,
                            amount);
                    break;

                default:
                    throw new IllegalStateException(
                            "Unsupported transaction type");
            }

            return threadName + " | " + type
                    + " | SUCCESS | Amount: " + amount;

        } catch (Exception e) {

            return threadName + " | " + type
                    + " | FAILED | " + e.getMessage();
        }
    }
}
