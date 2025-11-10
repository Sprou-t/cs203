package app.features.notifications.entities;

import app.features.newsroom.entities.NewsArticle;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity representing a user notification for new news articles.
 * Each notification is linked to a specific news article and user (via Clerk ID).
 * Notifications are marked as read when the user views the associated news article.
 */
@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notification_user", columnList = "clerk_user_id"),
    @Index(name = "idx_notification_read", columnList = "is_read"),
    @Index(name = "idx_notification_created", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;

    /**
     * Clerk user ID of the notification recipient.
     * This links the notification to a specific user.
     */
    @Column(name = "clerk_user_id", nullable = false, length = 255)
    private String clerkUserId;

    /**
     * Reference to the news article that triggered this notification.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "news_id", referencedColumnName = "news_id", nullable = false)
    private NewsArticle newsArticle;

    /**
     * Notification title (usually the news headline).
     */
    @Column(nullable = false, length = 500)
    private String title;

    /**
     * Short notification message/preview.
     */
    @Column(columnDefinition = "TEXT")
    private String message;

    /**
     * Type of notification: "NEW_ARTICLE", "URGENT_NEWS", etc.
     */
    @Column(name = "notification_type", length = 50)
    @Builder.Default
    private String notificationType = "NEW_ARTICLE";

    /**
     * Whether the user has read this notification.
     */
    @Column(name = "is_read")
    @Builder.Default
    private Boolean isRead = false;

    /**
     * When the notification was read.
     */
    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * Mark this notification as read.
     */
    public void markAsRead() {
        this.isRead = true;
        this.readAt = LocalDateTime.now();
    }
}
