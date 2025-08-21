# Setup Guide: JWT Authentication & Security Infrastructure

This guide explains how the JWT authentication system and security infrastructure is set up in the project. Once this is configured, you can build features on top of it.

---

## 🔐 **JWT Authentication Infrastructure**

### **File: `src/main/java/com/cs203/security/JwtUtils.java`**

**Purpose**: Core JWT token operations - creation, validation, and parsing.

**Key Points**:

- **Lines 15-16**: Loads JWT secret and expiration from `application.yml`
- **generateJwtToken()**: Creates JWT with username, issued time, and 24-hour expiration
- **validateJwtToken()**: Validates token and catches specific JWT exceptions
- **getUsernameFromJwtToken()**: Extracts username from valid tokens

**Why Important**: This is the foundation - all token operations go through this utility.

### **File: `src/main/java/com/cs203/security/JwtAuthenticationFilter.java`**

**Purpose**: Intercepts every HTTP request to check for valid JWT tokens.

**Key Flow**:

1. **Line 28**: Extracts JWT from `Authorization: Bearer <token>` header
2. **Line 29**: Validates token using `JwtUtils`
3. **Line 30**: Gets username from token
4. **Line 32**: Loads full user details from database
5. **Line 37**: Sets authentication in Spring Security context
6. **Line 42**: Continues to next filter/controller

**Why Important**: This makes authentication automatic - controllers just get the authenticated user.

### **Boilerplate Files** (Don't Need to Touch):

- **`JwtAuthenticationEntryPoint.java`**: Returns 401 errors for unauthenticated requests
- **`UserDetailsServiceImpl.java`**: Loads user data for Spring Security (standard implementation)
- **`UserPrincipal.java`**: Wraps User entity for Spring Security (standard implementation)

---

## 🔒 **Security Configuration**

### **File: `src/main/java/com/cs203/config/SecurityConfig.java`**

**Purpose**: Configures what endpoints require authentication and how security works.

**Critical Configuration**:

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/auth/**").permitAll()     // Public: login, register
    .requestMatchers("/api/test/health").permitAll() // Public: health check
    .anyRequest().authenticated()                    // Everything else needs auth
)
```

**Key Points**:

- **Line 27**: Disables CSRF (not needed for stateless APIs)
- **Line 28**: No server-side sessions (stateless)
- **Line 31-33**: Defines public vs protected endpoints
- **Line 35**: Adds JWT filter to check tokens before Spring's default filter

**Why Important**: This controls what's public vs protected in your entire application.

---

## 👤 **User Management Foundation**

### **File: `src/main/java/com/cs203/features/users/User.java`**

**Purpose**: User entity that represents users in the database.

**Key Fields**:

- **Username**: Unique identifier, used in JWT tokens
- **Email**: Unique, validated email address
- **Password**: BCrypt encrypted (never stored in plain text)
- **Role**: USER or ADMIN (defaults to USER)

**Why Important**: This is linked to every user-created resource (like todos).

### **File: `src/main/java/com/cs203/features/users/service/UserService.java`**

**Purpose**: Handles user registration logic.

**Key Operations**:

- **Lines 22-24**: Checks username uniqueness
- **Lines 27-29**: Checks email uniqueness
- **Line 35**: Encrypts password with BCrypt
- **Line 39**: Saves user to database

**Why Important**: This creates users that can then authenticate and own resources.

### **File: `src/main/java/com/cs203/features/users/UserRepository.java`**

**Purpose**: Database operations for User entity (boilerplate JPA repository).

---

## 🔑 **Authentication Endpoints**

### **File: `src/main/java/com/cs203/features/auth/controller/AuthController.java`**

**Purpose**: Provides `/api/auth/login`, `/api/auth/register`, `/api/auth/logout` endpoints.

**Registration Flow** (`/api/auth/register`):

1. Validates request data (username, email, password)
2. Calls `UserService.registerUser()`
3. Returns 201 CREATED or 409 CONFLICT (if duplicate)

**Login Flow** (`/api/auth/login`):

1. **Lines 80-82**: Spring Security validates username/password against database
2. **Line 85**: Generates JWT token with `JwtUtils`
3. **Lines 91-97**: Returns token + user details

**Logout Flow** (`/api/auth/logout`):

- Currently just validates token exists
- **Note**: Real logout would require token blacklisting (not implemented)

### **DTOs** (Boilerplate):

- **`LoginRequest.java`**: Username + password structure
- **`AuthResponse.java`**: Token + user details response structure

---

## 🛡️ **Complete Security Flow**

### **How a Request is Processed**:

1. **Request arrives**: `POST /api/todos` with `Authorization: Bearer <token>`

2. **JwtAuthenticationFilter** (runs first):

   - Extracts token from header
   - Validates token with `JwtUtils`
   - Loads user from database
   - Sets authentication in Spring Security context

3. **SecurityConfig** (runs second):

   - Checks if `/api/todos` requires authentication (it does)
   - Since user is authenticated, allows request to continue

4. **Controller** (runs third):
   - Method executes normally
   - Can get current user via `SecurityContextHolder.getContext().getAuthentication()`

### **Critical Security Points**:

- **JWT secret**: Must be kept secure (loaded from environment variable)
- **Password encryption**: Uses BCrypt (configured in SecurityConfig)
- **Stateless**: No server-side sessions, everything is in the JWT token
- **User ownership**: Features must check that users only access their own data

---

## 🚀 **What's Ready to Use**

After this setup, you have:

✅ **User registration** (`/api/auth/register`)  
✅ **User login** (`/api/auth/login`) - returns JWT token  
✅ **Automatic authentication** - JWT filter handles everything  
✅ **Protected endpoints** - any endpoint outside `/api/auth/**` requires valid token  
✅ **Current user access** - controllers can get the authenticated user  
✅ **Database integration** - users are stored and validated against PostgreSQL

You can now build features on top of this foundation!
