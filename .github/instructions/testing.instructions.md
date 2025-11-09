---
applyTo: "**/*Test.java,**/test/**/*.java"
description: "Testing standards and practices for Spring Boot with Testcontainers"
---

# Testing Guidelines

## Testing Strategy

### Test Pyramid

- **Unit Tests** - Fast, isolated tests for business logic
- **Integration Tests** - Test module interactions with Testcontainers
- **End-to-End Tests** - Full application flow testing

### Spring Boot Testing

- Use `@SpringBootTest` for full application context tests
- Use `@WebMvcTest` for controller layer tests
- Use `@DataJpaTest` for repository layer tests
- Use `@ApplicationModuleTest` for Spring Modulith module testing

### Testcontainers Integration

- Use Testcontainers for database integration tests
- Use Kafka Testcontainers for event-driven testing
- Prefer `@ServiceConnection` annotation for automatic configuration
- Use `@Testcontainers` and `@Container` for container lifecycle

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