package app.features.newsroom.entities;

import app.features.newsroom.utilities.LikeType;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity representing a like/dislike on a news article or comment.
 * Each user can like/dislike either an article OR a comment (not both).
 * Unique constraint prevents duplicate likes from same user.
 */
@Entity
@Table(name = "news_likes", 
    indexes = {
        @Index(name = "idx_likes_clerk_user_id", columnList = "clerk_user_id"),
        @Index(name = "idx_likes_news_id", columnList = "news_id"),
        @Index(name = "idx_likes_comment_id", columnList = "comment_id")
    },
    uniqueConstraints = @UniqueConstraint(
        name = "unique_user_like", 
        columnNames = {"clerk_user_id", "news_id", "comment_id"}
    )
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "like_id")
    private Long likeId;

    /**
     * Clerk user ID who created the like/dislike.
     * Stored as string to match existing auth pattern.
     */
    @Column(name = "clerk_user_id", nullable = false)
    private String clerkUserId;

    /**
     * The news article being liked/disliked.
     * NULL if liking a comment instead.
     * Either news_id OR comment_id must be non-null (enforced in DB migration).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "news_id")
    private NewsArticle article;

    /**
     * The comment being liked/disliked.
     * NULL if liking an article instead.
     * Either news_id OR comment_id must be non-null (enforced in DB migration).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id")
    private NewsComment comment;

    /**
     * Type of engagement: LIKE or DISLIKE
     * Allows users to express positive or negative sentiment.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "like_type", nullable = false, length = 10)
    private LikeType likeType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * PrePersist callback: Sets created timestamp and validates target.
     * Ensures either article OR comment is set, not both or neither.
     * This is also enforced by database check constraint in migration.
     */
    @PrePersist
    protected void onCreate() {
        // Set created timestamp
        createdAt = LocalDateTime.now();
        
        // Validate target (either article OR comment, not both)
        validateTarget();
    }

    /**
     * PreUpdate callback: Validates target when updating.
     */
    @PreUpdate
    protected void onUpdate() {
        validateTarget();
    }

    /**
     * Helper method to validate that exactly one target is set.
     */
    private void validateTarget() {
        boolean hasArticle = article != null;
        boolean hasComment = comment != null;
        
        if (hasArticle == hasComment) {
            throw new IllegalStateException(
                "NewsLike must have exactly one target: either article or comment, not both or neither"
            );
        }
    }
}
