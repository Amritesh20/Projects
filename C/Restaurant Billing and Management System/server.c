#include<stdio.h>
#include<string.h>
#include<stdlib.h>
#include "server.h"
#include "validation.h"

int generateServerID(void) {
    FILE *fp = fopen(SERVER_FILE, "rb");
    struct server server;
    int maxServerID = 0;

    if (fp == NULL) {
        return maxServerID + 1;
    }

    while (fread(&server, sizeof(struct server), 1, fp) == 1) {
        if (server.serverID > maxServerID) {
            maxServerID = server.serverID;
        }
    }
    fclose(fp);
    return maxServerID + 1;
}

int addServer()
{
    Server newserver;
    FILE *fp;
    fp = fopen(SERVER_FILE, "ab");

    if (fp == NULL) {
        printf("Error opening file for writing.\n");
        return -1;
    }
    memset(&newserver, 0, sizeof(Server));
    newserver.serverID = generateServerID();
    newserver.isActive = true;
    printf("\n========== CREATE SERVER ==========\n");
    while (1) {
        printf("Enter server first name: ");
        readLine(newserver.serverFirstName, sizeof(newserver.serverFirstName));
        if (validateName(newserver.serverFirstName)) {
            break;
        }
        printf("Invalid name. Use letters, spaces, apostrophe, hyphen or period only.\n");
    }
    while (1) {
        printf("Enter server last name: ");
        readLine(newserver.serverLastName, sizeof(newserver.serverLastName));
        if (validateLastName(newserver.serverLastName)) {
            break;
        }
        printf("Invalid name. Use letters, spaces, apostrophe, hyphen or period only.\n");
    }
    char ageInput[10];
    while(1) {
        printf("Enter server age: ");
        readLine(ageInput, sizeof(ageInput));
        if (validateage(ageInput)) {
            newserver.serverAge = atoi(ageInput);
            break;
        }
        printf("Invalid age. Please enter an Proper Legal age (greater than 18).\n");
    }
    char phoneNumber[15];
    while (1) {
        printf("Enter phone number: ");
        readLine(phoneNumber, sizeof(phoneNumber));
        if (validatePhone(phoneNumber)) {
            newserver.phoneNumber = atoi(phoneNumber);
            break;
        }
        printf("Invalid phone.\n");
    }

    if(fwrite(&newserver,sizeof(Server),1,fp) != 1) {
        printf("Error writing to file.\n");
        fclose(fp);
        return -1;
    }
    else {
        printf("\nServer added successfully.\n");
        printf("Server ID      : %d\n", newserver.serverID);
        printf("Server Name    : %s %s\n", newserver.serverFirstName, newserver.serverLastName);
        printf("Server Age     : %d\n", newserver.serverAge);
        printf("Phone Number   : %d\n", newserver.phoneNumber);
        printf("Status         : %s\n", newserver.isActive ? "ACTIVE" : "INACTIVE");
    }

    fclose(fp);
    return 0;
} 

Server getServerInfo(int id){
    FILE *fp = fopen(SERVER_FILE, "rb");
    Server server;
    memset(&server, 0, sizeof(Server));
    if (fp == NULL) {
        printf("Error opening file for reading.\n");
        return server;
    }
    while (fread(&server, sizeof(Server), 1, fp) == 1) {
        if (server.serverID == id) {
            fclose(fp);
            return server;
        }
    }
    fclose(fp);
    return server;
}

int authenticateServer(int serverID, int phoneNumber) {
    FILE *fp = fopen(SERVER_FILE, "rb");
    Server server;

    if (fp == NULL) {
        return 0;
    }
    while (fread(&server, sizeof(Server), 1, fp) == 1) {
        if (server.serverID == serverID && server.phoneNumber == phoneNumber) {
            if (server.isActive) {
                return 1; // Authentication successful
            }
            fclose(fp);
            return 0; // Server is inactive
        }
    }

    fclose(fp);
    return 0;
}   

int updateServerInfo(int id){ 
    FILE *fp = fopen(SERVER_FILE, "rb+"); 
    Server server; 
    int found = 0; 
 
    if (fp == NULL) { 
        printf("Error opening file for reading and writing.\n"); 
        return -1; 
    } 
 
    while (fread(&server, sizeof(Server), 1, fp) == 1) { 
        if (server.serverID == id) { 
            found = 1; 
            break; 
        } 
    } 
 
    if (!found) { 
        printf("Server with ID %d not found.\n", id); 
        fclose(fp); 
        return -1; 
    } 
 
    printf("\n========== UPDATE SERVER INFO ==========\n"); 
    printf("Current First Name: %s\n", server.serverFirstName); 
    printf("Current Last Name : %s\n", server.serverLastName); 
    printf("Current Age       : %d\n", server.serverAge); 
    printf("Current Phone     : %d\n", server.phoneNumber); 
    printf("Current Status    : %s\n", 
           server.isActive ? "ACTIVE" : "INACTIVE"); 
 
    while (1) { 
        printf("Enter new first name (or press Enter to keep current): "); 
        char input[50]; 
        readLine(input, sizeof(input)); 
 
        if (strlen(input) == 0) { 
            break; 
        } 
 
        if (validateName(input)) { 
            strcpy(server.serverFirstName, input); 
            break; 
        } 
 
        printf("Invalid name. Use letters, spaces, apostrophe, hyphen or period only.\n"); 
    } 
 
    while (1) { 
        printf("Enter new last name (or press Enter to keep current): "); 
        char input[50]; 
        readLine(input, sizeof(input)); 
 
        if (strlen(input) == 0) { 
            break; 
        } 
 
        if (validateLastName(input)) { 
            strcpy(server.serverLastName, input); 
            break; 
        } 
 
        printf("Invalid name. Use letters, spaces, apostrophe, hyphen or period only.\n"); 
    } 
 
    while (1) { 
        printf("Enter new age (or press Enter to keep current): "); 
        char input[10]; 
        readLine(input, sizeof(input)); 
 
        if (strlen(input) == 0) { 
            break; 
        } 
 
        if (validateage(input)) { 
            server.serverAge = atoi(input); 
            break; 
        } 
 
        printf("Invalid age. Please enter a valid age.\n"); 
    } 
 
    while (1) { 
        printf("Enter new phone number (or press Enter to keep current): "); 
        char input[15]; 
        readLine(input, sizeof(input)); 
 
        if (strlen(input) == 0) { 
            break; 
        } 
 
        if (validatePhone(input)) { 
            server.phoneNumber = atoi(input); 
            break; 
        } 
 
        printf("Invalid phone number.\n"); 
    } 

    // Update ACTIVE / INACTIVE status
    while (1) {
        char input[10];

        printf("Enter new status (1 = ACTIVE, 0 = INACTIVE, "
               "or press Enter to keep current): ");

        readLine(input, sizeof(input));

        if (strlen(input) == 0) {
            break;
        }

        if (strcmp(input, "1") == 0) {
            server.isActive = true;
            break;
        }

        if (strcmp(input, "0") == 0) {
            server.isActive = false;
            break;
        }

        printf("Invalid input. Enter 1 for ACTIVE or 0 for INACTIVE.\n");
    }
 
    fseek(fp, -(long)sizeof(Server), SEEK_CUR); 

    if (fwrite(&server, sizeof(Server), 1, fp) != 1) {
        printf("Error updating server information.\n");
        fclose(fp);
        return -1;
    }

    printf("\nServer with ID %d updated successfully.\n", server.serverID);

    fclose(fp); 
    return 0; 
}
void displayallserverinfo() {
    Server server;
    FILE *fp = fopen(SERVER_FILE, "rb");
    if (fp == NULL) {
        printf("Error opening file for reading.\n");
        return;
    }
    printf("\n========== ALL SERVER INFO ==========\n");
    while (fread(&server, sizeof(Server), 1, fp) == 1) {
        printf("\nServer ID      : %d\n", server.serverID);
        printf("Server Name    : %s %s\n", server.serverFirstName, server.serverLastName);
        printf("Server Age     : %d\n", server.serverAge);
        printf("Phone Number   : %d\n", server.phoneNumber);
        printf("Status         : %s\n", server.isActive ? "ACTIVE" : "INACTIVE");
    }
    fclose(fp);
}