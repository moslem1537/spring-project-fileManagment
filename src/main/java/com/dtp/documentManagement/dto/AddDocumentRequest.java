package com.dtp.documentManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

import com.dtp.documentManagement.entities.Folder;
import com.dtp.documentManagement.entities.FormatDocument;
import com.dtp.documentManagement.entities.User;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddDocumentRequest {

    private String title;
    private Float size;
    private String description;
    private String tags;
    private String format;
    private String file;
    private Long author;
    private Long folder;
}
