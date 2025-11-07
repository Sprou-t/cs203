package app.features.auth.controllers;

import app.features.auth.dto.LoginRequest;
import app.security.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("AuthController Tests")
class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthController authController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("GET /api/auth/check-username/{username} - Should return available true")
    void checkUsernameAvailability_ShouldReturnAvailableTrue() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/auth/check-username/testuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    @DisplayName("GET /api/auth/check-username/{username} - Should handle special characters")
    void checkUsernameAvailability_WithSpecialCharacters_ShouldReturnAvailableTrue() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/auth/check-username/test_user-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    @DisplayName("GET /api/auth/check-email/{email} - Should return available true")
    void checkEmailAvailability_ShouldReturnAvailableTrue() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/auth/check-email/test@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    @DisplayName("GET /api/auth/check-email/{email} - Should handle complex email formats")
    void checkEmailAvailability_WithComplexEmail_ShouldReturnAvailableTrue() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/auth/check-email/test.user+tag@subdomain.example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    @DisplayName("POST /api/auth/register - Should return GONE status with Clerk message")
    void register_ShouldReturnGoneWithMessage() throws Exception {
        // Arrange
        Map<String, String> registrationData = new HashMap<>();
        registrationData.put("username", "testuser");
        registrationData.put("email", "test@example.com");
        registrationData.put("password", "password123");

        String requestBody = objectMapper.writeValueAsString(registrationData);

        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.message").value("Registration is now handled by Clerk on the frontend"));
    }

    @Test
    @DisplayName("POST /api/auth/register - Should handle empty request body")
    void register_WithEmptyBody_ShouldReturnGone() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("POST /api/auth/login - Should return GONE status with Clerk message")
    void login_ShouldReturnGoneWithMessage() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        String requestBody = objectMapper.writeValueAsString(loginRequest);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.message").value("Login is now handled by Clerk on the frontend"));
    }

    @Test
    @DisplayName("POST /api/auth/login - Should handle different credential types")
    void login_WithDifferentCredentials_ShouldReturnGone() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("user@example.com");
        loginRequest.setPassword("SecurePassword!123");

        String requestBody = objectMapper.writeValueAsString(loginRequest);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("POST /api/auth/logout - Should return OK with logout message")
    void logout_ShouldReturnOkWithMessage() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logout handled by Clerk on frontend"));
    }

    @Test
    @DisplayName("POST /api/auth/logout - Should handle logout without body")
    void logout_WithoutBody_ShouldReturnOk() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("POST /api/auth/logout - Should handle multiple logout calls")
    void logout_MultipleTimesames_ShouldAlwaysReturnOk() throws Exception {
        // Act & Assert - First logout
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk());

        // Act & Assert - Second logout (should still work)
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logout handled by Clerk on frontend"));
    }
}
