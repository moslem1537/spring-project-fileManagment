package com.dtp.documentManagement.dto;

import lombok.*;

@Getter
@EqualsAndHashCode
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ResetPasswordRequest {
    private String email;
    private String token;
    private String newPassword;
    private String confirmNewPassword;



}
