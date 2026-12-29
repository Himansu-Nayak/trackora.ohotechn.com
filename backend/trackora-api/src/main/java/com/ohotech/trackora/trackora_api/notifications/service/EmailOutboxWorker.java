package com.ohotech.trackora.trackora_api.notifications.service;

import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.notifications.entity.EmailOutbox;
import com.ohotech.trackora.trackora_api.notifications.repository.EmailOutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class EmailOutboxWorker {

    private static final Logger log = LoggerFactory.getLogger(EmailOutboxWorker.class);

    private final EmailOutboxRepository outboxRepository;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final ObjectProvider<EmailDeliveryService> deliveryServiceProvider;
    private final String mailHost;
    private final String fromAddress;
    private final String resendApiKey;

    public EmailOutboxWorker(
            EmailOutboxRepository outboxRepository,
            ObjectProvider<JavaMailSender> mailSenderProvider,
            ObjectProvider<EmailDeliveryService> deliveryServiceProvider,
            @Value("${spring.mail.host:}") String mailHost,
            @Value("${trackora.mail.from:Trackora <onboarding@resend.dev>}") String fromAddress,
            @Value("${trackora.mail.resend-api-key:}") String resendApiKey
    ) {
        this.outboxRepository = outboxRepository;
        this.mailSenderProvider = mailSenderProvider;
        this.deliveryServiceProvider = deliveryServiceProvider;
        this.mailHost = mailHost;
        this.fromAddress = fromAddress;
        this.resendApiKey = resendApiKey;
    }

    @Scheduled(fixedDelay = 15000)
    @Transactional
    public void processPendingEmails() {
        boolean hasResend = resendApiKey != null && !resendApiKey.isBlank();
        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        boolean hasSmtp = sender != null && mailHost != null && !mailHost.isBlank();
        if (!hasResend && !hasSmtp) {
            return;
        }

        List<EmailOutbox> due = outboxRepository
                .findAllByStatusInAndNextRetryAtLessThanEqualOrderByCreatedAtAsc(
                        List.of("QUEUED", "RETRYING"),
                        Instant.now()
                );

        for (EmailOutbox email : due) {
            if ("OTP_".regionMatches(0, email.getTemplateCode(), 0, 4)) {
                continue;
            }
            email.markProcessing();
            outboxRepository.save(email);
            try {
                if (hasResend) {
                    EmailDeliveryService delivery = deliveryServiceProvider.getIfAvailable();
                    if (delivery == null) {
                        throw new IllegalStateException("EmailDeliveryService unavailable.");
                    }
                    delivery.sendViaResend(email.getRecipientEmail(), email.getSubject(), email.getBody());
                } else {
                    SimpleMailMessage msg = new SimpleMailMessage();
                    msg.setFrom(fromAddress);
                    msg.setTo(email.getRecipientEmail());
                    msg.setSubject(email.getSubject());
                    msg.setText(email.getBody());
                    sender.send(msg);
                }
                email.markSent();
                outboxRepository.save(email);
                log.info("Outbox worker delivered email id={} template={}", email.getId(), email.getTemplateCode());
            } catch (Exception ex) {
                email.markFailedOrRetry(ex.getMessage());
                outboxRepository.save(email);
                log.warn("Outbox worker retry/failure id={} status={} retryCount={}",
                        email.getId(), email.getStatus(), email.getRetryCount());
            }
        }
    }
}
