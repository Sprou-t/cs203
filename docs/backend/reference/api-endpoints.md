# API Endpoints Reference

Complete reference for all REST API endpoints in the CS203 Spring Boot application.

## 🔗 **Base URL**

```
http://localhost:8080
```

## 🔐 **Authentication**

Most endpoints require JWT authentication. Include the token in the Authorization header:

```
Authorization: Bearer YOUR_JWT_TOKEN
```

Get your JWT token by logging in through `/api/auth/login`.

---

## 👤 **Authentication Endpoints**

### **Register User**

```http
POST /api/auth/register
```

**Request Body:**

```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "securepass123"
}
```

**Response (201 Created):**

```json
{
  "message": "User registered successfully",
  "username": "john_doe"
}
```

**Response (409 Conflict):**

```json
{
  "error": "Username already exists"
}
```

### **Login User**

```http
POST /api/auth/login
```

**Request Body:**

```json
{
  "username": "john_doe",
  "password": "securepass123"
}
```

**Response (200 OK):**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "USER"
}
```

**Response (401 Unauthorized):**

```json
{
  "error": "Invalid username or password"
}
```

### **Logout User**

```http
POST /api/auth/logout
```

**Headers:**

```
Authorization: Bearer YOUR_JWT_TOKEN
```

**Response (200 OK):**

```json
{
  "message": "Logged out successfully"
}
```

---

## 📝 **Todo Endpoints**

All todo endpoints require JWT authentication.

### **Get User's Todos**

```http
GET /api/todos
```

**Headers:**

```
Authorization: Bearer YOUR_JWT_TOKEN
```

**Query Parameters (Optional):**

- `completed` - Filter by completion status (true/false)

**Examples:**

```bash
# Get all todos
GET /api/todos

# Get only completed todos
GET /api/todos?completed=true

# Get only incomplete todos
GET /api/todos?completed=false
```

**Response (200 OK):**

```json
[
  {
    "id": 1,
    "title": "Learn Spring Boot",
    "description": "Complete the todo feature implementation",
    "completed": false,
    "createdAt": "2025-08-25T10:30:00",
    "username": "john_doe"
  },
  {
    "id": 2,
    "title": "Write Documentation",
    "description": "Document all API endpoints",
    "completed": true,
    "createdAt": "2025-08-24T14:20:00",
    "username": "john_doe"
  }
]
```

### **Create Todo**

```http
POST /api/todos
```

**Headers:**

```
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json
```

**Request Body:**

```json
{
  "title": "New Todo Item",
  "description": "Optional description of the todo"
}
```

**Response (201 Created):**

```json
{
  "id": 3,
  "title": "New Todo Item",
  "description": "Optional description of the todo",
  "completed": false,
  "createdAt": "2025-08-25T15:45:00",
  "username": "john_doe"
}
```

### **Update Todo**

```http
PUT /api/todos/{id}
```

**Headers:**

```
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json
```

**Request Body:**

```json
{
  "title": "Updated Todo Title",
  "description": "Updated description"
}
```

**Response (200 OK):**

```json
{
  "id": 1,
  "title": "Updated Todo Title",
  "description": "Updated description",
  "completed": false,
  "createdAt": "2025-08-25T10:30:00",
  "username": "john_doe"
}
```

### **Toggle Todo Completion**

```http
PATCH /api/todos/{id}/toggle
```

**Headers:**

```
Authorization: Bearer YOUR_JWT_TOKEN
```

**Response (200 OK):**

```json
{
  "id": 1,
  "title": "Learn Spring Boot",
  "description": "Complete the todo feature implementation",
  "completed": true,
  "createdAt": "2025-08-25T10:30:00",
  "username": "john_doe"
}
```

### **Delete Todo**

```http
DELETE /api/todos/{id}
```

**Headers:**

```
Authorization: Bearer YOUR_JWT_TOKEN
```

**Response (200 OK):**

```json
{
  "message": "Todo deleted successfully"
}
```

**Response (404 Not Found):**

```json
{
  "error": "Todo not found or access denied"
}
```

---

## 📊 **Trade Data Endpoints (WITS API)**

All tariff endpoints require JWT authentication.

### **Get Tariff Data**

```http
GET /api/tariffs/data
```

**Headers:**

```
Authorization: Bearer YOUR_JWT_TOKEN
```

**Query Parameters:**

- `datasource` - Data source (default: "TRAINS")
- `reporter` - Reporter country code (required, e.g., "USA")
- `year` - Year (required, e.g., "2020")
- `partner` - Partner country code (default: "ALL")
- `product` - Product code (default: "ALL")

**Example:**

```bash
GET /api/tariffs/data?reporter=USA&partner=CHN&year=2020
```

**Response (200 OK):**

```json
{
  "data": [
    {
      "country": "United States",
      "year": "2020",
      "partner": "China",
      "tariff": 7.5,
      "productcode": "010121",
      "partnercode": "CHN",
      "countrycode": "USA",
      "productdescription": "Live horses",
      "partnerdescription": "China",
      "countrydescription": "United States",
      "unit": "Percent",
      "tarifftype": "MFN"
    }
  ],
  "status": "success",
  "message": "Data retrieved successfully"
}
```

### **Get Tariff Data (Simple)**

```http
GET /api/tariffs/simple
```

**Headers:**

```
Authorization: Bearer YOUR_JWT_TOKEN
```

**Query Parameters:**

- `country` - Country code (required)
- `partner` - Partner country (default: "ALL")
- `product` - Product code (default: "ALL")
- `year` - Year (required)

### **Query Tariff Data (POST)**

```http
POST /api/tariffs/query
```

**Headers:**

```
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json
```

**Request Body:**

```json
{
  "reporter": "USA",
  "year": "2020",
  "partner": "CHN",
  "product": "ALL",
  "datasource": "TRAINS"
}
```

### **Get Available Countries**

```http
GET /api/tariffs/countries
```

**No authentication required.**

**Response (200 OK):**

```json
[
  {
    "code": "USA",
    "name": "United States"
  },
  {
    "code": "CHN",
    "name": "China"
  }
]
```

---

## 🏥 **Health Check Endpoints**

### **Application Health**

```http
GET /api/test/health
```

**No authentication required.**

**Response (200 OK):**

```json
{
  "status": "OK",
  "message": "Application is running",
  "timestamp": "2025-08-25T16:30:45.123Z",
  "uptime": "2 hours 15 minutes"
}
```

---

## 🚨 **Error Responses**

### **Common HTTP Status Codes**

- **200 OK** - Request successful
- **201 Created** - Resource created successfully
- **400 Bad Request** - Invalid request data
- **401 Unauthorized** - Missing or invalid JWT token
- **403 Forbidden** - Insufficient permissions
- **404 Not Found** - Resource not found or access denied
- **409 Conflict** - Resource already exists (e.g., duplicate username)
- **500 Internal Server Error** - Server error

### **Error Response Format**

```json
{
  "error": "Error message describing what went wrong",
  "timestamp": "2025-08-25T16:30:45.123Z",
  "status": 400,
  "path": "/api/todos"
}
```

### **Validation Errors**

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

## 🧪 **Testing with Postman**

### **1. Create Environment**

Set up Postman environment variables:

- `base_url` = `http://localhost:8080`
- `jwt_token` = `(empty initially)`

### **2. Authentication Flow**

1. **Register** → Save username/password
2. **Login** → Copy JWT token to `jwt_token` variable
3. **Use token** → Add `Authorization: Bearer {{jwt_token}}` to requests

### **3. Sample Collection**

```json
{
  "info": {
    "name": "CS203 API Collection"
  },
  "item": [
    {
      "name": "Health Check",
      "request": {
        "method": "GET",
        "url": "{{base_url}}/api/test/health"
      }
    },
    {
      "name": "Register User",
      "request": {
        "method": "POST",
        "url": "{{base_url}}/api/auth/register",
        "body": {
          "mode": "raw",
          "raw": "{\n  \"username\": \"testuser\",\n  \"email\": \"test@example.com\",\n  \"password\": \"password123\"\n}"
        }
      }
    }
  ]
}
```

---

## 🔧 **Rate Limiting & Best Practices**

### **API Limits**

- **WITS API:** External API may have rate limits
- **Authentication:** JWT tokens expire after 24 hours
- **Request Size:** Maximum 10MB request body

### **Best Practices**

1. **Always include Content-Type** for POST/PUT requests
2. **Handle errors gracefully** - check status codes
3. **Store JWT tokens securely** - never log or expose them
4. **Use HTTPS in production** - current setup is HTTP for development
5. **Validate input data** - API validates but frontend should too

### **Security Notes**

- **User Isolation:** Users can only access their own todos
- **JWT Expiration:** Tokens expire automatically
- **Password Security:** Passwords are BCrypt hashed
- **SQL Injection Prevention:** JPA/Hibernate provides protection

---

**Need help with API integration? Check the [API Integration Guide](../guides/api-integration.md)! 🚀**
