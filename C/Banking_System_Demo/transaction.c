#include <stdio.h>
#include <string.h>
#include <time.h>
#include "transaction.h"
#include "validation.h"

long generateTransactionId(void) {
    FILE *fp = fopen(TRANSACTIONS_FILE, "rb");
    Transaction transaction;
    long maxId = 10000;

    if (fp == NULL) {
        return maxId + 1;
    }

    while (fread(&transaction, sizeof(Transaction), 1, fp) == 1) {
        if (transaction.transactionId > maxId) {
            maxId = transaction.transactionId;
        }
    }

    fclose(fp);
    return maxId + 1;
}

static void getCurrentDateTime(char *buffer, int size) {
    time_t now = time(NULL);
    struct tm *local = localtime(&now);

    if (local == NULL) {
        strncpy(buffer, "UNKNOWN", size - 1);
        buffer[size - 1] = '\0';
        return;
    }

    strftime(buffer, size, "%Y-%m-%d %H:%M:%S", local);
}

void recordTransaction(int accountNumber,
                       int relatedAccount,
                       const char *type,
                       double amount,
                       double balanceAfter) {
    FILE *fp = fopen(TRANSACTIONS_FILE, "ab");
    Transaction transaction;

    if (fp == NULL) {
        printf("Warning: transaction history could not be saved.\n");
        return;
    }

    transaction.transactionId = generateTransactionId();
    transaction.accountNumber = accountNumber;
    transaction.relatedAccount = relatedAccount;
    strncpy(transaction.type, type, TYPE_LEN - 1);
    transaction.type[TYPE_LEN - 1] = '\0';
    transaction.amount = amount;
    transaction.balanceAfter = balanceAfter;
    getCurrentDateTime(transaction.dateTime, sizeof(transaction.dateTime));

    fwrite(&transaction, sizeof(Transaction), 1, fp);
    fclose(fp);
}

void deposit(Account *account) {
    double amount = readDouble("Enter deposit amount: ");

    if (!validateAmount(amount)) {
        printf("Deposit amount must be greater than zero.\n");
        return;
    }

    Account old = *account;
    account->balance += amount;

    if (!updateAccountRecord(account)) {
        *account = old;
        printf("Deposit failed while updating account.\n");
        return;
    }

    recordTransaction(account->accountNumber, 0, "DEPOSIT", amount, account->balance);

    printf("Deposit successful.\n");
    printf("Deposited Amount : %.2f\n", amount);
    printf("Current Balance  : %.2f\n", account->balance);
}

void withdrawMoney(Account *account) {
    double amount = readDouble("Enter withdrawal amount: ");

    if (!validateAmount(amount)) {
        printf("Withdrawal amount must be greater than zero.\n");
        return;
    }

    if (amount > account->balance) {
        printf("Insufficient balance.\n");
        printf("Available Balance: %.2f\n", account->balance);
        return;
    }

    int pin = readInt("Enter PIN to confirm withdrawal: ");
    if (pin != account->pin) {
        printf("Incorrect PIN. Withdrawal cancelled.\n");
        return;
    }

    Account old = *account;
    account->balance -= amount;

    if (!updateAccountRecord(account)) {
        *account = old;
        printf("Withdrawal failed while updating account.\n");
        return;
    }

    recordTransaction(account->accountNumber, 0, "WITHDRAW", amount, account->balance);

    printf("Withdrawal successful.\n");
    printf("Withdrawn Amount : %.2f\n", amount);
    printf("Current Balance  : %.2f\n", account->balance);
}

void transferMoney(Account *sender) {
    int receiverNumber = readInt("Enter receiver account number: ");

    if (receiverNumber == sender->accountNumber) {
        printf("You cannot transfer money to the same account.\n");
        return;
    }

    Account receiver;
    if (!getAccountByNumber(receiverNumber, &receiver)) {
        printf("Receiver account does not exist.\n");
        return;
    }

    if (!receiver.active) {
        printf("Receiver account is closed.\n");
        return;
    }

    printf("Receiver: %s\n", receiver.name);

    double amount = readDouble("Enter transfer amount: ");
    if (!validateAmount(amount)) {
        printf("Transfer amount must be greater than zero.\n");
        return;
    }

    if (amount > sender->balance) {
        printf("Insufficient balance.\n");
        return;
    }

    int pin = readInt("Enter PIN to confirm transfer: ");
    if (pin != sender->pin) {
        printf("Incorrect PIN. Transfer cancelled.\n");
        return;
    }

    Account oldSender = *sender;
    sender->balance -= amount;
    receiver.balance += amount;

    if (!updateAccountRecord(sender)) {
        *sender = oldSender;
        printf("Transfer failed while updating sender account.\n");
        return;
    }

    if (!updateAccountRecord(&receiver)) {
        updateAccountRecord(&oldSender);
        *sender = oldSender;
        printf("Transfer failed while updating receiver account. Sender balance restored.\n");
        return;
    }

    recordTransaction(sender->accountNumber,
                      receiver.accountNumber,
                      "TRANSFER_OUT",
                      amount,
                      sender->balance);

    recordTransaction(receiver.accountNumber,
                      sender->accountNumber,
                      "TRANSFER_IN",
                      amount,
                      receiver.balance);

    printf("Transfer successful.\n");
    printf("Transferred To   : %s (%d)\n", receiver.name, receiver.accountNumber);
    printf("Transfer Amount   : %.2f\n", amount);
    printf("Remaining Balance : %.2f\n", sender->balance);
}

void showTransactionHistory(int accountNumber) {
    FILE *fp = fopen(TRANSACTIONS_FILE, "rb");
    Transaction transaction;
    int found = 0;

    if (fp == NULL) {
        printf("No transaction history found.\n");
        return;
    }

    printf("\n================ TRANSACTION HISTORY ================\n");
    printf("%-10s %-19s %-14s %-10s %-10s %-10s\n",
           "TXN ID", "DATE/TIME", "TYPE", "RELATED", "AMOUNT", "BALANCE");
    printf("--------------------------------------------------------------------------\n");

    while (fread(&transaction, sizeof(Transaction), 1, fp) == 1) {
        if (transaction.accountNumber == accountNumber) {
            printf("%-10ld %-19s %-14s %-10d %-10.2f %-10.2f\n",
                   transaction.transactionId,
                   transaction.dateTime,
                   transaction.type,
                   transaction.relatedAccount,
                   transaction.amount,
                   transaction.balanceAfter);
            found = 1;
        }
    }

    fclose(fp);

    if (!found) {
        printf("No transactions found for this account.\n");
    }
}
