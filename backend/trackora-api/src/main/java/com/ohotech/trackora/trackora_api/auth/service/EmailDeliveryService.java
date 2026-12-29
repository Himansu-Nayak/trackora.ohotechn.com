package com.ohotech.trackora.trackora_api.auth.service;

import com.ohotech.trackora.trackora_api.notifications.entity.EmailOutbox;
import com.ohotech.trackora.trackora_api.notifications.repository.EmailOutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class EmailDeliveryService {

    private static final Logger log = LoggerFactory.getLogger(EmailDeliveryService.class);
    private static final URI RESEND_ENDPOINT = URI.create("https://api.resend.com/emails");

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final ObjectProvider<EmailOutboxRepository> outboxRepositoryProvider;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String mailHost;
    private final String fromAddress;
    private final String resendApiKey;

    public EmailDeliveryService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            ObjectProvider<EmailOutboxRepository> outboxRepositoryProvider,
            ObjectMapper objectMapper,
            @Value("${spring.mail.host:}") String mailHost,
            @Value("${trackora.mail.from:Trackora <onboarding@resend.dev>}") String fromAddress,
            @Value("${trackora.mail.resend-api-key:}") String resendApiKey
    ) {
        this.mailSenderProvider = mailSenderProvider;
        this.outboxRepositoryProvider = outboxRepositoryProvider;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.mailHost = mailHost;
        this.fromAddress = fromAddress;
        this.resendApiKey = resendApiKey;
    }

    public boolean sendOtpEmail(String toEmail, String subject, String otp, String contextLabel) {
        String body = "TRACKORA — Cognisoftoho Technologies Pvt. Ltd.\n\n"
                + "Your verification code for " + contextLabel + " is: " + otp + "\n\n"
                + "This code expires in 15 minutes. Do not share this code with anyone.\n";
        String outboxSummary = "OTP email dispatched for " + contextLabel + " (code masked).";
        return dispatchEmail(
                toEmail,
                subject,
                body,
                outboxSummary,
                "OTP_" + contextLabel.toUpperCase().replace(' ', '_')
        );
    }

    public boolean sendNotificationEmail(String toEmail, String subject, String body, String templateCode) {
        return dispatchEmail(toEmail, subject, body, body, templateCode);
    }

    public boolean sendMaskedOutboxEmail(
            String toEmail,
            String subject,
            String rawBody,
            String maskedOutboxSummary,
            String templateCode
    ) {
        return dispatchEmail(toEmail, subject, rawBody, maskedOutboxSummary, templateCode);
    }

    private boolean dispatchEmail(
            String toEmail,
            String subject,
            String rawBody,
            String storedBody,
            String templateCode
    ) {
        EmailOutboxRepository outboxRepo = outboxRepositoryProvider.getIfAvailable();
        EmailOutbox outbox = outboxRepo != null
                ? outboxRepo.save(new EmailOutbox(toEmail, subject, storedBody, templateCode))
                : null;

        if (resendApiKey != null && !resendApiKey.isBlank()) {
            try {
                sendViaResend(toEmail, subject, rawBody);
                if (outbox != null && outboxRepo != null) {
                    outbox.markSent();
                    outboxRepo.save(outbox);
                }
                log.info("Email delivered via Resend to {} [template={}]", toEmail, templateCode);
                return true;
            } catch (Exception ex) {
                if (outbox != null && outboxRepo != null) {
                    outbox.markFailedOrRetry(ex.getMessage());
                    outboxRepo.save(outbox);
                }
                log.error("Resend delivery failed for {} [template={}]: {}", toEmail, templateCode, ex.getMessage());
                return false;
            }
        }

        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (sender != null && mailHost != null && !mailHost.isBlank()) {
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setFrom(fromAddress);
                msg.setTo(toEmail);
                msg.setSubject(subject);
                msg.setText(rawBody);
                sender.send(msg);
                if (outbox != null && outboxRepo != null) {
                    outbox.markSent();
                    outboxRepo.save(outbox);
                }
                log.info("Email delivered via SMTP to {} [template={}]", toEmail, templateCode);
                return true;
            } catch (Exception ex) {
                if (outbox != null && outboxRepo != null) {
                    outbox.markFailedOrRetry(ex.getMessage());
                    outboxRepo.save(outbox);
                }
                log.error("SMTP delivery failed for {} [template={}]: {}", toEmail, templateCode, ex.getMessage());
                return false;
            }
        }

        if (outbox != null && outboxRepo != null) {
            outbox.markFailedOrRetry("Neither RESEND_API_KEY nor MAIL_HOST is configured.");
            outboxRepo.save(outbox);
        }
        log.info("No mail provider configured. Logged [template={}] for {}", templateCode, toEmail);
        return false;
    }

    public void sendViaResend(String toEmail, String subject, String textBody) throws Exception {
        Map<String, Object> payload = Map.of(
                "from", fromAddress,
                "to", List.of(toEmail),
                "subject", subject,
                "text", textBody
        );
        String json = objectMapper.writeValueAsString(payload);
        HttpRequest request = HttpRequest.newBuilder(RESEND_ENDPOINT)
                .timeout(Duration.ofSeconds(15))
                .header("Authorization", "Bearer " + resendApiKey.trim())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("Resend API error status=" + response.statusCode());
        }
    }
}
