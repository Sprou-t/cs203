# Managing Environment Values in Spring Boot

In Spring Boot, you can manage configuration values using the **application.yml** (or application.properties) file. This file serves as a central place to define application settings such as database connections, security parameters, and more.

## Referencing Environment Variables

You can reference environment variables using the following syntax in the **application.yml** file:

```
property: ${ENV_VAR_NAME:defaultValue}
```

- **ENV_VAR_NAME**: The name of the environment variable.
- **defaultValue**: A default value to be used if the environment variable is not set.

### Example: JWT Secret and Expiration

For instance, in your **application.yml** you might have:

```yaml
jwt:
  secret: ${JWT_SECRET:mySecretKey123456789012345678901234567890}
  expiration: 86400000 # expiration time in milliseconds (24 hours)
```

Here, if the environment variable `JWT_SECRET` is defined, its value is used. Otherwise, Spring Boot falls back to the default value ("mySecretKey123456789012345678901234567890").

### Example: Google Maps API Key

For external API integrations, you should always use environment variables:

```yaml
google:
  maps:
    api:
      key: ${GOOGLE_MAPS_API_KEY}
```

This keeps sensitive API keys out of your codebase and allows different keys for different environments.

## Managing Other Configuration Settings

You can also use environment variables for other configuration values, such as data source details:

```yaml
spring:
  datasource:
    url: ${NEON_DB_URL}
    username: ${NEON_DB_USER}
    password: ${NEON_DB_PASSWORD}
    driver-class-name: org.postgresql.Driver

google:
  maps:
    api:
      key: ${GOOGLE_MAPS_API_KEY}
```

This approach decouples sensitive information (like database credentials) from the codebase.

## Setting Up Environment Variables

There are multiple ways to set environment variables:

1. **Operating System Level**: Define the environment variables in your OS.
   - On Windows (Command Prompt):
     ```
     set JWT_SECRET=myActualSecret
     ```
   - On Windows (Powershell):
     ```
     $env:JWT_SECRET="myActualSecret"
     ```
2. **.env Files**: Use a tool or library (like [dotenv](https://github.com/motdotla/dotenv) for Java) to load environment variables.
3. **Command Line Arguments**: You can also pass the environment values as command line arguments when running your application.

## Order of Precedence

Spring Boot resolves properties with the following general order (from highest to lowest priority):

1. Command line arguments
2. Environment variables
3. application.properties/application.yml
4. Default values specified in the configuration files

This ensures that your environment variable values override the defaults defined in **application.yml**.

---

By using **application.yml** together with environment variables, you can easily manage configurations across different environments (development, staging, production) without modifying your code.

---
