package com.dtp.documentManagement.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ChangePasswordRequest {
    private String Email;
    private String CurrentPassword;
    private String NewPassword;
    private String ConfirmNewPassword;

}
