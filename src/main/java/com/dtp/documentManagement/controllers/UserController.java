package com.dtp.documentManagement.controllers;

import io.jsonwebtoken.ExpiredJwtException;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dtp.documentManagement.configurations.JwtUtils;
import com.dtp.documentManagement.configurations.UserDetailsServiceImpl;
import com.dtp.documentManagement.dto.*;
import com.dtp.documentManagement.entities.User;
import com.dtp.documentManagement.services.EmailService;
import com.dtp.documentManagement.services.IUserService;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@Api(tags = "User management")
@RequestMapping("/user")
public class UserController {

    @Autowired
    IUserService userService;

    @Autowired
    EmailService emailService;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;


    @GetMapping("/RetrieveUsers")
    @PreAuthorize("hasRole('SuperAdmin')")
    public List<User> RetrieveUsers(){
        return userService.retrieveAllUsers();
    }

    @GetMapping("/RetrieveAdminsAndUserApi")
    @PreAuthorize("hasRole('SuperAdmin')")
    public List<User> RetrieveAdminsAndUserApi(){
        return userService.retrieveAllAdminsAndUserApis();
    }

    @GetMapping("/RetrieveAllAdmins")
    @PreAuthorize("hasRole('SuperAdmin')")
    public List<User> RetrieveAdmins(){
        return userService.retrieveAllAdmins();
    }

    @GetMapping("/RetrieveAdmins/{page}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Page<User> RetrieveAdmins(@PathVariable("page") int page){
        return userService.retrieveAdmins(page);
    }

    @GetMapping("/RetrieveSuperAdmins")
    @PreAuthorize("hasRole('SuperAdmin')")
    public List<User> RetrieveSuperAdmins(){
        return userService.retrieveAllSuperAdmins();
    }

    @GetMapping("/RetrieveUserApis")
    @PreAuthorize("hasRole('SuperAdmin')")
    public List<User> RetrieveUserApis(){
        return userService.retrieveAllUserApis();
    }

    @GetMapping("/RetrieveUser/{email}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response RetrieveUser(@PathVariable("email") String email){

        User user = userService.retrieveUserByEmail(email);
        if(user!=null){
            return new Response(200,"User retrieved",user);
        }
        return new Response(404,"User Not exist");
    }

    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public AuthResponse Login(@RequestBody AuthenticationRequest request) {
        return userService.authenticate(request.getEmail(), request.getPassword());
    }


    @GetMapping("/userConnected/{token}")
    @ResponseBody
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public User retrieveUserConnected(@PathVariable("token") String token) {
        return userService.retrieveUserConnected(token);
    }

    @PostMapping("/registerAdmin")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response registerAdmin(@RequestBody RegistrationRequest request)  {

         return userService.addAdmin(request);
   }

    @PostMapping("/registerSuperAdmin")
    public Response registerSuperAdmin(@RequestBody RegistrationRequest request)  {

        return userService.addSuperAdmin(request);
    }

    @GetMapping("/confirmMail/{token}")
    public Response confirmMail(@PathVariable("token") String token)  {
        return userService.confirmMail(token);

    }
    @PostMapping("/changePassword")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response changePassword(@RequestBody ChangePasswordRequest request)  {
        return userService.ChangePassword(request);
    }

    @PutMapping("/updateUser/{email}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin')")
    public Response updateUserInfo(@RequestBody UpdateUserInfoRequest request, @PathVariable("email") String email)  {
        return userService.updateUser(request,email);
    }

    @PutMapping("/editUser/{email}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response editUser(@RequestBody UpdateUserRequest request, @PathVariable("email") String email) {
        return userService.editUser(request, email);
    }

    @PutMapping("/disableUser/{email}")
    @PreAuthorize("hasRole('SuperAdmin')  or hasRole('Admin')")
    public Response disableUser(@PathVariable("email") String email){
        return userService.disableUser(email);
    }

    @PutMapping("/enableUser/{email}")
    @PreAuthorize("hasRole('SuperAdmin')  or hasRole('Admin')")
    public Response enableUser(@PathVariable("email") String email){
        return userService.enableUser(email);
    }


    @DeleteMapping("/deleteUser/{email}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response deleteUser(@PathVariable("email") String email)
    {
        return userService.deleteUser(email);
    }

    @PostMapping("/forgetPassword")
    public Response forgetPassword(@RequestBody ForgetPasswordRequest request) throws Exception  {
        return userService.forgetPassword(request.getEmail());
    }

    @PostMapping("/resetPassword")
    public Response resetPassword(@RequestBody ResetPasswordRequest request)  {
        return userService.resetPassword(request);
    }

    @GetMapping("/isTokenExpired/{token}")
    public Boolean isTokenExpired(@PathVariable("token") String token)  {
        try {
            return this.jwtUtils.isTokenExpired(token);
        }catch (ExpiredJwtException e){
            return true;
        }
    }
    @PostMapping("/registerUserApi")
    @PreAuthorize("hasRole('Admin')")
    public Response registerUserApi(HttpServletRequest httpServletRequest, @RequestBody RegistrationUserApiRequest request)  {
        return userService.addUserApi(httpServletRequest,request);
    }

    @PostMapping("/assignAdminToProject/{projectId}/{userId}")
    @PreAuthorize("hasRole('SuperAdmin')")
    public Response assignAdminToProject(@PathVariable("projectId") long projectId,@PathVariable("userId") long userId)  {
        return userService.assignAdminToProject(projectId,userId);
    }

    /*@GetMapping("/retrieveAllUserApiByProject")
    @PreAuthorize("hasRole('Admin')")
    public Response retrieveAllUserApiByProject(HttpServletRequest request){
        return userService.retrieveAllUserApiByProject(request);
    }*/

    @GetMapping("/retrieveAllUserApiByProject/{page}")
    @PreAuthorize("hasRole('Admin')")
    public Page<User> retrieveAllUserApiByProject(@PathVariable("page") int page, HttpServletRequest request){
        return userService.retrieveAllUserApiByProject(request, page);
    }




}
