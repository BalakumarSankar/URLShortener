# URL Shortener - Spring Boot Application

A URL shortener service built with Spring Boot, providing REST APIs to shorten and manage URLs.

## Features

- REST API for URL shortening
- H2 in-memory database for development
- Spring Boot Actuator for health monitoring
- Comprehensive logging
- Maven build system

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher

## Getting Started

### 1. Clone and Navigate to Project
```bash
cd /Users/bala-18121/Documents/build/URLShortener
```

### 2. Build the Application
```bash
mvn clean install
```

### 3. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Health Check
- **GET** `/api/health` - Application health status
- **GET** `/api/hello` - Simple hello message

### Actuator Endpoints
- **GET** `/actuator/health` - Detailed health information
- **GET** `/actuator/info` - Application information
- **GET** `/actuator/metrics` - Application metrics

### H2 Database Console
- **URL** `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: `password`

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── urlshortener/
│   │           ├── UrlShortenerApplication.java
│   │           └── controller/
│   │               └── HealthController.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/
        └── com/
            └── urlshortener/
```

## Configuration

The application uses `application.properties` for configuration:

- **Server Port**: 8080
- **Database**: H2 in-memory database
- **Logging**: DEBUG level for development
- **Actuator**: Health, info, and metrics endpoints enabled

## Development

### Running Tests
```bash
mvn test
```

### Building JAR
```bash
mvn clean package
```

### Running JAR
```bash
java -jar target/url-shortener-0.0.1-SNAPSHOT.jar
```

## Next Steps

1. Add URL entity and repository
2. Implement URL shortening logic
3. Add URL validation
4. Implement redirect functionality
5. Add analytics and tracking
6. Add authentication and authorization
7. Configure production database (PostgreSQL/MySQL)
8. Add caching (Redis)
9. Implement rate limiting
10. Add comprehensive testing

## Dependencies

- **Spring Boot Starter Web**: Web framework
- **Spring Boot Starter Data JPA**: Database access
- **Spring Boot Starter Validation**: Input validation
- **Spring Boot Starter Actuator**: Monitoring and management
- **H2 Database**: In-memory database for development
- **Spring Boot Starter Test**: Testing framework
