package com.dtp.documentManagement.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateUserInfoRequest {
    private String firstName;
    private String lastName;
}
