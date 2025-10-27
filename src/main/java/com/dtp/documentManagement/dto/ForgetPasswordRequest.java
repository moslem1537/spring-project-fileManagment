package com.dtp.documentManagement.dto;

import lombok.*;

@Getter
@EqualsAndHashCode
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ForgetPasswordRequest {
    private String email;
}
