package com.dtp.documentManagement.controllers;

import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dtp.documentManagement.entities.Notification;
import com.dtp.documentManagement.entities.UserNotification;
import com.dtp.documentManagement.services.NotificationService;

import java.util.List;

@RestController
@Api(tags = "Notification management")
@RequestMapping("/notification")
public class NotificationController {
    @Autowired
    NotificationService notificationService;

    @GetMapping("/retrieveNotificationByUser/{userId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public List<Notification> retrieveNotificationByUser(@PathVariable("userId") Long userId){
        return notificationService.getNotificationByUser(userId);
    }
    @GetMapping("/getUserNotificationByUser/{userId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public List<UserNotification> getUserNotificationByUser(@PathVariable("userId") Long userId){
        return notificationService.getUserNotificationByUser(userId);
    }
    @GetMapping("/getFirstUserNotificationsSeenByUser/{userId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public List<UserNotification> getFirstUserNotificationsSeenByUser(@PathVariable("userId") Long userId){
        return notificationService.getFirstUserNotificationsSeenByUser(userId);
    }
    @GetMapping("/getFirstTwoUserNotificationsNotSeenByUser/{userId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public List<UserNotification> getFirstTwoUserNotificationsNotSeenByUser(@PathVariable("userId") Long userId){
        return notificationService.getFirstTwoUserNotificationsNotSeenByUser(userId);
    }

    @PutMapping("/updateUserNotificationToAllSeenByUser/{userId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public void updateNotificationViewed(@PathVariable("userId") Long userId){
        notificationService.updateUserNotificationToAllSeenByUser(userId);
    }

    @PutMapping("/updateNotificationViewed/{userId}/{notificationId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('Admin') or hasRole('UserApi')")
    public void updateNotificationViewed(@PathVariable("userId") Long userId, @PathVariable("notificationId") Long notificationId){
        notificationService.updateNotificationViewed(userId, notificationId);
    }


}
