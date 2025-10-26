package app.features.newsroom.repositories;

import app.features.newsroom.entities.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Announcement entity.
 * Provides database access methods for admin announcements.
 */
@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    /**
     * Find active (non-expired) announcements.
     * Used to display current announcements to users.
     * Returns announcements sorted by priority (urgent first) then creation date.
     * 
     * @param now Current date/time for expiration check
     * @param pageable Pagination parameters
     * @return Page of active announcements
     */
    @Query("SELECT a FROM Announcement a WHERE a.isActive = true AND " +
           "(a.expiresAt IS NULL OR a.expiresAt > :now) " +
           "ORDER BY a.priority DESC, a.createdAt DESC")
    Page<Announcement> findActiveAnnouncements(@Param("now") LocalDateTime now, Pageable pageable);

    /**
     * Find all announcements (for admin dashboard).
     * Includes both active and inactive announcements.
     * 
     * @param pageable Pagination parameters
     * @return Page of all announcements
     */
    Page<Announcement> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Find announcements by type.
     * Used to filter announcements by category.
     * 
     * @param type Announcement type
     * @param pageable Pagination parameters
     * @return Page of announcements of the specified type
     */
    Page<Announcement> findByTypeOrderByCreatedAtDesc(
        app.features.newsroom.utilities.AnnouncementType type, 
        Pageable pageable
    );

    /**
     * Find announcements created by a specific admin.
     * 
     * @param clerkUserId Admin's Clerk user ID
     * @return List of announcements created by the admin
     */
    List<Announcement> findByCreatedByClerkIdOrderByCreatedAtDesc(String clerkUserId);

    /**
     * Find expired but still active announcements.
     * Used by scheduled job to auto-deactivate expired announcements.
     * 
     * @param now Current date/time
     * @return List of expired announcements
     */
    @Query("SELECT a FROM Announcement a WHERE a.isActive = true AND " +
           "a.expiresAt IS NOT NULL AND a.expiresAt <= :now")
    List<Announcement> findExpiredActiveAnnouncements(@Param("now") LocalDateTime now);
}
