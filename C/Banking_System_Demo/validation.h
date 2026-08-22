#ifndef VALIDATION_H
#define VALIDATION_H

void clearInputBuffer(void);
void readLine(char *buffer, int size);
int readInt(const char *prompt);
double readDouble(const char *prompt);
int validateName(const char *name);
int validatePhone(const char *phone);
int validateEmail(const char *email);
int validatePin(int pin);
int validateAmount(double amount);

#endif
