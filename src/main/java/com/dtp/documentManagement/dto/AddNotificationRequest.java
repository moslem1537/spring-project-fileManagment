package com.dtp.documentManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddNotificationRequest {
    private String content;
    private Long userId;
    private Long documentId;
    private Long folderId;

}
