# Project Structure Guide: Understanding the CS203 Backend

This guide explains how the Spring Boot backend is organized using a **feature-based architecture** and what files you can safely modify.

## In This Guide

- [Overall Project Structure](#️-overall-project-structure)
- [Feature-Based Architecture](#-feature-based-architecture)
- [Component Types Explained](#-component-types-explained)
- [Files & Folders You CAN Touch](#-files--folders-you-can-touch)
- [Files & Folders You Can Touch with CAUTION](#️-files--folders-you-can-touch-with-caution)
- [Files & Folders You CANNOT Touch](#-files--folders-you-cannot-touch)
- [How to Extend the Project](#-how-to-extend-the-project)
- [Quick Reference Rules](#-quick-reference-rules)
- [Benefits of This Structure](#-benefits-of-this-structure)

---

## 🏗️ **Overall Project Structure**

```
backend/
├── src/main/java/app/
│   ├── Application.java              # Main application entry point
│   ├── config/                       # Global configuration classes
|   ├── entity/                       # Global entities
|   ├── entity/                       # Global entities
│   ├── exceptions/                   # Global exception handling
│   ├── features/                     # Feature-based modules (main development area)
│   │   ├── auth/                    # Authentication feature
│   │   │   ├── controller/          # Auth REST endpoints
│   │   │   └── dto/                 # Auth request/response objects
│   │   ├── todos/                   # Todo management feature
│   │   │   ├── Todo.java            # Todo entity
│   │   │   ├── TodoRepository.java  # Todo data access
│   │   │   ├── controller/          # Todo REST endpoints
│   │   │   └── dto/                 # Todo request/response objects
│   │   ├── users/                   # User management feature
│   │   │   ├── User.java            # User entity
│   │   │   ├── UserRepository.java  # User data access
│   │   │   ├── controller/          # User REST endpoints
│   │   │   └── dto/                 # User request/response objects
│   │   └── tariffs/                 # WITS API integration (if implemented)
│   │       ├── controller/          # Tariff REST endpoints
│   │       └── dto/                 # Tariff request/response objects
│   ├── security/                    # Security-related components (global)
│   ├── service/                     # Business logic for all features (global)
│   ├── test/                        # Test controllers (global)
│   └── utility/                     # Shared utilities (global)
├── src/main/resources/
│   ├── application.yml              # Spring Boot configuration
│   ├── static/                      # Static web assets
│   └── templates/                   # Server-side templates
├── src/test/java/                   # Test classes
├── target/                          # Build output (auto-generated)
├── pom.xml                          # Maven dependencies and build config
├── .env                            # Environment variables (not in git)
└── .gitignore                      # Git ignore rules
```

---

## 🎯 **Feature-Based Architecture**

### **Key Principle: Organize by Business Function, Not Technical Layer**

Instead of having separate folders for "controllers", "services", "repositories", we group everything related to a specific business feature together.

### **Pattern Consistency**

Both the root `app/` folder and individual `features/` follow the same organizational pattern:

| Folder Type   | Global Level (`app/`)       | Feature Level (`features/todo/`) | Purpose                     |
| ------------- | --------------------------- | -------------------------------- | --------------------------- |
| `config/`     | ✅ Global configuration     | ✅ Feature-specific config       | Configuration classes       |
| `controller/` | ❌ (use features)           | ✅ Feature REST endpoints        | HTTP request handlers       |
| `dto/`        | ❌ (use features)           | ✅ Feature data transfer         | Request/response objects    |
| `service/`    | ✅ **Centralized services** | ❌ (moved to global)             | Business logic layer        |
| `entity/`     | ✅ Global entities          | ❌ (use global)                  | JPA models, database tables |
| `exceptions/` | ✅ Global exceptions        | ✅ Feature exceptions            | Error handling              |
| `utility/`    | ✅ Shared utilities         | ✅ Feature utilities             | Helper functions            |

### **Decision Rule: Global vs Feature**

- **Global**: When multiple features need it
- **Feature**: When only that feature needs it

---

## 📋 **Component Types Explained**

### **1. Entities/Models** (`Feature.java`)

- **Purpose**: Represent database tables and business objects
- **Example**: `Todo.java`, `User.java`
- **Contains**: JPA annotations, field definitions, relationships

### **2. Repositories** (`FeatureRepository.java`)

- **Purpose**: Handle data access and database operations
- **Example**: `TodoRepository.java`, `UserRepository.java`
- **Contains**: JPA repository interfaces, custom queries

### **3. Controllers** (`controller/FeatureController.java`)

- **Purpose**: Handle HTTP requests and responses (REST API layer)
- **Example**: `TodoController.java` handles `/api/todos` endpoints
- **Contains**: `@RestController`, `@RequestMapping`, HTTP method handlers

### **4. DTOs** (`dto/`)

- **Purpose**: Data Transfer Objects for API requests and responses
- **Examples**:
  - `CreateTodoRequest.java` - for incoming todo creation data
  - `TodoResponse.java` - for outgoing todo data
- **Contains**: Plain Java objects with validation annotations

### **5. Services** (`service/FeatureService.java`)

- **Purpose**: Contains business logic and coordinates between layers. All services are now located in the global `app/service` folder.
- **Example**: `TodoService.java`, `UserService.java`
- **Contains**: `@Service` annotation, business rules, transaction management

---

## ✅ **Files & Folders You CAN Touch**

### **🎯 Primary Development Areas**

#### **`src/main/java/app/features/`**

- **What it is**: Feature-based business logic organization
- **Perfect for**: Adding new features (orders, notifications, etc.)
- **How to use**: Create new folders following the pattern: `features/your-feature/`

#### **`src/main/java/app/utility/`**

- **What it is**: Shared utility classes and helper functions
- **Perfect for**: Adding validation utils, constants, mappers, formatters
- **How to use**: Add files to appropriate subfolders: `constants/`, `validator/`, `mapper/`

#### **`src/main/java/app/exceptions/`**

- **What it is**: Custom exception classes and global error handling
- **Perfect for**: Adding new business-specific exceptions
- **How to use**: Create new exception classes, update `GlobalExceptionHandler.java`

#### **`src/main/java/app/test/`**

- **What it is**: Test controllers and development endpoints
- **Perfect for**: Adding test endpoints for development/debugging

#### **`src/main/resources/static/`**

- **What it is**: Static web assets served directly by Spring Boot
- **Perfect for**: Adding images, documentation, etc.

### **📚 Documentation**

- All files in the `docs/` folder
- Perfect for: API docs, setup guides, development notes

---

## ⚠️ **Files & Folders You Can Touch with CAUTION**

### **`pom.xml`**

- **When to touch**: Adding new dependencies, updating versions
- **Caution**: Can break builds for entire team
- **Best practice**: Test locally, get team review

### **`src/main/resources/application.yml`**

- **When to touch**: Adding new configuration properties
- **Caution**: Wrong values can prevent application startup
- **Best practice**: Use environment variables for secrets

### **`src/main/java/app/security/`**

- **When to touch**: Adding new security rules, modifying authentication logic
- **Caution**: Security vulnerabilities can expose entire application
- **Best practice**: Security changes require thorough testing

### **`src/main/java/app/config/`**

- **When to touch**: Adding new global configurations
- **Caution**: Can affect application startup and core functionality
- **Best practice**: Understand impact on entire system

### **`.env`**

- **When to touch**: Adding new environment variables for features
- **Caution**: Contains sensitive credentials
- **Best practice**: Never commit to Git, document new variables

---

## ❌ **Files & Folders You CANNOT Touch**

### **Build System**

- `mvnw` & `mvnw.cmd` - Maven wrapper scripts
- `.mvn/wrapper/` - Maven wrapper configuration
- `target/` - Build output directory (auto-generated)

### **Core Application**

- `Application.java` - Main entry point (application won't start if broken)

### **Generated/Runtime Files**

- `target/classes/` - Compiled Java classes
- `target/test-classes/` - Compiled test classes

---

## 🚀 **How to Extend the Project**

### **Adding a New Feature**

1.  **Create Feature Directory**:
    ```
    features/orders/                 # New feature
    ├── Order.java                   # Entity
    ├── OrderRepository.java         # Repository
    ├── controller/
    │   └── OrderController.java     # REST endpoints
    └── dto/
        ├── CreateOrderRequest.java  # Request DTO
        └── OrderResponse.java       # Response DTO
    ```
2.  **Create Service in Global Service Folder**:

    ```
    service/
    └── OrderService.java            # Business logic for the new feature
    ```

3.  **Follow Security Patterns**:

    ```java
    // Always link resources to users
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Always filter by user in repositories
    List<Order> findByUserOrderByCreatedAtDesc(User user);
    Optional<Order> findByIdAndUser(Long id, User user);
    ```

4.  **Follow Naming Conventions**:
    - `{Feature}Controller` - REST endpoints
    - `{Feature}Service` - Business logic (in `app/service`)
    - `{Feature}Repository` - Data access
    - `Create{Feature}Request` - Input DTOs
    - `{Feature}Response` - Output DTOs

### **When to Create Global Components**

- **Add to `config/`**: Application-wide configuration
- **Add to `security/`**: Authentication/authorization components
- **Add to `utility/`**: Helper functions used by multiple features
- **Add to `exceptions/`**: Custom exceptions that multiple features might throw

---

## 🎯 **Quick Reference Rules**

### **✅ Green Light (Safe to Modify)**

- Anything in `features/` for new business logic
- Utility classes in `utility/`
- Custom exceptions in `exceptions/`
- Test controllers in `test/`
- Documentation files

### **⚠️ Yellow Light (Touch with Caution)**

- `pom.xml` for dependency changes
- `application.yml` for configuration updates
- Security files in `security/` package
- Configuration files in `config/` package

### **🔴 Red Light (Never Touch)**

- Maven wrapper files
- Build output (`target/` folder)
- Core application entry point (`Application.java`)

### **🔍 When in Doubt**

1. If it's auto-generated → Don't touch
2. If it affects security → Ask senior developer
3. If it affects the entire team → Discuss first
4. If it's in your feature folder → You're safe to proceed

---

## 🏆 **Benefits of This Structure**

1. **Easy Navigation**: Related code is grouped together
2. **Clear Separation**: Each feature is self-contained
3. **Scalable**: Easy to add new features without affecting existing ones
4. **Team-Friendly**: Different developers can work on different features independently
5. **Maintainable**: Changes to one feature rarely affect others

**This structure ensures your codebase remains organized and maintainable as it grows! 🚀**
