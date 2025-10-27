package com.dtp.documentManagement.services;

import org.springframework.data.domain.Page;

import com.dtp.documentManagement.dto.*;
import com.dtp.documentManagement.entities.User;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface IUserService {

    List<User> retrieveAllUsers();

    List<User> retrieveAllAdminsAndUserApis();

    List<User> retrieveAllAdmins();
    Page<User> retrieveAdmins(int page);

    List<User> retrieveAllSuperAdmins();

    List<User> retrieveAllUserApis();

    Response addAdmin(RegistrationRequest request);

    Response addSuperAdmin(RegistrationRequest request);

    Response addUserApi(HttpServletRequest httpServletRequest, RegistrationUserApiRequest request);

    Response confirmMail(String token);

    Response deleteUser(String email);

    User retrieveUserConnected(String token);

    User retrieveUserByEmail(String email);

    Response updateUser(UpdateUserInfoRequest request, String email);

    Response editUser(UpdateUserRequest request, String email);
    Response disableUser(String email);

    Response enableUser(String email);

    AuthResponse authenticate(String login, String password);

    Response ChangePassword(ChangePasswordRequest request);

    Response forgetPassword(String email) throws MessagingException;

    Response resetPassword(ResetPasswordRequest request);

    Response assignAdminToProject(long projectId, long userId);

    /*Response retrieveAllUserApiByProject(HttpServletRequest httpServletRequest);*/
    Page<User> retrieveAllUserApiByProject(HttpServletRequest httpServletRequest, int page);

    boolean isUserApiWithMatchingRoleAndProject(User user, long projectId);

    long getUserProjectId(User user);
}
