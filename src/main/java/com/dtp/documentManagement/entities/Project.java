package com.dtp.documentManagement.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Project implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long projectId ;
    private String name ;
    private Date creationDate = new Date();
    private Date modificationDate;

    @OneToOne(mappedBy="project",optional = true)
    private Admin admin;

    @OneToMany(cascade = CascadeType.ALL, mappedBy="project")
    private List<Folder> folders;

    @OneToMany(cascade = CascadeType.ALL, mappedBy="project")
    private List<Document> documents;



}
