#include <stdio.h>
#include <string.h>
#include <ctype.h>
#include <stdlib.h>
#include "validation.h"    

void clearInputBuffer(void) {//reads and discard all input buffer till \n(new line) or EOF
    int c;
    while ((c = getchar()) != '\n' && c != EOF) {
        ;
    }
} 

void readLine(char *buffer, int size) {//eliminating chance of buffer overflow if long inout char can remain in keyboard buffer of stdin
    if (fgets(buffer, size, stdin) != NULL) {
        size_t len = strlen(buffer);
        if (len > 0 && buffer[len - 1] == '\n') {
            buffer[len - 1] = '\0';
        } else {
            clearInputBuffer();
        }
    }
}

int readInt(const char *prompt) {//input validation for int type //const as not to edit prompt
    char buffer[100];
    char *end;
    long value;

    while (1) {
        printf("%s", prompt);
        readLine(buffer, sizeof(buffer));

        if (buffer[0] == '\0') {//check if empty
            printf("Invalid input. Please enter a number.\n");
            continue;
        }
        

        value = strtol(buffer, &end, 10);//convert str to int 
        if (value < 0 || value > 2147483647) { //if negative or too large
            printf("Invalid input. Please enter a valid integer.\n");
            continue;
        }
        if (*end == '\0') { //if all char are int last is \0 else skip
            return (int)value;//long to int
        }

        printf("Invalid input. Please enter an integer.\n");
    }
}

double readDouble(const char *prompt) {//input validation for double type //const as not to edit prompt
    char buffer[100];
    char *end;
    double value;

    while (1) {
        printf("%s", prompt);
        readLine(buffer, sizeof(buffer));

        if (buffer[0] == '\0') {//check if empty
            printf("Invalid input. Please enter a number.\n");
            continue;
        }

        value = strtod(buffer, &end);//convert str to double 
        if (*end == '\0') {//if all char are number last is \0 else skip
            return value;//return
        }

        printf("Invalid input. Please enter a valid amount.\n");
    }
}

int validateName(const char *name) {
    int hasLetter = 0;
    int wordCount = 0;
    int inWord = 0;

    if (name == NULL || strlen(name) < 4) {
        return 0;
    }

    for (int i = 0; name[i] != '\0'; i++) {
        unsigned char ch = (unsigned char)name[i];

        if (isalpha(ch)) {
            hasLetter = 1;

            // Start of a new word
            if (!inWord) {
                wordCount++;
                inWord = 1;
            }
        } 
        else if (ch == ' ') {
            inWord = 0;
        }
        else if (ch == '.' || ch == '-' || ch == '\'') {
            // Allowed symbols
        }
        else {
            // Invalid character
            return 0;
        }
    }

    return hasLetter && wordCount >= 2;
}

int validatePhone(const char *phone) {
    int len = (int)strlen(phone);
    if (len < 10 || len >= 11) {
        return 0;
    }

    for (int i = 0; i < len; i++) {
        if (!isdigit((unsigned char)phone[i])) {
            return 0;
        }
    }

    return 1;
}

int validateEmail(const char *email) {

    if (email == NULL || strlen(email) < 5) {
        return 0;
    }

    const char *at = strchr(email, '@');
    const char *dot = strrchr(email, '.');

    if (at == NULL || dot == NULL) {
        return 0;
    }

    if (at == email || dot < at + 2 || dot[1] == '\0') {
        return 0;
    }

    if (strchr(at + 1, '@') != NULL) {
        return 0;
    }

    return 1;
}

int validatePin(int pin) {
    return pin >= 1000 && pin <= 9999;
}

int validateAmount(double amount) {
    return amount > 0.0;
}
