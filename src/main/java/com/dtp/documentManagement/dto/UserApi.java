package com.dtp.documentManagement.dto;

import com.dtp.documentManagement.entities.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserApi {
    private User user;
    private long projectId;

    private String accessToken;

    public UserApi(User user, long projectId) {
        this.user = user;
        this.projectId = projectId;
    }

    public UserApi(User user, String accessToken) {
        this.user = user;
        this.accessToken = accessToken;
    }

    public UserApi(User user) {
        this.user = user;
    }
}
