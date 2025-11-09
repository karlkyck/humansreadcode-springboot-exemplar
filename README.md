# Spring Boot Exemplar

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.7-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Gradle](https://img.shields.io/badge/Gradle-8.x-blue.svg)](https://gradle.org/)

AI-Augmented Modernisation: A comprehensive Spring Boot exemplar project demonstrating modern enterprise application development practices with modular architecture, event-driven capabilities, and industry-standard testing approaches.

## Technology Stack

### Core Technologies
- **Java 21** - Modern LTS Java version with latest language features
- **Spring Boot 3.5.7** - Enterprise-grade application framework
- **Gradle 8.x** - Build automation and dependency management

### Spring Ecosystem
- **Spring Data JPA** - Data persistence with JPA/Hibernate
- **Spring Web** - RESTful web services and MVC support
- **Spring for Apache Kafka** - Event-driven messaging capabilities
- **Spring Modulith 1.4.4** - Modular monolith architecture support
  - Core modular architecture
  - JPA integration
  - Event API and Kafka integration

### Database & Migration
- **Flyway** - Database version control and migration management
- **JPA/Hibernate** - ORM for database operations

### Testing
- **JUnit 5** (Jupiter) - Modern testing framework
- **Spring Boot Test** - Comprehensive testing support
- **Testcontainers** - Docker-based integration testing
  - Kafka module for messaging tests
  - JUnit Jupiter integration
- **Spring Modulith Test** - Modular architecture testing

### Development Tools
- **Docker** - Containerization (via Testcontainers)
- **Apache Kafka Native** - Message broker (latest version via Testcontainers)

## Project Architecture

This project follows a **modular monolith** architecture pattern using Spring Modulith, which provides:

- **Module Boundaries** - Clear separation of concerns with well-defined module boundaries
- **Event-Driven Communication** - Modules communicate via domain events
- **Event Persistence** - JPA-based event store for reliability
- **Kafka Integration** - External event publishing capabilities
- **Architectural Observability** - Built-in module structure verification

The architecture promotes:
- High cohesion within modules
- Low coupling between modules
- Event-driven design patterns
- Testable, maintainable code structure

## Getting Started

### Prerequisites

- Java 21 or higher
- Docker Desktop (for Testcontainers)
- Gradle 8.x (or use the included wrapper)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/karlkyck/humansreadcode-springboot-exemplar.git
   cd humansreadcode-springboot-exemplar
   ```

2. **Build the project**
   ```bash
   ./gradlew build
   ```

3. **Run the application**
   ```bash
   ./gradlew bootRun
   ```

   The application will start on `http://localhost:8080`

### Running Tests

Execute the full test suite:
```bash
./gradlew test
```

Tests use Testcontainers to spin up Docker containers for Kafka and other dependencies automatically.

### Development Mode with Testcontainers

This project leverages [Testcontainers at development time](https://docs.spring.io/spring-boot/3.5.7/reference/features/dev-services.html#features.dev-services.testcontainers), which means you can run the application with real backing services in Docker containers during development.

Run the test application starter:
```bash
./gradlew test --tests TestSpringbootExemplarApplication
```

## Project Structure

```
springboot-exemplar/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/humansreadcode/springboot_exemplar/
│   │   │       └── SpringbootExemplarApplication.java
│   │   └── resources/
│   │       ├── application.yaml           # Application configuration
│   │       ├── db/migration/              # Flyway migration scripts
│   │       ├── static/                    # Static web resources
│   │       └── templates/                 # Template files
│   └── test/
│       └── java/
│           └── com/humansreadcode/springboot_exemplar/
│               ├── SpringbootExemplarApplicationTests.java
│               ├── TestcontainersConfiguration.java
│               └── TestSpringbootExemplarApplication.java
├── build.gradle                           # Build configuration
├── settings.gradle                        # Project settings
└── gradlew                               # Gradle wrapper scripts
```

### Key Directories

- **`src/main/java`** - Application source code
- **`src/main/resources/db/migration`** - Database migration scripts managed by Flyway
- **`src/test/java`** - Test code with Testcontainers configuration
- **`gradle/wrapper`** - Gradle wrapper for consistent builds

## Key Features

- **RESTful API** - Build robust REST services with Spring Web
- **Data Persistence** - JPA/Hibernate integration with Spring Data
- **Database Migrations** - Version-controlled schema changes with Flyway
- **Event-Driven Architecture** - Kafka-based messaging with Spring Modulith events
- **Modular Design** - Spring Modulith for maintainable modular monolith architecture
- **Container-Ready** - OCI image support for cloud deployment
- **Comprehensive Testing** - Integration testing with Testcontainers

## Development Workflow

### Building the Project

```bash
# Clean build
./gradlew clean build

# Build without tests
./gradlew build -x test

# Create OCI image
./gradlew bootBuildImage
```

### Database Migrations

Database schema changes are managed through Flyway migrations:

1. Create new migration files in `src/main/resources/db/migration/`
2. Follow naming convention: `V{version}__{description}.sql`
   - Example: `V1__initial_schema.sql`
3. Migrations run automatically on application startup

### Testing Strategy

The project uses a multi-layered testing approach:

- **Unit Tests** - Fast, isolated component tests
- **Integration Tests** - Full Spring context with Testcontainers
- **Module Tests** - Spring Modulith architectural validation

All tests leverage Testcontainers for realistic backing services without manual setup.

## Coding Standards

### Package Structure
- **Note**: The package name `com.humansreadcode.springboot_exemplar` uses underscore instead of hyphen due to Java package naming requirements

### Best Practices
- Follow Spring Boot conventions and best practices
- Use dependency injection via constructor injection
- Maintain clear separation between modules
- Write tests for all new functionality
- Use meaningful variable and method names
- Document public APIs and complex logic

## Testing

### Testing Framework
- **JUnit 5** - Core testing framework with modern assertions and assumptions
- **Spring Boot Test** - Provides `@SpringBootTest` and comprehensive testing utilities
- **Testcontainers** - Provides real services (Kafka, databases) in Docker for integration tests

### Test Configuration

The `TestcontainersConfiguration` class provides:
- Kafka container setup with `apache/kafka-native:latest`
- Automatic service connection via `@ServiceConnection`
- Reusable test infrastructure

### Running Specific Tests

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests SpringbootExemplarApplicationTests

# Run tests with detailed output
./gradlew test --info
```

### Testing Best Practices
- Use Testcontainers for integration tests requiring external services
- Keep unit tests fast and isolated
- Leverage Spring Modulith test support for architectural validation
- Review and update Docker image tags to match production versions

## Contributing

Contributions are welcome! This project serves as an exemplar for modern Spring Boot development practices.

### Guidelines
- Follow the established architecture patterns
- Maintain test coverage for new features
- Use Spring Modulith conventions for module boundaries
- Write clear commit messages
- Ensure all tests pass before submitting PRs

### Development Setup
1. Fork the repository
2. Create a feature branch
3. Make your changes with appropriate tests
4. Run the full test suite
5. Submit a pull request with a clear description

## Reference Documentation

For further reference, please consider the following:

- [Official Gradle Documentation](https://docs.gradle.org)
- [Spring Boot Gradle Plugin Reference](https://docs.spring.io/spring-boot/3.5.7/gradle-plugin)
- [Spring Data JPA Reference](https://docs.spring.io/spring-boot/3.5.7/reference/data/sql.html#data.sql.jpa-and-spring-data)
- [Spring for Apache Kafka](https://docs.spring.io/spring-boot/3.5.7/reference/messaging/kafka.html)
- [Spring Modulith Documentation](https://docs.spring.io/spring-modulith/reference/)
- [Testcontainers Documentation](https://java.testcontainers.org/)
- [Flyway Migration Guide](https://docs.spring.io/spring-boot/3.5.7/how-to/data-initialization.html#howto.data-initialization.migration-tool.flyway)

### Guides
- [Accessing Data with JPA](https://spring.io/guides/gs/accessing-data-jpa/)
- [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
- [Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content/)
- [Building REST Services with Spring](https://spring.io/guides/tutorials/rest/)

## License

This project is part of the HumansReadCode initiative focused on AI-augmented modernisation practices.

---

**Version:** 0.0.1-SNAPSHOT  
**Group:** com.humansreadcode  
**Artifact:** springboot-exemplar
