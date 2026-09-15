#ifndef PRODUCT_H
#define PRODUCT_H
#define PRODUCT_FILE "products.dat"
#include <stdbool.h>

typedef struct product
 {
    int productID;
    char productName[50];
    float Price;
    bool isActive;
} Product;
int addProduct();
Product getProduct(int id);
void updateProduct(int id);
void displayallproductinfo();


#endif // PRODUCT_H