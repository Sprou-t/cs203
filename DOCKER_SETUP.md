# Docker Setup Guide

This guide will help you run the TariffEase application using Docker Compose.

## Prerequisites

- Docker Desktop installed
- Docker Compose installed (comes with Docker Desktop)

## Setup Instructions

### 1. Create Environment File

Copy the example environment file and fill in your actual values:

```bash
cp .env.example .env
```

Then edit `.env` with your actual credentials:

```bash
# Required variables:
- DB_USERNAME
- DB_PASSWORD
- JWT_SECRET (minimum 32 characters)
- CLERK_SECRET_KEY
- CLERK_JWKS_URI
- CLERK_ISSUER_URI
- NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY
- GOOGLE_MAPS_API_KEY
```

### 2. Build and Start Services

Build and start all services (database, backend, frontend):

```bash
docker-compose up --build
```

Or run in detached mode (background):

```bash
docker-compose up -d --build
```

### 3. Access the Application

- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080
- **Backend Health Check**: http://localhost:8080/actuator/health

### 4. View Logs

View logs for all services:

```bash
docker-compose logs -f
```

View logs for a specific service:

```bash
docker-compose logs -f frontend
docker-compose logs -f backend
docker-compose logs -f postgres
```

### 5. Stop Services

Stop all services:

```bash
docker-compose down
```

Stop and remove volumes (⚠️ this will delete database data):

```bash
docker-compose down -v
```

## Environment Variables

### Security Notes

✅ **SAFE**: `CLERK_SECRET_KEY` in `.env` file (never committed to Git)
✅ **SAFE**: Docker passes it as environment variable to containers
✅ **SAFE**: Only server-side code can access it
❌ **UNSAFE**: Committing `.env` to Git
❌ **UNSAFE**: Using `NEXT_PUBLIC_CLERK_SECRET_KEY`

### Frontend Variables

- **Build-time**: `NEXT_PUBLIC_*` variables are baked into the build
- **Runtime**: `CLERK_SECRET_KEY` is only available server-side

### Backend Variables

All environment variables are passed at runtime via Docker Compose.

## Troubleshooting

### Database Connection Issues

If backend can't connect to database:

1. Check if postgres container is healthy:

   ```bash
   docker-compose ps
   ```

2. Verify database credentials in `.env`

3. Wait for postgres to be fully ready (check logs):
   ```bash
   docker-compose logs postgres
   ```

### Frontend Build Issues

If you get errors about missing `NEXT_PUBLIC_*` variables:

1. Ensure all `NEXT_PUBLIC_*` variables are in `.env`
2. Rebuild with no cache:
   ```bash
   docker-compose build --no-cache frontend
   ```

### Port Conflicts

If ports 3000 or 8080 are already in use, modify `docker-compose.yml`:

```yaml
ports:
  - "3001:3000" # Change host port (left side)
```

## Development vs Production

### Development

Use docker-compose for local development with hot reload disabled (containers need rebuild for code changes).

For faster development, run services locally:

```bash
# Terminal 1: Database only
docker-compose up postgres

# Terminal 2: Backend
cd backend
./mvnw spring-boot:run

# Terminal 3: Frontend
cd frontend
npm run dev
```

### Production

For production deployment:

1. Use production-grade secrets management (AWS Secrets Manager, Azure Key Vault, etc.)
2. Use proper SSL/TLS certificates
3. Set up proper logging and monitoring
4. Use managed database services (AWS RDS, Azure Database, etc.)
5. Consider using Kubernetes for orchestration

## Clean Up

Remove all containers, networks, and volumes:

```bash
docker-compose down -v
docker system prune -a
```
