package com.dtp.documentManagement.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private int status;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String token;
    private String message;


    public AuthResponse(int status, String message) {
        this.status = status;
        this.message = message;
    }
}
