package app.features.users.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.features.users.dto.UserResponse;
import app.features.users.service.UserService;

// Indicates that this class is a REST controller, handling HTTP requests and returning JSON/XML responses
@RestController

// Maps HTTP requests starting with "/api/users" to methods in this controller
@RequestMapping("/api/users")

// Allows cross-origin requests from any domain, with a maximum age of 3600 seconds for preflight requests
@CrossOrigin(origins = "*", maxAge = 3600)
// The 'maxAge' parameter specifies how long (in seconds) the results of a preflight request (OPTIONS) can be cached by the browser.
// This reduces the number of preflight requests sent, improving performance.
// For example, if maxAge is 3600, the browser will remember the permissions for 1 hour before sending another preflight request.
// preflight request is an HTTP request sent by the browser before an actual
// CORS request, to check if the server allows the actual request.

public class UserController {
    
    // Declares a final reference to the UserService, which contains business logic for user operations
    private final UserService userService;
    
    // Marks the constructor for dependency injection, so Spring will inject a UserService instance
    @Autowired
    public UserController(UserService userService) {
        // Assigns the injected UserService to the local field
        this.userService = userService;
    }
    
    // Placeholder for user management endpoints (not related to authentication)
    // Example endpoints: get user profile, update profile, etc.
    
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
}
