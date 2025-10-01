# Todo Application

A modern, reactive Spring Boot application built with WebFlux, R2DBC, and following CQRS principles. This application provides a RESTful API for managing todos with file upload capabilities and comprehensive API documentation.

## 🚀 Features

- **Reactive Programming**: Built with Spring WebFlux for non-blocking, reactive operations
- **CQRS Pattern**: Separates command and query operations for better scalability
- **File Upload**: Support for image uploads with local file storage
- **Pagination & Sorting**: Advanced pagination with customizable sorting options
- **API Documentation**: Interactive Swagger UI documentation
- **Validation**: Comprehensive input validation using Hibernate Validator
- **Clean Architecture**: Well-structured codebase following best practices
- **Error Handling**: Global exception handling with consistent API responses

## 🛠️ Technology Stack

### Backend Framework
- **Spring Boot 3.5.6** - Main application framework
- **Spring WebFlux** - Reactive web framework
- **Spring Data R2DBC** - Reactive database access

### Database
- **PostgreSQL** - Primary database
- **R2DBC PostgreSQL Driver** - Reactive database connectivity

### Additional Libraries
- **Lombok** - Reduces boilerplate code
- **MapStruct 1.5.5** - Type-safe bean mapping
- **Hibernate Validator 8.0.1** - Bean validation
- **SpringDoc OpenAPI 2.8.5** - API documentation

### Development Tools
- **Java 17** - Programming language
- **Gradle** - Build tool
- **Docker Compose** - Container orchestration

## 📁 Project Structure

```
src/main/java/com/kithya/todoapp/
├── TodoappApplication.java                 # Main application class
├── application/                            # Application layer (CQRS)
│   ├── dto/                               # Data Transfer Objects
│   │   ├── CreateTodoCommand.java         # Command for creating todos
│   │   ├── UpdateTodoCommand.java         # Command for updating todos
│   │   ├── TodoQuery.java                 # Query parameters
│   │   └── TodoResponse.java              # Response DTO
│   ├── mapper/                            # MapStruct mappers
│   │   └── TodoMapper.java                # Todo entity/DTO mapping
│   └── service/                           # Application services
│       ├── TodoCommandService.java        # Command service interface
│       ├── TodoQueryService.java          # Query service interface
│       └── impl/                          # Service implementations
├── domain/                                # Domain layer
│   ├── model/                             # Domain entities
│   │   └── Todo.java                      # Todo entity
│   ├── repository/                        # Repository interfaces
│   │   └── TodoRepository.java            # Todo repository
│   └── service/                           # Domain services
│       └── FileStorageService.java        # File storage interface
├── infrastructure/                        # Infrastructure layer
│   ├── config/                            # Configuration classes
│   │   └── SwaggerConfig.java             # OpenAPI configuration
│   ├── persistence/                       # Persistence layer
│   │   ├── PagedResult.java               # Pagination wrapper
│   │   ├── entity/                        # Database entities
│   │   ├── mapper/                        # Entity mappers
│   │   └── repository/                    # Repository implementations
│   └── storage/                           # File storage
│       └── LocalFileStorageService.java   # Local file storage implementation
└── presentation/                          # Presentation layer
    ├── controller/                        # REST controllers
    │   ├── TodoController.java            # Todo API endpoints
    │   └── FileController.java            # File serving endpoints
    ├── exception/                         # Exception handling
    │   └── GlobalExceptionHandler.java    # Global exception handler
    ├── response/                          # Response wrappers
    │   └── ApiResponse.java               # Standardized API response
    └── util/                              # Utility classes
        └── PaginationUtils.java           # Pagination helper
```

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Docker and Docker Compose
- Gradle (or use the included wrapper)

### 1. Clone the Repository

```bash
git clone <repository-url>
cd todoapp
```

### 2. Start PostgreSQL Database

```bash
docker-compose up -d postgres
```

This will start a PostgreSQL container with:
- Database: `todoapp`
- Username: `todoapp`
- Password: `secret`
- Port: `5432`

### 3. Build the Application

```bash
./gradlew clean build
```

### 4. Run the Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

## 📖 API Documentation

### Swagger UI
Access the interactive API documentation at:
```
http://localhost:8080/swagger-ui.html
```

### OpenAPI Specification
Raw OpenAPI JSON specification available at:
```
http://localhost:8080/v3/api-docs
```

## 🔗 API Endpoints

### Todo Management

| Method | Endpoint | Description |
| ------ | -------- | ----------- |
| `GET` | `/api/todos` | Get all todos with pagination and sorting |
| `GET` | `/api/todos/{id}` | Get a specific todo by ID |
| `POST` | `/api/todos` | Create a new todo (with optional image) |
| `PUT` | `/api/todos/{id}` | Update an existing todo (with optional image) |
| `DELETE` | `/api/todos/{id}` | Delete a todo |

### File Management

| Method | Endpoint | Description |
| ------ | -------- | ----------- |
| `GET` | `/files/**` | Serve uploaded files |

### Health Check

| Method | Endpoint | Description |
| ------ | -------- | ----------- |
| `GET` | `/api/health` | Application health status |

## 📝 API Usage Examples

### Create a Todo with Image

```bash
curl -X POST "http://localhost:8080/api/todos" \
  -H "Content-Type: multipart/form-data" \
  -F "todo={\"title\":\"My Todo\",\"description\":\"Todo description\",\"completed\":false}" \
  -F "image=@/path/to/image.jpg"
```

### Get Todos with Pagination

```bash
curl "http://localhost:8080/api/todos?page=1&size=10&sortBy=title&direction=asc"
```

### Update a Todo

```bash
curl -X PUT "http://localhost:8080/api/todos/1" \
  -H "Content-Type: multipart/form-data" \
  -F "todo={\"title\":\"Updated Todo\",\"description\":\"Updated description\",\"completed\":true}" \
  -F "image=@/path/to/new-image.jpg"
```

## 🔧 Configuration

### Application Properties

Key configuration options in `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.r2dbc.url=r2dbc:postgresql://localhost:5432/todoapp
spring.r2dbc.username=todoapp
spring.r2dbc.password=secret

# Server Configuration
server.port=8080

# File Upload Configuration
app.file.upload-dir=uploads
app.file.base-url=http://localhost:8080/files
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# API Documentation
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.api-docs.path=/v3/api-docs
```

## 📦 Response Format

All API responses follow a consistent format:

### Success Response
```json
{
  "success": true,
  "data": {
    "id": 1,
    "title": "Sample Todo",
    "description": "This is a sample todo",
    "completed": false,
    "imagePath": "/uploads/todos/2025/10/01/image.jpg",
    "imageUrl": "http://localhost:8080/files/todos/2025/10/01/image.jpg"
  },
  "error": null,
  "pagination": null
}
```

### Paginated Response
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "title": "Todo 1",
      "description": "First todo",
      "completed": false
    }
  ],
  "error": null,
  "pagination": {
    "page": 1,
    "size": 10,
    "totalItems": 25,
    "totalPages": 3,
    "hasNext": true,
    "hasPrevious": false
  }
}
```

### Error Response
```json
{
  "success": false,
  "data": null,
  "error": "Todo not found with id: 999",
  "pagination": null
}
```

## 🏗️ Architecture Patterns

### CQRS (Command Query Responsibility Segregation)
- **Commands**: Handle write operations (Create, Update, Delete)
- **Queries**: Handle read operations (Get, Search, List)
- Separate services for commands and queries

### Clean Architecture
- **Domain Layer**: Core business logic and entities
- **Application Layer**: Application services and DTOs
- **Infrastructure Layer**: External concerns (database, file storage)
- **Presentation Layer**: REST controllers and request/response handling

### Reactive Programming
- Non-blocking I/O operations
- Reactive streams with Project Reactor
- Mono and Flux for asynchronous data handling

## 🔄 Development Workflow

### Build and Test
```bash
# Clean build
./gradlew clean build

# Run tests
./gradlew test

# Run application
./gradlew bootRun
```

### Database Management
```bash
# Start database
docker-compose up -d postgres

# Stop database
docker-compose down

# View logs
docker-compose logs postgres
```

## 📚 Key Dependencies

```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-webflux'
    implementation 'org.springframework.boot:spring-boot-starter-data-r2dbc'
    implementation 'io.r2dbc:r2dbc-postgresql:0.8.13.RELEASE'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    implementation 'org.mapstruct:mapstruct:1.5.5.Final'
    implementation 'org.springdoc:springdoc-openapi-starter-webflux-ui:2.8.5'
    implementation 'org.hibernate.validator:hibernate-validator:8.0.1.Final'
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    annotationProcessor 'org.mapstruct:mapstruct-processor:1.5.5.Final'
}
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support

For support and questions, please open an issue in the GitHub repository.

---

**Built with ❤️ using Spring Boot, WebFlux, and modern Java practices**
