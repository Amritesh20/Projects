#include <stdbool.h>
#ifndef SERVER_H
#define SERVER_H    
#define SERVER_FILE "servers.dat"
typedef struct server
{
    int serverID;
    char serverFirstName[50];
    char serverLastName[50];
    int serverAge;
    int phoneNumber;
    bool isActive;
} Server;

int addServer();
Server getServerInfo(int id);
int authenticateServer(int serverID, int phoneNumber);
int updateServerInfo(int id);
void displayallserverinfo();

#endif // SERVER_H