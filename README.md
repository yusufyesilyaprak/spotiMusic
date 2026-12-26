# SpotiMusic

A full-stack music and playlist management app. I built it during my software development internship at Etiya (August - September 2026).

Users can browse songs and manage their own playlists. Admins also get forms to add artists, categories and songs.

## Features

- Register and log in with JWT (stateless, BCrypt-hashed passwords)
- Create playlists, add songs and see each playlist's songs on the dashboard
- Manage artists, categories and songs
- Search and filter songs by name, artist, category, status or release date
- One central exception handler that returns consistent JSON errors
- Swagger UI for trying the API
- Sample data is loaded on startup, so there is no database to set up

## Tech stack

| Part | Technologies |
|---|---|
| Backend | Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA, Lombok |
| Frontend | Angular 20, TypeScript, RxJS |
| Database | H2 (in-memory) |
| Tests | JUnit 5, Mockito, JaCoCo |

## Getting started

You need Java 17+ and Node.js 20.19+.

**1. Start the backend** (http://localhost:8080)

```bash
sh mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`.

**2. Start the frontend** (http://localhost:4200)

```bash
cd frontend
npm install
npm start
```

**3. Log in** with the demo admin account, or register a new user:

```
admin@spotimusic.com / admin1234
```

This account only exists in the local in-memory database. All data is reset when the backend stops.

The backend creates a random JWT key on every start. To use a fixed one, set the `JWT_SECRET` environment variable to a Base64 value of at least 256 bits.

## API overview

Full documentation: http://localhost:8080/swagger-ui.html

| Area | Base path | Access |
|---|---|---|
| Auth | `/api/auth` | Public |
| Songs, artists, categories | `/api/songs`, `/api/artists`, `/api/categories` | Reading is public, writing is for admins only |
| Playlists | `/api/playlists`, `/api/users/me/playlists` | Needs a token |
| Countries | `/api/countries` | Needs a token |

## Project structure

```
src/main/java/com/example/spotiMusic
├── controller   REST endpoints
├── service      Business logic
├── repository   Spring Data JPA repositories
├── entity       Database models
├── dto          Request and response objects
├── mapper       Entity <-> DTO conversion
├── security     JWT filter and token service
├── exception    Custom exceptions and the global handler
└── config       Security, Swagger and sample data
frontend/        Angular app
```

## Tests

```bash
sh mvnw test
```

There are 132 tests. JUnit 5 and Mockito cover the service, controller, mapper and security classes. A few integration tests check the access rules with real tokens.

The same command creates a JaCoCo coverage report at `target/site/jacoco/index.html`.
