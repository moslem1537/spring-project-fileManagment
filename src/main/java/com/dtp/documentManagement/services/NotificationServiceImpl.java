package com.dtp.documentManagement.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dtp.documentManagement.dto.AddNotificationRequest;
import com.dtp.documentManagement.entities.*;
import com.dtp.documentManagement.repositories.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

@Service
public class NotificationServiceImpl implements NotificationService{

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private UserNotificationRepository userNotificationRepository;

    @Autowired
    private ProjectService projectService;

    @Override
    public UserNotification retrieveUserNotificationByUserAndNotification(Long userId, Long notificationId) {
        UserNotification currentUserNotification = new UserNotification();
        List<UserNotification> userNotificationList = (List<UserNotification>) userNotificationRepository.findAll();
        for(UserNotification userNotification :userNotificationList){
            if (userNotification.getUser().getUserId() == userId && userNotification.getNotification().getNotificationId() == notificationId) {
                currentUserNotification = userNotification;
            }
        }
        return currentUserNotification;
    }

    /*@Override
    public UserNotification retrieveAllUserNotificationByUserAndNotifications(Long userId, List<UserNotification> userNotifications) {
        List<UserNotification> currentUserNotification = new UserNotification();
        List<UserNotification> userNotificationList = (List<UserNotification>) userNotificationRepository.findAll();
        for(UserNotification userNotification :userNotificationList){
            if (userNotification.getUser().getUserId() == userId && userNotification.getNotification().getNotificationId() == notificationId) {
                currentUserNotification = userNotification;
            }
        }
        return currentUserNotification;
    }*/

    @Override
    public void addNotification(HttpServletRequest httpServletRequest, AddNotificationRequest request) {
        Notification notification = new Notification();
        notification.setCreationDate(new Date());
        notification.setContent(request.getContent());
        if(request.getDocumentId() != null){
            Document document = documentRepository.findById(request.getDocumentId()).orElse(null);
            notification.setDocument(document);
        }
        if(request.getFolderId() != null){
            Folder folder = folderRepository.findById(request.getFolderId()).orElse(null);
            notification.setFolder(folder);
        }
        if(request.getUserId()!= null){
            User author = userRepository.findById(request.getUserId()).orElse(null);
            if(author!= null){
                notification.setAuthor(author.getUserName());
            }
        }
        notificationRepository.save(notification);
        Project project = projectService.retrieveProjectByUser(httpServletRequest);
        Admin admin = projectService.retrieveAdminByProject(project.getProjectId());
        UserNotification userNotification = new UserNotification();
        userNotification.setUser(admin);
        userNotification.setNotification(notification);
        userNotificationRepository.save(userNotification);

    }

   /* @Override
    public List<Notification> getNotificationByUser(Long UserId) {
         List<UserNotification> userNotifications = userRepository.findById(UserId).get().getUserNotifications();
         List<Notification> notifications = new ArrayList<>();
         for(UserNotification userNotification :userNotifications){
             notifications.add(userNotification.getNotification());
         }
        return notifications;
    }*/
   @Override
   public List<Notification> getNotificationByUser(Long UserId) {
       List<UserNotification> userNotifications = userRepository.findById(UserId).get().getUserNotifications();
       List<Notification> notifications = new ArrayList<>();
       for (UserNotification userNotification: userNotifications) {
           notifications.add(userNotification.getNotification());
       }
       notifications.sort(Comparator.comparingLong(Notification::getNotificationId).reversed());
       return notifications;
   }
    @Override
    public List<UserNotification> getUserNotificationByUser(Long UserId) {
        List<UserNotification> userNotifications = userRepository.findById(UserId).get().getUserNotifications();
        userNotifications.sort(Comparator.comparingLong(UserNotification::getUserNotificationId).reversed());

        return userNotifications;
    }

   @Override
   public List<UserNotification> getFirstUserNotificationsSeenByUser(Long UserId) {
       List<UserNotification> userNotifications = userRepository.findById(UserId).get().getUserNotifications();
       userNotifications.sort(Comparator.comparingLong(UserNotification::getUserNotificationId).reversed());
       List<UserNotification> userNotificationSeen = new ArrayList<>();
       for(UserNotification userNotification : userNotifications){
           if(userNotification.isSeen()){
               userNotificationSeen.add(userNotification);

           }
       }
       return userNotificationSeen;
   }


    @Override
    public List<UserNotification> getFirstTwoUserNotificationsNotSeenByUser(Long UserId) {
        List<UserNotification> userNotifications = userRepository.findById(UserId).get().getUserNotifications();
        userNotifications.sort(Comparator.comparingLong(UserNotification::getUserNotificationId).reversed());
        List<UserNotification> userNotificationNotSeen = new ArrayList<>();
        for(UserNotification userNotification : userNotifications){
            if(!userNotification.isSeen()){
                userNotificationNotSeen.add(userNotification);

            }
        }
        return userNotificationNotSeen;
    }

    @Override
    public void updateUserNotificationToAllSeenByUser(Long userId) {
        List<UserNotification> userNotifications = getFirstTwoUserNotificationsNotSeenByUser(userId);
        for(UserNotification userNotification : userNotifications){
            userNotification.setSeen(true);
            userNotificationRepository.save(userNotification);
        }
    }

    @Override
    public void updateNotificationViewed(Long userId, Long notificationId) {
        UserNotification userNotification = retrieveUserNotificationByUserAndNotification(userId, notificationId);
        userNotification.setSeen(true);
        userNotificationRepository.save(userNotification);
    }
}
