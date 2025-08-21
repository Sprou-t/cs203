# Backend Files & Folders: Touch vs Touch-with-caution vs No-Touch Guide

This guide categorizes all backend files and folders to help new developers understand what they can safely modify and what they should avoid.

---

## ✅ **Files & Folders You CAN Touch**

### **🎯 Source Code (Primary Development Areas)**

#### **`src/main/java/com/cs203/features/`**

- **What it is:** Feature-based business logic organization
- **Can touch for:** Adding new features (orders, products, notifications)
- **How to use:** Create new folders following the pattern: `features/your-feature/`
- **Example:** `features/orders/`, `features/products/`
- **Note:** Each feature's service layer can include both business logic and external API calls

#### **`src/main/java/com/cs203/services/`** (Global Services)

- **What it is:** Shared services used by multiple features
- **Can touch for:** Adding services that multiple features need (external APIs, shared business logic)
- **How to use:** Create services when you have functionality needed across features
- **Example:** `services/WeatherApiService.java`, `services/PaymentApiService.java`

#### **`src/main/java/com/cs203/utility/`**

- **What it is:** Shared utility classes and helper functions
- **Can touch for:** Adding validation utils, constants, mappers, formatters
- **How to use:** Add files to appropriate subfolders: `constants/`, `validator/`, `mapper/`
- **Example:** `utility/validator/EmailValidator.java`

#### **`src/main/java/com/cs203/exceptions/`**

- **What it is:** Custom exception classes and global error handling
- **Can touch for:** Adding new business-specific exceptions
- **How to use:** Create new exception classes, update `GlobalExceptionHandler.java`
- **Example:** `exceptions/OrderNotFoundException.java`

#### **`src/main/java/com/cs203/test/`**

- **What it is:** Test controllers and development endpoints
- **Can touch for:** Adding test endpoints for development/debugging
- **How to use:** Add simple REST controllers for testing features
- **Example:** `test/OrderTestController.java`

### **📚 Resources (Static Content)**

#### **`src/main/resources/static/`**

- **What it is:** Static web assets served directly by Spring Boot
- **Can touch for:** Adding images, documentation etc
- **How to use:** Files here are accessible at `/static/filename`
- **Example:** `static/images/logo.png`

#### **`src/main/resources/templates/`**

- **What it is:** Server-side template files (Thymeleaf, Mustache)
- **Can touch for:** Adding HTML templates if using server-side rendering
- **How to use:** Create `.html` template files
- **Example:** `templates/email-template.html`

### **📋 Documentation**

#### **`documentation/`**

- **What it is:** Project documentation and guides
- **Can touch for:** Adding API docs, setup guides, development notes
- **How to use:** Create markdown files for different topics
- **Example:** `documentation/api/endpoints.md`

#### **`.env.example`** (if you create one)

- **What it is:** Template showing required environment variables
- **Can touch for:** Documenting new environment variables needed
- **How to use:** Add example values (no real secrets)
- **Example:** `JWT_SECRET=your-secret-here`

---

## ⚠️ **Files & Folders You Can Touch with CAUTION**

These files may need to be modified for certain features but require careful consideration and ideally senior developer review:

### **📦 Project Configuration**

#### **`pom.xml`**

- **What it is:** Maven project configuration, dependencies, build settings
- **When to touch:** Adding new dependencies, updating versions, adding build plugins
- **Caution:** Can break builds for entire team, version conflicts can cause runtime errors
- **Best practice:** Always test locally, get team lead review, update in small increments

### **⚙️ Application Configuration**

#### **`src/main/resources/application.yml`**

- **What it is:** Spring Boot application configuration (database, security, server settings)
- **When to touch:** Adding new configuration properties, environment-specific settings
- **Caution:** Contains sensitive settings, wrong values can prevent application startup
- **Best practice:** Use environment variables for secrets, never commit sensitive data

### **🔐 Security Infrastructure**

#### **`src/main/java/com/cs203/security/`**

- **What it is:** JWT authentication, security filters, token management
- **When to touch:** Adding new security rules, modifying authentication logic, updating JWT settings
- **Caution:** Security vulnerabilities can expose entire application to attacks
- **Best practice:** Security changes require thorough testing and security expert review

### **🔧 System Configuration**

#### **`src/main/java/com/cs203/config/`**

- **What it is:** Spring framework configuration classes (CORS, database, beans)
- **When to touch:** Adding new global configurations, modifying CORS settings
- **Caution:** Can affect application startup and core functionality across all features
- **Best practice:** Understand impact on entire system, test with multiple scenarios

### **📂 Environment Files**

#### **`.env`**

- **What it is:** Personal environment variables with database credentials and secrets
- **When to touch:** Adding new environment variables for features
- **Caution:** Contains sensitive credentials, each developer has different values
- **Best practice:** Never commit to Git, document new variables in `.env.example`

---

## ❌ **Files & Folders You CANNOT Touch**

### **🔧 Maven Build System**

#### **`mvnw` & `mvnw.cmd`**

- **What it is:** Maven wrapper scripts for Unix/Windows
- **Why not touch:** Auto-generated, ensures consistent Maven version across team
- **If broken:** Re-run `mvn wrapper:wrapper` or ask senior developer

#### **`.mvn/wrapper/maven-wrapper.properties`**

- **What it is:** Configuration specifying Maven version to download
- **Why not touch:** Controls Maven version for entire project, affects all developers
- **If changes needed:** Only senior developers should modify

#### **`target/` (entire folder)**

- **What it is:** Build output directory with compiled classes and artifacts
- **Why not touch:** Completely auto-generated, gets deleted/recreated on builds
- **Important:** Should be in `.gitignore`, never commit this folder

### **� Security & Environment**

#### **Root directory files**

- **What it is:** `LICENSE` files
- **Why not touch:** Project-wide settings that affect entire repository

### **🏠 Core Application**

#### **`Application.java`**

- **What it is:** Main entry point of Spring Boot application
- **Why not touch:** Application won't start if broken
- **Current purpose:** Loads `.env` file and starts Spring Boot

### **🧪 Generated/Runtime Files**

#### **`target/classes/`**

- **What it is:** Compiled Java classes (.class files)
- **Why not touch:** Auto-generated from source code

#### **`target/test-classes/`**

- **What it is:** Compiled test classes
- **Why not touch:** Auto-generated from test source code

#### **`target/generated-sources/`**

- **What it is:** Auto-generated source code from annotation processors
- **Why not touch:** Generated by build tools, gets overwritten

---

## 🎯 **Quick Reference Rules**

### **✅ Green Light (Safe to Modify)**

- Anything in `features/` for new business logic
- Utility classes in `utility/`
- Custom exceptions in `exceptions/`
- Test controllers in `test/`
- Static assets in `static/`
- Documentation files

### **⚠️ Yellow Light (Touch with Caution - Senior Review Recommended)**

- `pom.xml` for dependency changes
- `application.yml` for configuration updates
- Security files in `security/` package
- Configuration files in `config/` package

### **🔴 Red Light (Never Touch)**

- Maven wrapper files (`mvnw*`, `maven-wrapper.properties`)
- Build output (`target/` folder)
- Core application entry point (`Application.java`)
- Root directory files (`LICENSE`)

### **🔍 When in Doubt**

1. If it's auto-generated → Don't touch
2. If it affects security → Ask senior developer
3. If it affects the entire team → Discuss first
4. If it's in your feature folder → You're safe to proceed
