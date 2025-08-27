# API Usage Guide & Reference

This guide explains the core concepts for using the CS203 REST API, including authentication, error handling, and best practices.

---

## 🚀 Live API Documentation (Swagger UI)

The complete and interactive reference for all API endpoints is provided by Swagger UI.

**When your backend application is running, access it here:**

### **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

The Swagger UI is the **single source of truth** for all endpoint details, including:
- Required parameters
- Request body structures
- Response examples
- Live "try it out" functionality

--- 

## 🔗 Base URL

All API endpoints are relative to the following base URL:

```
http://localhost:8080
```

## 🔐 Authentication

Most endpoints require JWT authentication. To authenticate your requests, you must first obtain a token from the login endpoint and then include it in the `Authorization` header for all subsequent requests.

**Authentication Flow:**

1.  **Register a user** using `POST /api/auth/register`.
2.  **Log in** using `POST /api/auth/login` with your credentials. The response will contain your JWT token.
3.  **Include the token** in the `Authorization` header for all protected endpoints:

    ```
    Authorization: Bearer YOUR_JWT_TOKEN
    ```

--- 

## 🚨 Error Responses

The API uses standard HTTP status codes to indicate the success or failure of a request.

### Common HTTP Status Codes

-   **200 OK** - Request was successful.
-   **201 Created** - A new resource was created successfully.
-   **400 Bad Request** - The request was invalid (e.g., missing required fields, validation error).
-   **401 Unauthorized** - The request requires authentication, but a valid JWT token was not provided.
-   **403 Forbidden** - The authenticated user does not have permission to access the resource.
-   **404 Not Found** - The requested resource could not be found.
-   **409 Conflict** - The request could not be completed due to a conflict, such as creating a user that already exists.
-   **500 Internal Server Error** - An unexpected error occurred on the server.

### Standard Error Response Format

When an error occurs, the response body will typically contain a JSON object with more details:

```json
{
  "error": "A descriptive error message",
  "timestamp": "2025-08-25T16:30:45.123Z",
  "status": 400,
  "path": "/api/endpoint-that-failed"
}
```

### Validation Errors

For validation failures (e.g., submitting a request with missing or invalid data), the error response will include a `details` array:

```json
{
  "error": "Validation failed",
  "details": [
    {
      "field": "title",
      "message": "Title is required"
    },
    {
      "field": "email",
      "message": "Email must be valid"
    }
  ]
}
```

---

## 🔧 Best Practices & Notes

-   **`Content-Type` Header**: For `POST` and `PUT` requests with a JSON body, always include the `Content-Type: application/json` header.
-   **HTTPS**: The current setup is for local development over HTTP. In a production environment, always use HTTPS.
-   **User Isolation**: The API enforces data ownership. Authenticated users can only access and modify their own resources (e.g., their own todos).
-   **Password Security**: User passwords are never stored in plain text. They are securely hashed using BCrypt.
