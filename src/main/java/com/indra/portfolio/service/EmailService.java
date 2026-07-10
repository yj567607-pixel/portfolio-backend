package com.indra.portfolio.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.notification-email}")
    private String notificationEmail;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Fire-and-forget style: if email sending fails (e.g. wrong SMTP creds),
     * we log it but never let it break the contact-form flow. The message is
     * already safely saved in MongoDB regardless of email outcome.
     */
    public void sendContactNotification(String name, String senderEmail, String subject, String message) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromEmail);
            mail.setTo(notificationEmail);
            mail.setReplyTo(senderEmail);
            mail.setSubject("New portfolio contact: " + subject);
            mail.setText("From: " + name + " <" + senderEmail + ">\n\n" + message);
            mailSender.send(mail);
        } catch (Exception e) {
            log.error("Failed to send contact notification email: {}", e.getMessage());
        }
    }
}
