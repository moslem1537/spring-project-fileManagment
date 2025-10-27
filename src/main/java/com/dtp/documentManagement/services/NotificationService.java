package com.dtp.documentManagement.services;

import javax.servlet.http.HttpServletRequest;

import com.dtp.documentManagement.dto.AddNotificationRequest;
import com.dtp.documentManagement.entities.Notification;
import com.dtp.documentManagement.entities.User;
import com.dtp.documentManagement.entities.UserNotification;

import java.util.List;

public interface NotificationService {
    UserNotification retrieveUserNotificationByUserAndNotification(Long userId, Long notificationId);

    void addNotification(HttpServletRequest httpServletRequest, AddNotificationRequest request);

    List<Notification> getNotificationByUser(Long UserId);
    List<UserNotification> getUserNotificationByUser(Long UserId);
    List<UserNotification> getFirstUserNotificationsSeenByUser(Long UserId);
    List<UserNotification> getFirstTwoUserNotificationsNotSeenByUser(Long UserId);
    void updateUserNotificationToAllSeenByUser(Long userId);

    void updateNotificationViewed(Long userId, Long notificationId);
}
