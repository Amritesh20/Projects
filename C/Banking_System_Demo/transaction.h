#ifndef TRANSACTION_H
#define TRANSACTION_H

#include "account.h"

#define TRANSACTIONS_FILE "transactions.dat"
#define TYPE_LEN 20
#define DATETIME_LEN 30

typedef struct {
    long transactionId;
    int accountNumber;
    int relatedAccount;
    char type[TYPE_LEN];
    double amount;
    double balanceAfter;
    char dateTime[DATETIME_LEN];
} Transaction;

long generateTransactionId(void);
void recordTransaction(int accountNumber,
                       int relatedAccount,
                       const char *type,
                       double amount,
                       double balanceAfter);
void deposit(Account *account);
void withdrawMoney(Account *account);
void transferMoney(Account *sender);
void showTransactionHistory(int accountNumber);

#endif
