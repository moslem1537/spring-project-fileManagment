package com.dtp.documentManagement.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DocumentWord implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id ;
    private String documentTitle;
    @Lob
    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;
    @ElementCollection
    private List<String> mostFrequentWords;

    @ElementCollection
    private List<String> images;

    @JsonIgnore
    @OneToOne(mappedBy="documentWord")
    private Document document;

    public DocumentWord(String documentTitle, String content, List<String> mostFrequentWords, Document document) {
        this.documentTitle = documentTitle;
        this.content = content;
        this.mostFrequentWords = mostFrequentWords;
        this.document = document;
    }
}
