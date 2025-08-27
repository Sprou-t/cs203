# Swagger API Documentation Guide

## In This Guide

- [Overview](#overview)
- [Basic Annotations](#basic-annotations)
- [Controller-Level Documentation](#controller-level-documentation)
- [Method-Level Documentation](#method-level-documentation)
- [Request/Response Documentation](#requestresponse-documentation)
- [Error Handling Documentation](#error-handling-documentation)
- [Best Practices](#best-practices)
- [Examples from Our Codebase](#examples-from-our-codebase)

## Overview

This guide covers how to use Swagger annotations to document our Spring Boot REST APIs. Our project uses `springdoc-openapi` which automatically generates OpenAPI 3.0 documentation from these annotations.

The Swagger UI is available at: `http://localhost:8080/swagger-ui.html`

## Basic Annotations

### Core Annotations

- `@Tag` - Groups related operations together
- `@Operation` - Describes an API operation (endpoint)
- `@ApiResponse` - Describes possible responses
- `@Parameter` - Describes request parameters
- `@RequestBody` - Describes request body
- `@Schema` - Describes data models/DTOs

## Controller-Level Documentation

Use `@Tag` at the controller level to group related endpoints:

```java
@RestController
@RequestMapping("/api/todos")
@Tag(name = "Todo Management", description = "Operations related to todo items")
public class TodoController {
    // controller methods...
}
```

## Method-Level Documentation

### Basic Method Documentation

```java
@PostMapping
@Operation(
    summary = "Create a new todo",
    description = "Creates a new todo item for the authenticated user"
)
@ApiResponses(value = {
    @ApiResponse(
        responseCode = "201",
        description = "Todo created successfully",
        content = @Content(schema = @Schema(implementation = TodoResponse.class))
    ),
    @ApiResponse(
        responseCode = "400",
        description = "Invalid input data",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    ),
    @ApiResponse(
        responseCode = "401",
        description = "User not authenticated"
    )
})
public ResponseEntity<?> createTodo(@Valid @RequestBody CreateTodoRequest request) {
    // method implementation...
}
```

### GET Endpoints with Parameters

```java
@GetMapping
@Operation(
    summary = "Get user's todos",
    description = "Retrieves all todos for the authenticated user, optionally filtered by completion status"
)
@ApiResponses(value = {
    @ApiResponse(
        responseCode = "200",
        description = "Todos retrieved successfully",
        content = @Content(schema = @Schema(implementation = TodoResponse.class))
    ),
    @ApiResponse(
        responseCode = "401",
        description = "User not authenticated"
    )
})
public ResponseEntity<List<TodoResponse>> getUserTodos(
        @Parameter(
            description = "Filter by completion status (true for completed, false for pending)",
            example = "true"
        )
        @RequestParam(value = "completed", required = false) Boolean completed) {
    // method implementation...
}
```

### PUT/DELETE Endpoints with Path Variables

```java
@PutMapping("/{id}/toggle")
@Operation(
    summary = "Toggle todo completion",
    description = "Toggles the completion status of a specific todo item"
)
@ApiResponses(value = {
    @ApiResponse(
        responseCode = "200",
        description = "Todo status updated successfully",
        content = @Content(schema = @Schema(implementation = TodoResponse.class))
    ),
    @ApiResponse(
        responseCode = "404",
        description = "Todo not found or user not authorized"
    ),
    @ApiResponse(
        responseCode = "401",
        description = "User not authenticated"
    )
})
public ResponseEntity<?> toggleTodoCompletion(
        @Parameter(
            description = "ID of the todo to toggle",
            required = true,
            example = "1"
        )
        @PathVariable Long id) {
    // method implementation...
}
```

## Request/Response Documentation

### Documenting DTOs

Add `@Schema` annotations to your DTO classes:

```java
@Schema(description = "Request to create a new todo item")
public class CreateTodoRequest {

    @Schema(
        description = "Title of the todo item",
        example = "Complete project documentation",
        required = true,
        maxLength = 255
    )
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;

    @Schema(
        description = "Detailed description of the todo item",
        example = "Write comprehensive documentation for the REST API endpoints",
        maxLength = 1000
    )
    @Size(max = 1000, message = "Description must be less than 1000 characters")
    private String description;

    // constructors, getters, setters...
}
```

### Response DTOs

```java
@Schema(description = "Todo item response")
public class TodoResponse {

    @Schema(description = "Unique identifier of the todo", example = "1")
    private Long id;

    @Schema(description = "Title of the todo", example = "Complete project documentation")
    private String title;

    @Schema(description = "Description of the todo", example = "Write comprehensive documentation")
    private String description;

    @Schema(description = "Completion status", example = "false")
    private Boolean completed;

    @Schema(description = "Creation timestamp", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp", example = "2024-01-15T14:20:00")
    private LocalDateTime updatedAt;

    @Schema(description = "Username of the todo owner", example = "john_doe")
    private String username;

    // constructors, getters, setters...
}
```

## Error Handling Documentation

Create a standard error response DTO:

```java
@Schema(description = "Standard error response")
public class ErrorResponse {

    @Schema(description = "Error message", example = "Todo not found")
    private String error;

    @Schema(description = "HTTP status code", example = "404")
    private int status;

    @Schema(description = "Timestamp of the error", example = "2024-01-15T10:30:00")
    private LocalDateTime timestamp;

    // constructors, getters, setters...
}
```

## Best Practices

### 1. Consistent Response Codes

Use standard HTTP status codes consistently:

- `200` - OK (GET, PUT success)
- `201` - Created (POST success)
- `204` - No Content (DELETE success)
- `400` - Bad Request (validation errors)
- `401` - Unauthorized (authentication required)
- `403` - Forbidden (insufficient permissions)
- `404` - Not Found (resource doesn't exist)
- `500` - Internal Server Error (unexpected errors)

### 2. Meaningful Descriptions

- Use clear, concise summaries
- Provide detailed descriptions when needed
- Include examples for parameters and responses

### 3. Group Related Operations

Use `@Tag` to group related endpoints logically:

- User Management
- Todo Management
- Authentication
- Admin Operations

### 4. Document All Possible Responses

Include documentation for both success and error scenarios.

### 5. Use Examples

Provide realistic examples for:

- Request parameters
- Request bodies
- Response bodies
- Error messages

## Examples from Our Codebase

### Complete Todo Controller Example

Here's how our `TodoController` should be documented:

```java
@RestController
@RequestMapping("/api/todos")
@Tag(name = "Todo Management", description = "CRUD operations for todo items")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class TodoController {

    @PostMapping
    @Operation(
        summary = "Create a new todo",
        description = "Creates a new todo item for the authenticated user"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Todo created successfully",
            content = @Content(schema = @Schema(implementation = TodoResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid input data"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "User not authenticated"
        )
    })
    public ResponseEntity<?> createTodo(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Todo creation request",
                required = true,
                content = @Content(schema = @Schema(implementation = CreateTodoRequest.class))
            )
            @Valid @RequestBody CreateTodoRequest request) {
        // implementation...
    }

    // Other methods with similar documentation...
}
```

## Testing Your Documentation

1. Start your Spring Boot application
2. Navigate to `http://localhost:8080/swagger-ui.html`
3. Verify that:
   - All endpoints are grouped correctly
   - Descriptions are clear and helpful
   - Examples are realistic
   - All response codes are documented
   - Request/response schemas are complete

## Maintenance

- Update Swagger annotations when you modify endpoints
- Add documentation for new endpoints immediately
- Review and update examples periodically
- Ensure error responses are consistent across all endpoints

## Additional Resources

- [OpenAPI 3.0 Specification](https://swagger.io/specification/)
- [Springdoc OpenAPI Documentation](https://springdoc.org/)
- [Swagger Annotations Guide](https://github.com/swagger-api/swagger-core/wiki/Swagger-2.X---Annotations)
