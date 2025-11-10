package app.features.notifications.controllers;

import app.features.notifications.dto.NotificationResponse;
import app.features.notifications.entities.Notification;
import app.features.notifications.services.NotificationService;
import app.utilities.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST controller for user notifications.
 * Handles fetching notifications, marking as read, and getting unread count.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Get all notifications for the authenticated user.
     */
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAllNotifications(
            @AuthenticationPrincipal Jwt jwt
    ) {
        String clerkUserId = AuthUtils.getClerkUserId(jwt);
        List<Notification> notifications = notificationService.getAllNotifications(clerkUserId);
        
        List<NotificationResponse> response = notifications.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get only unread notifications for the authenticated user.
     */
    @GetMapping("/unread")
    public ResponseEntity<List<NotificationResponse>> getUnreadNotifications(
            @AuthenticationPrincipal Jwt jwt
    ) {
        String clerkUserId = AuthUtils.getClerkUserId(jwt);
        List<Notification> notifications = notificationService.getUnreadNotifications(clerkUserId);
        
        List<NotificationResponse> response = notifications.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get count of unread notifications.
     */
    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @AuthenticationPrincipal Jwt jwt
    ) {
        String clerkUserId = AuthUtils.getClerkUserId(jwt);
        long count = notificationService.getUnreadCount(clerkUserId);
        
        return ResponseEntity.ok(Map.of("count", count));
    }

    /**
     * Mark a specific notification as read.
     */
    @PostMapping("/{notificationId}/read")
    public ResponseEntity<Map<String, String>> markAsRead(
            @PathVariable Long notificationId
    ) {
        notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(Map.of("message", "Notification marked as read"));
    }

    /**
     * Mark all notifications as read for the authenticated user.
     */
    @PostMapping("/read-all")
    public ResponseEntity<Map<String, Object>> markAllAsRead(
            @AuthenticationPrincipal Jwt jwt
    ) {
        String clerkUserId = AuthUtils.getClerkUserId(jwt);
        int count = notificationService.markAllAsRead(clerkUserId);
        
        return ResponseEntity.ok(Map.of(
            "message", "All notifications marked as read",
            "count", count
        ));
    }

    /**
     * Map Notification entity to NotificationResponse DTO.
     */
    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .newsId(notification.getNewsArticle().getNewsId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .notificationType(notification.getNotificationType())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .newsHeadline(notification.getNewsArticle().getHeadline())
                .urgencyLevel(notification.getNewsArticle().getUrgencyLevel())
                .build();
    }
}
