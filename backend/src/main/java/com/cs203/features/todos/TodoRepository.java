package com.cs203.features.todos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cs203.features.users.User;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    
    List<Todo> findByUserOrderByCreatedAtDesc(User user);
    
    List<Todo> findByUserAndCompletedOrderByCreatedAtDesc(User user, Boolean completed);
    
    Optional<Todo> findByIdAndUser(Long id, User user);
    
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.user = :user AND t.completed = :completed")
    Long countByUserAndCompleted(@Param("user") User user, @Param("completed") Boolean completed);
    
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.user = :user")
    Long countByUser(@Param("user") User user);
}
