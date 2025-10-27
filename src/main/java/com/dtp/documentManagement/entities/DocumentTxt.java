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
public class DocumentTxt implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id ;
    private String documentTitle;
    @Lob
    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;
    @ElementCollection
    private List<String> mostFrequentWords;

    @JsonIgnore
    @OneToOne(mappedBy="documentTxt")
    private Document document;

    public DocumentTxt(String content, List<String> mostFrequentWords, Document document) {
        this.content = content;
        this.mostFrequentWords = mostFrequentWords;
        this.document = document;
    }
}
