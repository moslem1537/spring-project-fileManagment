package com.dtp.documentManagement.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Notification implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long notificationId ;
    private String content;
    private Date creationDate;
    private String author;
    @ManyToOne(optional = true)
    private Document document;
    @ManyToOne(optional = true)
    private Folder folder;

    @JsonIgnore
    @OneToMany(mappedBy = "notification")
    private List<UserNotification> userNotifications;

}
