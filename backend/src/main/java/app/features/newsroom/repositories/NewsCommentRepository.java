package app.features.newsroom.repositories;

import app.features.newsroom.entities.NewsComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for NewsComment entity.
 * Provides database access methods for comments on news articles.
 */
@Repository
public interface NewsCommentRepository extends JpaRepository<NewsComment, Long> {

    /**
     * Find top-level comments for an article (no parent).
     * Returns root comments ordered by creation date (newest first).
     * Used to display main comments on article detail page.
     * 
     * @param newsId Article ID
     * @return List of top-level comments
     */
    List<NewsComment> findByArticle_NewsIdAndParentCommentIsNullOrderByCreatedAtDesc(Long newsId);

    /**
     * Find replies to a specific comment (threaded discussion).
     * Returns child comments ordered by creation date (oldest first for chronological reading).
     * Used to display nested comment threads.
     * 
     * @param parentCommentId Parent comment ID
     * @return List of reply comments
     */
    List<NewsComment> findByParentComment_CommentIdOrderByCreatedAtAsc(Long parentCommentId);

    /**
     * Count total comments for an article (including all nested replies).
     * Used to update article.commentCount and display in UI.
     * 
     * @param newsId Article ID
     * @return Total number of comments
     */
    long countByArticle_NewsId(Long newsId);

    /**
     * Find all comments by a specific user (for user profile page).
     * 
     * @param clerkUserId Clerk user ID
     * @return List of user's comments
     */
    List<NewsComment> findByClerkUserIdOrderByCreatedAtDesc(String clerkUserId);

    /**
     * Delete all comments for an article.
     * Cascade delete handles this automatically, but included for explicit control.
     * 
     * @param newsId Article ID
     */
    void deleteByArticle_NewsId(Long newsId);
}
