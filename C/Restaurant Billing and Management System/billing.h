#ifndef BILLING_H
#define BILLING_H

#define BILL_FILE "bills.dat"
#define MAX_BILL_ITEMS 30

typedef struct billItem
{
    int productID;
    char productName[50];

    float price;
    int quantity;
    float subtotal;

} BillItem;


typedef struct bill
{
    int billID;

    int serverID;
    char serverName[101];

    char date[11];
    char time[9];

    BillItem items[MAX_BILL_ITEMS];

    int itemCount;

    float total;

} Bill;


/* Main billing function */
void billing(int serverID);


/* Billing operations */
int generateBillID(void);

void calculateBillTotal(Bill *bill);

void addBillItem(Bill *bill);

void updateBillQuantity(Bill *bill);

void deleteBillItem(Bill *bill);

void displayCurrentBill(Bill *bill);

int confirmBillActive(Bill *bill);

int saveBill(Bill *bill);

void printBill(Bill *bill);

void showAllBills(void);

#endif