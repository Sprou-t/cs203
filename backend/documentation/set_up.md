# Backend Setup Guide

This document outlines how to configure and run the Spring Boot backend for the CS203 project.

## Prerequisites

- Java 21 installed (`java -version`)
- Git client
- NeonDB account (PostgreSQL service)
- Bash (macOS/Linux) or PowerShell/Git Bash (Windows)

## 1. Clone the repository

```bash
git clone https://github.com/Sprou-t/cs203.git
cd cs203/backend
```

## 2. Configure Environment Variables

Create a file named `.env` in the `backend/` folder (this file should **not** be committed).

## 4. Build and Run the Application

### Unix (macOS/Linux)

```bash
chmod +x run.sh
./run.sh
```

### Windows (Git Bash or PowerShell)

```bash
./run.bat
```

Or run directly with Maven wrapper:

```bash
./mvnw clean compile spring-boot:run
```

**When the application starts successfully, you'll see:**
```
🔥 Starting CS203 Application...
🔥🔥🔥 CS203 APPLICATION IS RUNNING! 🔥🔥🔥
🚀 Ready to accept requests!
📍 Available at: http://localhost:8080
🔧 Live reload is active - code changes will auto-restart
💡 Try: curl http://localhost:8080/api/test/health
```

## 5. Verify the Application

Open a separate terminal and run:

```bash
curl http://localhost:8080/api/test/health
# Expected response: "Application is running"
```

## 6. Test with postman/insomia

- Use Postman to hit `/api/auth/register`, `/api/auth/login`, and protected `/api/todos` endpoints.
- Monitor logs for any errors connecting to the database or JWT issues.
