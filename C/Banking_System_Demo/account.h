#ifndef ACCOUNT_H
#define ACCOUNT_H

#define NAME_LEN 50
#define PHONE_LEN 16
#define EMAIL_LEN 60

#define ACCOUNTS_FILE "accounts.dat"

typedef struct {
    int accountNumber;
    char name[NAME_LEN];
    char phone[PHONE_LEN];
    char email[EMAIL_LEN];
    int pin;
    double balance;
    int active;
} Account;

int generateAccountNumber(void);
int createAccount(void);
int authenticateAccount(int accountNumber, int pin, Account *loggedInAccount);
int getAccountByNumber(int accountNumber, Account *account);
int updateAccountRecord(const Account *updatedAccount);
void displayAccountDetails(const Account *account);
void updateCustomerDetails(Account *account);
void changePin(Account *account);
void closeAccount(Account *account);

#endif
