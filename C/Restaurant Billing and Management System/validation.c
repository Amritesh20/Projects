#include <stdio.h>
#include <string.h>
#include <ctype.h>
#include <stdlib.h>
#include <stdbool.h>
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
int validateName(const char *name){
    bool valid = false;
    if (name == NULL || strlen(name) < 4) {
        return false;
    }
    for (int i = 0; name[i] != '\0'; i++) {
        unsigned char ch = (unsigned char)name[i];
        if (isalpha(ch)) {
            valid = true;
        } else if (ch != ' ' && ch != '.' && ch != '-' && ch != '\'') {
            return false;
        }
    }
    return valid;
}
int validateLastName(const char *name){
    bool valid = false;
    if (name == NULL || strlen(name) < 2) {
        return false;
    }
    for (int i = 0; name[i] != '\0'; i++) {
        unsigned char ch = (unsigned char)name[i];
        if (isalpha(ch)) {
            valid = true;
        } else if (ch != '.' && ch != '-' && ch != '\'') {
            return false;
        }
    }
    return valid;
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
int validateage(const char *age) {
    int len = (int)strlen(age);
    if (len < 2 || len > 3) {
        return 0;
    }

    for (int i = 0; i < len; i++) {
        if (!isdigit((unsigned char)age[i])) {
            return 0;
        }
    }

    int ageValue = atoi(age);
    if (ageValue < 18) {
        return 0;
    }

    return 1;
}
int validatePrice(const char *price) {
    int len = (int)strlen(price);
    if (len == 0) {
        return 0;
    }

    int decimalPoint = 0;
    for (int i = 0; i < len; i++) {
        if (price[i] == '.') {
            decimalPoint++;
            if (decimalPoint > 1) {
                return 0;
            }
        } else if (!isdigit((unsigned char)price[i])) {
            return 0;
        }
    }

    return 1;
}
int validateNumber(const char *number){
    int len = (int)strlen(number);

    if (len == 0 || len > 3) {
        return 0;
    }
    for (int i = 0; i < len; i++) {
        if (!isdigit((unsigned char)number[i])) {
            return 0;
        }
    }
    if (atoi(number) < 0) {
        return 0;
    }

    return 1;
}