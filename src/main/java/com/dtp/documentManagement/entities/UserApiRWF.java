package com.dtp.documentManagement.entities;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Entity;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class UserApiRWF extends User  {
    private long projectId ;
    private String AccessToken;

    public UserApiRWF(String email, String userName, String password, Role role) {
        super(email, userName, password, role);
    }

}
