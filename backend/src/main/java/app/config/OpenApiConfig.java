package app.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger configuration for the CS203 API documentation.
 * 
 * This configuration:
 * - Sets up interactive API documentation at /swagger-ui.html
 * - Configures JWT authentication for protected endpoints
 * - Provides comprehensive API information and contact details
 * 
 * Access the Swagger UI at: http://localhost:8080/swagger-ui.html
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "CS203 Spring Boot API",
        version = "1.0.0",
        description = """
            Comprehensive REST API for the CS203 project featuring:
            
            🔐 **JWT Authentication** - Secure user registration and login
            📝 **Todo Management** - Full CRUD operations for user todos
            📊 **Trade Data Integration** - Access to WITS API for tariff information
            🏥 **Health Monitoring** - System status and diagnostics
            
            **Getting Started:**
            1. Register a new user account via /api/auth/register
            2. Login to get your JWT token via /api/auth/login
            3. Use the 'Authorize' button above to set your Bearer token
            4. Explore and test all protected endpoints
            
            **Security:** All endpoints (except auth and health) require JWT authentication.
            """,
        contact = @Contact(
            name = "CS203 Development Team",
            url = "https://github.com/Sprou-t/cs203"
        )
    ),
    security = @SecurityRequirement(name = "JWT Authentication")
)
@SecurityScheme(
    name = "JWT Authentication",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = """
        Enter your JWT token in the format: **Bearer {token}**
        
        To get a token:
        1. Use /api/auth/register to create an account
        2. Use /api/auth/login to get your JWT token
        3. Copy the token value (without 'Bearer' prefix)
        4. Click 'Authorize' and paste the token
        """
)
public class OpenApiConfig {
    
    // Spring Boot 3 + SpringDoc automatically configures OpenAPI
    // No additional beans needed - annotations above handle everything
    
}