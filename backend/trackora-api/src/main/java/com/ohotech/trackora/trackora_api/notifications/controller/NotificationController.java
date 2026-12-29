package com.ohotech.trackora.trackora_api.notifications.controller;

import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.notifications.entity.InAppNotification;
import com.ohotech.trackora.trackora_api.notifications.entity.NotificationPreference;
import com.ohotech.trackora.trackora_api.notifications.repository.InAppNotificationRepository;
import com.ohotech.trackora.trackora_api.notifications.repository.NotificationPreferenceRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final InAppNotificationRepository notificationRepository;
    private final NotificationPreferenceRepository preferenceRepository;

    public NotificationController(
            InAppNotificationRepository notificationRepository,
            NotificationPreferenceRepository preferenceRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @GetMapping
    public NotificationFeedResponse listNotifications(@AuthenticationPrincipal TrackoraPrincipal principal) {
        UUID userId = requireUserId(principal);
        List<InAppNotification> items = notificationRepository.findTop50ByRecipientUserIdOrderByCreatedAtDesc(userId);
        long unread = notificationRepository.countByRecipientUserIdAndReadFalse(userId);
        return new NotificationFeedResponse(unread, items);
    }

    @PatchMapping("/{notificationId}/read")
    public InAppNotification markAsRead(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID notificationId
    ) {
        UUID userId = requireUserId(principal);
        InAppNotification notification = notificationRepository.findByIdAndRecipientUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        notification.markRead();
        return notificationRepository.save(notification);
    }

    @GetMapping("/preferences")
    public NotificationPreference getPreferences(@AuthenticationPrincipal TrackoraPrincipal principal) {
        UUID userId = requireUserId(principal);
        return preferenceRepository.findByUserId(userId)
                .orElseGet(() -> preferenceRepository.save(new NotificationPreference(userId)));
    }

    @PutMapping("/preferences")
    public NotificationPreference updatePreferences(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestBody UpdatePreferencesRequest request
    ) {
        UUID userId = requireUserId(principal);
        NotificationPreference pref = preferenceRepository.findByUserId(userId)
                .orElseGet(() -> new NotificationPreference(userId));
        if (request.emailEnabled() != null) pref.setEmailEnabled(request.emailEnabled());
        if (request.inAppEnabled() != null) pref.setInAppEnabled(request.inAppEnabled());
        if (request.leadAlerts() != null) pref.setLeadAlerts(request.leadAlerts());
        if (request.billingAlerts() != null) pref.setBillingAlerts(request.billingAlerts());
        if (request.supportAlerts() != null) pref.setSupportAlerts(request.supportAlerts());
        return preferenceRepository.save(pref);
    }

    private UUID requireUserId(TrackoraPrincipal principal) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required.");
        }
        return principal.userId();
    }

    public record NotificationFeedResponse(long unreadCount, List<InAppNotification> items) {
    }

    public record UpdatePreferencesRequest(
            Boolean emailEnabled,
            Boolean inAppEnabled,
            Boolean leadAlerts,
            Boolean billingAlerts,
            Boolean supportAlerts
    ) {
    }
}
