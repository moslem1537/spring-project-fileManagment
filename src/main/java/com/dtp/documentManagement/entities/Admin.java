package com.dtp.documentManagement.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Admin extends User {
    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, mappedBy="creator")
    private Set<Claim> claims;

    @JsonIgnore
    @OneToOne
    private Project project;

    public Admin(String firstName, String lastName, String email, String userName, String password, Role role) {
        super(firstName, lastName, email, userName, password, role);
    }
}
