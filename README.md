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
  - PostgreSQL module for database integration
  - JUnit Jupiter integration
- **Spring Modulith Test** - Modular architecture testing
- **Specmatic** - Contract-first API testing and external service mocking
  - REST API virtualization for external dependencies
  - Kafka virtualization for event-driven testing
  - Contract validation and stub generation
- **Cucumber Java** - BDD component testing with Gherkin scenarios
- **k6** - Performance and load testing
- **OWASP ZAP** - Security testing and vulnerability scanning
- **AssertJ** - Fluent assertions for comprehensive test validation

### Development Tools
- **Docker** - Containerization (via Testcontainers for PostgreSQL)
- **Specmatic** - Contract-first testing with Kafka and REST API virtualization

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

## Git Hooks Quality Strategy

This project uses Gradle-native Git hooks to implement automated quality checks that run at different stages of the Git workflow. By leveraging Gradle tasks, we ensure consistent cross-platform execution without external dependencies.

### Quick Setup

**Install Git hooks (one-time setup):**
```bash
# Gradle automatically installs hooks on project configuration
./gradlew installGitHooks

# Verify installation
ls -la .git/hooks/

# Manual execution for testing
./gradlew preCommitChecks
./gradlew prePushChecks
```

### Multi-Stage Execution

**Pre-Commit Stage (< 30 seconds):**
- **Secrets Scanning** - Gitleaks detects hardcoded secrets
- **Code Formatting** - Spotless applies consistent formatting
- **Basic Linting** - Fast syntax and style validation

**Pre-Push Stage (2-5 minutes):**
- **Static Analysis** - PMD, Checkstyle, SpotBugs comprehensive validation
- **Unit Tests** - Fast test suite execution
- **Contract Validation** - Specmatic contract compliance

**Commit-Msg Stage (< 5 seconds):**
- **Conventional Commits** - Enforce commit message standards
- **Issue Linking** - Validate ticket references

### Integration with Test Commands

Git hooks integrate seamlessly with the specialized test commands:

```bash
# Git hooks automatically run during commits and pushes
git commit -m "feat: new feature"  # Runs preCommitChecks automatically
git push                           # Runs prePushChecks automatically

# Manual hook execution
./gradlew preCommitChecks         # Run pre-commit checks manually
./gradlew prePushChecks           # Run pre-push checks manually
./gradlew secretsCheck            # Run secrets scanning only
git commit --no-verify -m "msg"   # Skip hooks for emergency fixes
```

### Developer Experience Features

- **Zero Dependencies** - No Python or external framework installation required
- **Gradle Integration** - Native IDE support and familiar build patterns
- **Automatic Formatting** - Code is formatted automatically via Spotless
- **Incremental Execution** - Gradle's incremental builds optimize performance
- **Emergency Bypass** - Use `git commit --no-verify` for urgent fixes
- **Consistent Cross-Platform** - JVM ensures identical behavior across environments

See [Git Hooks Instructions](.github/instructions/git-hooks.instructions.md) for comprehensive setup and configuration details.

### Running Tests

Execute the full test suite:
```bash
./gradlew test
```

#### Specialized Test Commands

```bash
# Contract testing with Specmatic
./gradlew testContract

# Narrow integration tests with TestContainers PostgreSQL
./gradlew testIntegration

# BDD component tests with Cucumber Java
./gradlew testComponent

# Security testing with OWASP ZAP
./gradlew testSecurity

# Performance testing with k6
./gradlew testPerformance
```

Tests leverage TestContainers for PostgreSQL and Specmatic for external service virtualization.

### Development Mode with Testcontainers

This project leverages [Testcontainers at development time](https://docs.spring.io/spring-boot/3.5.7/reference/features/dev-services.html#features.dev-services.testcontainers), which means you can run the application with real backing services in Docker containers during development.

Run the test application starter:
```bash
./gradlew test --tests TestSpringbootExemplarApplication
```

## Project Structure

```
springboot-exemplar/
├── .github/
│   ├── instructions/                      # Development guidelines
│   │   ├── springboot.instructions.md     # Spring Boot best practices
│   │   ├── testing.instructions.md        # Testing standards
│   │   ├── contract-testing.instructions.md # Contract-first API testing
│   │   ├── component-testing.instructions.md # BDD component testing
│   │   ├── performance-testing.instructions.md # k6 performance testing
│   │   └── flyway.instructions.md         # Database migration practices
│   └── prompts/                           # Setup automation prompts
│       ├── setup-spring-component.prompt.md
│       ├── setup-contract-testing.prompt.md
│       ├── setup-component-testing.prompt.md
│       └── setup-performance-testing.prompt.md
├── .specify/memory/
│   └── constitution.md                    # Project governance and architecture
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/humansreadcode/springboot_exemplar/
│   │   │       └── SpringbootExemplarApplication.java
│   │   └── resources/
│   │       ├── application.yaml           # Application configuration
│   │       ├── contracts/                 # OpenAPI specifications
│   │       └── db/migration/              # Flyway migration scripts
│   └── test/
│       ├── performance/                   # k6 performance tests
│       │   ├── tests/                     # Test scenarios (smoke, load, stress)
│       │   └── utils/                     # Test utilities and helpers
│       ├── resources/
│       │   ├── component/                 # Component test resources
│       │   ├── isolation/                 # Shared test resources
│       │   └── specmatic.yaml             # Specmatic configuration
│       └── java/
│           ├── component/                 # BDD component tests
│           │   ├── ComponentTestRunner.java
│           │   ├── ComponentTestBase.java
│           │   ├── steps/                 # Cucumber step definitions
│           │   └── hooks/                 # Test hooks
│           ├── isolation/                 # Shared test scaffolding
│           │   ├── IsolationTestApplication.java
│           │   └── IsolationTestConfiguration.java
│           ├── contract/                  # Contract-only scaffolding
│           │   ├── ContractTestApplication.java
│           │   └── ContractTestConfiguration.java
│           └── com/humansreadcode/springboot_exemplar/
│               ├── SpringbootExemplarApplicationTests.java
│               ├── TestcontainersConfiguration.java
│               └── TestSpringbootExemplarApplication.java
├── build.gradle                           # Build configuration
├── settings.gradle                        # Project settings
└── gradlew                               # Gradle wrapper scripts
```

### Key Directories

- **`src/main/java`** - Application source code with Spring Modulith architecture
- **`src/main/resources/contracts`** - OpenAPI specifications for contract-first development
- **`src/main/resources/db/migration`** - Database migration scripts managed by Flyway
- **`src/test/performance`** - k6 performance and load testing scripts
- **`src/test/java/component`** - BDD component tests with Cucumber Java
- **`src/test/java/isolation`** - Shared test scaffolding (component/performance/security)
- **`src/test/java/contract`** - Contract-only test scaffolding with Specmatic
- **`.github/instructions`** - Comprehensive development guidelines and standards
- **`.github/prompts`** - Automated setup prompts for development workflows
- **`.specify/memory/constitution.md`** - Project governance and architectural principles

## Key Features

- **RESTful API** - Build robust REST services with Spring Web
- **Data Persistence** - JPA/Hibernate integration with Spring Data and PostgreSQL
- **Database Migrations** - Version-controlled schema changes with Flyway
- **Event-Driven Architecture** - Kafka-based messaging with Spring Modulith events
- **Modular Design** - Spring Modulith for maintainable modular monolith architecture
- **Contract-First Development** - OpenAPI specifications with Specmatic validation
- **BDD Component Testing** - Cucumber Java with Gherkin scenarios for business validation
- **Performance Testing** - k6 load testing with realistic database scenarios
- **Comprehensive Testing** - Multi-layer testing strategy with proper scaffolding separation
- **Container-Ready** - OCI image support with Testcontainers for development and testing

## Development Workflow

### Building the Project

```bash
# Clean build with all tests
./gradlew clean build

# Build without tests
./gradlew build -x test

# Build with specific test types
./gradlew build -x testPerformance -x testSecurity  # Skip long-running tests

# Create OCI image
./gradlew bootBuildImage
```

### Comprehensive Testing Workflow

```bash
# Full testing pipeline (recommended for CI/CD)
./gradlew clean testContract testIntegration testComponent test

# Development testing (fast feedback)
./gradlew test testContract

# Pre-release testing (comprehensive validation)
./gradlew test testContract testIntegration testComponent testSecurity testPerformance
```

### Database Migrations

Database schema changes are managed through Flyway migrations:

1. Create new migration files in `src/main/resources/db/migration/`
2. Follow naming convention: `V{version}__{description}.sql`
   - Example: `V1__initial_schema.sql`
3. Migrations run automatically on application startup

### Testing Strategy

The project implements a comprehensive 6-layer testing pyramid with standardized scaffolding:

#### Test Architecture
- **Contract Testing** - Specmatic-based API validation with `ContractTestApplication` (contract-only)
- **BDD Component Testing** - Cucumber Java business scenarios with `IsolationTestApplication` (shared)
- **Unit Tests** - Fast, isolated component tests with Spring Boot Test
- **Integration Tests** - Focused integration with Testcontainers PostgreSQL
- **Performance Testing** - k6 load testing with real database scenarios
- **Security Testing** - OWASP ZAP vulnerability scanning and penetration testing
- **Module Tests** - Spring Modulith architectural validation and event testing

#### Test Scaffolding Separation
- **ContractTestApplication** - Exclusive to contract testing with mocked services
- **IsolationTestApplication** - Shared by component, performance, and security testing with real services
- **Standardized Directory Structure** - Maven/Gradle conventions with proper resource organization
- **Gradle Test Tasks** - Specialized commands for each test type with proper isolation

#### External Dependencies
- **Testcontainers PostgreSQL** - Real database for integration and performance testing
- **Specmatic Virtualization** - Contract-based mocking for external REST APIs and Kafka events
- **k6 Performance Scripts** - Load testing with realistic user scenarios and database volumes

All testing follows contract-first principles with OpenAPI specifications driving development.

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

The test infrastructure provides:
- **TestContainers PostgreSQL** - Real database for integration testing with `@ServiceConnection`
- **Specmatic Kafka Virtualization** - Contract-based Kafka event mocking and validation
- **Specmatic REST Stubs** - External API mocking with contract validation
- **Reusable Test Infrastructure** - Shared scaffolding across test types

### Running Specific Tests

```bash
# Run all standard tests (unit + integration)
./gradlew test

# Run contract tests with Specmatic validation
./gradlew testContract

# Run narrow integration tests with real dependencies
./gradlew testIntegration

# Run BDD component tests with Cucumber scenarios
./gradlew testComponent

# Run security testing with OWASP ZAP
./gradlew testSecurity

# Run performance testing with k6 load tests
./gradlew testPerformance

# Run smoke tests only (subset of performance tests)
./gradlew smokeTest

# Run Spring Modulith architectural verification
./gradlew test --tests "*ModularityTests"

# Run specific test class with detailed output
./gradlew test --tests SpringbootExemplarApplicationTests --info
```

### Testing Best Practices
- **Contract-First Development** - Define OpenAPI specs and Kafka event schemas before implementation
- **Use Proper Test Scaffolding** - ContractTestApplication for contracts only, IsolationTestApplication for shared testing
- **Testcontainers for PostgreSQL Only** - Use Specmatic virtualization for external REST/Kafka dependencies
- **Specmatic Event Testing** - Contract-based Kafka event validation and mocking
- **BDD for Business Logic** - Write Cucumber scenarios in business language for component testing
- **Performance Validation** - Use k6 with real database loads to validate performance requirements
- **Keep Unit Tests Fast** - Isolated component tests under 100ms execution time
- **Spring Modulith Validation** - Verify module boundaries and event flows in dedicated tests
- **Standardized Directory Structure** - Follow Maven/Gradle conventions for all test resources
- **Event-Driven Testing** - Use Scenario API for testing cross-module event communication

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
- [Building REST Services with Spring](https://spring.io/guides/tutorials/rest/)

## License

This project is part of the HumansReadCode initiative focused on AI-augmented modernisation practices.

---

**Version:** 0.0.1-SNAPSHOT  
**Group:** com.humansreadcode  
**Artifact:** springboot-exemplar
