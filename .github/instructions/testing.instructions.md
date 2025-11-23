---
applyTo: "**/*Test.java,**/test/**/*.java"
description: "Testing standards and practices for Spring Boot with Testcontainers"
---

# Testing Guidelines

## Testing Strategy

### Test Pyramid

- **Unit Tests** - Fast, isolated tests for business logic
- **Contract Tests** - Specmatic-based API contract validation with external examples
- **Narrow Integration Tests** - Focused tests with Specmatic stubs (REST/Kafka) or TestContainers (PostgreSQL only)
- **Module Integration Tests** - Spring Modulith module boundary and event testing
- **End-to-End Tests** - Full application flow testing

### Spring Boot Testing

- Use ContractTestApplication (src/test/java/contract) exclusively for contract testing with mocked services
- Use IsolationTestApplication (src/test/java/isolation) for component, performance, and security testing with real services
- Use `@WebMvcTest` for controller layer tests
- Use `@DataJpaTest` with TestContainers for PostgreSQL repository tests
- Use `@ApplicationModuleTest` for Spring Modulith module testing
- Use Specmatic stubs for external REST/Kafka dependencies

### Testcontainers Integration

- Use TestContainers PostgreSQL in IsolationTestApplication for component/performance/security testing
- Use Specmatic virtualisation for external REST APIs and Kafka in narrow integration tests
- Prefer `@ServiceConnection` annotation for automatic configuration
- Use `@Testcontainers` and `@Container` for container lifecycle in IsolationTestConfiguration
- Keep contract tests isolated with mocked dependencies in ContractTestApplication

### Naming Conventions

- Test classes end with `Test` (e.g., `OrderServiceTest`)
- Integration tests end with `IntegrationTest`
- Test methods use descriptive names: `should_create_order_when_valid_request()`

### Test Structure

- Follow Arrange-Act-Assert (AAA) pattern
- Use `@DisplayName` for readable test descriptions
- Group related tests with `@Nested` classes
- Use `@ParameterizedTest` for multiple input scenarios

### Assertions

- Prefer AssertJ fluent assertions over JUnit assertions
- Use specific assertion methods for better error messages
- Test both success and failure scenarios
- Verify exception messages and types

### Test Data

- Use factory methods or builders for test data creation
- Keep test data minimal and relevant
- Use `@Sql` for database test setup when needed
- Prefer programmatic setup over external files

### Directory Structure

Follow the standardized testing directory structure:

```
src/test/
├── performance/                              # k6 performance tests
├── resources/
│   ├── component/                           # Component-specific resources
│   ├── isolation/                          # Shared test resources
│   └── specmatic.yaml                     # Shared Specmatic configuration
└── java/
    ├── component/                          # Component test Java code (BDD)
    │   ├── ComponentTestRunner.java        # Cucumber test runner
    │   ├── ComponentTestBase.java          # Spring Boot test context
    │   └── steps/                          # Step definitions
    ├── isolation/                          # Shared test scaffolding (component/performance/security)
    └── contract/                           # Contract-only test scaffolding
```

**Key Rules**:
- Java files: `src/test/java/{package}/`
- Resources: `src/test/resources/{package}/`
- Contract testing: Exclusive ContractTestApplication
- Component/Performance/Security: Shared IsolationTestApplication

### Spring Modulith Testing

- Use `Scenario` API for event-driven testing
- Test module boundaries and event publication
- Verify module structure with verification tests
- Test cross-module interactions through events only

### Performance

- Keep unit tests fast (< 100ms)
- Use `@DirtiesContext` sparingly
- Share application context where possible
- Use test slices to reduce context loading time