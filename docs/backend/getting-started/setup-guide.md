# Backend Setup Guide

This guide will help you set up the Spring Boot backend development environment and get the application running locally.

## In This Guide

- [Prerequisites](#-prerequisites)
- [Repository Setup](#-repository-setup)
- [Environment Configuration](#️-environment-configuration)
- [Running the Application](#-running-the-application)
- [Verification Steps](#-verification-steps)
- [Development Workflow](#-development-workflow)
- [Troubleshooting](#-troubleshooting)

---

## 📋 **Prerequisites**

Before starting, ensure you have completed the [Environment Setup](../../getting-started/environment-setup.md):

- Java 17+
- Maven 3.6+
- Git
- VS Code or IntelliJ IDEA

## 🚀 **Quick Setup (5 Minutes)**

### **1. Clone the Repository**

```bash
git clone https://github.com/Sprou-t/cs203.git
cd cs203/backend
```

### **2. Get Environment Variables**

Contact the project administrator for:

- Database credentials (username, password)
- JWT secret key
- Your IP address whitelisted in AWS security group

### **3. Create .env File**

Create a `.env` file in the `backend/` directory:

```properties
# Database Configuration
DB_HOST=cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com
DB_PORT=5432
DB_NAME=cs203db_dev
DB_USERNAME=[contact admin]
DB_PASSWORD=[contact admin]

# JWT Configuration
JWT_SECRET=[contact admin]
```

### **4. Run the Application**

```bash
# Using Maven wrapper (recommended)
./mvnw spring-boot:run

# Or using global Maven
mvn spring-boot:run

# Or using the convenience script
./run.bat    # Windows
./run.sh     # macOS/Linux
```

### **5. Verify Setup**

Open http://localhost:8080/api/test/health - you should see:

```json
{
  "status": "OK",
  "message": "Application is running",
  "timestamp": "2025-08-25T..."
}
```

## 🔧 **Detailed Setup**

### **Project Structure**

```
backend/
├── src/main/java/app/         # Application source code
├── src/main/resources/        # Configuration files
├── src/test/java/             # Test files
├── target/                    # Compiled classes (generated)
├── .env                       # Environment variables (create this)
├── pom.xml                    # Maven dependencies
├── run.bat                    # Windows convenience script
└── run.sh                     # Unix convenience script
```

### **Dependencies Overview**

The project uses these key dependencies (defined in `pom.xml`):

- **Spring Boot Starter Web** - REST API framework
- **Spring Boot Starter Security** - Authentication and authorization
- **Spring Boot Starter Data JPA** - Database ORM
- **PostgreSQL Driver** - Database connectivity
- **JWT Libraries** - Token-based authentication
- **Validation** - Input validation
- **Lombok** - Reduce boilerplate code

### **Configuration Files**

- **`application.yml`** - Main Spring Boot configuration
- **`.env`** - Environment-specific variables (not in git)
- **`application-test.yml`** - Test configuration (if needed)

## 🗄️ **Database Connection**

The application connects to AWS RDS PostgreSQL. For detailed database setup, see [Database Setup Guide](database-setup.md).

**Quick Connection Verification:**

```bash
# If you have psql installed
psql -h cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com -p 5432 -U [username] -d cs203db_dev
```

## 🧪 **Testing Your Setup**

### **1. Application Health**

```bash
curl http://localhost:8080/api/test/health
```

### **2. User Registration**

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }'
```

### **3. User Login**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

Save the JWT token from the response for authenticated requests.

### **4. Create a Todo (Authenticated)**

```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "title": "My First Todo",
    "description": "Testing the API"
  }'
```

## 🔧 **IDE Configuration**

### **VS Code Setup**

1. **Open the backend folder** in VS Code
2. **Install recommended extensions** when prompted
3. **Trust the workspace** for Java extensions to work
4. **Configure Java path** if needed (Ctrl+Shift+P → "Java: Configure Java Runtime")

**Recommended VS Code Extensions:**

- Extension Pack for Java
- Spring Boot Extension Pack
- Lombok Annotations Support
- PostgreSQL (for database viewing)

### **IntelliJ IDEA Setup**

1. **Open the backend folder** as a project
2. **Import as Maven project** when prompted
3. **Set Project SDK** to Java 17+
4. **Enable annotation processing** for Lombok
5. **Configure database connection** (optional)

## 🔥 **Development Workflow**

### **Starting Development**

```bash
# 1. Pull latest changes
git pull origin main

# 2. Start the application
./mvnw spring-boot:run

# 3. Application runs on http://localhost:8080
```

### **Hot Reload**

The application supports hot reload for development:

- **Java changes:** Require restart
- **Resource changes:** Auto-reload (templates, static files)
- **Configuration changes:** Require restart

### **Running Tests**

```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=UserServiceTest

# Run tests with coverage
./mvnw test jacoco:report
```

## 📚 **API Documentation**

Once running, you can test the API endpoints:

| Endpoint             | Method   | Purpose           | Authentication |
| -------------------- | -------- | ----------------- | -------------- |
| `/api/test/health`   | GET      | Health check      | None           |
| `/api/auth/register` | POST     | User registration | None           |
| `/api/auth/login`    | POST     | User login        | None           |
| `/api/todos`         | GET/POST | Todo operations   | JWT Required   |
| `/api/tariffs/*`     | GET/POST | Trade data        | JWT Required   |

For detailed API documentation, see [API Endpoints Reference](../reference/api-endpoints.md).

## 🚨 **Troubleshooting**

### **Application Won't Start**

1. **Check Java version:** `java -version` (must be 17+)
2. **Check port 8080:** Another application might be using it
3. **Check .env file:** Ensure it exists and has correct values
4. **Check logs:** Look for error messages in console output

### **Database Connection Issues**

1. **Check credentials:** Verify username/password in .env
2. **Check IP whitelist:** Contact admin to verify your IP is allowed
3. **Check network:** Ensure you can reach the database host
4. **See [Database Setup Guide](database-setup.md)** for detailed troubleshooting

### **Build Issues**

```bash
# Clean and rebuild
./mvnw clean install

# Skip tests if needed
./mvnw clean install -DskipTests

# Clear Maven cache
rm -rf ~/.m2/repository
./mvnw clean install
```

### **IDE Issues**

- **VS Code:** Reload window (Ctrl+Shift+P → "Developer: Reload Window")
- **IntelliJ:** Invalidate caches and restart (File → Invalidate Caches and Restart)

## 🔗 **Next Steps**

After successfully setting up the backend:

1. **Database Access:** Set up [Database Connection](database-setup.md) for data viewing
2. **Learn Development Patterns:** Read [Feature Development Guide](../guides/feature-development.md)
3. **Understand Project Structure:** Review [Project Structure Guide](../guides/project-structure.md)
4. **API Integration:** Learn about [WITS API Integration](../guides/api-integration.md)

## 📞 **Getting Help**

- **Check [Troubleshooting](../reference/troubleshooting.md)** for common issues
- **Review [Environment Variables](../reference/environment-variables.md)** for configuration
- **Ask in team chat** with specific error messages
- **Contact project maintainer** for credentials or access issues

---

**Backend setup complete! Ready to build amazing features! 🚀**
