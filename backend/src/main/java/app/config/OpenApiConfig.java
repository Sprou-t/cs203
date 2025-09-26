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
@OpenAPIDefinition(info = @Info(title = "CS203 International Trade API", version = "1.0.0", description = """
        ## Comprehensive REST API for International Trade Management

        This API provides a complete solution for calculating and managing international trade costs including:

        ### **Authentication**
        - **Clerk Integration** - Modern authentication via Clerk service
        - **JWT Security** - Protected endpoints with JWT tokens

        ### **Trade Calculations**
        - **Tariff Calculator** - Calculate duties based on HTS codes and trade agreements
        - **Customs Calculator** - Determine customs duties and taxes
        - **Freight Calculator** - Calculate shipping costs and transit times
        - **Insurance Calculator** - Calculate insurance premiums for shipments
        - **Currency Converter** - Handle multiple currency conversions

        ### **Geographic Data**
        - **Country Information** - Access to comprehensive country data
        - **Coordinate Services** - Geographic positioning and distance calculations

        ### **System Monitoring**
        - Health checks and system diagnostics
        - Performance monitoring endpoints

        ---

        ## Getting Started

        1. **Authentication**: Use Clerk for user registration and login
        2. **Authorization**: Click 'Authorize' above and enter your JWT token
        3. **Trade Calculations**: Use the calculation endpoints with appropriate parameters
        4. **Country Data**: Access geographic and trade information

        ## API Groups

        - **Authentication**: `/api/auth/*`
        - **Trade Calculations**: `/api/v1/tariffs/*`, `/api/v1/customs/*`, `/api/v1/freight/*`, `/api/v1/insurance/*`
        - **Currency**: `/api/v1/currency/*`
        - **Countries**: `/api/v1/countries/*`
        - **System**: `/actuator/health/*`, `/api/admin/*`

        **Note**: All endpoints require authentication except health checks and public data endpoints.
        """, contact = @Contact(name = "CS203 Development Team", url = "https://github.com/Sprou-t/cs203", email = "cs203-team@smu.edu.sg")), security = @SecurityRequirement(name = "JWT Authentication"), servers = @Server(url = "http://localhost:8080", description = "Development Server"))
@SecurityScheme(name = "JWT Authentication", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT", description = """
        **Authentication with Clerk JWT tokens**

        This API uses Clerk for authentication. To get a JWT token:

        1. **Register/Login via Frontend**: Use the Clerk authentication on the frontend application
        2. **Get Token**: The frontend will automatically handle token management
        3. **Use Token**: The token will be automatically included in API requests

        **For Manual Testing:**
        1. Log in to the frontend application
        2. Open browser developer tools (F12)
        3. Check the Authorization header in API requests
        4. Copy the token value (everything after 'Bearer ')
        5. Click 'Authorize' above and paste the token

        **Token Format:** `Bearer {your-jwt-token-here}`
        """)
public class OpenApiConfig {

    // Spring Boot 3 + SpringDoc automatically configures OpenAPI
    // No additional beans needed - annotations above handle everything

}