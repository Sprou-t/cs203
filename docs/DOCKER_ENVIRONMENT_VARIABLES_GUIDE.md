# Docker Environment Variables Guide

## Overview

Understanding how environment variables work in Docker is crucial for security and proper configuration management. This guide covers ARG vs ENV, when they're used, where values come from, and their security implications.

---

## ARG vs ENV: Quick Comparison

| Aspect                           | ARG                           | ENV                      |
| -------------------------------- | ----------------------------- | ------------------------ |
| **Available When**               | Build time only               | Build time + Runtime     |
| **Persists in Image**            | No (but value does in layers) | Yes                      |
| **Visible in `docker history`**  | Yes ⚠️                        | Yes ⚠️                   |
| **Visible in running container** | No                            | Yes                      |
| **Use Case**                     | Build configuration           | Runtime configuration    |
| **Safe for Secrets**             | ❌ No                         | ❌ No (if in Dockerfile) |

---

## ARG (Build Arguments)

### What is ARG?

`ARG` defines variables that are available **only during the Docker build process**. They don't persist in the final image (but their values do in image layers).

### Syntax

```dockerfile
# Define an ARG
ARG VARIABLE_NAME

# ARG with default value
ARG VARIABLE_NAME=default_value

# Use the ARG
RUN echo "Building with ${VARIABLE_NAME}"
```

### When ARG is Available

```
docker build  →  ARG available  →  Build complete  →  ARG gone
                                                        (but value in layers)
```

**Timeline:**

- ✅ Available: During `docker build`
- ❌ Not available: In running container
- ⚠️ Value visible: In image layers via `docker history`

### Where ARG Values Come From

**Method 1: docker-compose.yml (Recommended)**

```yaml
services:
  frontend:
    build:
      args:
        NEXT_PUBLIC_API_URL: ${NEXT_PUBLIC_API_URL}
        # Value comes from .env file
```

**Method 2: Command line**

```bash
docker build --build-arg NEXT_PUBLIC_API_URL=http://localhost:8080 .
```

**Method 3: Default value in Dockerfile**

```dockerfile
ARG NEXT_PUBLIC_API_URL=http://localhost:8080
```

### Example Flow

```
1. You write in .env:
   NEXT_PUBLIC_API_URL=http://localhost:8080

2. docker-compose.yml reads .env:
   args:
     NEXT_PUBLIC_API_URL: ${NEXT_PUBLIC_API_URL}

3. Passes to Dockerfile during build:
   ARG NEXT_PUBLIC_API_URL
   # Value: http://localhost:8080

4. Use during build:
   RUN echo "API URL: ${NEXT_PUBLIC_API_URL}"
```

### Security Implications ⚠️

**❌ DO NOT use ARG for secrets!**

```dockerfile
# ❌ INSECURE - visible in docker history
ARG DATABASE_PASSWORD
ARG API_SECRET_KEY
```

**Why it's insecure:**

1. Values stored in image layers (metadata)
2. Visible via `docker history <image>`
3. Anyone with access to the image can see them
4. Persists even if you delete the ARG line later

**Example of exposure:**

```bash
docker history cs203-frontend
# Shows: ARG DATABASE_PASSWORD=mypassword123  ⚠️ EXPOSED!
```

**✅ Safe uses for ARG:**

- Public configuration (URLs, ports)
- Build-time settings (Node version, build flags)
- Non-sensitive data

```dockerfile
# ✅ SAFE - public values
ARG NEXT_PUBLIC_API_URL
ARG NODE_ENV=production
```

---

## ENV (Environment Variables)

### What is ENV?

`ENV` defines variables that are available **during build AND at runtime**. They persist in the final image and running containers.

### Syntax

```dockerfile
# Define an ENV
ENV VARIABLE_NAME=value

# Multiple ENV variables
ENV VAR1=value1 \
    VAR2=value2

# ENV from ARG
ARG BUILD_VERSION
ENV APP_VERSION=${BUILD_VERSION}
```

### When ENV is Available

```
docker build  →  ENV available  →  Container runs  →  ENV available
                                                        (in container)
```

**Timeline:**

- ✅ Available: During `docker build`
- ✅ Available: In running container
- ⚠️ Visible: In image layers via `docker history`

### Where ENV Values Come From

**Method 1: Set in Dockerfile (Build-time)**

```dockerfile
ENV NODE_ENV=production
ENV PORT=3000
```

**Method 2: From ARG (Build-time)**

```dockerfile
ARG NEXT_PUBLIC_API_URL
ENV NEXT_PUBLIC_API_URL=${NEXT_PUBLIC_API_URL}
```

**Method 3: docker-compose.yml (Runtime - RECOMMENDED FOR SECRETS)**

```yaml
services:
  frontend:
    environment:
      CLERK_SECRET_KEY: ${CLERK_SECRET_KEY}
      DATABASE_URL: ${DATABASE_URL}
```

**Method 4: Command line (Runtime)**

```bash
docker run -e DATABASE_URL=postgres://... myimage
```

### Example Flow - Build-time ENV

```
1. Dockerfile defines:
   ARG NEXT_PUBLIC_API_URL
   ENV NEXT_PUBLIC_API_URL=${NEXT_PUBLIC_API_URL}

2. Build process:
   ARG gets value → ENV copies it → ENV persists in image

3. Container runs:
   ENV NEXT_PUBLIC_API_URL is available
```

### Example Flow - Runtime ENV (Secure)

```
1. You write in .env:
   CLERK_SECRET_KEY=sk_test_abc123

2. docker-compose.yml:
   environment:
     CLERK_SECRET_KEY: ${CLERK_SECRET_KEY}

3. Container starts:
   ENV CLERK_SECRET_KEY is injected at runtime
   (NOT in image layers!)

4. Application accesses:
   process.env.CLERK_SECRET_KEY  // "sk_test_abc123"
```

### Security Implications

#### ❌ INSECURE: ENV in Dockerfile

```dockerfile
# ❌ INSECURE - hardcoded secret
ENV DATABASE_PASSWORD=mypassword123

# ❌ STILL INSECURE - secret ends up in image
ARG DATABASE_PASSWORD
ENV DATABASE_PASSWORD=${DATABASE_PASSWORD}
```

**Why it's insecure:**

1. Stored in image layers
2. Visible via `docker history`
3. Visible via `docker inspect`
4. Anyone with the image can extract them

#### ✅ SECURE: ENV from docker-compose (Runtime)

```yaml
# ✅ SECURE - injected at runtime only
services:
  app:
    environment:
      DATABASE_PASSWORD: ${DATABASE_PASSWORD}
      API_SECRET_KEY: ${API_SECRET_KEY}
```

**Why it's secure:**

1. NOT stored in image layers
2. NOT visible in `docker history`
3. Only exists in running container
4. Different values for dev/staging/prod

---

## Complete Security Matrix

| Method                        | In Image Layers? | In `docker history`? | Safe for Secrets? | Use Case              |
| ----------------------------- | ---------------- | -------------------- | ----------------- | --------------------- |
| `ARG SECRET=value`            | ✅ Yes           | ✅ Yes               | ❌ **NO**         | Never use             |
| `ENV SECRET=value`            | ✅ Yes           | ✅ Yes               | ❌ **NO**         | Never use             |
| `ARG` → `ENV`                 | ✅ Yes           | ✅ Yes               | ❌ **NO**         | Never use             |
| docker-compose `environment:` | ❌ No            | ❌ No                | ✅ **YES**        | Secrets (recommended) |
| docker-compose `build: args:` | ✅ Yes           | ✅ Yes               | ❌ **NO**         | Public config only    |
| Docker Secrets (Swarm)        | ❌ No            | ❌ No                | ✅ **YES**        | Production secrets    |

---

## Real-World Example: Our Setup

### Dockerfile (Frontend)

```dockerfile
# ✅ SAFE - Public keys meant to be exposed
ARG NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY
ARG NEXT_PUBLIC_API_URL

# Convert ARG to ENV for runtime access
ENV NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY=${NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY}
ENV NEXT_PUBLIC_API_URL=${NEXT_PUBLIC_API_URL}

# Build the app (can access NEXT_PUBLIC_* during build)
RUN npm run build

# ❌ NEVER DO THIS (only put it in docker-compose file where the secrets will be injected only at runtime)
# ARG CLERK_SECRET_KEY
# ENV CLERK_SECRET_KEY=${CLERK_SECRET_KEY}
```

### docker-compose.yml

```yaml
services:
  frontend:
    build:
      args:
        # Build-time: Public values only
        NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY: ${NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY}
        NEXT_PUBLIC_API_URL: ${NEXT_PUBLIC_API_URL}

    environment:
      # Runtime: Secrets injected here
      CLERK_SECRET_KEY: ${CLERK_SECRET_KEY} # ✅ SECURE

      # Runtime: Public values (also needed at runtime)
      NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY: ${NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY}
      NEXT_PUBLIC_API_URL: ${NEXT_PUBLIC_API_URL}
```

### .env File (gitignored!)

```bash
# Public keys - safe in build args
NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY=pk_test_abc123
NEXT_PUBLIC_API_URL=http://localhost:8080

# Secret keys - ONLY in runtime environment
CLERK_SECRET_KEY=sk_test_xyz789
DATABASE_PASSWORD=secure_password
```

---

## Value Source Flow Diagram

```
┌─────────────────────────────────────────────────┐
│ .env file (gitignored)                          │
│ - NEXT_PUBLIC_API_URL=http://localhost:8080     │
│ - CLERK_SECRET_KEY=sk_test_xyz789               │
└─────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────┐
│ docker-compose.yml reads .env                   │
│ - Replaces ${VARIABLE} with actual values       │
└─────────────────────────────────────────────────┘
         ↓                           ↓
    Build Time                  Runtime Only
         ↓                           ↓
┌─────────────────┐       ┌─────────────────────┐
│ build: args:    │       │ environment:        │
│ - Public values │       │ - Secrets           │
└─────────────────┘       └─────────────────────┘
         ↓                           ↓
┌─────────────────┐       ┌─────────────────────┐
│ Dockerfile ARG  │       │ Running Container   │
│ - Available     │       │ - ENV injected      │
│   during build  │       │ - NOT in image      │
└─────────────────┘       └─────────────────────┘
         ↓
┌─────────────────┐
│ Dockerfile ENV  │
│ - Persists in   │
│   image         │
│ - Available at  │
│   runtime       │
└─────────────────┘
```

---

## Best Practices

### ✅ DO

1. **Use ARG for build-time public configuration**

   ```dockerfile
   ARG NODE_VERSION=20
   ARG NEXT_PUBLIC_API_URL
   ```

2. **Use ENV (in Dockerfile) for public runtime settings**

   ```dockerfile
   ENV NODE_ENV=production
   ENV PORT=3000
   ```

3. **Use docker-compose environment for ALL secrets**

   ```yaml
   environment:
     DATABASE_PASSWORD: ${DATABASE_PASSWORD}
     API_KEY: ${API_KEY}
   ```

4. **Always gitignore .env files**

   ```gitignore
   .env
   .env.local
   .env*.local
   ```

5. **Create .env.example with dummy values**
   ```bash
   CLERK_SECRET_KEY=sk_test_your_key_here
   DATABASE_PASSWORD=your_password_here
   ```

### ❌ DON'T

1. **Never hardcode secrets in Dockerfile**

   ```dockerfile
   # ❌ NEVER DO THIS
   ENV API_KEY=sk_live_abc123
   ```

2. **Never use ARG for secrets**

   ```dockerfile
   # ❌ NEVER DO THIS
   ARG DATABASE_PASSWORD
   ```

3. **Never commit .env files to Git**

   ```bash
   # ❌ NEVER DO THIS
   git add .env
   ```

4. **Never use ARG → ENV for secrets**

   ```dockerfile
   # ❌ NEVER DO THIS
   ARG SECRET_KEY
   ENV SECRET_KEY=${SECRET_KEY}
   ```

5. **Never push images with secrets to public registries**

---

## Testing Security

### Check what's exposed in image layers:

```bash
# Build your image
docker-compose build frontend

# Check image history (see ARG/ENV values)
docker history cs203-frontend

# Inspect image (see ENV variables)
docker inspect cs203-frontend
```

### Check runtime environment:

```bash
# Start container
docker-compose up -d

# Check running container environment
docker exec cs203-frontend env

# Should see CLERK_SECRET_KEY here (runtime injection)
# Should NOT see it in docker history (secure!)
```

---

## Quick Reference

### When to use ARG:

- ✅ Build configuration
- ✅ Public API URLs (NEXT*PUBLIC*\*)
- ✅ Build-time feature flags
- ✅ Node/package versions
- ❌ Never for secrets

### When to use ENV (in Dockerfile):

- ✅ Public runtime configuration
- ✅ Converting ARG to ENV for public values
- ✅ Default ports, paths
- ❌ Never for secrets

### When to use docker-compose environment:

- ✅ All secrets (passwords, API keys, tokens)
- ✅ Different values per environment (dev/staging/prod)
- ✅ Database credentials
- ✅ Service-to-service authentication

---

## Summary

- **ARG**: Build-time only, visible in image layers, NOT safe for secrets
- **ENV (Dockerfile)**: Build + Runtime, visible in image layers, NOT safe for secrets
- **ENV (docker-compose)**: Runtime only, NOT in image layers, ✅ SAFE for secrets
- **Always use docker-compose environment for secrets**
- **Always gitignore .env files**
- **Public keys (NEXT*PUBLIC*\*) are safe in ARG/ENV**
- **Secret keys must ONLY be in docker-compose environment**

---

## Additional Resources

- [Docker ARG vs ENV](https://docs.docker.com/engine/reference/builder/#arg)
- [Docker Secrets](https://docs.docker.com/engine/swarm/secrets/)
- [Docker Compose Environment Variables](https://docs.docker.com/compose/environment-variables/)
- [Next.js Environment Variables](https://nextjs.org/docs/basic-features/environment-variables)
