#include <stdio.h>
#include <stdbool.h>
#include <string.h>
#include <stdlib.h>
#include "validation.h"
#include "server.h"
#include "product.h"
#include "admin.h"
#include "billing.h"
#define Pass "gg1243"
//#include "unit_test.h"
//login/logout/exit
//if server check if active go billing
//if verver ==1 and pass go admin
void check_admin(){
    char pass[40];
    printf("Enter Password : ");                
    readLine(pass,sizeof(pass));
    if(strcmp(pass, Pass) == 0){
        admin();
    }
    else{
        printf("Wrong Password");
        return;
    }
    return;
}
void check_server(int server_id){
    Server server = getServerInfo(server_id);

    if(server.serverID == 0){
        printf("Server not found\n");
        return;
    }

    if(!server.isActive){
        printf("Server is INACTIVE\n");
        return;
    }

    billing(server_id);
}
int main(){
    int i,id;
    while (1)
    {
        char input[4],s_id[4];
        printf("1. Log IN:\n");
        printf("2. Exit\n");
        while(1){
            printf("Enter Choice: ");
            readLine(input, sizeof(input));
            if (!validateNumber(input)) {
                printf("Invalid input. Please enter 1 or 2.\n");
                continue;
            }
            break;
        }
        i = atoi(input);
        switch (i)
        {
        case 1:
            while(1){
                printf("Enter ID");                
                readLine(s_id,sizeof(s_id));
                if (!validateNumber(s_id)) {
                printf("Invalid input. Please enter 1 or 2.\n");
                continue;
                }
                break;
            }
            id=atoi(s_id);            
            if(id == 1){
                check_admin();
            }
            else
            {
                check_server(id);
            }
            break;

        case 2:
            printf("BYE");
            return 0;
        default:
            printf("Invalid input. Please enter 1 or 2.\n");
            break;
        }
    }
    

}