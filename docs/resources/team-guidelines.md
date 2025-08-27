# Team Guidelines

Development conventions and guidelines for the CS203 project by SinSinAlliance.

## In This Guide

- [Project Goals](#-project-goals)
- [Development Principles](#️-development-principles)
- [Code Conventions](#-code-conventions)
- [Git Workflow](#-git-workflow)
- [Documentation Standards](#-documentation-standards)
- [Testing Guidelines](#-testing-guidelines)
- [Security Guidelines](#️-security-guidelines)
- [API Design Guidelines](#-api-design-guidelines)
- [Code Review Process](#-code-review-process)
- [Communication Guidelines](#-communication-guidelines)

---

## 🎯 **Project Goals**

Build a secure, scalable todo application with:

- **User Authentication** - JWT-based security
- **Data Ownership** - Users only access their own data
- **External Integration** - WITS API for trade data
- **Clean Architecture** - Feature-based organization
- **Team Collaboration** - Git workflow and code review

## 👥 **Team Roles & Responsibilities**

### **Backend Developers**

- **Primary Focus:** Spring Boot API development
- **Responsibilities:**
  - RESTful API design and implementation
  - Database schema design and migrations
  - Security and authentication implementation
  - External API integrations
  - Testing and documentation

### **Frontend Developers** (When Added)

- **Primary Focus:** User interface development
- **Responsibilities:**
  - React/Vue/Angular application development
  - API integration and state management
  - User experience and interface design
  - Frontend testing and optimization

### **DevOps/Infrastructure** (Shared)

- **Shared Responsibilities:**
  - AWS RDS database management
  - Security group configuration
  - Environment variable management
  - Deployment and CI/CD (future)

## 🔧 **Development Standards**

### **Code Quality**

#### **Java/Spring Boot Standards**

```java
// Use meaningful names
public class TodoService {
    private final TodoRepository todoRepository;

    // Methods should do one thing well
    public TodoResponse createTodo(CreateTodoRequest request, User user) {
        // Implementation
    }
}
```

#### **Naming Conventions**

- **Classes:** PascalCase (`TodoService`, `UserController`)
- **Methods:** camelCase (`createTodo`, `getUserTodos`)
- **Variables:** camelCase (`currentUser`, `todoList`)
- **Constants:** UPPER_SNAKE_CASE (`JWT_SECRET`, `MAX_LOGIN_ATTEMPTS`)
- **Packages:** lowercase (`app.features.todos`, `app.security`)

#### **Documentation Standards**

```java
/**
 * Creates a new todo for the authenticated user.
 *
 * @param request The todo creation request containing title and description
 * @param user The authenticated user who owns the todo
 * @return TodoResponse containing the created todo details
 * @throws ValidationException if request data is invalid
 */
public TodoResponse createTodo(CreateTodoRequest request, User user) {
    // Implementation
}
```

### **Security Standards**

#### **User Ownership Pattern**

```java
// ✅ CORRECT: Always verify user ownership
Todo todo = todoRepository.findByIdAndUser(todoId, currentUser)
    .orElseThrow(() -> new RuntimeException("Todo not found or access denied"));

// ❌ INCORRECT: Don't use ID directly
Todo todo = todoRepository.findById(todoId).get(); // Security risk!
```

#### **Authentication Pattern**

```java
// ✅ CORRECT: Get current user from security context
private User getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String username = authentication.getName();
    return userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
}
```

#### **Environment Variables**

```properties
# ✅ CORRECT: Use environment variables for sensitive data
DB_PASSWORD=${DB_PASSWORD}
JWT_SECRET=${JWT_SECRET}

# ❌ INCORRECT: Never hardcode secrets
# DB_PASSWORD=mypassword123  # DON'T DO THIS!
```

## 🌿 **Git Workflow Standards**

### **Branch Naming**

```bash
# Feature branches
feature/user-authentication
feature/todo-crud-operations
feature/wits-api-integration

# Bug fixes
bugfix/database-connection-timeout
bugfix/jwt-token-validation

# Documentation
docs/api-documentation-update
docs/setup-guide-improvements

# Setup/configuration
setup/docker-configuration
setup/ci-cd-pipeline
```

### **Commit Message Format**

```bash
# Format: type(scope): description
feat(auth): add user registration endpoint
fix(database): resolve connection timeout issue
docs(api): update endpoint documentation
refactor(todos): reorganize service layer
test(auth): add user registration tests

# Types: feat, fix, docs, style, refactor, test, chore
```

### **Pull Request Standards**

#### **PR Title Format**

```
feat(todos): implement todo CRUD operations with user ownership
fix(auth): resolve JWT token expiration handling
docs(setup): improve database setup guide
```

#### **PR Description Template**

```markdown
## What this PR does

Brief description of the changes made.

## Why these changes are needed

Explanation of the problem being solved or feature being added.

## Testing

- [ ] Tested locally with Postman
- [ ] All existing tests pass
- [ ] Added new tests for new functionality
- [ ] Verified database operations work correctly

## Checklist

- [ ] Code follows project conventions
- [ ] Documentation updated if needed
- [ ] No sensitive data committed
- [ ] PR is focused on one feature/fix

## Screenshots (if applicable)

Include API response examples or relevant screenshots.
```

### **Code Review Guidelines**

#### **For Authors**

1. **Self-review first** - Review your own code before requesting review
2. **Small, focused PRs** - One feature or fix per PR
3. **Clear description** - Explain what and why, not just what
4. **Test thoroughly** - Include manual testing and automated tests
5. **Update documentation** - Keep docs in sync with code changes

#### **For Reviewers**

1. **Check functionality** - Does the code do what it's supposed to do?
2. **Security review** - Are user ownership patterns followed?
3. **Code quality** - Is the code readable and maintainable?
4. **Testing** - Are there appropriate tests?
5. **Documentation** - Is documentation updated?

#### **Review Checklist**

```markdown
- [ ] Functionality works as described
- [ ] Security patterns followed (user ownership, etc.)
- [ ] Code is readable and well-structured
- [ ] No hardcoded secrets or sensitive data
- [ ] Appropriate error handling
- [ ] Tests included for new functionality
- [ ] Documentation updated if needed
- [ ] No breaking changes without discussion
```

## 📚 **Documentation Standards**

### **Documentation Files**

All documentation should be:

- **Clear and concise** - Easy to understand for new team members
- **Up to date** - Keep in sync with code changes
- **Well-organized** - Follow the established structure
- **Example-rich** - Include code examples and API calls

### **API Documentation**

````markdown
### Create Todo

```http
POST /api/todos
```
````

**Headers:**

```
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json
```

**Request Body:**

```json
{
  "title": "Learn Spring Boot",
  "description": "Complete the tutorial"
}
```

**Response (201 Created):**

```json
{
  "id": 1,
  "title": "Learn Spring Boot",
  "description": "Complete the tutorial",
  "completed": false,
  "createdAt": "2025-08-25T10:30:00",
  "username": "john_doe"
}
```

### **Code Comments**

```java
// ✅ GOOD: Explain WHY, not WHAT
// Calculate tax rate based on user's country for WITS integration
Double taxRate = calculateTaxRate(user.getCountry());

// ❌ UNNECESSARY: Obvious what the code does
// Set the user ID to the current user's ID
todo.setUserId(currentUser.getId());

// ✅ GOOD: Explain complex business logic
// WITS API requires 3-letter country codes and has rate limiting,
// so we cache responses and validate country codes before calling
if (isValidCountryCode(countryCode) && !cache.contains(cacheKey)) {
    // Make API call
}
```

## 🧪 **Testing Standards**

### **Test Categories**

1. **Unit Tests** - Test individual methods and classes
2. **Integration Tests** - Test API endpoints with authentication
3. **Manual Testing** - Use Postman for comprehensive API testing

### **Testing Patterns**

```java
@Test
void createTodo_WithValidData_ShouldReturnCreatedTodo() {
    // Arrange
    CreateTodoRequest request = new CreateTodoRequest("Test Todo", "Description");
    User user = createTestUser();

    // Act
    TodoResponse response = todoService.createTodo(request, user);

    // Assert
    assertThat(response.getTitle()).isEqualTo("Test Todo");
    assertThat(response.getUsername()).isEqualTo(user.getUsername());
    assertThat(response.getCompleted()).isFalse();
}

@Test
void getTodo_WithWrongUser_ShouldThrowException() {
    // Arrange
    Todo todo = createTodoForUser(user1);
    User differentUser = createTestUser("different");

    // Act & Assert
    assertThrows(RuntimeException.class, () -> {
        todoService.getTodo(todo.getId(), differentUser);
    });
}
```

## 🔒 **Security Guidelines**

### **Environment Variables**

```bash
# ✅ CORRECT: .env file for local development
DB_PASSWORD=secret123
JWT_SECRET=verylongsecretkey

# ✅ CORRECT: .gitignore includes .env
.env
*.env
.env.*
```

### **Password Security**

```java
// ✅ CORRECT: Use BCrypt for password hashing
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}

// ✅ CORRECT: Hash passwords before saving
String hashedPassword = passwordEncoder.encode(plainPassword);
user.setPassword(hashedPassword);
```

### **JWT Token Security**

```java
// ✅ CORRECT: Validate tokens properly
if (jwtUtils.validateJwtToken(token)) {
    String username = jwtUtils.getUsernameFromJwtToken(token);
    // Continue with authentication
}

// ✅ CORRECT: Set appropriate expiration
private int jwtExpirationMs = 86400000; // 24 hours
```

## 📊 **Performance Guidelines**

### **Database Queries**

```java
// ✅ GOOD: Use specific queries with user filtering
List<Todo> findByUserOrderByCreatedAtDesc(User user);

// ❌ AVOID: Loading all data then filtering in code
List<Todo> findAll(); // Then filter by user in Java code
```

### **API Response Size**

```java
// ✅ GOOD: Return only necessary data
public class TodoResponse {
    private Long id;
    private String title;
    private String description;
    private Boolean completed;
    // Don't include entire User object, just username
    private String username;
}
```

## 🚀 **Deployment Guidelines** (Future)

### **Environment Management**

- **Development:** Local with AWS RDS
- **Staging:** TBD (when needed)
- **Production:** TBD (when needed)

### **Configuration Management**

- Use environment variables for all configuration
- Never commit secrets to git
- Document all required environment variables

---

## 📞 **Communication Guidelines**

### **Team Chat**

- **Ask specific questions** with error messages and context
- **Share solutions** when you solve problems
- **Update status** on major features or blockers
- **Be responsive** to team member questions

### **Code Review Communication**

- **Be constructive** in feedback
- **Explain reasoning** behind suggestions
- **Ask questions** when code is unclear
- **Acknowledge feedback** and discuss if needed

### **Documentation Updates**

- **Update immediately** when making changes that affect setup or API
- **Test your documentation** - make sure instructions actually work
- **Include examples** for complex procedures

---

**Following these guidelines helps us build better software together! 🚀**
