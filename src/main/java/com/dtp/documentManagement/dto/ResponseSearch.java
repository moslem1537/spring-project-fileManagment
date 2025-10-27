package com.dtp.documentManagement.dto;

import com.dtp.documentManagement.entities.Document;
import com.dtp.documentManagement.entities.Folder;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ResponseSearch {
    private int status;
    private String message;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<Folder> FolderList;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<Document> DocumentList;

    public ResponseSearch(int status, String message, List<Folder> folderList, List<Document> documentList) {
        this.status = status;
        this.message = message;
        FolderList = folderList;
        DocumentList = documentList;
    }
    public ResponseSearch(int status, String message) {
        this.status = status;
        this.message = message;
    }
}