package main;

import exception.InvalidInputException;
import model.Customer;
import service.AuthenticationService;
import service.BankingService;
import service.LoanService;
import model.AccountDetails;
import model.TransactionRecord;
import service.StatementService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Scanner;
import java.time.LocalDate;
import java.util.List;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final AuthenticationService auth =
            new AuthenticationService();

    private static final BankingService bank =
            new BankingService();

    private static final LoanService loanService =
            new LoanService();

    private static final StatementService statementService =
            new StatementService();

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       BANKING MANAGEMENT");
            System.out.println("================================");
            System.out.println("1. Register Customer");
            System.out.println("2. Customer Login");
            System.out.println("3. Exit");

            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    registerCustomer();
                    break;

                case "2":
                    loginCustomer();
                    break;

                case "3":
                    System.out.println("Thank you for using our bank!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // ==========================================
    // CUSTOMER REGISTRATION
    // ==========================================

    private static void registerCustomer() {

        try {

            System.out.print("Enter name: ");
            String name = scanner.nextLine();

            System.out.print("Enter email: ");
            String email = scanner.nextLine();

            System.out.print("Enter phone: ");
            String phone = scanner.nextLine();

            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            int customerId = auth.register(
                    name, email, phone, password);

            System.out.println("\nRegistration successful!");
            System.out.println("Customer ID: " + customerId);

        } catch (InvalidInputException e) {

            System.out.println(
                    "Validation Error: " + e.getMessage());

        } catch (SQLException e) {

            System.out.println(
                    "Database error during registration.");
        }
    }

    // ==========================================
    // CUSTOMER LOGIN
    // ==========================================

    private static void loginCustomer() {

        try {

            System.out.print("Enter email: ");
            String email = scanner.nextLine();

            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            Customer customer = auth.login(email, password);

            System.out.println(
                    "\nWelcome, " + customer.getName());

            customerDashboard(customer);

        } catch (InvalidInputException e) {

            System.out.println(
                    "Login Error: " + e.getMessage());

        } catch (SQLException e) {

            System.out.println("Database error during login.");
        }
    }

    // ==========================================
    // CUSTOMER DASHBOARD
    // ==========================================

    private static void customerDashboard(Customer customer) {

        int customerId = customer.getCustomerId();

        while (true) {

            System.out.println("\n================================");
            System.out.println("         CUSTOMER DASHBOARD");
            System.out.println("================================");
            System.out.println("1. Create Savings Account");
            System.out.println("2. Create Current Account");
            System.out.println("3. Deposit Money");
            System.out.println("4. Withdraw Money");
            System.out.println("5. Transfer Money");
            System.out.println("6. Check Balance");
            System.out.println("7. Apply for Loan");
            System.out.println("8. Repay Loan");
            System.out.println("9. Check Loan Outstanding");
            System.out.println("10. View My Accounts");
            System.out.println("11. Mini Statement");
            System.out.println("12. Search Transactions by Date");
            System.out.println("13. Logout");
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                    case "2": {

                        String type = choice.equals("1")
                                ? "SAVINGS" : "CURRENT";

                        long accountNumber =
                                bank.createAccount(customerId, type);

                        System.out.println(
                                "Account created successfully!");

                        System.out.println(
                                "Account Number: " + accountNumber);

                        break;
                    }

                    case "3": {

                        long accountNumber = readAccountNumber();
                        BigDecimal amount = readAmount();

                        bank.deposit(
                                customerId, accountNumber, amount);

                        System.out.println("Deposit successful!");
                        break;
                    }

                    case "4": {

                        long accountNumber = readAccountNumber();
                        BigDecimal amount = readAmount();

                        bank.withdraw(
                                customerId, accountNumber, amount);

                        System.out.println("Withdrawal successful!");
                        break;
                    }

                    case "5": {

                        System.out.println("Source Account:");
                        long from = readAccountNumber();

                        System.out.println("Destination Account:");
                        long to = readAccountNumber();

                        BigDecimal amount = readAmount();

                        bank.transfer(
                                customerId, from, to, amount);

                        System.out.println("Transfer successful!");
                        break;
                    }

                    case "6": {

                        long accountNumber = readAccountNumber();

                        BigDecimal balance =
                                bank.checkBalance(
                                        customerId, accountNumber);

                        System.out.println(
                                "Available Balance: ₹" + balance);

                        break;
                    }


                    case "7": {
                        long accountNumber = readAccountNumber();

                        System.out.print("Loan type (PERSONAL/HOME/EDUCATION/VEHICLE): ");
                        String type = scanner.nextLine();

                        BigDecimal amount = readAmount();

                        System.out.print("Annual interest rate (%): ");
                        BigDecimal rate = new BigDecimal(
                                scanner.nextLine().trim());

                        System.out.print("Tenure in months: ");
                        int months = Integer.parseInt(
                                scanner.nextLine().trim());

                        long loanNumber = loanService.applyForLoan(
                                customerId, accountNumber,
                                type, amount, rate, months);

                        System.out.println(
                                "Loan application submitted: " + loanNumber);
                        System.out.println("Status: PENDING");
                        break;
                    }

                    case "8": {
                        System.out.print("Loan number: ");
                        long loanNumber = Long.parseLong(
                                scanner.nextLine().trim());

                        BigDecimal amount = readAmount();

                        loanService.repayLoan(
                                customerId, loanNumber, amount);

                        System.out.println("Loan repayment successful.");
                        break;
                    }

                    case "9": {
                        System.out.print("Loan number: ");
                        long loanNumber = Long.parseLong(
                                scanner.nextLine().trim());

                        BigDecimal outstanding =
                                loanService.getOutstandingBalance(
                                        customerId, loanNumber);

                        System.out.println(
                                "Outstanding balance: ₹" + outstanding);
                        break;
                    }


                    case "10": {

                        List<AccountDetails> accounts =
                                statementService.getAccounts(customerId);

                        if (accounts.isEmpty()) {
                            System.out.println("No bank accounts found.");
                        } else {
                            for (AccountDetails account : accounts) {
                                System.out.println(
                                        "\nAccount: " + account.getAccountNumber());
                                System.out.println(
                                        "Type: " + account.getAccountType());
                                System.out.println(
                                        "Balance: ₹" + account.getBalance());
                                System.out.println(
                                        "Status: " + account.getStatus());
                            }
                        }

                        break;
                    }

                    case "11": {

                        long accountNumber = readAccountNumber();

                        List<TransactionRecord> records =
                                statementService.getMiniStatement(
                                        customerId, accountNumber);

                        printTransactions(records);
                        break;
                    }

                    case "12": {

                        long accountNumber = readAccountNumber();

                        System.out.print("Start date (YYYY-MM-DD): ");
                        LocalDate startDate = LocalDate.parse(
                                scanner.nextLine().trim());

                        System.out.print("End date (YYYY-MM-DD): ");
                        LocalDate endDate = LocalDate.parse(
                                scanner.nextLine().trim());

                        System.out.print("Page number: ");
                        int page = Integer.parseInt(
                                scanner.nextLine().trim());

                        List<TransactionRecord> records =
                                statementService.getTransactionsByDate(
                                        customerId,
                                        accountNumber,
                                        startDate,
                                        endDate,
                                        page,
                                        10);

                        printTransactions(records);
                        break;
                    }

                    case "13":
                        System.out.println("Logged out successfully.");
                        return;

                    default:

                        System.out.println("Invalid choice!");
                }

            } catch (SQLException e) {

                System.out.println(
                        "Database Error: Transaction failed.");

            } catch (Exception e) {

                System.out.println(
                        "Error: " + e.getMessage());
            }
        }
    }

    // ==========================================
    // ACCOUNT NUMBER INPUT
    // ==========================================

    private static long readAccountNumber() {

        while (true) {

            System.out.print("Enter account number: ");
            String input = scanner.nextLine().trim();

            try {

                long accountNumber = Long.parseLong(input);

                if (accountNumber <= 0) {
                    System.out.println(
                            "Account number must be positive.");
                    continue;
                }

                return accountNumber;

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid account number. Try again.");
            }
        }
    }

    // ==========================================
    // AMOUNT INPUT
    // ==========================================

    private static BigDecimal readAmount() {

        while (true) {

            System.out.print("Enter amount: ");
            String input = scanner.nextLine().trim();

            try {

                BigDecimal amount = new BigDecimal(input);

                if (amount.compareTo(BigDecimal.ZERO) <= 0) {

                    System.out.println(
                            "Amount must be greater than zero.");
                    continue;
                }

                if (amount.scale() > 2) {

                    System.out.println(
                            "Maximum 2 decimal places allowed.");
                    continue;
                }

                return amount;

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid amount. Enter a numeric value.");
            }
        }

    }


    private static void printTransactions(
            List<TransactionRecord> records) {

        if (records == null || records.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.println("\n========== TRANSACTIONS ==========");

        for (TransactionRecord transaction : records) {

            System.out.println(
                    "Transaction ID: " +
                            transaction.getTransactionId());

            System.out.println(
                    "Type: " + transaction.getType());

            System.out.println(
                    "Amount: ₹" + transaction.getAmount());

            System.out.println(
                    "Balance After: ₹" +
                            transaction.getBalanceAfter());

            System.out.println(
                    "Reference Account: " +
                            (transaction.getReferenceAccount() == null
                                    ? "N/A"
                                    : transaction.getReferenceAccount()));

            System.out.println(
                    "Date: " + transaction.getDate());

            System.out.println("--------------------------------");
        }
    }

}