package app.features.todos.services;

import app.features.todos.dto.CreateTodoRequest;
import app.features.todos.dto.TodoResponse;
import app.features.todos.Todo;
import app.features.todos.repositories.TodoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TodoService {
    
    private final TodoRepository todoRepository;
    
    @Autowired
    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }
    
    public TodoResponse createTodo(CreateTodoRequest request, String clerkUserId) {
        try {
            if (clerkUserId == null || clerkUserId.trim().isEmpty()) {
                throw new RuntimeException("Clerk user ID is required");
            }
            if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
                throw new RuntimeException("Todo title is required");
            }
            
            Todo todo = new Todo();
            todo.setTitle(request.getTitle());
            todo.setDescription(request.getDescription());
            todo.setClerkUserId(clerkUserId);
            todo.setCompleted(false);
            
            Todo savedTodo = todoRepository.save(todo);
            return convertToResponse(savedTodo);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create todo: " + e.getMessage(), e);
        }
    }
    
    public List<TodoResponse> getUserTodos(String clerkUserId) {
        try {
            if (clerkUserId == null || clerkUserId.trim().isEmpty()) {
                throw new RuntimeException("Clerk user ID is required");
            }
            
            List<Todo> todos = todoRepository.findByClerkUserIdOrderByCreatedAtDesc(clerkUserId);
            return todos.stream()
                       .map(this::convertToResponse)
                       .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("Failed to get user todos: " + e.getMessage(), e);
        }
    }
    
    public List<TodoResponse> getUserTodosByStatus(String clerkUserId, Boolean completed) {
        List<Todo> todos = todoRepository.findByClerkUserIdAndCompletedOrderByCreatedAtDesc(clerkUserId, completed);
        return todos.stream()
                   .map(this::convertToResponse)
                   .collect(Collectors.toList());
    }
    
    public TodoResponse toggleTodoCompletion(Long todoId, String clerkUserId) {
        Todo todo = todoRepository.findByIdAndClerkUserId(todoId, clerkUserId)
                .orElseThrow(() -> new RuntimeException("Todo not found or access denied"));
        
        todo.setCompleted(!todo.getCompleted());
        Todo savedTodo = todoRepository.save(todo);
        return convertToResponse(savedTodo);
    }
    
    public void deleteTodo(Long todoId, String clerkUserId) {
        Todo todo = todoRepository.findByIdAndClerkUserId(todoId, clerkUserId)
                .orElseThrow(() -> new RuntimeException("Todo not found or access denied"));
        
        todoRepository.delete(todo);
    }
    
    private TodoResponse convertToResponse(Todo todo) {
        return new TodoResponse(
            todo.getId(),
            todo.getTitle(),
            todo.getDescription(),
            todo.getCompleted(),
            todo.getCreatedAt(),
            todo.getUpdatedAt(),
            todo.getClerkUserId()
        );
    }
}
