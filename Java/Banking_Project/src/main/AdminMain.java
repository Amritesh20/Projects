
package main;

import model.Admin;
import service.AdminService;
import service.AdminReportService;

import java.sql.SQLException;
import java.util.Scanner;

public class AdminMain {

    private static final Scanner scanner =
            new Scanner(System.in);

    private static final AdminService adminService =
            new AdminService();

    private static final AdminReportService reportService =
            new AdminReportService();

    // ==========================================
    // MAIN METHOD - ADMIN LOGIN
    // ==========================================

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("       BANK ADMIN SYSTEM        ");
        System.out.println("================================");

        try {
            System.out.print("Admin username: ");
            String username = scanner.nextLine().trim();

            System.out.print("Admin password: ");
            String password = scanner.nextLine();

            Admin admin = adminService.login(
                    username, password);

            if (admin == null) {
                System.out.println(
                        "Invalid admin credentials.");
                return;
            }

            System.out.println(
                    "\nWelcome, " + admin.getUsername());

            adminDashboard(admin);

        } catch (SQLException e) {
            System.out.println(
                    "Database error: " + e.getMessage());

        } catch (Exception e) {
            System.out.println(
                    "Admin error: " + e.getMessage());

        } finally {
            scanner.close();
        }
    }

    // ==========================================
    // ADMIN DASHBOARD
    // ==========================================

    private static void adminDashboard(Admin admin) {

        while (true) {

            System.out.println(
                    "\n================================");
            System.out.println(
                    "         ADMIN DASHBOARD        ");
            System.out.println(
                    "================================");

            System.out.println("1. Block Account");
            System.out.println("2. Unblock Account");
            System.out.println("3. View Pending Loans");
            System.out.println("4. Approve Loan");
            System.out.println("5. Reject Loan");
            System.out.println("6. Disburse Loan");
            System.out.println("7. View All Customers");
            System.out.println("8. Search Customer by ID");
            System.out.println("9. View Customer Accounts");
            System.out.println("10. Banking Summary Report");
            System.out.println("11. Loan Summary Report");
            System.out.println("12. Logout");

            System.out.print("\nEnter choice: ");
            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    // --------------------------
                    // BLOCK ACCOUNT
                    // --------------------------

                    case "1":
                        changeAccountStatus(
                                admin, "BLOCKED");
                        break;

                    // --------------------------
                    // UNBLOCK ACCOUNT
                    // --------------------------

                    case "2":
                        changeAccountStatus(
                                admin, "ACTIVE");
                        break;

                    // --------------------------
                    // VIEW PENDING LOANS
                    // --------------------------

                    case "3":
                        adminService.viewPendingLoans(admin);
                        break;

                    // --------------------------
                    // APPROVE LOAN
                    // --------------------------

                    case "4":
                        approveLoan(admin);
                        break;

                    // --------------------------
                    // REJECT LOAN
                    // --------------------------

                    case "5":
                        rejectLoan(admin);
                        break;

                    // --------------------------
                    // DISBURSE LOAN
                    // --------------------------

                    case "6":
                        disburseLoan(admin);
                        break;

                    // --------------------------
                    // VIEW ALL CUSTOMERS
                    // --------------------------

                    case "7":
                        reportService.viewAllCustomers(admin);
                        break;

                    // --------------------------
                    // SEARCH CUSTOMER BY ID
                    // --------------------------

                    case "8": {
                        int customerId = readPositiveInt(
                                "Enter customer ID: ");

                        reportService.searchCustomer(
                                admin, customerId);
                        break;
                    }

                    // --------------------------
                    // VIEW CUSTOMER ACCOUNTS
                    // --------------------------

                    case "9": {
                        int customerId = readPositiveInt(
                                "Enter customer ID: ");

                        reportService.viewCustomerAccounts(
                                admin, customerId);
                        break;
                    }

                    // --------------------------
                    // BANKING SUMMARY REPORT
                    // --------------------------

                    case "10":
                        reportService.bankingSummary(admin);
                        break;

                    // --------------------------
                    // LOAN SUMMARY REPORT
                    // --------------------------

                    case "11":
                        reportService.loanSummary(admin);
                        break;

                    // --------------------------
                    // LOGOUT
                    // --------------------------

                    case "12":
                        System.out.println(
                                "\nAdmin logged out successfully.");
                        return;

                    default:
                        System.out.println(
                                "Invalid choice. Please try again.");
                }

            } catch (SQLException e) {

                System.out.println(
                        "Database error: " + e.getMessage());

            } catch (SecurityException e) {

                System.out.println(
                        "Authorization error: " +
                                e.getMessage());

            } catch (IllegalArgumentException e) {

                System.out.println(
                        "Invalid input: " + e.getMessage());
            }
        }
    }

    // ==========================================
    // BLOCK / UNBLOCK ACCOUNT
    // ==========================================

    private static void changeAccountStatus(
            Admin admin, String status)
            throws SQLException {

        long accountNumber = readPositiveLong(
                "Enter account number: ");

        adminService.changeAccountStatus(
                admin, accountNumber, status);

        System.out.println(
                "Account status updated to " + status);
    }

    // ==========================================
    // APPROVE LOAN
    // ==========================================

    private static void approveLoan(Admin admin)
            throws SQLException {

        long loanNumber = readPositiveLong(
                "Enter loan number to approve: ");

        adminService.approveLoan(
                admin, loanNumber);

        System.out.println(
                "Loan approved successfully.");
    }

    // ==========================================
    // REJECT LOAN
    // ==========================================

    private static void rejectLoan(Admin admin)
            throws SQLException {

        long loanNumber = readPositiveLong(
                "Enter loan number to reject: ");

        adminService.rejectLoan(
                admin, loanNumber);

        System.out.println(
                "Loan rejected successfully.");
    }

    // ==========================================
    // DISBURSE LOAN
    // ==========================================

    private static void disburseLoan(Admin admin)
            throws SQLException {

        long loanNumber = readPositiveLong(
                "Enter approved loan number: ");

        System.out.print(
                "Confirm disbursement (YES/NO): ");

        String confirmation =
                scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("YES")) {
            System.out.println(
                    "Loan disbursement cancelled.");
            return;
        }

        adminService.disburseLoan(
                admin, loanNumber);

        System.out.println(
                "Loan disbursed successfully.");
    }

    // ==========================================
    // VALIDATE LONG INPUT
    // ==========================================

    private static long readPositiveLong(String prompt) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {
                long number = Long.parseLong(input);

                if (number <= 0) {
                    System.out.println(
                            "Number must be greater than zero.");
                    continue;
                }

                return number;

            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid number. Please try again.");
            }
        }
    }

    // ==========================================
    // VALIDATE INTEGER INPUT
    // ==========================================

    private static int readPositiveInt(String prompt) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {
                int number = Integer.parseInt(input);

                if (number <= 0) {
                    System.out.println(
                            "ID must be greater than zero.");
                    continue;
                }

                return number;

            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid ID. Please enter a valid integer.");
            }
        }
    }
}
