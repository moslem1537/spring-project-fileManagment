package com.dtp.documentManagement.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Claim implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long claimId ;
    private Date creationDate;
    private String subject;
    @Lob
    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;
    @Enumerated(EnumType.STRING)
    private StatusClaim status;
    @ManyToOne
    private Admin creator;

}
