package app.features.todos.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import app.features.todos.dto.CreateTodoRequest;
import app.features.todos.dto.TodoResponse;
import app.features.todos.service.TodoService;
import app.features.todos.Todo;
import app.utils.AuthUtils;
import app.utils.ControllerUtils;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Parameter;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/todos")
@Tag(name = "Todo Management", description = "Operations related to todo items")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class TodoController {
    
    private final TodoService todoService;
    
    @Autowired
    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }
    
        @GetMapping("/debug")
    @Operation(summary = "Debug endpoint", description = "Simple debug endpoint to test basic functionality")
    @ApiResponse(responseCode = "200", description = "Debug info returned successfully")
    public ResponseEntity<Map<String, Object>> debug() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Debug endpoint working");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        response.put("server", "Todo API");
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Create a new todo", description = "Create a new todo item for the authenticated user")
    @ApiResponse(responseCode = "201", description = "Todo created successfully", 
                content = @Content(mediaType = "application/json", 
                                  schema = @Schema(implementation = Todo.class)))
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "401", description = "User not authenticated")
    public ResponseEntity<Map<String, Object>> createTodo(@Valid @RequestBody CreateTodoRequest request) {
        try {
            String currentUserId = AuthUtils.getCurrentUserId();
            TodoResponse createdTodo = todoService.createTodo(request, currentUserId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Todo created successfully");
            response.put("todo", createdTodo);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ControllerUtils.handleControllerException(e);
        }
    }

    @GetMapping("/test-auth")
    @Operation(summary = "Test authentication", description = "Test endpoint to verify Clerk JWT authentication is working")
    @ApiResponse(responseCode = "200", description = "Authentication successful", 
                content = @Content(mediaType = "application/json"))
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    public ResponseEntity<Map<String, Object>> testAuth() {
        try {
            String userId = AuthUtils.getCurrentUserId();
            String email = AuthUtils.getCurrentUserEmail();
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "authenticated");
            response.put("clerkUserId", userId);
            response.put("email", email);
            response.put("message", "Clerk JWT authentication working successfully");
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ControllerUtils.handleControllerException(e);
        }
    }
    
        @GetMapping
    @Operation(summary = "Get user todos", description = "Retrieve all todos for the authenticated user, optionally filtered by completion status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Todos retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<?> getUserTodos(
        @Parameter(description = "Filter by completion status (true for completed, false for pending)")
        @RequestParam(value = "completed", required = false) Boolean completed) {
        try {
            String currentUserId = AuthUtils.getCurrentUserId();
            List<TodoResponse> todos;
            if (completed != null) {
                todos = todoService.getUserTodosByStatus(currentUserId, completed);
            } else {
                todos = todoService.getUserTodos(currentUserId);
            }
            return ResponseEntity.ok(todos);
        } catch (RuntimeException e) {
            return ControllerUtils.handleControllerException(e);
        }
    }
    
    @PutMapping("/{id}/toggle")
    @Operation(summary = "Toggle todo completion", description = "Toggles the completion status of a specific todo item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Todo status updated successfully"),
        @ApiResponse(responseCode = "401", description = "User not authenticated"),
        @ApiResponse(responseCode = "404", description = "Todo not found or user not authorized")
    })
    public ResponseEntity<?> toggleTodoCompletion(@PathVariable Long id) {
        try {
            String currentUserId = AuthUtils.getCurrentUserId();
            TodoResponse updatedTodo = todoService.toggleTodoCompletion(id, currentUserId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Todo status updated successfully");
            response.put("todo", updatedTodo);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ControllerUtils.handleControllerException(e);
        }
    }
    
        @DeleteMapping("/{id}")
    @Operation(summary = "Delete a todo", description = "Delete a specific todo item for the authenticated user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Todo deleted successfully"),
        @ApiResponse(responseCode = "401", description = "User not authenticated"),
        @ApiResponse(responseCode = "404", description = "Todo not found or user not authorized")
    })
    public ResponseEntity<?> deleteTodo(@PathVariable Long id) {
        try {
            String currentUserId = AuthUtils.getCurrentUserId();
            todoService.deleteTodo(id, currentUserId);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Todo deleted successfully");
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ControllerUtils.handleControllerException(e);
        }
    }
}
