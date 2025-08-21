# Project Structure Guide: Feature-Based Organization

This Spring Boot project follows a **feature-based architecture** that organizes code by business functionality rather than technical layers. This approach makes the codebase more maintainable, scalable, and easier to understand as the project grows.

## Overall Project Structure

```
src/main/java/com/cs203/
├── Application.java              # Main application entry point
├── config/                       # Global configuration classes
├── exceptions/                   # Global exception handling
├── features/                     # Feature-based modules
│   ├── auth/                    # Authentication feature
│   ├── products/                # Product management feature
│   ├── todos/                   # Todo management feature
│   └── users/                   # User management feature
├── security/                     # Security-related components
├── test/                        # Test controllers
└── utility/                     # Shared utilities
```

## Feature-Based Organization

Each feature under the `features/` directory contains all the components needed for that specific business functionality:

### Example: Todo Feature Structure

```
features/todos/
├── Todo.java                    # Entity/Model
├── TodoRepository.java          # Data access layer
├── controller/
│   └── TodoController.java      # REST endpoints
├── dto/
│   ├── CreateTodoRequest.java   # Request DTOs
│   └── TodoResponse.java        # Response DTOs
└── service/
    └── TodoService.java         # Business logic
```

### Example: User Feature Structure

```
features/users/
├── User.java                    # User entity
├── UserRepository.java          # User data access
├── controller/
│   └── UserController.java      # User API endpoints
├── dto/
│   ├── UserRegistrationRequest.java
│   └── UserRegistrationResponse.java
└── service/
    └── UserService.java         # User business logic
```

## Component Types Explained

### 1. **Entities/Models** (`Feature.java`)

- **Purpose**: Represent database tables and business objects
- **Example**: `Todo.java`, `User.java`, `Product.java`
- **Contains**: JPA annotations, field definitions, relationships

### 2. **Repositories** (`FeatureRepository.java`)

- **Purpose**: Handle data access and database operations
- **Example**: `TodoRepository.java`, `UserRepository.java`
- **Contains**: JPA repository interfaces, custom queries

### 3. **Controllers** (`controller/FeatureController.java`)

- **Purpose**: Handle HTTP requests and responses (REST API layer)
- **Example**: `TodoController.java` handles `/api/todos` endpoints
- **Contains**: `@RestController`, `@RequestMapping`, HTTP method handlers

### 4. **DTOs** (`dto/`)

- **Purpose**: Data Transfer Objects for API requests and responses
- **Examples**:
  - `CreateTodoRequest.java` - for incoming todo creation data
  - `TodoResponse.java` - for outgoing todo data
- **Contains**: Plain Java objects with validation annotations

### 5. **Services** (`service/FeatureService.java`)

- **Purpose**: Contains business logic and coordinates between layers
- **Example**: `TodoService.java`, `UserService.java`
- **Contains**: `@Service` annotation, business rules, transaction management
- **External APIs**: Can include external API calls when they're core to the feature's business logic
- **When to separate**: Move external API calls to global services only when multiple features need the same external API

## Global Components

### Configuration (`config/`)

- **Purpose**: Application-wide configuration classes
- **Example**: `SecurityConfig.java` - configures Spring Security
- **When to use**: For cross-cutting concerns that affect multiple features

### Security (`security/`)

- **Purpose**: Authentication and authorization components
- **Examples**:
  - `JwtUtils.java` - JWT token handling
  - `JwtAuthenticationFilter.java` - request filtering
- **When to use**: For security-related functionality used across features

### Exceptions (`exceptions/`)

- **Purpose**: Global error handling and custom exceptions
- **Examples**:
  - `GlobalExceptionHandler.java` - handles all application exceptions
  - `DuplicateResourceException.java` - custom business exception

### Utilities (`utility/`)

- **Purpose**: Shared helper classes and constants
- **Examples**:
  - `constants/ApiConstants.java` - API-related constants
  - `mapper/UserMapper.java` - object mapping utilities
  - `validator/ValidationUtils.java` - common validation logic

## External API Integration Strategy

### In Feature Services (Recommended Start)

Keep external API calls within feature services when:

- The API call is core to that feature's business logic
- It's tightly coupled to the feature's data operations
- Only that feature needs the external API

```java
@Service
public class TodoService {
    private final TodoRepository todoRepository;
    private final RestTemplate restTemplate;

    public List<TodoResponse> getTodosWithWeather(User user) {
        List<Todo> todos = todoRepository.findByUser(user);
        // External API call integrated in business logic
        WeatherData weather = restTemplate.getForObject("weather-api", WeatherData.class);
        return combineWithWeather(todos, weather);
    }
}
```

### In Global Services (When Needed)

Create global services when multiple features need the same external API:

```
src/main/java/com/cs203/services/
├── WeatherApiService.java       # When multiple features need weather
├── PaymentApiService.java       # When multiple features need payments
└── NotificationApiService.java  # When multiple features need notifications
```

## How to Expand the Project

When adding new features, follow this pattern:

### 1. Create a New Feature Directory

```
features/orders/                 # New feature
├── Order.java                   # Entity
├── OrderRepository.java         # Repository
├── controller/
│   └── OrderController.java     # REST endpoints
├── dto/
│   ├── CreateOrderRequest.java  # Request DTO
│   └── OrderResponse.java       # Response DTO
└── service/
    └── OrderService.java        # Business logic
```

### 2. Feature Guidelines

- **Keep related functionality together**: All order-related code goes in `features/orders/`
- **Minimize cross-feature dependencies**: Features should be as independent as possible
- **Use shared utilities**: Common functionality goes in `utility/` or `config/`
- **Follow naming conventions**: `{Feature}Controller`, `{Feature}Service`, etc.

### 3. When to Create Global Components

- **Add to `config/`**: When you need application-wide configuration
- **Add to `security/`**: For authentication/authorization components
- **Add to `utility/`**: For helper functions used by multiple features
- **Add to `exceptions/`**: For custom exceptions that multiple features might throw

## Benefits of This Structure

1. **Easy Navigation**: Related code is grouped together
2. **Clear Separation**: Each feature is self-contained
3. **Scalable**: Easy to add new features without affecting existing ones
4. **Team-Friendly**: Different developers can work on different features independently
5. **Maintainable**: Changes to one feature rarely affect others

## Example: Adding a New "Notifications" Feature

```
features/notifications/
├── Notification.java            # Notification entity
├── NotificationRepository.java  # Data access
├── controller/
│   └── NotificationController.java
├── dto/
│   ├── CreateNotificationRequest.java
│   └── NotificationResponse.java
└── service/
    └── NotificationService.java
```

This structure ensures your codebase remains organized and maintainable as it grows!
