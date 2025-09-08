package app.features.auth.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

import app.exceptions.DuplicateResourceException;
import app.features.auth.dto.AuthResponse;
import app.features.auth.dto.LoginRequest;
import app.features.users.User;
import app.features.users.UserRepository;
import app.features.users.dto.UserRegistrationRequest;
import app.features.users.dto.UserRegistrationResponse;
import app.features.users.service.UserService;
import app.security.JwtUtils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
    
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final UserService userService;
    
    @Autowired
    public AuthController(AuthenticationManager authenticationManager, 
                         JwtUtils jwtUtils, 
                         UserRepository userRepository,
                         UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
        this.userService = userService;
    }
    
    // Registration is now handled by Clerk
    @Deprecated
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserRegistrationRequest request) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Registration is now handled by Clerk on the frontend");
        return ResponseEntity.status(HttpStatus.GONE).body(response);
    }
    
    @GetMapping("/check-username/{username}")
    public ResponseEntity<Map<String, Boolean>> checkUsernameAvailability(@PathVariable String username) {
        Map<String, Boolean> response = new HashMap<>();
        response.put("available", !userService.existsByUsername(username));
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/check-email/{email}")
    public ResponseEntity<Map<String, Boolean>> checkEmailAvailability(@PathVariable String email) {
        Map<String, Boolean> response = new HashMap<>();
        response.put("available", !userService.existsByEmail(email));
        return ResponseEntity.ok(response);
    }
    
    // Login is now handled by Clerk
    @Deprecated  
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Login is now handled by Clerk on the frontend");
        return ResponseEntity.status(HttpStatus.GONE).body(response);
    }
    
    // Logout can be kept for backend cleanup if needed
    @PostMapping("/logout") 
    public ResponseEntity<?> logout(jakarta.servlet.http.HttpServletRequest request) {
        // With Clerk, logout is primarily handled on frontend
        // This endpoint can be used for any backend cleanup if needed
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logout handled by Clerk on frontend");
        return ResponseEntity.ok(response);
    }
}
