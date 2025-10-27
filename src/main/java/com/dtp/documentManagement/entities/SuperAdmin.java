package com.dtp.documentManagement.entities;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Entity;


@Entity
@Getter
@Setter
@NoArgsConstructor
public class SuperAdmin extends User {


    public SuperAdmin(String firstName, String lastName, String email, String userName, String password, Role role) {
        super(firstName, lastName, email, userName, password, role);
    }
}
