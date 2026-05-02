# AGENTS.md

This file gives coding agents the local project context needed to work safely in this repository.

## Project Overview

- This is a Java 8 Spring Boot backend project named `offers_backend`.
- The main application class is `src/main/java/com/lzwq/offers_backend/OffersBackendApplication.java`.
- The backend exposes REST APIs under `/api/...` for interview questions, answers, categories, favorites, users, statistics, QR codes, WeChat login, and Alipay flows.
- Persistence uses MyBatis-Plus repositories against MySQL.
- Redis is used for cached/counting behavior, including question view count accumulation.
- The project also includes WebSocket support, JWT utilities, role checks, Swagger 2, QR code generation, and third-party payment/login integrations.

## Repository Layout

- `pom.xml` - Maven build, dependencies, Java version, Spring Boot parent.
- `mvnw`, `mvnw.cmd` - Maven wrapper scripts. Prefer these over a globally installed Maven.
- `src/main/java/com/lzwq/offers_backend/`
  - `controller/` - REST controllers returning the shared `Result<T>` response wrapper.
  - `service/` - Service interfaces and implementations. Business logic belongs here.
  - `repository/` - MyBatis-Plus mapper interfaces scanned by `@MapperScan`.
  - `entity/` - Database entity classes.
  - `dto/` - Request/response transfer objects.
  - `common/` - Shared helpers such as `Result`, `PageResult`, `JwtUtils`, `RedisUtils`, and password utilities.
  - `config/` - Spring configuration for MyBatis-Plus, Redis, security, Swagger, WebSocket, CORS, and external integrations.
  - `interceptor/` - Request logging and permission enforcement.
  - `annotation/` and `enums/` - Role annotation and role constants.
  - `scheduler/` - Scheduled jobs such as syncing Redis view counts to the database.
- `src/main/resources/application.properties` - Local application configuration.
- `src/test/java/...` - Spring Boot test skeleton.
- `*.sql` files in the project root - Database schema/data scripts. Some filenames are Chinese.
- `target/` - Build output. Do not edit or commit generated files here.

## Build, Run, and Test

Run commands from this project root:

```powershell
.\mvnw.cmd clean test
```

```powershell
.\mvnw.cmd spring-boot:run
```

```powershell
.\mvnw.cmd clean package
```

The app expects local infrastructure matching `src/main/resources/application.properties`:

- MySQL: `localhost:3306`, database `interview_questions`
- Redis: `localhost:6379`
- Default HTTP server port is Spring Boot's default unless configured elsewhere.

Tests may require the configured MySQL and Redis services because the current test uses `@SpringBootTest` and loads the full application context.

## Coding Guidelines

- Keep package names under `com.lzwq.offers_backend`.
- Follow the existing layered shape: `Controller -> Service -> Repository`.
- Controllers should return `Result.success(...)` or `Result.error(...)` consistently.
- Put business rules in services, not controllers.
- Use MyBatis-Plus `QueryWrapper`, `UpdateWrapper`, `Page`, and mapper methods in repositories/services, matching the existing style.
- Use DTOs when an API shape differs from the database entity or combines related records.
- Add `@Transactional` around multi-step write operations that must succeed or fail together.
- Keep role-protected endpoints aligned with `@RequiresRoles` and `PermissionInterceptor`.
- For new database fields, update the entity, relevant DTOs, service mapping code, and SQL scripts together.
- Do not hand-edit generated files in `target/`.

## Configuration and Secrets

- `application.properties` currently contains local database, Redis, JWT, Alipay, and WeChat settings.
- Treat credentials, private keys, app secrets, and tokens as sensitive. Do not add new real secrets to the repository.
- Prefer environment-specific external configuration for deployable changes.
- Be careful when changing CORS, JWT expiration, payment callback URLs, and Redis keys because those affect frontend integration and production behavior.

## Known Local Quirks

- Some existing Chinese comments/messages appear mojibake-encoded in source files. Preserve nearby code behavior when editing, and avoid broad re-encoding churn unless explicitly requested.
- `package.json` only declares `@vant/weapp`; the backend build is Maven-based.
- The repository root is the directory containing this file, `pom.xml`, and `.git`.

## Before Finishing a Change

- Run the narrowest useful verification command, usually `.\mvnw.cmd test` or `.\mvnw.cmd clean test`.
- If tests cannot run because MySQL or Redis is unavailable, report that clearly.
- Check that API responses still use the shared `Result<T>` shape.
- For data changes, mention any required SQL migration or seed update.
- Keep changes focused on the requested behavior and avoid unrelated formatting or generated-file churn.
