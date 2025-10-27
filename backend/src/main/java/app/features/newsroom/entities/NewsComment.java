package app.features.newsroom.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a comment on a news article.
 * Supports threaded discussions with parent-child relationships (like Reddit/daily.dev).
 * Each comment can have multiple nested replies.
 */
@Entity
@Table(name = "news_comments", indexes = {
    @Index(name = "idx_comments_news_id", columnList = "news_id"),
    @Index(name = "idx_comments_clerk_user_id", columnList = "clerk_user_id"),
    @Index(name = "idx_comments_parent_id", columnList = "parent_comment_id"),
    @Index(name = "idx_comments_created_at", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "comment_id")
    private Long commentId;

    /**
     * The news article this comment belongs to.
     * Foreign key to news_articles table.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "news_id", nullable = false)
    private NewsArticle article;

    /**
     * Clerk user ID of the comment author.
     * Stored as string to match existing auth pattern (no User entity).
     */
    @Column(name = "clerk_user_id", nullable = false)
    private String clerkUserId;

    /**
     * Parent comment for threaded discussions.
     * NULL = top-level comment
     * Non-NULL = reply to another comment
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private NewsComment parentComment;

    /**
     * Child comments (replies to this comment).
     * Used to build nested comment threads in UI.
     */
    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL)
    @Builder.Default
    private List<NewsComment> replies = new ArrayList<>();

    /**
     * The actual comment text.
     * Supports markdown formatting on frontend.
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    /**
     * Number of likes on this comment.
     * Updated when users like/unlike.
     */
    @Column(name = "like_count")
    @Builder.Default
    private Integer likeCount = 0;

    /**
     * Number of dislikes on this comment.
     * Updated when users dislike/remove dislike.
     */
    @Column(name = "dislike_count")
    @Builder.Default
    private Integer dislikeCount = 0;

    /**
     * Whether this comment has been edited after posting.
     * Set to true automatically in @PreUpdate.
     */
    @Column(name = "is_edited", nullable = false)
    @Builder.Default
    private Boolean isEdited = false;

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
        isEdited = true;
    }
}
