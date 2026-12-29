package com.ohotech.trackora.trackora_api.notifications.service;

import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.notifications.entity.EmailOutbox;
import com.ohotech.trackora.trackora_api.notifications.repository.EmailOutboxRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailOutboxWorkerTest {

    @Test
    @SuppressWarnings("unchecked")
    void shouldTransitionToRetryingAndDeadLetterAfterThreeFailures() {
        EmailOutbox email = new EmailOutbox(
                "user@acme.com",
                "Welcome",
                "Hello from Trackora",
                "WELCOME"
        );

        EmailOutboxRepository repo = mock(EmailOutboxRepository.class);
        when(repo.findAllByStatusInAndNextRetryAtLessThanEqualOrderByCreatedAtAsc(any(), any(Instant.class)))
                .thenReturn(List.of(email));

        JavaMailSender mailSender = mock(JavaMailSender.class);
        doThrow(new MailSendException("SMTP timeout")).when(mailSender).send(any(SimpleMailMessage.class));

        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(mailSender);

        ObjectProvider<EmailDeliveryService> deliveryProvider = mock(ObjectProvider.class);

        EmailOutboxWorker worker = new EmailOutboxWorker(
                repo,
                provider,
                deliveryProvider,
                "smtp.example.com",
                "no-reply@trackora.ohotechn.com",
                ""
        );

        worker.processPendingEmails();
        assertEquals("RETRYING", email.getStatus());
        assertEquals(1, email.getRetryCount());
        assertNotNull(email.getNextRetryAt());

        worker.processPendingEmails();
        assertEquals("RETRYING", email.getStatus());
        assertEquals(2, email.getRetryCount());

        worker.processPendingEmails();
        assertEquals("DEAD_LETTER", email.getStatus());
        assertEquals(3, email.getRetryCount());
        assertNull(email.getNextRetryAt());
    }
}
