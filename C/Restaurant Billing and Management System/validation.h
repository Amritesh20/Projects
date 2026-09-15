#ifndef VALIDATION_H
#define VALIDATION_H

void clearInputBuffer(void);
void readLine(char *buffer, int size);
int validateName(const char *name);
int validateLastName(const char *name);
int validatePhone(const char *phone);
int validateage(const char *age);
int validatePrice(const char *price);
int validateNumber(const char *number);
#endif // VALIDATION_H