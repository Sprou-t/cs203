package app.features.todos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    
    List<Todo> findByClerkUserIdOrderByCreatedAtDesc(String clerkUserId);
    
    List<Todo> findByClerkUserIdAndCompletedOrderByCreatedAtDesc(String clerkUserId, Boolean completed);
    
    // Optional is a Java type that may or may not contain a value.
    Optional<Todo> findByIdAndClerkUserId(Long id, String clerkUserId);
    
    // Use @Query only when you need custom logic not supported by method naming.
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.clerkUserId = :clerkUserId AND t.completed = :completed")
    Long countByClerkUserIdAndCompleted(@Param("clerkUserId") String clerkUserId, @Param("completed") Boolean completed);
    
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.clerkUserId = :clerkUserId")
    Long countByClerkUserId(@Param("clerkUserId") String clerkUserId);
}
