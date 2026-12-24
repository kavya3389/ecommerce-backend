# E-Commerce Backend Application

A RESTful E-Commerce Backend Application developed using **Java, Spring Boot, Spring Security, Spring Data JPA, Hibernate and MySQL**.

This backend application provides REST APIs for product management, user registration, login, JWT authentication and role-based authorization. It also includes input validation, centralized exception handling, pagination, sorting and filtering.

## Features

### Product Management
- Create, retrieve, update and delete products.
- Retrieve products by ID.
- Search products by name.
- Filter products by category.
- Filter products by price range.
- Pagination and sorting.

### Authentication and Security
- User registration and login.
- Password encryption using BCrypt.
- JWT-based authentication.
- Role-based authorization (USER and ADMIN).
- Public access to product GET endpoints.
- ADMIN-only access to product creation, updating and deletion.
- Unauthorized requests return HTTP 401.
- Authenticated users without the required role receive HTTP 403.

### Additional Features
- Input validation using Jakarta Validation.
- Custom exception handling.
- Centralized exception handling using `@RestControllerAdvice`.
- MySQL database integration using Spring Data JPA and Hibernate.
- Automated unit testing using JUnit and Mockito.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming |
| Spring Boot | Application framework |
| Spring Web | REST API development |
| Spring Security | Application security |
| Spring Data JPA | Database operations |
| Hibernate | Object-relational mapping |
| MySQL | Relational database |
| JWT (JJWT) | Token-based authentication |
| BCrypt | Password encryption |
| Maven | Build and dependency management |
| Jakarta Validation | Input validation |
| JUnit and Mockito | Unit testing |
| Postman | API testing |
| Git and GitHub | Version control |

## Project Architecture

The application follows a layered architecture.

```text
src/main/java/com/ecommerce/backend/
│
├── EcommerceBackendApplication.java
│
├── controller/
│   ├── ProductController.java
│   ├── AuthController.java
│   └── HomeController.java
│
├── dto/
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   └── AuthResponse.java
│
├── entity/
│   ├── Product.java
│   ├── User.java
│   └── Role.java
│
├── repository/
│   ├── ProductRepository.java
│   └── UserRepository.java
│
├── service/
│   ├── ProductService.java
│   └── AuthService.java
│
├── security/
│   ├── SecurityConfig.java
│   ├── JwtService.java
│   ├── JwtAuthenticationFilter.java
│   └── CustomUserDetailsService.java
│
└── exception/
    ├── GlobalExceptionHandler.java
    └── ProductNotFoundException.java
```

### Layer Responsibilities

- **Controller Layer:** Handles incoming HTTP requests and returns API responses.
- **Service Layer:** Implements business logic for product management and authentication.
- **Repository Layer:** Communicates with MySQL using Spring Data JPA.
- **Entity Layer:** Defines database entities such as Product and User.
- **DTO Layer:** Transfers request and response data.
- **Security Layer:** Handles JWT validation, authentication and authorization.
- **Exception Layer:** Handles application errors and returns meaningful HTTP responses.

## Database Design

Database: `ecommerce_db`

### Product Entity

| Field | Data Type | Description |
|---|---|---|
| id | Long | Primary key |
| name | String | Product name |
| description | String | Product description |
| price | BigDecimal | Product price |
| stockQuantity | Integer | Available stock |
| category | String | Product category |

### User Entity

| Field | Data Type | Description |
|---|---|---|
| id | Long | Primary key |
| username | String | Unique username |
| email | String | Unique email |
| password | String | BCrypt-encoded password |
| role | Enum | USER or ADMIN |

## REST API Endpoints

Base URL:

```text
http://localhost:8080
```

### Authentication APIs

| HTTP Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/api/auth/register` | Register a user | Public |
| POST | `/api/auth/login` | Login and receive JWT | Public |

### Product APIs

| HTTP Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/api/products` | Create a product | ADMIN |
| GET | `/api/products` | Retrieve all products | Public |
| GET | `/api/products/{id}` | Retrieve product by ID | Public |
| PUT | `/api/products/{id}` | Update a product | ADMIN |
| DELETE | `/api/products/{id}` | Delete a product | ADMIN |
| GET | `/api/products/page` | Pagination and sorting | Public |
| GET | `/api/products/search` | Search products by name | Public |
| GET | `/api/products/category` | Filter by category | Public |
| GET | `/api/products/price-range` | Filter by price range | Public |

### Sample Registration Request

`POST /api/auth/register`

```json
{
  "username": "kavya123",
  "email": "kavya@example.com",
  "password": "YourPassword123"
}
```

### Sample Login Request

`POST /api/auth/login`

```json
{
  "username": "kavya123",
  "password": "YourPassword123"
}
```

The successful authentication response contains the user details, role and JWT token.

### JWT Authentication

For protected product operations, include the token in the HTTP request header:

```text
Authorization: Bearer YOUR_JWT_TOKEN
```

Newly registered users receive the USER role. ADMIN privileges are assigned separately.

### Product Filtering Examples

```text
GET /api/products/search?name=laptop&page=0&size=5

GET /api/products/category?category=Electronics&page=0&size=5

GET /api/products/price-range?minPrice=10000&maxPrice=50000&page=0&size=5
```

## HTTP Status Codes

| Status Code | Description |
|---|---|
| 200 OK | Request successful |
| 201 Created | Resource successfully created |
| 204 No Content | Resource successfully deleted |
| 400 Bad Request | Invalid request or input |
| 401 Unauthorized | Authentication required or invalid |
| 403 Forbidden | Insufficient permissions |
| 404 Not Found | Requested resource does not exist |

## API Documentation

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

## Installation and Setup

### Prerequisites

- Java JDK 17 or later
- MySQL Server
- Git
- Postman

### Step 1: Clone the Repository

```bash
git clone https://github.com/kavya3389/ecommerce-backend.git
```

### Step 2: Open the Project

```bash
cd ecommerce-backend
```

### Step 3: Create the Database

Execute in MySQL:

```sql
CREATE DATABASE ecommerce_db;
```

### Step 4: Configure Environment Variables

The application uses environment variables for database credentials and the JWT secret.

Configure these variables in PowerShell before running the application:

- `DB_PASSWORD` — MySQL application user's password.
- `JWT_SECRET` — a securely generated JWT signing secret.

Do not commit actual passwords, JWT secrets or `.env` files to GitHub.

### Step 5: Build and Test

On Windows PowerShell:

```powershell
.\mvnw.cmd clean verify
```

### Step 6: Run the Application

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

### Step 7: Test Using Postman

Use the documented endpoints to test registration, login, product operations, filtering and role-based authorization.

## Testing

The application has been tested using Postman for:

- User registration and login.
- JWT token generation.
- BCrypt password storage.
- Product creation, retrieval, updating and deletion.
- Product search and filtering.
- Invalid input validation.
- Product-not-found exception handling.
- Unauthorized access without a token.
- Role-based access restrictions.

Automated JUnit and Mockito tests have also been executed successfully.

## Screenshots

## Screenshots

### 1. User Registration
![User Registration](screenshots/user-registration.png)

### 2. JWT Authentication
![JWT Token](screenshots/jwt-token.png)

### 3. Create Product
![Create Product](screenshots/create-product.png)

### 4. Retrieve All Products
![Get Products](screenshots/get-products.png)

### 5. Retrieve Product by ID
![Get Product by ID](screenshots/get-product-by-id.png)

### 6. Update Product
![Update Product](screenshots/update-product.png)

### 7. Product Creation Request
![POST Product](screenshots/post-product.png)

### 8. Product Not Found - 404
![Product Not Found](screenshots/product-not-found-404.png)

### 9. Validation Error - 400
![Validation Error](screenshots/validation-error-400.png)

### 10. Unauthorized Request - 401
![Unauthorized](screenshots/unauthorized-401.png)

### 11. Request Without Token - 401
![Request Without Token](screenshots/request-without-token-401.png)

### 12. Swagger API Documentation
![Swagger API](screenshots/swagger-api.png)

### 13. Additional Swagger API View
![Swagger API Endpoints](screenshots/swagger-api-2.png)

## Future Improvements

- Shopping cart management.
- Order management.
- Payment gateway integration.
- Integration testing.
- Deployment to a cloud platform.

## Author

**Kavya**

Java Backend Development | Spring Boot | REST APIs | MySQL | Spring Security

GitHub: https://github.com/kavya3389