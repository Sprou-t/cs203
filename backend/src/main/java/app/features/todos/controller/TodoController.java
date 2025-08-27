package app.features.todos.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.features.todos.dto.CreateTodoRequest;
import app.features.todos.dto.TodoResponse;
import app.features.todos.service.TodoService;
import app.features.users.User;
import app.features.users.UserRepository;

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
    private final UserRepository userRepository;
    
    @Autowired
    public TodoController(TodoService todoService, UserRepository userRepository) {
        this.todoService = todoService;
        this.userRepository = userRepository;
    }
    
    @PostMapping
    @Operation(summary = "Create a new todo", description = "Creates a new todo item for the authenticated user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Todo created successfully", content = @Content(schema = @Schema(implementation = TodoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content(schema = @Schema(implementation = Map.class))),
        @ApiResponse(responseCode = "500", description = "Server error", content = @Content(schema = @Schema(implementation = Map.class)))
    })
    public ResponseEntity<?> createTodo(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Todo creation request", required = true,
            content = @Content(schema = @Schema(implementation = CreateTodoRequest.class)))
        @Valid @RequestBody CreateTodoRequest request) {
        try {
            User currentUser = getCurrentUser();
            TodoResponse response = todoService.createTodo(request, currentUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create todo: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    @GetMapping
    @Operation(summary = "Get user's todos", description = "Retrieves all todos for the authenticated user, optionally filtered by completion status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Todos retrieved successfully", content = @Content(schema = @Schema(implementation = TodoResponse.class))),
        @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<List<TodoResponse>> getUserTodos(
        @Parameter(description = "Filter by completion status (true for completed, false for pending)", example = "true")
        @RequestParam(value = "completed", required = false) Boolean completed) {
        User currentUser = getCurrentUser();
        
        List<TodoResponse> todos;
        if (completed != null) {
            todos = todoService.getUserTodosByStatus(currentUser, completed);
        } else {
            todos = todoService.getUserTodos(currentUser);
        }
        
        return ResponseEntity.ok(todos);
    }
    
    @PutMapping("/{id}/toggle")
    @Operation(summary = "Toggle todo completion", description = "Toggles the completion status of a specific todo item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Todo status updated successfully", content = @Content(schema = @Schema(implementation = TodoResponse.class))),
        @ApiResponse(responseCode = "404", description = "Todo not found or user not authorized"),
        @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<?> toggleTodoCompletion(
        @Parameter(description = "ID of the todo to toggle", required = true, example = "1")
        @PathVariable Long id) {
        try {
            User currentUser = getCurrentUser();
            TodoResponse response = todoService.toggleTodoCompletion(id, currentUser);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a todo", description = "Deletes a specific todo item for the authenticated user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Todo deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Todo not found or user not authorized"),
        @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<?> deleteTodo(
        @Parameter(description = "ID of the todo to delete", required = true, example = "1")
        @PathVariable Long id) {
        try {
            User currentUser = getCurrentUser();
            todoService.deleteTodo(id, currentUser);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Todo deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
