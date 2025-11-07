package app.features.newsroom.entities;

import app.features.newsroom.utilities.AnnouncementType;
import app.features.newsroom.utilities.AnnouncementPriority;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity representing system-wide announcements created by administrators.
 * Used for notifying users about tariff updates, system maintenance, new features, etc.
 * Displayed in a separate announcements section or as banners.
 */
@Entity
@Table(name = "announcements", indexes = {
    @Index(name = "idx_announcements_active", columnList = "is_active, expires_at"),
    @Index(name = "idx_announcements_priority", columnList = "priority"),
    @Index(name = "idx_announcements_created_at", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Announcement{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "announcement_id")
    private Long announcementId;

    /**
     * Title of the announcement.
     * Example: "Database Maintenance Scheduled", "New Feature: Route Optimization"
     */
    @Column(nullable = false)
    private String title;

    /**
     * Full content of the announcement.
     * Supports markdown formatting on frontend.
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    /**
     * Type/category of announcement.
     * Used for filtering and icon display in UI.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private AnnouncementType type;

    /**
     * Priority level for display ordering and badge styling.
     * URGENT > HIGH > MEDIUM > LOW
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AnnouncementPriority priority;

    /**
     * Clerk user ID of the admin who created this announcement.
     * Stored as string to match existing auth pattern.
     */
    @Column(name = "created_by_clerk_id", nullable = false)
    private String createdByClerkId;

    /**
     * Whether this announcement is currently active/visible.
     * Admins can deactivate announcements without deleting them.
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * Optional expiration date/time.
     * Announcements automatically become inactive after this time.
     * NULL = never expires
     */
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    /**
     * Number of times this announcement has been viewed.
     * Incremented when users open the announcement.
     */
    @Column(name = "view_count")
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Helper method to check if announcement is expired.
     * Used by service layer to auto-deactivate expired announcements.
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
}
