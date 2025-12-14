# GitHub Copilot Instructions

This repository contains a Spring Boot 3.5.7 application with Java 21, Spring Modulith architecture, and modern testing practices using Testcontainers.

## Project Overview

**Technology Stack:**
- Java 21 with Spring Boot 3.5.7
- Spring Modulith for modular monolith architecture
- Spring Data JPA with Flyway migrations
- Apache Kafka for event streaming
- Testcontainers for integration testing
- Gradle build system

## Development Guidelines

This project follows modern Spring Boot best practices with a focus on:

1. **Modular Architecture** - Using Spring Modulith for well-defined module boundaries
2. **Event-Driven Design** - Leveraging application events and Kafka for loose coupling
3. **Database Migrations** - All schema changes managed through Flyway
4. **Comprehensive Testing** - Integration tests with Testcontainers
5. **Security First** - Following OWASP guidelines and secure coding practices

## Quick References

- [Spring Boot Guidelines](instructions/springboot.instructions.md)
- [Java Development Standards](instructions/java.instructions.md)
- [Spring Modulith Architecture](instructions/spring-modulith.instructions.md)
- [Contract Testing Guidelines](instructions/contract-testing.instructions.md)
- [Performance Testing Guidelines](instructions/performance-testing.instructions.md)
- [Flyway Migration Practices](instructions/flyway.instructions.md)
- [Testing Best Practices](instructions/testing.instructions.md)
- [Security Guidelines](instructions/security.instructions.md)

## Available Prompts

- [Setup Spring Boot Component](prompts/setup-spring-component.prompt.md)
- [Setup Contract Testing](prompts/setup-contract-testing.prompt.md)
- [Setup Performance Testing](prompts/setup-performance-testing.prompt.md)
- [Setup Component Testing](prompts/setup-component-testing.prompt.md)
- [Write Tests](prompts/write-tests.prompt.md)
- [Create Migration](prompts/create-migration.prompt.md)
- [Code Review](prompts/code-review.prompt.md)
- [Refactor Code](prompts/refactor-code.prompt.md)
- [Debug Issue](prompts/debug-issue.prompt.md)

## Specialized Chat Modes

*Chat modes to be created as needed for specialized workflows*

## Build Commands

```bash
# Run the application
./gradlew bootRun

# Run tests
./gradlew test

# Build the project
./gradlew build

# Run Flyway migrations
./gradlew flywayMigrate
```

## Code Style

- Use constructor injection for dependencies
- Follow Spring Modulith package structure conventions
- Write comprehensive tests with Testcontainers
- Use Flyway for all database schema changes
- Implement proper error handling and logging

## Active Technologies
- Java 21 with Spring Boot 3.5.7 + Spring Modulith 1.4.4, Spring Data JPA, Spring Kafka (planned future), Spring Security (001-spot-management)
- PostgreSQL with PostGIS for geospatial data, Flyway for migrations (initial table + indexes) (001-spot-management)

## Recent Changes
- 001-spot-management: Added Java 21 with Spring Boot 3.5.7 + Spring Modulith 1.4.4, Spring Data JPA, Spring Kafka (planned future), Spring Security
