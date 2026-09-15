#include <stdio.h>
#include <stdlib.h>
#include "admin.h"


void query_product(){
    while(1){
        char input[5];
        char i_input[5];
        int number,i;
        printf("\n\t\tQuery Product\n");
        printf("1. Add Product\n");
        printf("2. Display All Product\n");
        printf("3. Update Product\n");
        printf("4. Search By ID\n");
        printf("5. Back\n");
        printf("Select Option: ");
        readLine(input, sizeof(input));
        if (!validateNumber(input)) {
            printf("Invalid input. Please enter 1 to 5.\n");
            continue;
        }
        number = atoi(input);
        switch(number){
            case 1:
                if (addProduct() == 1) {
                    printf("Product added successfully.\n");
                } 
                else {
                    printf("Failed to add product.\n");
                }
                break;
            case 2:
                displayallproductinfo();
                break;
            case 3:
                while (1) {
                    printf("Enter Product ID to update: ");
                    readLine(i_input, sizeof(i_input));
                    if (!validateNumber(i_input)) {
                        printf("Invalid input.\n");
                        continue;
                    }
                    i = atoi(i_input);
                    updateProduct(i);
                    break;
                }
                break;
            case 4:
                while(1){
                    printf("Enter Product ID to Search: ");
                    readLine(i_input, sizeof(i_input));
                    if (!validateNumber(i_input)) {
                        printf("Invalid input.\n");
                        continue;
                    }
                    i = atoi(i_input);
                    Product p = getProduct(i);

                    if (p.productID == 0) {
                        printf("Product not found.\n");
                    } 
                    else {
                        printf("Product found.\n");
                        printf("Product ID: %d\n", p.productID);
                        printf("Product Name: %s\n", p.productName);
                        printf("Product Price: %.2f\n", p.Price);
                        printf("Product Status: %s\n",p.isActive ? "ACTIVE" : "INACTIVE");
                        break;
                    }                    
                }
                break;
            case 5:
                return;
            default:
                printf("Invalid option. Please enter 1 to 5.\n");
        }

    }
}
void query_server() {
    while (1) {
        char input[5];
        char i_input[5];
        int number, i;

        printf("\n\t\tQuery Server\n");
        printf("1. Add Server\n");
        printf("2. Display All Server\n");
        printf("3. Update Server\n");
        printf("4. Search By ID\n");
        printf("5. Back\n");
        printf("Select Option: ");

        readLine(input, sizeof(input));

        if (!validateNumber(input)) {
            printf("Invalid input. Please enter 1 to 5.\n");
            continue;
        }

        number = atoi(input);

        switch (number) {

            case 1:
                if (addServer() == 0) {
                    printf("Server added successfully.\n");
                } else {
                    printf("Failed to add Server.\n");
                }
                break;

            case 2:
                displayallserverinfo();
                break;

            case 3:
                while (1) {
                    printf("Enter Server ID to update: ");
                    readLine(i_input, sizeof(i_input));

                    if (!validateNumber(i_input)) {
                        printf("Invalid input.\n");
                        continue;
                    }

                    i = atoi(i_input);

                    updateServerInfo(i);
                    break;
                }
                break;

            case 4:
                while (1) {
                    printf("Enter Server ID to Search: ");
                    readLine(i_input, sizeof(i_input));

                    if (!validateNumber(i_input)) {
                        printf("Invalid input.\n");
                        continue;
                    }

                    i = atoi(i_input);

                    Server s = getServerInfo(i);

                    if (s.serverID == 0) {
                        printf("Server not found.\n");
                        break;
                    } else {
                        printf("\nServer found.\n");
                        printf("Server ID      : %d\n", s.serverID);
                        printf("Server Name    : %s %s\n",
                               s.serverFirstName,
                               s.serverLastName);
                        printf("Server Age     : %d\n", s.serverAge);
                        printf("Phone Number   : %d\n", s.phoneNumber);
                        printf("Status         : %s\n",
                               s.isActive ? "ACTIVE" : "INACTIVE");
                        break;
                    }
                }
                break;

            case 5:
                return;

            default:
                printf("Invalid option. Please enter 1 to 5.\n");
        }
    }
}

void admin(){
    while (1) {
        char input[5];
        int number;

        printf("\n\t\tWelcome Admin\n");
        printf("Input Option:\n");
        printf("1. Query Product\n");
        printf("2. Query Server\n");
        printf("3. Billing\n");
        printf("4. Show all bills\n");
        printf("5. Logout\n");
        printf("Select Option: ");
        readLine(input, sizeof(input));
        if (!validateNumber(input)) {
            printf("Invalid input. Please enter 1 to 5.\n");
            continue;
        }
        number = atoi(input);
        switch (number) {
            case 1:
                printf("Query Product selected\n");
                query_product();
                break;
            case 2:
                printf("Query Server selected\n");
                query_server();
                break;
            case 3:
                printf("Billing selected\n");
                billing(1);
                break;
            case 4:
                showAllBills();
                break;
            case 5:
                printf("Logging out...\n");
                return;
            default:
                printf("Invalid option. Please enter 1 to 4.\n");
        }
    }
}