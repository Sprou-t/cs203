# Backend Documentation - Spring Boot API

Complete documentation for the CS203 Spring Boot backend - a secure todo application with JWT authentication and AWS RDS integration.

## In This Guide

- [Quick Start for Backend Developers](#️-quick-start-for-backend-developers)
- [Backend Development](#-backend-development)
- [Backend Architecture](#️-backend-architecture)
- [Development Workflow](#-development-workflow)
- [Security Overview](#-security-overview)
- [Getting Help](#getting-help)

---

## 🏃‍♂️ **Quick Start for Backend Developers**

1. [**Setup Guide**](getting-started/setup-guide.md) ⭐ - Get Spring Boot running locally
2. [**Database Setup**](getting-started/database-setup.md) ⭐ - Connect to AWS RDS PostgreSQL
3. [**Feature Development**](guides/feature-development.md) ⭐ - Build secure features with authentication

## 📖 **Backend Development**

### 🚀 **Getting Started**

- [**Setup Guide**](getting-started/setup-guide.md) - Development environment and dependencies
- [**Database Setup**](getting-started/database-setup.md) - AWS RDS PostgreSQL connection

### 🔨 **Development Guides**

- [**Feature Development**](guides/feature-development.md) - Authentication patterns and secure coding
- [**Project Structure**](guides/project-structure.md) - Understanding the Spring Boot codebase
- [**DB Migrations & Seeding**](guides/db-migrations-and-seeding.md) - Flyway + Hibernate workflow, one-time Parquet seeding
- [**DB Migration Workflow (no seeding)**](guides/db-migration-workflow.md) - Versioning, naming, rollout, baseline, rollback
- [**API Integration**](guides/api-integration.md) - WITS API integration patterns
- [**Security Guide**](guides/security-guide.md) - JWT, security groups, and best practices
- [**Swagger Documentation**](guides/swagger-documentation.md) - How to document APIs with Swagger annotations

### 📚 **API Reference**

- [**API Usage Guide**](reference/api-guide.md) - How to use the API, including authentication and error handling.
- [**Live API Endpoints (Swagger UI)**](http://localhost:8080/swagger-ui.html) - Interactive documentation for all endpoints.
- [**Environment Variables**](reference/environment-variables.md) - Backend configuration
- [**Troubleshooting**](reference/troubleshooting.md) - Common backend issues and solutions

## 🏗️ **Backend Architecture**

```
Spring Boot Application (Port 8080)
├── Security Layer
│   ├── JWT Authentication Filter
│   ├── User Registration/Login
│   └── Role-Based Access Control
├── API Layer
│   ├── Authentication Endpoints (/api/auth/*)
│   ├── Todo Management (/api/todos/*)
│   ├── WITS Integration (/api/tariffs/*)
│   └── Health Checks (/api/test/*)
├── Business Logic Layer
│   ├── User Service
│   ├── Todo Service
│   └── WITS Tariff Service
├── Data Access Layer
│   ├── User Repository
│   ├── Todo Repository
│   └── JPA/Hibernate ORM
└── Database Layer
    └── PostgreSQL (AWS RDS)
```

## 🔌 **External Integrations**

### **Database**

- **AWS RDS PostgreSQL** - Primary data storage
- **Connection Pooling** - HikariCP (Spring Boot default)
- **ORM** - JPA/Hibernate for data mapping

### **Security**

- **JWT Tokens** - Stateless authentication
- **Spring Security** - Authorization and security filters
- **BCrypt** - Password hashing

### **External APIs**

- **WITS API** - World Integrated Trade Solution for tariff data
- **WebClient** - Reactive HTTP client for API calls

## 🎯 **API Overview**

| Endpoint Category   | Base Path        | Purpose                             | Authentication          |
| ------------------- | ---------------- | ----------------------------------- | ----------------------- |
| **Authentication**  | `/api/auth/*`    | User registration, login, logout    | Public (register/login) |
| **Todo Management** | `/api/todos/*`   | CRUD operations for user todos      | JWT Required            |
| **Trade Data**      | `/api/tariffs/*` | WITS API integration for trade data | JWT Required            |
| **Intelligence**    | `/api/intelligence/*` | Route discovery APIs (sync + SSE streaming progress) | JWT Required |
| **Health Checks**   | `/api/test/*`    | Application health and status       | Public                  |

### **Key Security Features**

- All user data is **ownership-based** - users only see their own data
- **JWT tokens** expire after 24 hours
- **Password encryption** using BCrypt
- **CORS** configured for frontend integration
- **SQL injection prevention** through JPA/Hibernate

## 🔄 **Development Workflow**

### **1. Setup Phase**

1. **Environment Setup** - Java 17+, Maven, VS Code/IntelliJ
2. **Database Connection** - AWS RDS access and credentials
3. **Application Startup** - Verify connection and run tests

### **2. Feature Development**

1. **Choose a feature** from the project backlog
2. **Follow security patterns** from [Feature Development Guide](guides/feature-development.md)
3. **Test with Postman** or the interactive [Swagger UI](http://localhost:8080/swagger-ui.html)
4. **Verify database changes** using database tools
5. **Follow git workflow** from main project documentation

### **3. Testing & Deployment**

1. **Unit Testing** - Test business logic and repositories
2. **Integration Testing** - Test API endpoints with authentication
3. **Database Testing** - Verify data persistence and relationships
4. **API Testing** - Use Postman collections or Swagger UI for comprehensive testing

## 📊 **Database Schema**

### **Core Tables**

#### **users**

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### **todos**

```sql
CREATE TABLE todos (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    completed BOOLEAN DEFAULT false,
    user_id BIGINT REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### **Key Relationships**

- **One-to-Many**: User → Todos (one user can have many todos)
- **Foreign Key Constraints**: Ensure data integrity
- **Ownership Model**: All user-created resources link to the user

## 🧪 **Testing Your Backend**

### **1. Health Check**

```bash
curl http://localhost:8080/api/test/health
```

### **2. User Registration**

```bash
curl -X POST "http://localhost:8080/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"password123"}'
```

### **3. Login & Get JWT Token**

```bash
curl -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

### **4. Create Todo (Authenticated)**

```bash
curl -X POST "http://localhost:8080/api/todos" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{"title":"Test Todo","description":"Learning Spring Boot"}'
```

### **5. Get User Todos**

```bash
curl -X GET "http://localhost:8080/api/todos" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 🆘 **Getting Help**

### **Common Issues**

1. **Application won't start** → Check [Troubleshooting Guide](reference/troubleshooting.md)
2. **Database connection fails** → Verify [Database Setup](getting-started/database-setup.md)
3. **Authentication errors** → Review [Security Guide](guides/security-guide.md)
4. **API integration issues** → Check [API Integration Guide](guides/api-integration.md)

### **Development Support**

1. **Review [Feature Development](guides/feature-development.md)** for secure coding patterns
2. **Check [Project Structure](guides/project-structure.md)** for code organization
3. **Use the [Live API Documentation](http://localhost:8080/swagger-ui.html)** for endpoint specifications
4. **Ask in team chat** with specific error messages and context

### **Advanced Topics**

- **Custom Security Configuration** - Modify JWT settings and access controls
- **Database Migrations** - Handle schema changes and data migrations
- **Performance Optimization** - Connection pooling and query optimization
- **API Rate Limiting** - Implement request throttling for external APIs

---

**Backend Version:** 1.0 | **Spring Boot:** 3.x | **Java:** 17+ | **Database:** PostgreSQL

**Ready to build secure, authenticated features! 🔒✨**
