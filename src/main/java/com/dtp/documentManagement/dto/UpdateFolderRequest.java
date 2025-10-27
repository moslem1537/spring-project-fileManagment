package com.dtp.documentManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateFolderRequest {
    private String name ;
    private String description;
    private String tags;
    private Long parent;
}
