
package main;

import service.BankingService;
import thread.BankingTask;
import thread.TransactionType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.*;

public class ConcurrencyTest {

    public static void main(String[] args) {

        BankingService bank = new BankingService();
        Scanner scanner = new Scanner(System.in);

        ExecutorService executor =
                Executors.newFixedThreadPool(5);

        try {
            System.out.print("Enter customer ID: ");
            int customerId = Integer.parseInt(
                    scanner.nextLine().trim());

            System.out.print("Enter source account number: ");
            long sourceAccount = Long.parseLong(
                    scanner.nextLine().trim());

            System.out.print("Enter destination account number: ");
            long destinationAccount = Long.parseLong(
                    scanner.nextLine().trim());

            if (sourceAccount == destinationAccount) {
                System.out.println(
                        "Source and destination must differ.");
                return;
            }

            BigDecimal initialBalance =
                    bank.checkBalance(
                            customerId, sourceAccount);

            System.out.println(
                    "\nInitial source balance: ₹" +
                            initialBalance);

            List<Callable<String>> tasks =
                    new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                tasks.add(new BankingTask(
                        bank,
                        TransactionType.DEPOSIT,
                        customerId,
                        sourceAccount,
                        0,
                        new BigDecimal("1000.00")));
            }

            for (int i = 0; i < 3; i++) {
                tasks.add(new BankingTask(
                        bank,
                        TransactionType.WITHDRAW,
                        customerId,
                        sourceAccount,
                        0,
                        new BigDecimal("500.00")));
            }

            for (int i = 0; i < 2; i++) {
                tasks.add(new BankingTask(
                        bank,
                        TransactionType.TRANSFER,
                        customerId,
                        sourceAccount,
                        destinationAccount,
                        new BigDecimal("250.00")));
            }

            List<Future<String>> results =
                    executor.invokeAll(tasks);

            System.out.println("\nTransaction results:");

            for (Future<String> result : results) {
                System.out.println(result.get());
            }

            BigDecimal finalBalance =
                    bank.checkBalance(
                            customerId, sourceAccount);

            System.out.println(
                    "\nFinal source balance: ₹" +
                            finalBalance);

            System.out.println(
                    "Balance change: ₹" +
                            finalBalance.subtract(initialBalance));

        } catch (Exception e) {

            System.out.println(
                    "Test error: " + e.getMessage());

            e.printStackTrace();

        } finally {

            executor.shutdown();
        }
    }
}
