# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

A full-stack personal blog system built with Vue 3 + Nuxt 3 (frontend) and Spring Boot 3 + MongoDB + Redis (backend). The project uses a monorepo structure with `blog-frontend` and `blog-backend` directories.

## Development Commands

### Backend (blog-backend/)

```bash
# Start dependencies (MongoDB & Redis)
docker start mongodb redis

# Run in development mode (port 8090)
./mvnw spring-boot:run

# Build JAR (skip tests)
./mvnw package -DskipTests

# Run tests
./mvnw test
```

### Frontend (blog-frontend/)

```bash
# Install dependencies
npm install

# Run dev server (port 3000)
npm run dev

# Build for production
npm run build

# Generate static site
npm run generate
```

### Docker (full stack)

```bash
# Start all services (MongoDB, Redis, backend, frontend)
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down
```

## Architecture

### Backend Layer Structure (Spring Boot)

- **controller/** - REST API endpoints. Public endpoints at root, admin endpoints in `controller/admin/`
- **service/** - Business logic with interface/impl pattern. Uses `@Cacheable`, `@CacheEvict` for Redis caching
- **repository/** - MongoDB data access using Spring Data
- **entity/** - MongoDB document models
- **dto/** - Request objects (e.g., `LoginRequest`, `ArticleRequest`)
- **vo/** - Response objects (e.g., `ArticleVO`, `ApiResponse`)
- **security/** - JWT authentication (`JwtUtils`, `JwtAuthenticationFilter`)
- **config/** - Spring configuration (`SecurityConfig`, `CorsConfig`, `MongoConfig`, `RedisConfig`)
- **exception/** - Global exception handling via `GlobalExceptionHandler`

### Caching Strategy (Redis)

- **article** - Article details cache (30 min TTL)
- **article_list** - Article list/pagination cache (10 min TTL)
- **category** - Category cache (1 hour TTL)
- **tag** - Tag cache (1 hour TTL)
- **archive** - Archive cache (1 hour TTL)
- **dashboard** - Dashboard stats cache (5 min TTL)

### Frontend Structure (Nuxt 3)

- **pages/** - File-based routing. `pages/admin/` for admin dashboard
- **components/** - Auto-imported Vue components
- **composables/** - Shared logic:
  - `useApi.ts` - Centralized API client
  - `useAuth.ts` - Authentication state and methods
- **layouts/** - `default.vue` (public) and `admin.vue` (admin panel)
- **middleware/** - Route guards (e.g., `auth.ts` for protected routes)

### API Conventions

- All responses wrapped in `ApiResponse` format: `{ code, message, data }`
- Public API: `/api/articles`, `/api/categories`, `/api/tags`, `/api/comments`, `/api/search`, `/api/archives`
- Admin API: `/api/admin/*` (requires JWT Bearer token)
- JWT tokens obtained via `POST /api/admin/auth/login`

### Key Configuration

- Backend port: 8090 (development), 8080 (Docker)
- Frontend port: 3000
- MongoDB: localhost:27017/blog
- Redis: localhost:6379
- API base configured via `NUXT_PUBLIC_API_BASE` env var
