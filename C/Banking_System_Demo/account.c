#include <stdio.h>
#include <string.h>
#include "account.h"
#include "validation.h"
#include "transaction.h"

int generateAccountNumber(void) {
    FILE *fp = fopen(ACCOUNTS_FILE, "rb");
    Account account;
    int maxAccount = 0;

    if (fp == NULL) {
        return maxAccount + 1;
    }

    while (fread(&account, sizeof(Account), 1, fp) == 1) {
        if (account.accountNumber > maxAccount) {
            maxAccount = account.accountNumber;
        }
    }

    fclose(fp);
    return maxAccount + 1;
}

int createAccount(void) {
    Account account;
    FILE *fp;

    memset(&account, 0, sizeof(account));
    account.accountNumber = generateAccountNumber();
    account.active = 1;

    printf("\n========== CREATE ACCOUNT ==========\n");

    while (1) {
        printf("Enter customer name: ");
        readLine(account.name, sizeof(account.name));
        if (validateName(account.name)) {
            break;
        }
        printf("Invalid name. Use letters, spaces, apostrophe, hyphen or period only.\n");
    }

    while (1) {
        printf("Enter phone number: ");
        readLine(account.phone, sizeof(account.phone));
        if (validatePhone(account.phone)) {
            break;
        }
        printf("Invalid phone.\n");
    }

    while (1) {
        printf("Enter email: ");
        readLine(account.email, sizeof(account.email));
        if (validateEmail(account.email)) {
            break;
        }
        printf("Invalid email format.\n");
    }

    while (1) {
        account.pin = readInt("Create a 4-digit PIN: ");
        if (validatePin(account.pin)) {
            break;
        }
        printf("PIN must contain exactly 4 digits.\n");
    }

    while (1) {
        account.balance = readDouble("Enter opening deposit: ");
        if (account.balance >= 0.0) {
            break;
        }
        printf("Opening deposit cannot be negative.\n");
    }

    fp = fopen(ACCOUNTS_FILE, "ab");
    if (fp == NULL) {
        printf("Error: could not open accounts file.\n");
        return 0;
    }

    if (fwrite(&account, sizeof(Account), 1, fp) != 1) {
        printf("Error: account could not be saved.\n");
        fclose(fp);
        return 0;
    }

    fclose(fp);

    if (account.balance > 0.0) {
        recordTransaction(account.accountNumber, 0, "OPENING", account.balance, account.balance);
    }

    printf("\nAccount created successfully.\n");
    printf("Account Number : %d\n", account.accountNumber);
    printf("Customer Name  : %s\n", account.name);
    printf("Balance        : %.2f\n", account.balance);
    printf("IMPORTANT: Save your account number and PIN.\n");

    return 1;
}

int getAccountByNumber(int accountNumber, Account *account) {
    FILE *fp = fopen(ACCOUNTS_FILE, "rb");
    Account current;

    if (fp == NULL) {
        return 0;
    }

    while (fread(&current, sizeof(Account), 1, fp) == 1) {
        if (current.accountNumber == accountNumber) {
            if (account != NULL) {
                *account = current;
            }
            fclose(fp);
            return 1;
        }
    }

    fclose(fp);
    return 0;
}

int authenticateAccount(int accountNumber, int pin, Account *loggedInAccount) {
    Account account;

    if (!getAccountByNumber(accountNumber, &account)) {
        return 0;
    }

    if (!account.active) {
        return -1;
    }

    if (account.pin != pin) {
        return 0;
    }

    if (loggedInAccount != NULL) {
        *loggedInAccount = account;
    }

    return 1;
}

int updateAccountRecord(const Account *updatedAccount) {
    FILE *fp = fopen(ACCOUNTS_FILE, "rb+");
    Account current;

    if (fp == NULL) {
        return 0;
    }

    while (fread(&current, sizeof(Account), 1, fp) == 1) {
        if (current.accountNumber == updatedAccount->accountNumber) {
            if (fseek(fp, -(long)sizeof(Account), SEEK_CUR) != 0) {
                fclose(fp);
                return 0;
            }

            if (fwrite(updatedAccount, sizeof(Account), 1, fp) != 1) {
                fclose(fp);
                return 0;
            }

            fclose(fp);
            return 1;
        }
    }

    fclose(fp);
    return 0;
}

void displayAccountDetails(const Account *account) {
    printf("\n========== ACCOUNT DETAILS ==========\n");
    printf("Account Number : %d\n", account->accountNumber);
    printf("Name           : %s\n", account->name);
    printf("Phone          : %s\n", account->phone);
    printf("Email          : %s\n", account->email);
    printf("Balance        : %.2f\n", account->balance);
    printf("Status         : %s\n", account->active ? "ACTIVE" : "CLOSED");
}

void updateCustomerDetails(Account *account) {
    int choice;

    while (1) {
        printf("\n========== UPDATE DETAILS ==========\n");
        printf("1. Update Name\n");
        printf("2. Update Phone\n");
        printf("3. Update Email\n");
        printf("0. Back\n");

        choice = readInt("Enter choice: ");

        if (choice == 0) {
            return;
        }

        if (choice == 1) {
            char newName[NAME_LEN];
            printf("Enter new name: ");
            readLine(newName, sizeof(newName));

            if (!validateName(newName)) {
                printf("Invalid name.\n");
                continue;
            }

            strcpy(account->name, newName);
        } else if (choice == 2) {
            char newPhone[PHONE_LEN];
            printf("Enter new phone: ");
            readLine(newPhone, sizeof(newPhone));

            if (!validatePhone(newPhone)) {
                printf("Invalid phone number.\n");
                continue;
            }

            strcpy(account->phone, newPhone);
        } else if (choice == 3) {
            char newEmail[EMAIL_LEN];
            printf("Enter new email: ");
            readLine(newEmail, sizeof(newEmail));

            if (!validateEmail(newEmail)) {
                printf("Invalid email.\n");
                continue;
            }

            strcpy(account->email, newEmail);
        } else {
            printf("Invalid choice.\n");
            continue;
        }

        if (updateAccountRecord(account)) {
            printf("Details updated successfully.\n");
        } else {
            printf("Unable to update account.\n");
        }
    }
}

void changePin(Account *account) {
    int oldPin = readInt("Enter current PIN: ");

    if (oldPin != account->pin) {
        printf("Incorrect current PIN.\n");
        return;
    }

    int newPin;
    while (1) {
        newPin = readInt("Enter new 4-digit PIN: ");
        if (!validatePin(newPin)) {
            printf("PIN must be exactly 4 digits.\n");
            continue;
        }

        if (newPin == account->pin) {
            printf("New PIN must be different from current PIN.\n");
            continue;
        }

        break;
    }

    int confirmPin = readInt("Confirm new PIN: ");
    if (newPin != confirmPin) {
        printf("PIN confirmation does not match.\n");
        return;
    }

    account->pin = newPin;
    if (updateAccountRecord(account)) {
        printf("PIN changed successfully.\n");
    } else {
        printf("Could not change PIN.\n");
    }
}

void closeAccount(Account *account) {
    if (account->balance != 0.0) {
        printf("Account cannot be closed while balance is %.2f.\n", account->balance);
        printf("Withdraw or transfer the remaining balance first.\n");
        return;
    }

    int pin = readInt("Enter PIN to confirm account closure: ");
    if (pin != account->pin) {
        printf("Incorrect PIN. Account was not closed.\n");
        return;
    }

    char confirmation[10];
    printf("Type YES to permanently close this account: ");
    readLine(confirmation, sizeof(confirmation));

    if (strcmp(confirmation, "YES") != 0) {
        printf("Account closure cancelled.\n");
        return;
    }

    account->active = 0;
    if (updateAccountRecord(account)) {
        recordTransaction(account->accountNumber, 0, "CLOSED", 0.0, account->balance);
        printf("Account closed successfully.\n");
    } else {
        account->active = 1;
        printf("Unable to close account.\n");
    }
}
