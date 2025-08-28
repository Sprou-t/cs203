# Usage Guide: Building Features with Authentication

This guide shows you exactly how to build new features (like the todo app) that work with the existing authentication system. Follow these patterns to create protected endpoints and user-owned resources.

## In This Guide

- [Building a Todo Feature (Complete Example)](#-building-a-todo-feature-complete-example)
- [Security Patterns](#-security-patterns)
- [Quick Reference Checklist](#-quick-reference-checklist)
- [Common Patterns](#-common-patterns)
- [Testing Your Feature](#-testing-your-feature)
- [Next Steps](#-next-steps)

---

## 🎯 **Building a Todo Feature (Complete Example)**

### **Step 1: Create the Entity**

**File: `src/main/java/app/features/todos/Todo.java`**

```java
@Entity
@Table(name = "todos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Todo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Boolean completed = false;

    // 🔐 CRITICAL: Link to user (ownership)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Auto-timestamps
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
```

**Key Points**:

- **User relationship**: Every todo belongs to a user (line with `@ManyToOne`)
- **Required fields**: Title is required, completed defaults to false
- **Auto-timestamps**: CreatedAt is set automatically

### **Step 2: Create the Repository**

**File: `src/main/java/app/features/todos/TodoRepository.java`**

```java
@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    // 🔐 SECURITY: Only find todos that belong to the user
    List<Todo> findByUserOrderByCreatedAtDesc(User user);
    List<Todo> findByUserAndCompletedOrderByCreatedAtDesc(User user, Boolean completed);
    Optional<Todo> findByIdAndUser(Long id, User user);
}
```

**Key Points**:

- **User filtering**: All queries include the user parameter
- **Security**: `findByIdAndUser()` ensures users can only access their own todos

### **Step 3: Create DTOs**

**Request DTO: `src/main/java/app/features/todos/dto/CreateTodoRequest.java`**

```java
public class CreateTodoRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    // Constructor, getters, setters...
}
```

**Response DTO: `src/main/java/app/features/todos/dto/TodoResponse.java`**

```java
public class TodoResponse {
    private Long id;
    private String title;
    private String description;
    private Boolean completed;
    private LocalDateTime createdAt;
    private String username; // Who owns this todo

    // Constructor, getters, setters...
}
```

### **Step 4: Create the Service (Business Logic)**

**File: `src/main/java/app/service/TodoService.java`**

```java
@Service
@Transactional
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoResponse createTodo(CreateTodoRequest request, User user) {
        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setUser(user); // 🔐 CRITICAL: Link to authenticated user
        todo.setCompleted(false);

        Todo savedTodo = todoRepository.save(todo);
        return convertToResponse(savedTodo);
    }

    public List<TodoResponse> getUserTodos(User user) {
        List<Todo> todos = todoRepository.findByUserOrderByCreatedAtDesc(user);
        return todos.stream()
                   .map(this::convertToResponse)
                   .collect(Collectors.toList());
    }

    public TodoResponse toggleTodoCompletion(Long todoId, User user) {
        // 🔐 SECURITY: Only find todo if it belongs to this user
        Todo todo = todoRepository.findByIdAndUser(todoId, user)
                .orElseThrow(() -> new RuntimeException("Todo not found or access denied"));

        todo.setCompleted(!todo.getCompleted());
        Todo savedTodo = todoRepository.save(todo);
        return convertToResponse(savedTodo);
    }

    private TodoResponse convertToResponse(Todo todo) {
        return new TodoResponse(
            todo.getId(),
            todo.getTitle(),
            todo.getDescription(),
            todo.getCompleted(),
            todo.getCreatedAt(),
            todo.getUser().getUsername()
        );
    }
}
```

**Key Security Patterns**:

- **Always pass user**: Every service method takes the authenticated user
- **Link to user**: When creating, set `todo.setUser(user)`
- **Filter by user**: When reading, use `findByUserOrderByCreatedAtDesc(user)`
- **Verify ownership**: When updating/deleting, use `findByIdAndUser(todoId, user)`

### **Step 5: Create the Controller (API Endpoints)**

**File: `src/main/java/app/features/todos/controller/TodoController.java`**

Note that `TodoService` is now in the global `app.service` package, so you would import it like this:
```java
import app.service.TodoService;
```

```java
@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TodoController {

    private final TodoService todoService;
    private final UserRepository userRepository;

    // 📝 CREATE TODO
    @PostMapping
    public ResponseEntity<?> createTodo(@Valid @RequestBody CreateTodoRequest request) {
        try {
            User currentUser = getCurrentUser(); // 🔐 Get authenticated user
            TodoResponse response = todoService.createTodo(request, currentUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create todo: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // 📖 GET USER'S TODOS
    @GetMapping
    public ResponseEntity<List<TodoResponse>> getUserTodos(
            @RequestParam(value = "completed", required = false) Boolean completed) {
        User currentUser = getCurrentUser(); // 🔐 Get authenticated user

        List<TodoResponse> todos;
        if (completed != null) {
            todos = todoService.getUserTodosByStatus(currentUser, completed);
        } else {
            todos = todoService.getUserTodos(currentUser);
        }

        return ResponseEntity.ok(todos);
    }

    // ✏️ UPDATE TODO
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<?> toggleTodoCompletion(@PathVariable Long id) {
        try {
            User currentUser = getCurrentUser(); // 🔐 Get authenticated user
            TodoResponse response = todoService.toggleTodoCompletion(id, currentUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    // 🔐 CRITICAL: How to get the authenticated user
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
```

**Key Controller Patterns**:

- **Protected endpoints**: No special annotations needed - JWT filter handles authentication
- **Get current user**: Use `getCurrentUser()` method to get authenticated user
- **Pass user to service**: Always pass the authenticated user to service methods
- **Error handling**: Wrap in try-catch and return appropriate HTTP status codes

---

## 🔒 **Security Patterns Summary**

### **✅ DO (Secure Patterns)**

**1. Always Get Current User:**

```java
User currentUser = getCurrentUser();
TodoResponse response = todoService.createTodo(request, currentUser);
```

**2. Link Resources to User:**

```java
todo.setUser(user); // When creating
```

**3. Filter by User:**

```java
List<Todo> todos = todoRepository.findByUserOrderByCreatedAtDesc(user);
```

**4. Verify Ownership:**

```java
Todo todo = todoRepository.findByIdAndUser(todoId, user)
    .orElseThrow(() -> new RuntimeException("Todo not found or access denied"));
```

### **❌ DON'T (Insecure Patterns)**

**1. Don't use ID directly:**

```java
// BAD: Any user can access any todo by ID
Todo todo = todoRepository.findById(todoId).get();
```

**2. Don't trust user ID from request:**

```java
// BAD: User could fake their ID in the request
@PostMapping
public ResponseEntity<?> createTodo(@RequestBody CreateTodoRequest request) {
    // DON'T: todo.setUserId(request.getUserId()); // User could fake this
    // DO: User currentUser = getCurrentUser(); // Get from authentication
}
```

**3. Don't skip user verification:**

```java
// BAD: Doesn't check if todo belongs to current user
@DeleteMapping("/{id}")
public ResponseEntity<?> deleteTodo(@PathVariable Long id) {
    todoRepository.deleteById(id); // Any user can delete any todo!
}
```

---
