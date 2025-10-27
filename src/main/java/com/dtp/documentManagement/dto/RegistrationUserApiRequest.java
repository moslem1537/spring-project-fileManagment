package com.dtp.documentManagement.dto;

import lombok.*;
@Getter
@EqualsAndHashCode
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationUserApiRequest {
    private String userName;
    //private String password;
    private Boolean readAuthorization;
    private Boolean writeAuthorization;
    private Boolean filterAuthorization;
}
