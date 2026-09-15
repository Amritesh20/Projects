#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#include "billing.h"
#include "product.h"
#include "server.h"
#include "validation.h"


int generateBillID(void){
    FILE *fp;
    Bill bill;
    int maxBillID = 0;
    fp = fopen(BILL_FILE, "rb");
    if (fp == NULL)    {
        return 1;
    }
    while (fread(&bill, sizeof(Bill), 1, fp) == 1)
    {
        if (bill.billID > maxBillID)       
        {
            maxBillID = bill.billID;
        }
    }
    fclose(fp);
    return maxBillID + 1;
}
static int findBillItem(Bill *bill, int productID)
{
    int i;
    for (i = 0; i < bill->itemCount; i++)    {
        if (bill->items[i].productID == productID)
        {
            return i;
        }
    }
    return -1;
}
void calculateBillTotal(Bill *bill)
{
    int i;
    bill->total = 0.0f;
    for (i = 0; i < bill->itemCount; i++)
    {
        bill->items[i].subtotal =bill->items[i].price *bill->items[i].quantity;
        bill->total += bill->items[i].subtotal;
    }
}
static void setBillDateTime(Bill *bill)
{
    time_t currentTime;
    struct tm *timeInfo;
    time(&currentTime);
    timeInfo = localtime(&currentTime);
    if (timeInfo == NULL)
    {
        strcpy(bill->date, "0000-00-00");
        strcpy(bill->time, "00:00:00");
        return;
    }

    strftime(bill->date,sizeof(bill->date),"%Y-%m-%d",timeInfo);
    strftime(bill->time,sizeof(bill->time),"%H:%M:%S",timeInfo);
}
void addBillItem(Bill *bill)
{
    int productID;
    int quantity;
    int index;
    Product product;
    BillItem *item;

    if (bill->itemCount >= MAX_BILL_ITEMS)
    {
        printf("\nMaximum bill items reached.\n");

        return;
    }

    printf("\n========== ADD ITEM ==========\n");
    char input[50];
    printf("Enter Product ID ");
    readLine(input, sizeof(input));
    if (!validateNumber(input)) {
        printf("Invalid Product ID.\n");
        return;
    }
    productID = atoi(input);
    product = getProduct(productID);
    if (product.productID == 0)
    {
        printf("Product not found.\n");
        return;
    }
    if (!product.isActive)
    {
        printf("Product is INACTIVE.\n");
        printf("Inactive product cannot be added.\n");
        return;
    }

    printf("\nProduct Found\n");
    printf("Product ID    : %d\n",product.productID);
    printf("Product Name  : %s\n",product.productName);
    printf("Product Price : %.2f\n",product.Price);
    while (1)
    {
        printf("Enter Quantity : ");
        readLine(input, sizeof(input));

        if (!validateNumber(input))
        {
            printf("Invalid Quantity.\n");
            continue;
        }

        quantity = atoi(input);
        break;
    }
    index =findBillItem(bill,productID);
    if (index != -1)
    {
        bill->items[index].quantity += quantity;
        calculateBillTotal(bill);
        printf("\nProduct already exists in bill.\n");
        printf("Updated Quantity : %d\n",bill->items[index].quantity);
        printf("Subtotal         : %.2f\n",bill->items[index].subtotal);
        return;
    }

    item =&bill->items[bill->itemCount];
    item->productID =product.productID;
    strcpy(item->productName,product.productName);
    item->price =product.Price;
    item->quantity =quantity;
    item->subtotal =item->price *item->quantity;
    bill->itemCount++;
    calculateBillTotal(bill);
    printf("\nItem added successfully.\n");
    printf("Quantity : %d\n",item->quantity);
    printf("Subtotal : %.2f\n",item->subtotal
    );
}
void updateBillQuantity(Bill *bill){
    char input[50];
    int productID;
    int quantity;
    int index;
    Product product;
    if (bill->itemCount == 0)
    {
        printf("\nBill is empty.\n");
        return;
    }
    printf("\n========== UPDATE QUANTITY ==========\n");

    printf("Enter Product ID ");
    readLine(input, sizeof(input));
    if (!validateNumber(input)) {
        printf("Invalid Product ID.\n");
        return;
    }
    productID = atoi(input);
    product = getProduct(productID);
    if (product.productID == 0)
    {
        printf("Product not found.\n");
        return;
    }
    index =findBillItem(bill,productID);
    if (index == -1)
    {
        printf("Product is not present in current bill.\n");
        return;
    }
    printf("\nProduct ID: %d\n",bill->items[index].productID);
    printf("Product Name     : %s\n",bill->items[index].productName);
    printf("Current Quantity : %d\n",bill->items[index].quantity);
    printf("Price            : %.2f\n",bill->items[index].price);
    while (1)
    {
        printf("Enter Quantity : ");
        readLine(input, sizeof(input));
        if (!validateNumber(input))
        {
            printf("Invalid Quantity.\n");
            continue;
        }
        quantity = atoi(input);
        break;
    }
    bill->items[index].quantity =quantity;
    bill->items[index].subtotal =bill->items[index].price * bill->items[index].quantity;
    calculateBillTotal(bill);
    printf("\nQuantity updated successfully.\n");
    printf("New Quantity : %d\n",bill->items[index].quantity);
    printf("New Subtotal : %.2f\n",bill->items[index].subtotal);
}
void deleteBillItem(Bill *bill)
{
    int productID;
    int index;
    int i;
    char confirm[10],input[50];
    Product product;
    if (bill->itemCount == 0)
    {
        printf("\nBill is empty.\n");
        return;
    }
    printf("\n========== DELETE ITEM ==========\n");
    printf("Enter Product ID ");
    readLine(input, sizeof(input));
    if (!validateNumber(input)) {
        printf("Invalid Product ID.\n");
        return;
    }
    productID = atoi(input);
    product = getProduct(productID);
    if (product.productID == 0)
    {
        printf("Product not found.\n");
        return;
    }
    index =findBillItem(bill,productID);
    if (index == -1)
    {
        printf("Product is not present in bill.\n");
        return;
    }
    printf("\nProduct ID   : %d\n",bill->items[index].productID);
    printf("Product Name : %s\n",bill->items[index].productName);
    printf("Quantity     : %d\n",bill->items[index].quantity);
    printf("Subtotal     : %.2f\n",bill->items[index].subtotal);
    printf("\nConfirm delete? (Y/N): ");
    readLine(confirm,sizeof(confirm));
    if (strcmp(confirm, "Y") != 0 &&strcmp(confirm, "y") != 0)
    {
        printf("Delete cancelled.\n");
        return;
    }
    for (i = index;i < bill->itemCount - 1;i++)
    {
        bill->items[i] =bill->items[i + 1];
    }
    memset(&bill->items[bill->itemCount - 1],0,sizeof(BillItem));
    bill->itemCount--;
    calculateBillTotal(bill);
    printf("Item deleted successfully.\n");
}
void displayCurrentBill(Bill *bill)
{
    int i;
    calculateBillTotal(bill);
    printf("\n""============================================================\n");
    printf("                     CURRENT BILL\n");
    printf("============================================================\n");
    printf("Bill ID   : %d\n",bill->billID);
    printf("Server ID : %d\n",bill->serverID);
    printf("Server: %s\n",bill->serverName);
    printf("------------------------------------------------------------\n");
    if (bill->itemCount == 0)
    {
        printf("No items added.\n");
        printf("============================================================\n");
        return;
    }
    printf("%-5s %-20s %-10s %-5s %-10s\n","ID","Product","Price","Qty","Subtotal");
    printf("------------------------------------------------------------\n");
    for (i = 0; i < bill->itemCount; i++)
    {
        printf("%-5d %-20s %-10.2f %-5d %-10.2f\n",bill->items[i].productID,bill->items[i].productName,bill->items[i].price,bill->items[i].quantity,bill->items[i].subtotal);
    }
    printf("------------------------------------------------------------\n");
    printf("TOTAL : %.2f\n",bill->total);
    printf("============================================================\n");
}
int saveBill(Bill *bill)
{
    FILE *fp;
    calculateBillTotal(bill);
    setBillDateTime(bill);
    fp =fopen(BILL_FILE,"ab");
    if (fp == NULL)
    {
        printf("Error opening bills.dat.\n");
        return 0;
    }
    if (fwrite(bill,sizeof(Bill),1,fp) != 1)
    {
        printf("Error saving bill.\n");
        fclose(fp);
        return 0;
    }
    fclose(fp);
    return 1;
}
void printBill(Bill *bill)
{
    FILE *fp;
    char fileName[100];
    int i;
    snprintf(fileName,sizeof(fileName),"%d.%s.dat",bill->serverID,bill->date);
    fp =fopen(fileName,"a");
    if (fp == NULL)
    {
        printf("Error creating bill print file.\n");
        return;
    }
    fprintf(fp,"\n============================================================\n");
    fprintf(fp,"                    RESTAURANT BILL\n");
    fprintf(fp,"============================================================\n");
    fprintf(fp,"Bill ID   : %d\n",bill->billID);
    fprintf(fp,"Server ID : %d\n",bill->serverID);
    fprintf(fp,"Server    : %s\n",bill->serverName);
    fprintf(fp,"Date      : %s\n",bill->date);
    fprintf(fp,"Time      : %s\n",bill->time);
    fprintf(fp,"------------------------------------------------------------\n");
    fprintf(fp,"%-5s %-20s %-10s %-5s %-10s\n","ID","Product","Price","Qty","Subtotal");
    fprintf(fp,"------------------------------------------------------------\n");
    for (i = 0; i < bill->itemCount; i++)
    {
        fprintf(fp,"%-5d %-20s %-10.2f %-5d %-10.2f\n",bill->items[i].productID,bill->items[i].productName,bill->items[i].price,bill->items[i].quantity,bill->items[i].subtotal);
    }
    fprintf(fp,"------------------------------------------------------------\n");
    fprintf(fp,"TOTAL : %.2f\n",bill->total);
    fprintf(fp,"============================================================\n");
    fclose(fp);
    printf("\n============================================================\n");
    printf("                    RESTAURANT BILL\n");
    printf("============================================================\n");
    printf("Bill ID   : %d\n",bill->billID);
    printf("Server ID : %d\n",bill->serverID);
    printf("Server    : %s\n",bill->serverName);
    printf("Date      : %s\n",bill->date);
    printf("Time      : %s\n",bill->time);
    printf("------------------------------------------------------------\n");
    printf("%-5s %-20s %-10s %-5s %-10s\n","ID","Product","Price","Qty","Subtotal");
    printf("------------------------------------------------------------\n");
    for (i = 0; i < bill->itemCount; i++)
    {
        printf("%-5d %-20s %-10.2f %-5d %-10.2f\n",bill->items[i].productID,bill->items[i].productName,bill->items[i].price,bill->items[i].quantity,bill->items[i].subtotal);
    }
    printf("------------------------------------------------------------\n");
    printf("TOTAL : %.2f\n",bill->total);
    printf("============================================================\n");
    printf("\nBill print saved in: %s\n",fileName);
}
void billing(int serverID)
{
    Bill bill;
    Server server;
    char input[10];
    int option;
    memset(&bill,0,sizeof(Bill));
    printf("\n========================================\n");
    printf("       BILLING \n");
    printf("========================================\n"    );
    server =getServerInfo(serverID);
    if (server.serverID == 0)
    {
        printf("Server ID %d not found.\n",serverID);
        return;
    }
    if (!server.isActive)
    {
        printf("Server ID %d is INACTIVE.\n",serverID);
        printf("Inactive server cannot create a bill.\n");
        return;
    }
    bill.billID =generateBillID();
    bill.serverID =server.serverID;
    snprintf(bill.serverName,sizeof(bill.serverName),"%s %s",server.serverFirstName,server.serverLastName);
    bill.itemCount = 0;
    bill.total = 0.0f;
    printf("\nServer accepted.\n");
    printf("Server ID   : %d\n",server.serverID);
    printf("Server Name : %s %s\n",server.serverFirstName,server.serverLastName);
    printf("Bill ID     : %d\n",bill.billID);
    while (1)
    {
        printf("\n========== BILLING MENU ==========\n");
        printf("1. Add Item\n");
        printf("2. Update Quantity\n");
        printf("3. Delete Item\n");
        printf("4. View Current Bill\n");
        printf("5. Confirm Bill\n");
        printf("6. Cancel Bill\n");
        printf("7. Back\n");
        printf("Select Option: ");
        readLine(input,sizeof(input));
        if (!validateNumber(input))
        {
            printf("Invalid option. Please enter 1 to 7.\n");
            continue;
        }
        option =atoi(input);
        switch (option)
        {
            case 1:
                addBillItem(&bill);
                break;
            case 2:
                updateBillQuantity(&bill);
                break;
            case 3:
                deleteBillItem(&bill);
                break;
            case 4:
                displayCurrentBill(&bill);
                break;
            case 5:
            {
                char confirm[10];
                if (bill.itemCount == 0)                {
                    printf("\nCannot confirm an empty bill.\n");
                    break;
                }
                displayCurrentBill(&bill);
                printf("\nConfirm Bill? (Y/N): ");
                readLine(confirm,sizeof(confirm));
                if (strcmp(confirm, "Y") != 0 &&strcmp(confirm, "y") != 0)
                {
                    printf("Bill confirmation cancelled.\n");
                    break;
                }
                if (!saveBill(&bill))                                
                {
                    printf("Bill could not be saved.\n");
                    break;
                }
                printf("\nBill saved successfully in %s.\n",BILL_FILE);                                
                printBill(&bill);
                printf("\nBill completed successfully.\n");
                return;
            }
            case 6:            
            {
                char confirm[10];
                printf("\nCancel entire bill? (Y/N): ");
                readLine(confirm,sizeof(confirm));
                if (strcmp(confirm, "Y") == 0 ||strcmp(confirm, "y") == 0)
                {
                    printf("Bill cancelled.\n");
                    printf("Nothing was saved.\n");
                    return;
                }
                printf("Continuing current bill.\n");
                break;
            }
            case 7:
                return;
            default:
                printf("Invalid option. Please enter 1 to 6.\n");
                break;
        }
    }
}
void showAllBills(void)
{
    FILE *fp;
    Bill bill;
    char fileName[100];

    fp = fopen(BILL_FILE, "rb");

    if (fp == NULL)
    {
        printf("\nNo bills found.\n");
        return;
    }

    printf("\n============================================================================================\n");
    printf("                                      ALL BILLS\n");
    printf("============================================================================================\n");

    while (fread(&bill, sizeof(Bill), 1, fp) == 1)
    {
        snprintf(fileName, sizeof(fileName), "%d.%s.dat",
                 bill.serverID, bill.date);

        printf("\nBill ID     : %d\n", bill.billID);
        printf("Server ID   : %d\n", bill.serverID);
        printf("Server Name : %s\n", bill.serverName);
        printf("Date        : %s\n", bill.date);
        printf("Time        : %s\n", bill.time);
        printf("Total       : %.2f\n", bill.total);
        printf("Saved File  : %s\n", fileName);
        printf("------------------------------------------------------------\n");
    }

    fclose(fp);
}