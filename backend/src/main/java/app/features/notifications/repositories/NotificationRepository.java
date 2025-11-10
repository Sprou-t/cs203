package app.features.notifications.repositories;

import app.features.notifications.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Find all notifications for a specific user, ordered by newest first.
     */
    List<Notification> findByClerkUserIdOrderByCreatedAtDesc(String clerkUserId);

    /**
     * Find unread notifications for a specific user.
     */
    List<Notification> findByClerkUserIdAndIsReadFalseOrderByCreatedAtDesc(String clerkUserId);

    /**
     * Count unread notifications for a specific user.
     */
    long countByClerkUserIdAndIsReadFalse(String clerkUserId);

    /**
     * Mark all notifications for a user as read.
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP WHERE n.clerkUserId = :clerkUserId AND n.isRead = false")
    int markAllAsReadForUser(@Param("clerkUserId") String clerkUserId);

    /**
     * Check if notification exists for user and news article.
     */
    boolean existsByClerkUserIdAndNewsArticle_NewsId(String clerkUserId, Long newsId);
}
