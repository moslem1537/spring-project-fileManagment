package com.dtp.documentManagement.services;

import javax.mail.MessagingException;

import com.dtp.documentManagement.dto.Mail;

public interface EmailService {
    void sendMail(Mail mail) throws MessagingException;
}
