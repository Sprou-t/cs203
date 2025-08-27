# CS203 Project Documentation

Complete documentation for the CS203 project by SinSinAlliance - a secure todo application with JWT authentication and AWS RDS integration.

## In This Guide

- [Quick Start](#-quick-start)
- [Development Guides](#-development-guides)
- [Reference & Resources](#-reference--resources)
- [Project Architecture](#️-project-architecture)
- [Current Features](#-current-features)
- [Quick Reference Table](#quick-reference-table)
- [Getting Help](#getting-help)

---

## 🏃‍♂️ **Quick Start**

**New to the project?** Start here:

1. [**Git Workflow**](getting-started/git-workflow.md) ⭐ - Team development process and branch strategy
2. [**Backend Setup**](backend/getting-started/setup-guide.md) ⭐ - Get your development environment running
3. [**Database Setup**](backend/getting-started/database-setup.md) ⭐ - Connect to AWS RDS PostgreSQL

## 📚 **Documentation Sections**

### 🏁 **Getting Started**

- [**Git Workflow**](getting-started/git-workflow.md) - Branch strategy, commits, and pull requests
- [**Environment Setup**](getting-started/environment-setup.md) - General prerequisites and tools

### 🖥️ **Backend Development**

- [**Backend Overview**](backend/README.md) - Spring Boot API documentation
- [**Setup Guide**](backend/getting-started/setup-guide.md) - Backend environment setup
- [**Database Setup**](backend/getting-started/database-setup.md) - AWS RDS connection guide
- [**Feature Development**](backend/guides/feature-development.md) - Building secure features with authentication
- [**API Integration**](backend/guides/api-integration.md) - WITS API integration patterns
- [**Project Structure**](backend/guides/project-structure.md) - Understanding the codebase organization
- [**Security Guide**](backend/guides/security-guide.md) - JWT, security groups, and best practices

### 📋 **Reference**

- [**API Usage Guide**](backend/reference/api-guide.md) - How to use the API (auth, errors, etc.)
- [**Live API Endpoints (Swagger UI)**](http://localhost:8080/swagger-ui.html) - Interactive API documentation.
- [**Environment Variables**](backend/reference/environment-variables.md) - Configuration options
- [**Troubleshooting**](backend/reference/troubleshooting.md) - Common issues and solutions

### 🔗 **Resources**

- [**External Links**](resources/external-links.md) - Useful tools and references
- [**Team Guidelines**](resources/team-guidelines.md) - Development conventions

## 🏗️ **Project Architecture**

```
CS203 Application
├── Spring Boot Backend (Port 8080)
│   ├── JWT Authentication System
│   ├── User Management (Registration/Login)
│   ├── Todo Management (CRUD Operations)
│   ├── WITS API Integration (Trade Data)
│   └── AWS RDS PostgreSQL Database
└── Frontend (Coming Soon)
    └── React/Vue/Angular (TBD)
```

## 🛠️ **Tech Stack**

### **Backend**

- **Framework:** Spring Boot 3.x
- **Language:** Java 17+
- **Security:** Spring Security + JWT
- **Database:** PostgreSQL (AWS RDS)
- **Build Tool:** Maven
- **External APIs:** WITS (World Integrated Trade Solution)

### **Infrastructure**

- **Database:** AWS RDS PostgreSQL
- **Security:** AWS Security Groups
- **Development:** Local environment with cloud database

## 🎯 **Current Features**

### **✅ Implemented**

- User registration and authentication
- JWT-based security system
- Todo CRUD operations with user ownership
- AWS RDS PostgreSQL integration
- WITS API integration for trade data
- Comprehensive error handling
- Interactive API documentation (Swagger UI)

### **🔄 In Development**

- Frontend application
- Additional API endpoints
- Enhanced security features

## 🏃‍♂️ **Quick Links**

| I Want To...                      | Go Here                                                                 |
| --------------------------------- | ----------------------------------------------------------------------- |
| Set up my development environment | [Backend Setup Guide](backend/getting-started/setup-guide.md)           |
| Connect to the database           | [Database Setup](backend/getting-started/database-setup.md)             |
| Learn the git workflow            | [Git Workflow](getting-started/git-workflow.md)                         |
| Build a new feature               | [Feature Development](backend/guides/feature-development.md)            |
| Understand the code structure     | [Project Structure](backend/guides/project-structure.md)                |
| See all API endpoints             | [**Live API Docs (Swagger UI)**](http://localhost:8080/swagger-ui.html) |
| Understand how to use the API     | [API Usage Guide](backend/reference/api-guide.md)                       |
| Fix a problem                     | [Troubleshooting](backend/reference/troubleshooting.md)                 |

## 👥 **Team Development**

### **For Backend Developers**

1. Start with [Backend Setup Guide](backend/getting-started/setup-guide.md)
2. Review [Feature Development Patterns](backend/guides/feature-development.md)
3. Follow [Git Workflow](getting-started/git-workflow.md) for team collaboration

### **For New Contributors**

1. Read [Git Workflow](getting-started/git-workflow.md) for branch strategy
2. Set up environment with [Backend Setup](backend/getting-started/setup-guide.md)
3. Connect to database with [Database Setup](backend/getting-started/database-setup.md)
4. Build your first feature with [Feature Development Guide](backend/guides/feature-development.md)

## 📝 **Contributing to Documentation**

Found something unclear or missing? Help improve our docs:

1. Edit the relevant markdown file
2. Follow our [documentation guidelines](resources/team-guidelines.md#documentation)
3. Submit a pull request using our [Git Workflow](getting-started/git-workflow.md)
4. Update the "Last Updated" date

## 🆘 **Getting Help**

1. **Search this documentation** using your browser's search (Ctrl+F)
2. **Check [Troubleshooting Guide](backend/reference/troubleshooting.md)** for common issues
3. **Review the [Live API Docs (Swagger UI)](http://localhost:8080/swagger-ui.html)** for endpoint details
4. **Ask in team chat** with specific error messages and context
5. **Contact project maintainers** for access/permission issues

## 📊 **Project Status**

- **Phase:** Backend Development Complete
- **Database:** AWS RDS PostgreSQL Configured
- **Authentication:** JWT Security Implemented
- **API Integration:** WITS Trade Data Available
- **Documentation:** Comprehensive Guides Available
- **Next Phase:** Frontend Development Planning

---

**Project by SinSinAlliance** | **Documentation Version:** 1.0 | **Last Updated:** August 2025
