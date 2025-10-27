package com.dtp.documentManagement.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Document implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long documentId ;
    private String title;
    private Date creationDate;
    private Date modificationDate;
    private Long size ;
    private String description;
    private String tags;
    @Enumerated(EnumType.STRING)
    private FormatDocument format;
    private int version = 1;
    private String fileName;
    private Boolean archived = false;
    @ManyToOne(optional = true)
    private User author;

    @JsonIgnore
    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Notification> notifications = new ArrayList<>();

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentVersion> versions = new ArrayList<>();
    @JsonIgnore
    @ManyToOne
    private Project project;

    @JsonIgnore
    @ManyToOne
    private Folder folder;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @OneToOne(cascade = CascadeType.ALL)
    private DocumentPPT documentPPT;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @OneToOne(cascade = CascadeType.ALL)
    private DocumentExcel documentExcel;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @OneToOne(cascade = CascadeType.ALL)
    private DocumentTxt documentTxt;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @OneToOne(cascade = CascadeType.ALL)
    private DocumentWord documentWord;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @OneToOne(cascade = CascadeType.ALL)
    private DocumentPDF documentPDF;

    public Document(String title, String description, String tags) {
        this.title = title;
        this.description = description;
        this.tags = tags;
    }
}
