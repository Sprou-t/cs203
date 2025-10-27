package app.features.newsroom.repositories;

import app.features.newsroom.entities.NewsLike;
import app.features.newsroom.utilities.LikeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for NewsLike entity.
 * Provides database access methods for likes/dislikes on articles and comments.
 */
@Repository
public interface NewsLikeRepository extends JpaRepository<NewsLike, Long> {

    /**
     * Find a user's like on a specific article.
     * Used to check if user already liked/disliked an article.
     * 
     * @param clerkUserId User ID
     * @param newsId Article ID
     * @return Optional containing the like if found
     */
    Optional<NewsLike> findByClerkUserIdAndArticle_NewsId(String clerkUserId, Long newsId);

    /**
     * Find a user's like on a specific comment.
     * Used to check if user already liked/disliked a comment.
     * 
     * @param clerkUserId User ID
     * @param commentId Comment ID
     * @return Optional containing the like if found
     */
    Optional<NewsLike> findByClerkUserIdAndComment_CommentId(String clerkUserId, Long commentId);

    /**
     * Count likes (not dislikes) for an article.
     * Used to update article.likeCount.
     * 
     * @param newsId Article ID
     * @return Number of likes
     */
    long countByArticle_NewsIdAndLikeType(Long newsId, LikeType likeType);

    /**
     * Count likes for a comment.
     * Used to update comment.likeCount.
     * 
     * @param commentId Comment ID
     * @param likeType Type of like (LIKE or DISLIKE)
     * @return Number of likes/dislikes
     */
    long countByComment_CommentIdAndLikeType(Long commentId, LikeType likeType);

    /**
     * Delete a user's like on an article.
     * Used when user removes their like/dislike.
     * 
     * @param clerkUserId User ID
     * @param newsId Article ID
     */
    void deleteByClerkUserIdAndArticle_NewsId(String clerkUserId, Long newsId);

    /**
     * Delete a user's like on a comment.
     * Used when user removes their like/dislike.
     * 
     * @param clerkUserId User ID
     * @param commentId Comment ID
     */
    void deleteByClerkUserIdAndComment_CommentId(String clerkUserId, Long commentId);
}
