---
applyTo: "**/*"
description: "Code review standards and GitHub review guidelines"
---

# Code Review Guidelines

## Review Standards

### Code Quality

- Verify adherence to Spring Boot best practices
- Check for proper dependency injection usage
- Ensure Spring Modulith boundaries are respected
- Validate proper exception handling
- Review logging implementation and levels

### Security Review

- Check for OWASP Top 10 compliance
- Verify input validation and sanitization
- Review authentication and authorization logic
- Check for hardcoded secrets or credentials
- Validate proper error handling without information disclosure

### Performance Review

- Check for potential N+1 query problems
- Review database query efficiency
- Validate proper caching implementation
- Check for blocking operations in async contexts
- Review resource management (connections, streams)

### Testing Review

- Ensure adequate test coverage for new code
- Verify proper use of Testcontainers
- Check for appropriate test isolation
- Review test naming and structure
- Validate integration test completeness

## GitHub Review Process

### Before Requesting Review

- Run all tests locally (`./gradlew test`)
- Verify build passes (`./gradlew build`)
- Check code formatting and style
- Update documentation as needed
- Add meaningful commit messages

### Review Checklist

#### Spring Boot Specific
- [ ] Controllers are thin and delegate to services
- [ ] Services implement interfaces and use DTOs
- [ ] Repositories follow Spring Data conventions
- [ ] Configuration uses `@ConfigurationProperties`
- [ ] Proper use of Spring profiles

#### Spring Modulith Specific
- [ ] Module boundaries are well-defined
- [ ] No direct dependencies between module internals
- [ ] Events are used for inter-module communication
- [ ] Module verification tests are included
- [ ] Event handlers are idempotent

#### Database & Migrations
- [ ] Flyway migrations follow naming conventions
- [ ] Database changes are backward compatible
- [ ] Proper indexing for new queries
- [ ] Migration rollback plan documented
- [ ] No direct SQL in business logic

#### Testing
- [ ] Unit tests for business logic
- [ ] Integration tests with Testcontainers
- [ ] Event-driven tests use Scenario API
- [ ] Test data is minimal and relevant
- [ ] Tests are isolated and repeatable

#### Security
- [ ] No hardcoded secrets
- [ ] Input validation at boundaries
- [ ] Proper error handling
- [ ] Authentication/authorization checks
- [ ] Secure configuration

### Review Comments

#### Constructive Feedback

- Be specific about issues and suggest solutions
- Reference relevant documentation or standards
- Explain the reasoning behind suggestions
- Acknowledge good practices when observed

#### Comment Categories

- **Must Fix**: Security issues, bugs, breaking changes
- **Should Fix**: Best practices, maintainability, performance
- **Consider**: Alternative approaches, future improvements
- **Nitpick**: Style preferences, minor optimizations

### Review Responses

#### As a Reviewer

- Provide clear, actionable feedback
- Test complex changes locally if needed
- Approve when all issues are addressed
- Re-review promptly after changes

#### As an Author

- Address all feedback or explain why not
- Ask questions if feedback is unclear
- Update tests and documentation as needed
- Thank reviewers for their time and input

## Common Issues to Watch For

### Spring Boot Anti-patterns

- Direct field injection instead of constructor injection
- Business logic in controllers
- Exposing entities directly from REST endpoints
- Missing input validation
- Improper exception handling

### Spring Modulith Issues

- Accessing internal classes from other modules
- Direct database access across modules
- Synchronous inter-module communication
- Missing event publication
- Circular module dependencies

### Database Issues

- Missing foreign key constraints
- Lack of proper indexing
- Non-transactional operations
- SQL injection vulnerabilities
- Missing migration rollback plans

### Testing Problems

- Tests that depend on external systems
- Flaky tests due to timing issues
- Insufficient test coverage
- Tests that test implementation details
- Missing integration tests for critical paths

## Automated Checks

### Pre-commit Hooks

- Code formatting (Spotless)
- Basic security scanning
- Test execution
- Build verification

### CI/CD Integration

- Automated testing with Testcontainers
- Security vulnerability scanning
- Code quality analysis
- Performance regression testing
- Documentation generation