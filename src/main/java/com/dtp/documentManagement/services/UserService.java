package com.dtp.documentManagement.services;

import io.jsonwebtoken.ExpiredJwtException;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.dtp.documentManagement.configurations.JwtUtils;
import com.dtp.documentManagement.configurations.PasswordEncoderr;
import com.dtp.documentManagement.configurations.UserDetailsServiceImpl;
import com.dtp.documentManagement.dto.*;
import com.dtp.documentManagement.entities.*;
import com.dtp.documentManagement.repositories.ProjectRepository;
import com.dtp.documentManagement.repositories.TokenRepository;
import com.dtp.documentManagement.repositories.UserRepository;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

@Service
@AllArgsConstructor
public class UserService implements IUserService {

    private final String clientUrl = "http://localhost:4300";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TokenRepository tokenRepository;

    @Autowired
    private EmailService emailService;
    @Autowired
    private AuthenticationManager authenticationManager;
    PasswordEncoderr passwordEncoderr;
    private final JwtUtils jwtUtils;
    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectService projectService;

    private static final int SIZE = 5;


    @Override
    public List<User> retrieveAllUsers() {
        return (List<User>) userRepository.findAll();
    }

    @Override
    public List<User> retrieveAllAdminsAndUserApis() {
        List<User> users = retrieveAllUsers();
        List<User> adminsAndUserApis = new ArrayList<>();
        for (User user : users) {
            if (user.getRole().toString().equals("Admin") || user.getRole().toString().equals("UserApi")) {
                adminsAndUserApis.add(user);
            }
        }
        return adminsAndUserApis;
    }

    @Override
    public List<User> retrieveAllAdmins() {
        List<User> users = retrieveAllUsers();
        List<User> admins = new ArrayList<>();
        for (User user : users) {
            if (user.getRole().toString().equals("Admin")) {
                admins.add(user);
            }
        }
        return admins;
    }

    @Override
    public Page<User> retrieveAdmins(int page) {

        return userRepository.findAllAdmins(PageRequest.of(page, SIZE));
    }

    @Override
    public List<User> retrieveAllSuperAdmins() {
        List<User> users = retrieveAllUsers();
        List<User> SuperAdmins = new ArrayList<>();
        for (User user : users) {
            if (user.getRole().toString().equals("SuperAdmin")) {
                SuperAdmins.add(user);
            }
        }
        return SuperAdmins;
    }

    @Override
    public List<User> retrieveAllUserApis() {
        List<User> users = retrieveAllUsers();
        List<User> UserApis = new ArrayList<>();
        for (User user : users) {
            if (user.getRole().toString().equals("UserApi")) {
                UserApis.add(user);
            }
        }
        return UserApis;
    }

    @Override
    public Response addAdmin(RegistrationRequest request) {
        User userExists = userRepository.findByEmail(request.getEmail());
        if (userExists != null) {
            return new Response(404, "User already exists !");
        } else {
            Admin user = new Admin(request.getFirstName(),
                    request.getLastName(),
                    request.getEmail(),
                    request.getEmail(),
                    request.getPassword(),
                    Role.Admin);
            user.setPassword(passwordEncoderr.bCryptPasswordEncoder().encode(user.getPassword()));

            User u = userRepository.save(user);
            final UserDetails userDetails = userDetailsService
                    .loadUserByUsername(u.getEmail());
            Token token = new Token(jwtUtils.generateToken(userDetails));
            tokenRepository.save(token);
            u.setToken(token);
            User newUser = userRepository.save(u);

            final String subject = "Email Confirmation";
            String url = clientUrl + "/confirmEmail/" + token.getToken();
            String body =
                    "<div><h3>Dear  " + user.getFirstName() + " " + user.getLastName() + " </h3>" +
                            "<br>" +
                            "<h4>Thank you for registering on our website. In order to complete the creation of your account, it is necessary to confirm your email address.</h4>" +
                            "<h4>please <a href='" + url + "'>click here</a>.</h4>" +
                            "<h4>If you need help, please contact the website administrator.</h4>" +
                            "<br>" +
                            "<h4>Admin</h4></div>";
            Mail mail = new Mail(newUser.getEmail(), subject, body);
            try {
                emailService.sendMail(mail);
                return new Response(200, "Confirm mail sent");
            } catch (Exception exception) {
                return new Response(404, "Mail invalid");
            }
        }
    }

    @Override
    public Response addSuperAdmin(RegistrationRequest request) {
        User userExists = userRepository.findByEmail(request.getEmail());
        if (userExists != null) {
            return new Response(404, "User already exists !");
        } else {
            SuperAdmin user = new SuperAdmin(request.getFirstName(),
                    request.getLastName(),
                    request.getEmail(),
                    request.getEmail(),
                    request.getPassword(),
                    Role.SuperAdmin);
            user.setPassword(passwordEncoderr.bCryptPasswordEncoder().encode(user.getPassword()));
            user.setEnabled(true);

            User u = userRepository.save(user);
            final UserDetails userDetails = userDetailsService
                    .loadUserByUsername(u.getEmail());
            Token token = new Token(jwtUtils.generateToken(userDetails));
            tokenRepository.save(token);
            u.setToken(token);
            User newUser = userRepository.save(u);
            return new Response(200, "The user " + request.getFirstName() + " " + request.getLastName() + " is Registered ", newUser);

        }
    }


    @Override
    public Response confirmMail(String token) {
        Token validToken = tokenRepository.findByToken(token).orElse(null);
        ;
        if (validToken != null) {
            User user = validToken.getUser();
            user.setEnabled(true);
            userRepository.save(user);
            return new Response(200, "The user " + user.getFirstName() + " " + user.getLastName() + " is Completely Registered ");
        } else {
            return new Response(404, "Invalid Account");
        }
    }

    @Override
    public Response deleteUser(String email) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            userRepository.deleteById(user.getUserId());
            return new Response(200, "User deleted Successfully");
        }
        return new Response(404, "User not exist");
    }

    @Override
    public User retrieveUserConnected(String token) {
        return userRepository.findByEmail(jwtUtils.extractUsername(token));
    }

    @Override
    public User retrieveUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }


    @Override
    public Response updateUser(UpdateUserInfoRequest request, String email) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            userRepository.save(user);
            return new Response(200, "User updated Successfully");
        }
        return new Response(404, "User not exist");
    }

    @Override
    public Response editUser(UpdateUserRequest request, String email) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            if (!Objects.equals(email, request.getEmail())) {
                user.setEmail(request.getEmail());
                User u = userRepository.save(user);
                final UserDetails userDetails = userDetailsService
                        .loadUserByUsername(u.getEmail());
                Token token = new Token(jwtUtils.generateToken(userDetails));
                tokenRepository.save(token);
                u.setToken(token);
                User newUser = userRepository.save(u);

                final String subject = "Email Confirmation";
                String url = clientUrl + "/confirmEmail/" + token.getToken();
                String body =
                        "<div><h3>Dear  " + user.getFirstName() + " " + user.getLastName() + " </h3>" +
                                "<br>" +
                                "<h4>Thank you for registering on our website. In order to complete the creation of your account, it is necessary to confirm your email address.</h4>" +
                                "<h4>please <a href='" + url + "'>click here</a>.</h4>" +
                                "<h4>If you need help, please contact the website administrator.</h4>" +
                                "<br>" +
                                "<h4>Admin</h4></div>";
                Mail mail = new Mail(newUser.getEmail(), subject, body);
                try {
                    emailService.sendMail(mail);
                    return new Response(200, "User updated Successfully And confirm mail sent");
                } catch (Exception exception) {
                    return new Response(404, "Mail invalid");
                }
            } else {
                userRepository.save(user);
                return new Response(200, "User updated Successfully");
            }

        }
        return new Response(404, "User not exist");
    }

    @Override
    public Response disableUser(String email) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            user.setEnabled(false);
            userRepository.save(user);
            return new Response(200, "User disabled Successfully");
        }
        return new Response(404, "User not exist");
    }

    @Override
    public Response enableUser(String email) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            user.setEnabled(true);
            userRepository.save(user);
            return new Response(200, "User enabled Successfully");
        }
        return new Response(404, "User not exist");
    }


    @Override
    public AuthResponse authenticate(String email, String password) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
            final UserDetails userDetails = userDetailsService
                    .loadUserByUsername(email);
            User user = userRepository.findByEmail(email);
            if (user != null && user.getRole() == Role.Admin) {
                Admin admin = (Admin) userRepository.findByEmail(email);
                if (admin.getProject() == null) {
                    return new AuthResponse(404, "Admin doesn't have a project.");
                }
            }

            final String token = jwtUtils.generateToken(userDetails);
            return new AuthResponse(200, token, "The user is connected successfully");
        } catch (BadCredentialsException e) {
            return new AuthResponse(404, "Invalid email or password");
        } catch (DisabledException d) {
            return new AuthResponse(404, "Account disabled ! check you email to enabled it.");
        }
    }

    @Override
    public Response ChangePassword(ChangePasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user != null) {
            String CurrentPasswordHash = user.getPassword();
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            if (encoder.matches(request.getCurrentPassword(), CurrentPasswordHash)) {
                if (request.getNewPassword().matches(request.getConfirmNewPassword()) && !encoder.matches(request.getNewPassword(), CurrentPasswordHash)) {
                    user.setPassword(passwordEncoderr.bCryptPasswordEncoder().encode(request.getNewPassword()));
                    userRepository.save(user);
                    return new Response(200, "Password Changed");
                } else {
                    return new Response(404, "NewPassword and confirmNewPassword are not equal or Invalid new Password");
                }
            } else
                return new Response(404, "Wrong password");
        } else
            return new Response(404, "User not exist");
    }

    @Override
    public Response forgetPassword(String email) throws MessagingException {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            final UserDetails userDetails = userDetailsService
                    .loadUserByUsername(email);
            String token = jwtUtils.generateTokenForResetPassword(userDetails);
            user.getToken().setToken(token);
            userRepository.save(user);
            final String subject = "Reset Password";
            String url = clientUrl + "/resetPassword/" + email + "/" + token;
            String body =
                    "<div><h3>Hello " + user.getFirstName() + " " + user.getLastName() + " </h3>" +
                            "<br>" +
                            "<h4>A password reset request has been requested for your user account  " + user.getEmail() + " </h4>" +
                            "<h4>To confirm this request and set a new password, please <a href='" + url + "'>click here</a>.</h4>" +
                            "<h4>If you need help, please contact the website administrator.</h4>" +
                            "<br>" +
                            "<h4>Admin</h4></div>";
            Mail mail = new Mail(email, subject, body);
            try {
                emailService.sendMail(mail);
                return new Response(200, "Reset mail sent");
            } catch (Exception exception) {
                return new Response(404, "Mail invalid");
            }

        } else {
            return new Response(404, "User Not exist");
        }
    }

    @Override
    public Response resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user != null) {
            try {
                if (user.getToken().getToken().equals(request.getToken()) && !jwtUtils.isTokenExpired(request.getToken())) {
                    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                    if (request.getNewPassword().matches(request.getConfirmNewPassword()) && !encoder.matches(request.getNewPassword(), user.getPassword())) {
                        user.setPassword(passwordEncoderr.bCryptPasswordEncoder().encode(request.getNewPassword()));
                        userRepository.save(user);
                        return new Response(200, "Password Changed");
                    } else {
                        return new Response(404, "NewPassword and confirmNewPassword are not equal & invalid password");
                    }
                } else {
                    return new Response(404, "Token invalid");
                }
            } catch (ExpiredJwtException e) {
                return new Response(404, "Token invalid");
            }

        } else {
            return new Response(404, "User Not exist");
        }
    }

    @Override
    public Response addUserApi(HttpServletRequest httpServletRequest, RegistrationUserApiRequest request) {
        User userExists = userRepository.findByEmail(request.getUserName());
        if (userExists != null) {
            return new Response(404, "User already exists !");
        } else {
            UUID randomPassword = UUID.randomUUID();
            if (request.getReadAuthorization() && request.getWriteAuthorization() && request.getFilterAuthorization()) {
                UserApiRWF user = new UserApiRWF(
                        request.getUserName(),
                        request.getUserName(),
                        randomPassword.toString(),
                        Role.UserApiRWF);
                user.setPassword(passwordEncoderr.bCryptPasswordEncoder().encode(user.getPassword()));
                UserApiRWF u = userRepository.save(user);
                final UserDetails userDetails = userDetailsService
                        .loadUserByUsername(u.getUserName());
                Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, "UserApiRWF"));
                u.setAccessToken(token.getToken());
                u.setEnabled(true);
                u.setProjectId(projectService.retrieveProjectIdByAdmin(httpServletRequest));
                userRepository.save(u);
                Date date = jwtUtils.extractExpiration(token.getToken());
                regenerateToken(date, u, 28800000);
                //regenerateToken(date,u,10000);
                return new Response(200, "userApi created Successfully", user);
            }
            if (request.getReadAuthorization() && request.getWriteAuthorization() && !request.getFilterAuthorization()) {
                UserApiRW user = new UserApiRW(
                        request.getUserName(),
                        request.getUserName(),
                        randomPassword.toString(),
                        Role.UserApiRW);
                user.setPassword(passwordEncoderr.bCryptPasswordEncoder().encode(user.getPassword()));
                UserApiRW u = userRepository.save(user);
                final UserDetails userDetails = userDetailsService
                        .loadUserByUsername(u.getEmail());
                Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, "UserApiRW"));
                u.setAccessToken(token.getToken());
                u.setEnabled(true);
                u.setProjectId(projectService.retrieveProjectIdByAdmin(httpServletRequest));
                userRepository.save(u);
                Date date = jwtUtils.extractExpiration(token.getToken());
                regenerateToken(date, u, 28800000);
                //regenerateToken(date,u,10000);
                return new Response(200, "userApi created Successfully", user);
            }
            if (request.getReadAuthorization() && !request.getWriteAuthorization() && !request.getFilterAuthorization()) {
                UserApiR user = new UserApiR(request.getUserName(),
                        request.getUserName(),
                        randomPassword.toString(),
                        Role.UserApiR);
                user.setPassword(passwordEncoderr.bCryptPasswordEncoder().encode(user.getPassword()));
                UserApiR u = userRepository.save(user);
                final UserDetails userDetails = userDetailsService
                        .loadUserByUsername(u.getEmail());
                Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, "UserApiR"));
                u.setAccessToken(token.getToken());
                u.setEnabled(true);
                u.setProjectId(projectService.retrieveProjectIdByAdmin(httpServletRequest));
                userRepository.save(u);
                Date date = jwtUtils.extractExpiration(token.getToken());
                regenerateToken(date, u, 28800000);
                //regenerateToken(date,u,10000);
                return new Response(200, "userApi created Successfully", user);
            }
            if (request.getReadAuthorization() && !request.getWriteAuthorization() && request.getFilterAuthorization()) {
                UserApiRF user = new UserApiRF(request.getUserName(),
                        request.getUserName(),
                        randomPassword.toString(),
                        Role.UserApiRF);
                user.setPassword(passwordEncoderr.bCryptPasswordEncoder().encode(user.getPassword()));
                UserApiRF u = userRepository.save(user);
                final UserDetails userDetails = userDetailsService
                        .loadUserByUsername(u.getEmail());
                Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, "UserApiRF"));
                u.setAccessToken(token.getToken());
                u.setEnabled(true);
                u.setProjectId(projectService.retrieveProjectIdByAdmin(httpServletRequest));
                userRepository.save(u);
                Date date = jwtUtils.extractExpiration(token.getToken());
                regenerateToken(date, u, 28800000);
                //regenerateToken(date,u,10000);
                return new Response(200, "userApi created Successfully", user);
            }
            if (!request.getReadAuthorization() && request.getWriteAuthorization() && !request.getFilterAuthorization()) {
                UserApiW user = new UserApiW(request.getUserName(),
                        request.getUserName(),
                        randomPassword.toString(),
                        Role.UserApiW);
                user.setPassword(passwordEncoderr.bCryptPasswordEncoder().encode(user.getPassword()));
                UserApiW u = userRepository.save(user);
                final UserDetails userDetails = userDetailsService
                        .loadUserByUsername(u.getEmail());
                Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, "UserApiW"));
                u.setAccessToken(token.getToken());
                u.setEnabled(true);
                u.setProjectId(projectService.retrieveProjectIdByAdmin(httpServletRequest));
                userRepository.save(u);
                Date date = jwtUtils.extractExpiration(token.getToken());
                regenerateToken(date, u, 28800000);
                //regenerateToken(date,u,10000);
                return new Response(200, "userApi created Successfully", user);
            }
            return new Response(400, "something went wrong, please check all transmitted data");

        }
    }

    /*  @Scheduled(fixedRate = 300000000)
    public void regenerateToken() {
        System.out.println("*******************************************jibha*********************************************************");
        List<User> users = (List<User>) userRepository.findAll();
        for (User user : users) {
            if (user.getRole().equals(Role.UserApiRWF)) {
                UserApiRWF userApiRWF = (UserApiRWF) user;
                if (userApiRWF.getAccessToken() != null) {
                    final UserDetails userDetails = userDetailsService
                            .loadUserByUsername(userApiRWF.getUserName());
                    Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, userApiRWF.getRole().toString()));
                    userApiRWF.setAccessToken(token.getToken());
                    userRepository.save(userApiRWF);
                }
            }
            if (user.getRole().equals(Role.UserApiRW)) {
                UserApiRW userApiRW = (UserApiRW) user;
                if (userApiRW.getAccessToken() != null) {
                    final UserDetails userDetails = userDetailsService
                            .loadUserByUsername(userApiRW.getUserName());
                    Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, userApiRW.getRole().toString()));
                    userApiRW.setAccessToken(token.getToken());
                    userRepository.save(userApiRW);
                }
            }
            if (user.getRole().equals(Role.UserApiR)) {
                UserApiR userApiR = (UserApiR) user;
                if (userApiR.getAccessToken() != null) {
                    final UserDetails userDetails = userDetailsService
                            .loadUserByUsername(userApiR.getUserName());
                    Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, userApiR.getRole().toString()));
                    userApiR.setAccessToken(token.getToken());
                    userRepository.save(userApiR);
                }
            }
            if (user.getRole().equals(Role.UserApiRF)) {
                UserApiRF userApiRF = (UserApiRF) user;
                if (userApiRF.getAccessToken() != null) {
                    final UserDetails userDetails = userDetailsService
                            .loadUserByUsername(userApiRF.getUserName());
                    Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, userApiRF.getRole().toString()));
                    userApiRF.setAccessToken(token.getToken());
                    userRepository.save(userApiRF);
                }
            }
            if (user.getRole().equals(Role.UserApiW)) {
                UserApiW userApiW = (UserApiW) user;
                if (userApiW.getAccessToken() != null) {
                    final UserDetails userDetails = userDetailsService
                            .loadUserByUsername(userApiW.getUserName());
                    Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, userApiW.getRole().toString()));
                    userApiW.setAccessToken(token.getToken());
                    userRepository.save(userApiW);
                }
            }
        }

        System.out.println("*******************************************jibha*********************************************************");
    }*/


    public void regenerateToken(Date date, User user, long period) {
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (user.getRole().equals(Role.UserApiRWF)) {
                    UserApiRWF userApiRWF = (UserApiRWF) user;
                    if (userApiRWF.getAccessToken() != null) {
                        final UserDetails userDetails = userDetailsService
                                .loadUserByUsername(userApiRWF.getUserName());
                        Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, userApiRWF.getRole().toString()));
                        userApiRWF.setAccessToken(token.getToken());
                        userRepository.save(userApiRWF);
                    }
                }
                if (user.getRole().equals(Role.UserApiRW)) {
                    UserApiRW userApiRW = (UserApiRW) user;
                    if (userApiRW.getAccessToken() != null) {
                        final UserDetails userDetails = userDetailsService
                                .loadUserByUsername(userApiRW.getUserName());
                        Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, userApiRW.getRole().toString()));
                        userApiRW.setAccessToken(token.getToken());
                        userRepository.save(userApiRW);
                    }
                }
                if (user.getRole().equals(Role.UserApiR)) {
                    UserApiR userApiR = (UserApiR) user;
                    if (userApiR.getAccessToken() != null) {
                        final UserDetails userDetails = userDetailsService
                                .loadUserByUsername(userApiR.getUserName());
                        Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, userApiR.getRole().toString()));
                        userApiR.setAccessToken(token.getToken());
                        userRepository.save(userApiR);
                    }
                }
                if (user.getRole().equals(Role.UserApiRF)) {
                    UserApiRF userApiRF = (UserApiRF) user;
                    if (userApiRF.getAccessToken() != null) {
                        final UserDetails userDetails = userDetailsService
                                .loadUserByUsername(userApiRF.getUserName());
                        Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, userApiRF.getRole().toString()));
                        userApiRF.setAccessToken(token.getToken());
                        userRepository.save(userApiRF);
                    }
                }
                if (user.getRole().equals(Role.UserApiW)) {
                    UserApiW userApiW = (UserApiW) user;
                    if (userApiW.getAccessToken() != null) {
                        final UserDetails userDetails = userDetailsService
                                .loadUserByUsername(userApiW.getUserName());
                        Token token = new Token(jwtUtils.generateTokenForUserApi(userDetails, userApiW.getRole().toString()));
                        userApiW.setAccessToken(token.getToken());
                        userRepository.save(userApiW);
                    }
                }
            }
        }, date, period);

    }


    /*@Override
    public Response assignAdminToProject(long projectId, long userId){
        Admin admin =(Admin) userRepository.findById(userId).orElse(null);
        if(admin != null){
            if(admin.getProject() !=null){
                return new Response(400,"Admin already have a project !");
            }else{
               Project project= projectRepository.findById(projectId).orElse(null);
                if(project !=null){
                    if(project.getAdmin() != null){
                        return new Response(400,"Project already have an admin !");
                    }
                    admin.setProject(project);
                    userRepository.save(admin);
                    return new Response(200,"Administrator successfully assigned to the project.");
                }else {
                    return new Response(400,"Please select a project !");
                }
            }
        }else {
            return new Response(400,"Please select an admin !");
        }

    }*/

    @Override
    public Response assignAdminToProject(long projectId, long userId) {
        Admin admin = (Admin) userRepository.findById(userId).orElse(null);
        if (admin != null) {
            if (admin.getProject() != null) {
                return new Response(400, "Admin already have a project !");
            } else {
                Project project = projectRepository.findById(projectId).orElse(null);
                if (project != null) {
                    if (project.getAdmin() != null) {
                        return new Response(400, "Project already have an admin !");
                    }
                    admin.setProject(project);
                    userRepository.save(admin);
                    return new Response(200, "Administrator successfully assigned to the project.");
                } else {
                    return new Response(400, "Please select a project !");
                }
            }
        } else {
            return new Response(400, "Please select an admin !");
        }

    }



    /*@Override
    public Response retrieveAllUserApiByProject(HttpServletRequest httpServletRequest){
            List<User> users = (List<User>) userRepository.findAll();
            List<UserApiR> userApis = new ArrayList<>();
            List<User> userApisByProject = new ArrayList<>();
            for(User user : users){
                if(user.getRole() != Role.Admin && user.getRole() != Role.SuperAdmin )
                    userApis.add((UserApiR) user);
            }
            for(UserApiR userApiR : userApis){
                if(userApiR.getProjectId() == projectService.retrieveAdmin(httpServletRequest)){
                    userApisByProject.add(userApiR);
                }
            }
            return new Response(200,"user api retrieved by project",userApisByProject);
    }*/
    /*@Autowired
    public Response retrieveAllUserApiByProject(HttpServletRequest httpServletRequest) {
        long projectId = projectService.retrieveProjectIdByAdmin(httpServletRequest);
        List<User> users = (List<User>) userRepository.findAll();
        List<User> userApisByProject = new ArrayList<>();

        for (User user : users) {
            if (isUserApiWithMatchingRoleAndProject(user, projectId)) {
                userApisByProject.add(user);
            }
        }

        return new Response(200, "User APIs retrieved by project", userApisByProject);
    }*/

    public Page<User> retrieveAllUserApiByProject(HttpServletRequest httpServletRequest, int page) {
        long projectId = projectService.retrieveProjectIdByAdmin(httpServletRequest);
        List<User> users = (List<User>) userRepository.findAll();
        List<User> userApisByProject = new ArrayList<>();

        for (User user : users) {
            if (isUserApiWithMatchingRoleAndProject(user, projectId)) {
                userApisByProject.add(user);
            }
        }

        int pageSize = 5;
        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, userApisByProject.size());

        return new PageImpl<>(userApisByProject.subList(startIndex, endIndex), PageRequest.of(page, pageSize), userApisByProject.size());

    }

    @Override
    public boolean isUserApiWithMatchingRoleAndProject(User user, long projectId) {
        Role userRole = user.getRole();

        if (userRole == Role.UserApiRWF || userRole == Role.UserApiRW || userRole == Role.UserApiR ||
                userRole == Role.UserApiRF || userRole == Role.UserApiW) {
            long userProjectId = getUserProjectId(user);
            return userProjectId == projectId;
        }
        return false;
    }

    @Override
    public long getUserProjectId(User user) {
        if (user instanceof UserApiRWF) {
            return ((UserApiRWF) user).getProjectId();
        } else if (user instanceof UserApiRW) {
            return ((UserApiRW) user).getProjectId();
        } else if (user instanceof UserApiR) {
            return ((UserApiR) user).getProjectId();
        } else if (user instanceof UserApiRF) {
            return ((UserApiRF) user).getProjectId();
        } else if (user instanceof UserApiW) {
            return ((UserApiW) user).getProjectId();
        }

        return -1;
    }


}
