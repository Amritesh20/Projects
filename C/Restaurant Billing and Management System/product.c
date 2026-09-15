#include<stdio.h>
#include<string.h>
#include<stdlib.h>
#include "product.h"
#include "validation.h"

int generateProductID(void) {
    FILE *fp = fopen(PRODUCT_FILE, "rb");
    Product product;
    int maxProductID = 0;

    if (fp == NULL) {
        return maxProductID + 1;
    }

    while (fread(&product, sizeof(Product), 1, fp) == 1) {
        if (product.productID > maxProductID) {
            maxProductID = product.productID;
        }
    }
    fclose(fp);
    return maxProductID + 1;
}
int addProduct() {
    Product newProduct;
    FILE *fp;
    fp = fopen(PRODUCT_FILE, "ab");

    if (fp == NULL) {
        printf("Error opening file for writing.\n");
        return -1;
    }
    memset(&newProduct, 0, sizeof(Product));
    newProduct.productID = generateProductID();
    newProduct.isActive = true;
    printf("\n========== CREATE PRODUCT ==========\n");
    while (1) {
        printf("Enter product name: ");
        readLine(newProduct.productName, sizeof(newProduct.productName));
        if (validateName(newProduct.productName)) {
            break;
        }
        printf("Invalid name. Use letters, spaces, apostrophe, hyphen or period only.\n");
    }
    while (1) {
        char priceInput[20];
        printf("Enter product price: ");
        readLine(priceInput, sizeof(priceInput));
        if (validatePrice(priceInput) && atof(priceInput) >= 0) {
            newProduct.Price = atof(priceInput);
            break;
        }
        printf("Invalid price. Please enter a valid number.\n");
    }

    if (fwrite(&newProduct, sizeof(Product), 1, fp) != 1) {
        printf("Error writing to file.\n");
        fclose(fp);
        return -1;
    }
    printf("Product added with ID: %d\n", newProduct.productID);
    printf("Product Name: %s\n", newProduct.productName);
    printf("Product Price: %.2f\n", newProduct.Price);
    fclose(fp);
    return 1;
}
Product getProduct(int id) {
    FILE *fp = fopen(PRODUCT_FILE, "rb");
    Product product;
    memset(&product, 0, sizeof(Product));
    if (fp == NULL) {
        printf("Error opening file for reading.\n");
        return product;
    }
    while (fread(&product, sizeof(Product), 1, fp) == 1) {
        if (product.productID == id) {
            fclose(fp);
            return product;
        }
    }

    fclose(fp);
    memset(&product, 0, sizeof(Product));
    return product;
}
void updateProduct(int id) {
    FILE *fp = fopen(PRODUCT_FILE, "rb+");
    Product product;
    int found = 0;

    if (fp == NULL) {
        printf("Error opening file for reading and writing.\n");
        return;
    }

    while (fread(&product, sizeof(Product), 1, fp) == 1) {
        if (product.productID == id) {
            found = 1;
            break;
        }
    }

    if (!found) {
        printf("Product with ID %d not found.\n", id);
        fclose(fp);
        return;
    }

    printf("\n========== UPDATE PRODUCT INFO ==========\n");
    printf("Current Product Name: %s\n", product.productName);
    printf("Current Product Price: %.2f\n", product.Price);
    printf("Current Product Status: %s\n",product.isActive ? "ACTIVE" : "INACTIVE");

    while (1) {
        printf("Enter new product name (or press Enter to keep current): ");
        char input[50];
        readLine(input, sizeof(input));
        if (strlen(input) == 0) {
            break; // Keep current
        }
        if (validateName(input)) {
            strcpy(product.productName, input);
            break;
        }
        printf("Invalid name. Use letters, spaces, apostrophe, hyphen or period only.\n");
    }
    while (1) {
        char priceInput[20];
        printf("Enter new product price (or press Enter to keep current): ");
        readLine(priceInput, sizeof(priceInput));
        if (strlen(priceInput) == 0) {
            break; // Keep current
        }
        if (validatePrice(priceInput) && atof(priceInput) >= 0) {
            product.Price = atof(priceInput);
            break;
        }
        printf("Invalid price. Please enter a valid number.\n");
    }
    while(1) {
        printf("Is the product active? (1 for Yes, 0 for No, or press Enter to keep current): ");
        char input[10];
        readLine(input, sizeof(input));
        if (strlen(input) == 0) {
            break; // Keep current
        }
        if (strcmp(input, "1") == 0) {
            product.isActive = true;
            break;
        } else if (strcmp(input, "0") == 0) {
            product.isActive = false;
            break;
        }
        printf("Invalid input. Please enter 1 for Yes or 0 for No.\n");
    }
    fseek(fp, -sizeof(Product), SEEK_CUR);
    if (fwrite(&product, sizeof(Product), 1, fp) != 1) {
        printf("Error writing to file.\n");
        fclose(fp);
        return;
    }
    printf("Product with ID %d updated successfully.\n", product.productID);
    fclose(fp);
}
void displayallproductinfo() {
    FILE *fp = fopen(PRODUCT_FILE, "rb");
    Product product;

    if (fp == NULL) {
        printf("Error opening file for reading.\n");
        return;
    }

    printf("\n========== ALL PRODUCT INFO ==========\n");
    while (fread(&product, sizeof(Product), 1, fp) == 1) {
        printf("Product ID: %d\n", product.productID);
        printf("Product Name: %s\n", product.productName);
        printf("Product Price: %.2f\n", product.Price);
        printf("Status: %s\n", product.isActive ? "ACTIVE" : "INACTIVE");
        printf("-----------------------------\n");
    }

    fclose(fp);
}

