package app.features.todos.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import app.features.todos.Todo;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findByClerkUserIdOrderByCreatedAtDesc(String clerkUserId);

    List<Todo> findByClerkUserIdAndCompletedOrderByCreatedAtDesc(String clerkUserId, Boolean completed);

    Optional<Todo> findByIdAndClerkUserId(Long id, String clerkUserId);

    @Query("SELECT COUNT(t) FROM Todo t WHERE t.clerkUserId = :clerkUserId AND t.completed = :completed")
    Long countByClerkUserIdAndCompleted(@Param("clerkUserId") String clerkUserId, @Param("completed") Boolean completed);

    @Query("SELECT COUNT(t) FROM Todo t WHERE t.clerkUserId = :clerkUserId")
    Long countByClerkUserId(@Param("clerkUserId") String clerkUserId);
}