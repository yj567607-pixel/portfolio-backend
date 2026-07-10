package com.indra.portfolio.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

class EmailServiceTest {

    private JavaMailSender mailSender;
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        emailService = new EmailService(mailSender);
        setField(emailService, "notificationEmail", "admin@example.com");
        setField(emailService, "fromEmail", "sender@example.com");
    }

    @Test
    void sendContactNotification_shouldSendMailWhenEverythingIsConfigured() {
        assertDoesNotThrow(() -> emailService.sendContactNotification("Ada", "ada@example.com", "Hello", "Body"));

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage message = captor.getValue();
        assert message.getTo() != null;
        assert message.getTo()[0].equals("admin@example.com");
        assert message.getReplyTo().equals("ada@example.com");
        assert message.getSubject().contains("Hello");
        assert message.getText().contains("Ada");
    }

    @Test
    void sendContactNotification_shouldNotThrowWhenMailSenderFails() {
        doThrow(new RuntimeException("SMTP down")).when(mailSender).send(any(SimpleMailMessage.class));

        assertDoesNotThrow(() -> emailService.sendContactNotification("Ada", "ada@example.com", "Hello", "Body"));
        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    private static void setField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
