# Project Service API

REST API for user registration and login built with **Spring Boot 3.5.0** and **Java 17**.

---

## Features

- **User Registration** — `POST /register` with BCrypt password encryption
- **User Login** — `POST /login` with password validation
- **In-Memory Storage** — User data stored in a `HashMap` (no database required)
- **Swagger UI** — Interactive API documentation

---

## Prerequisites

- **Java 17** or higher installed  
  Verify with:
  ```bash
  java -version
  ```

> **Note:** Maven wrapper (`mvnw`) is included — no need to install Maven separately.

---

## How to Run

### 1. Clone / Navigate to the project

```bash
cd project-service
```

### 2. Run the application

**Windows (PowerShell / CMD):**

```bash
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

### 3. The server starts on port `8080`

```
Started ProjectServiceApplication in X.XX seconds
```

---

## API Endpoints

### Swagger UI

Open in your browser after starting the server:

```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON spec:

```
http://localhost:8080/v3/api-docs
```

---

### 1. Register User

```
POST /register
Content-Type: application/x-www-form-urlencoded
```

**Request Parameters:**

| Parameter  | Type   | Required | Description        |
| ---------- | ------ | -------- | ------------------ |
| `email`    | String | Yes      | User email address |
| `password` | String | Yes      | User password      |

**Example (curl):**

```bash
curl -X POST http://localhost:8080/register \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "email=test@example.com&password=mypassword"
```

**Responses:**

| Response                        | Description              |
| ------------------------------- | ------------------------ |
| `User registered successfully.` | Account created          |
| `Email already registered.`     | Duplicate email rejected |

---

### 2. Login

```
POST /login
Content-Type: application/x-www-form-urlencoded
```

**Request Parameters:**

| Parameter  | Type   | Required | Description        |
| ---------- | ------ | -------- | ------------------ |
| `email`    | String | Yes      | User email address |
| `password` | String | Yes      | User password      |

**Example (curl):**

```bash
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "email=test@example.com&password=mypassword"
```

**Responses:**

| Response                     | Description             |
| ---------------------------- | ----------------------- |
| `Login successful`           | Credentials are valid   |
| `Invalid email or password.` | Wrong email or password |

---

## Project Structure

```
project-service/
├── pom.xml
└── src/main/java/com/example/projectservice/
    ├── ProjectServiceApplication.java        # Main entry point
    ├── config/
    │   ├── OpenApiConfig.java                # Swagger/OpenAPI metadata
    │   └── SecurityConfig.java               # Spring Security configuration
    ├── controller/
    │   └── UserController.java               # REST endpoints
    ├── model/
    │   └── User.java                         # User model
    └── service/
        └── UserService.java                  # Business logic + in-memory storage
```

---

## Tech Stack

| Technology        | Version               |
| ----------------- | --------------------- |
| Java              | 17                    |
| Spring Boot       | 3.5.0                 |
| Spring Security   | 6.x                   |
| springdoc-openapi | 2.8.6                 |
| BCrypt            | (via Spring Security) |
