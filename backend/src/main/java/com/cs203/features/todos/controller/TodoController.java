package com.cs203.features.todos.controller;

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

import com.cs203.features.todos.dto.CreateTodoRequest;
import com.cs203.features.todos.dto.TodoResponse;
import com.cs203.features.todos.service.TodoService;
import com.cs203.features.users.User;
import com.cs203.features.users.UserRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/todos")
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
    public ResponseEntity<?> createTodo(@Valid @RequestBody CreateTodoRequest request) {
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
    public ResponseEntity<List<TodoResponse>> getUserTodos(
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
    public ResponseEntity<?> toggleTodoCompletion(@PathVariable Long id) {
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
    public ResponseEntity<?> deleteTodo(@PathVariable Long id) {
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
