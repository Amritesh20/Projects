#include <stdio.h>
#include "account.h"
#include "transaction.h"
#include "validation.h"

static void customerMenu(Account *account) {
    int choice;

    while (account->active) {
        printf("\n========================================\n");
        printf("        BANKING MANAGEMENT SYSTEM       \n");
        printf("========================================\n");
        printf("Logged in as: %s | A/C: %d\n", account->name, account->accountNumber);
        printf("----------------------------------------\n");
        printf("1. View Account Details\n");
        printf("2. Check Balance\n");
        printf("3. Deposit Money\n");
        printf("4. Withdraw Money\n");
        printf("5. Transfer Money\n");
        printf("6. Transaction History\n");
        printf("7. Update Customer Details\n");
        printf("8. Change PIN\n");
        printf("9. Close Account\n");
        printf("0. Logout\n");
        printf("----------------------------------------\n");

        choice = readInt("Enter choice: ");

        switch (choice) {
            case 1:
                displayAccountDetails(account);
                break;

            case 2:
                printf("\nCurrent Balance: %.2f\n", account->balance);
                break;

            case 3:
                deposit(account);
                break;

            case 4:
                withdrawMoney(account);
                break;

            case 5:
                transferMoney(account);
                break;

            case 6:
                showTransactionHistory(account->accountNumber);
                break;

            case 7:
                updateCustomerDetails(account);
                break;

            case 8:
                changePin(account);
                break;

            case 9:
                closeAccount(account);
                if (!account->active) {
                    printf("You have been logged out because the account is closed.\n");
                }
                break;

            case 0:
                printf("Logged out successfully.\n");
                return;

            default:
                printf("Invalid menu choice.\n");
        }
    }
}

static void login(void) {
    int accountNumber;
    int pin;
    Account account;

    printf("\n========== CUSTOMER LOGIN ==========\n");

    accountNumber = readInt("Enter account number: ");
    pin = readInt("Enter 4-digit PIN: ");

    int result = authenticateAccount(accountNumber, pin, &account);

    if (result == 1) {
        printf("\nLogin successful. Welcome, %s!\n", account.name);
        customerMenu(&account);
    } else if (result == -1) {
        printf("This account has been closed.\n");
    } else {
        printf("Invalid account number or PIN.\n");
    }
}

int main(void) {
    int choice;

    while (1) {
        printf("\n========================================\n");
        printf("        BANKING MANAGEMENT SYSTEM       \n");
        printf("========================================\n");
        printf("1. Create New Account\n");
        printf("2. Customer Login\n");
        printf("0. Exit\n");
        printf("----------------------------------------\n");

        choice = readInt("Enter choice: ");

        switch (choice) {
            case 1:
                createAccount();
                break;

            case 2:
                login();
                break;

            case 0:
                printf("Thank you for using the Banking Management System.\n");
                return 0;

            default:
                printf("Invalid choice. Please try again.\n");
        }
    }
}