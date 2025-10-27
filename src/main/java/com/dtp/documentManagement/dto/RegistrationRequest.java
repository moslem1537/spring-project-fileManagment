package com.dtp.documentManagement.dto;

import lombok.*;

@Getter
@EqualsAndHashCode
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationRequest {
    private  String firstName;
    private  String lastName ;
    private  String email;
    private  String password ;
}
