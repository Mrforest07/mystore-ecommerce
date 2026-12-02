# MyStore — E-commerce Application

A full-stack e-commerce application built using **Java, Spring Boot, MySQL, HTML, CSS, and JavaScript**. The project focuses on backend development, REST APIs, authentication, authorization, database management, and order processing.

## Features

### Authentication & Security
- User registration and login
- JWT-based authentication
- Password hashing using BCrypt
- Role-based authorization (USER and ADMIN)
- Protected API endpoints
- Order ownership validation

### Product Management
- Public product listing
- Product details
- Admin-only product management
- Input validation
- Stock availability tracking

### Order Management
- Multi-item orders
- Automatic order total calculation
- Stock deduction after successful orders
- Transactional order processing
- Insufficient-stock handling
- Users can access their own orders
- Admins can access all orders

### Frontend
- Responsive product listing
- Shopping cart
- Cart persistence using localStorage
- User registration and login
- JWT-based authenticated checkout
- Stock availability display

## Tech Stack

| Category | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Security | Spring Security, JWT, BCrypt |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Database Migrations | Flyway |
| API Documentation | Springdoc OpenAPI / Swagger UI |
| Frontend | HTML, CSS, JavaScript |
| Build Tool | Maven |
| Testing | JUnit, Spring Boot Test, MockMvc, H2 |

## Project Structure

```text
src/
├── main/
│   ├── java/com/forest/ecommerce/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── repository/
│   │   └── service/
│   └── resources/
│       ├── db/migration/
│       ├── static/
│       │   ├── css/
│       │   ├── images/
│       │   └── js/
│       ├── application.properties
│       ├── application-dev.properties
│       └── application-prod.properties
└── test/
    ├── java/
    └── resources/
        └── application-test.properties
```

## Getting Started

### Prerequisites

- Java 25
- MySQL 8
- Git

### 1. Clone the repository

```bash
git clone <YOUR_REPOSITORY_URL>
cd ecommerce-api
```

### 2. Create the database

Create a MySQL database:

```sql
CREATE DATABASE ecommerce;
```

Flyway manages the database schema migrations when the application starts.

### 3. Configure environment variables

Configure the following environment variables before starting the application:

| Variable | Description |
|---|---|
| `DB_URL` | MySQL JDBC connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | Base64-encoded random secret containing at least 32 bytes of key material |

Example database URL:

```text
jdbc:mysql://localhost:3306/ecommerce
```

Never commit actual credentials or production secrets to GitHub.

### 4. Run the application

Activate the development profile:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

The application runs at:

```text
http://localhost:8080
```

The frontend is served by Spring Boot.

### 5. API Documentation

When using the development profile, Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

## Main API Endpoints

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/products` | Public |
| GET | `/api/products/{id}` | Public |
| POST / PUT / DELETE | `/api/products/**` | ADMIN |
| POST | `/api/orders` | USER / ADMIN |
| GET | `/api/orders` | Authenticated |
| GET | `/api/orders/{id}` | Owner / ADMIN |

## Testing

The project includes automated integration tests covering:

- Product API validation
- Authentication and authorization
- Order ownership restrictions
- Admin access to orders
- Successful order creation
- Stock deduction
- Insufficient stock handling
- Transaction rollback
- Invalid order requests

Run the test suite:

```bash
./mvnw clean test
```

On Windows:

```powershell
.\mvnw.cmd clean test
```

Tests use an isolated in-memory H2 database.

**Latest verified test result:** 16 tests passed, 0 failures.

## Current Limitations

- No real payment gateway integration.
- Production deployment is not yet configured.
- Frontend uses vanilla JavaScript rather than a frontend framework.

## Author

Built as a personal full-stack development project to strengthen backend engineering skills through practical implementation.