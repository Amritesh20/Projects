//test validation of name and phone
#include <stdio.h>
#include <stdbool.h>
#include "validation.h"
#include "server.h"
#include "product.h"
#include "admin.h"
#include "billing.h"
#include "unit_test.h"

int unit(){
    /*
    char name[100] = "John Doe";
    char phone[100] = "1234567890";
    printf("Testing validateName with valid name: %s\n", name);
    if(validateName(name)){
        printf("validateName passed for valid name.\n");
    } else {
        printf("validateName failed for valid name.\n");
    }

    printf("Testing validatePhone with valid phone: %s\n", phone);
    if(validatePhone(phone)){
        printf("validatePhone passed for valid phone.\n");
    } else {
        printf("validatePhone failed for valid phone.\n");
    }
    if(validateage("25")) {
        printf("validateage passed for valid age.\n");
    } else {
        printf("validateage failed for valid age.\n");
    }
    if(validatePrice("19.99")) {
        printf("validatePrice passed for valid price.\n");
    } else {
        printf("validatePrice failed for valid price.\n");
    }
    */
    /*
    if(validateNumber("5")){
        printf("validateNumber pass");
    }
    if(!validateNumber("-5")){
        printf("validateNumber pass");
    }
    if(!validateNumber("5.4")){
        printf("validateNumber pass");
    }
    */

    /*
    if(addServer() == 0){
        printf("Server added successfully.\n");
    } else {
        printf("Failed to add server.\n");
    }
    Server added successfully.*/
    /*Server ID      : 1
    Server Name    : Admin OWNER
    Server Age     : 38
    Phone Number   : 1284628618
    Status         : ACTIVE
    Server ID      : 2
    Server Name    : Amritesh Saha
    Server Age     : 25
    Phone Number   : 750002394
    Status         : ACTIVE
    */

    /*
    Server s = getServerInfo(1);
    printf("Server ID: %d\n", s.serverID);
    printf("Server Name: %s %s\n", s.serverFirstName, s.serverLastName);
    printf("Server Age: %d\n", s.serverAge);
    printf("Phone Number: %d\n", s.phoneNumber);
    printf("Status: %s\n", s.isActive ? "ACTIVE" : "INACTIVE");
    */

    /*
    printf("Testing authenticateServer with valid credentials:\n");
    int serverID = 1; // Replace with a valid server ID
    int phoneNumber =1425639870; // Replace with a valid phone number
    int authResult = authenticateServer(serverID, phoneNumber, isActive);
    printf("Authentication result: %d\n", authResult); 
    */

    /*
    if (updateServerInfo(1) == 0) {
        printf("Server information updated successfully.\n");
    } else {
        printf("Failed to update server information.\n");
    }
    */
    /*
    displayallserverinfo();
    printf("Testing Add Product:\n");
    /*
    /*
    if (addProduct() == 1) {
        printf("Product added successfully.\n");
    } else {
        printf("Failed to add product.\n");
    }*/
    /*
    Product p = getProduct(1);
    printf("Product ID: %d\n", p.productID);
    printf("Product Name: %s\n", p.productName);
    printf("Product Price: %.2f\n", p.Price);*/

    //updateProduct(1);
    //displayallproductinfo();

    //admin();
    //printf("%d",generateBillID());
//billing    
    //Bill *bill;
    //addBillItem(bill);
    //addBillItem(bill);
    //updateBillQuantity(bill);
    //deleteBillItem(bill);
    //displayCurrentBill(bill);
    //saveBill(bill);
    //printBill(bill);
    admin();

}
