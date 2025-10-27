package com.dtp.documentManagement.repositories;

import org.springframework.data.repository.CrudRepository;

import com.dtp.documentManagement.entities.UserNotification;

public interface UserNotificationRepository extends CrudRepository<UserNotification,Long> {
}
