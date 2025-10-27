package com.dtp.documentManagement.entities;

public enum Role {
    SuperAdmin,
    Admin,
    UserApiRWF,//read & write & list with filter
    UserApiRW,//read & write & list without filter
    UserApiR, //read Only without list filter
    UserApiRF, //read Only with list filter
    UserApiW, //write Only


}
