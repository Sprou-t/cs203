package com.cs203.features.users.dto;

public class UserRegistrationResponse {
    
    private Long id;
    private String username;
    private String email;
    private String message;
    
    // Constructors
    public UserRegistrationResponse() {}
    
    public UserRegistrationResponse(Long id, String username, String email, String message) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.message = message;
    }
    
    // Static factory method for success response
    public static UserRegistrationResponse success(Long id, String username, String email) {
        return new UserRegistrationResponse(id, username, email, "User registered successfully");
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
