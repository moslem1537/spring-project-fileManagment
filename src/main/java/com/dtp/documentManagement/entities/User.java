package com.dtp.documentManagement.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long userId ;
    private String firstName;
    private String lastName;
    private String email;
    private String userName;
    private String password;
    private Boolean enabled = false ;
    @Enumerated(EnumType.STRING)
    private Role role;
    @JsonIgnore
    @OneToOne
    private Token token;

    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, mappedBy="author")
    private Set<Document> documents;
    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, mappedBy="author")
    private Set<Folder> folders;

    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE)
    private List<UserNotification> userNotifications;


    public User(String firstName, String lastName, String email, String userName, String password, Role role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.userName = userName;
        this.password = password;
        this.role = role;
    }

    public User(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public User(String email, String userName, String password, Role role) {
        this.email = email;
        this.userName = userName;
        this.password = password;
        this.role = role;
    }
}
