package com.dtp.documentManagement.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.dtp.documentManagement.entities.Folder;
import com.dtp.documentManagement.entities.Notification;

@Repository
public interface NotificationRepository extends CrudRepository<Notification,Long> {
}
