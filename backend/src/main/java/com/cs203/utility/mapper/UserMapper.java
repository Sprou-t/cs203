package com.cs203.utility.mapper;

import com.cs203.features.users.User;
import com.cs203.features.users.dto.UserRegistrationResponse;

/**
 * Utility class for mapping between User entities and DTOs
 */
public final class UserMapper {
    
    // Prevent instantiation
    private UserMapper() {}
    
    /**
     * Maps User entity to UserRegistrationResponse DTO
     * @param user the user entity
     * @return the response DTO
     */
    public static UserRegistrationResponse toUserRegistrationResponse(User user) {
        if (user == null) {
            return null;
        }
        
        return UserRegistrationResponse.success(
            user.getId(),
            user.getUsername(),
            user.getEmail()
        );
    }
    
    /**
     * Creates a basic user info response (without sensitive data)
     * @param user the user entity
     * @return basic user info
     */
    public static UserRegistrationResponse toBasicUserResponse(User user) {
        if (user == null) {
            return null;
        }
        
        return UserRegistrationResponse.success(
            user.getId(),
            user.getUsername(),
            user.getEmail()
        );
    }
}
