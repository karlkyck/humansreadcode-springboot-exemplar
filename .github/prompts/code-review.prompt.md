---
agent: 'agent'
model: Claude Sonnet 4.5
tools: ['search/codebase', 'search/textSearch', 'search/readFile']
description: 'Perform comprehensive code review following project standards'
---

# Code Review

You are performing a comprehensive code review for a Spring Boot application following the project's established standards and best practices.

## Review Focus Areas

### 1. Spring Boot Best Practices

**Architecture & Design:**
- [ ] Controllers are thin and delegate to services
- [ ] Services implement interfaces for testability
- [ ] Proper separation of concerns (Controller -> Service -> Repository)
- [ ] DTOs used for API contracts, not entities
- [ ] Business logic contained in service layer

**Dependency Injection:**
- [ ] Constructor injection used (not field injection)
- [ ] Dependencies declared as `private final`
- [ ] No circular dependencies
- [ ] Proper bean scope usage

**Configuration:**
- [ ] `@ConfigurationProperties` used for type-safe configuration
- [ ] No hardcoded values in business logic
- [ ] Proper use of Spring profiles
- [ ] Environment-specific configurations separated

### 2. Spring Modulith Compliance

**Module Boundaries:**
- [ ] Module structure follows package conventions
- [ ] Internal classes in `internal` sub-packages
- [ ] No direct access to other modules' internal classes
- [ ] Public APIs clearly defined with interfaces

**Event-Driven Design:**
- [ ] Events used for inter-module communication
- [ ] Events are immutable (preferably records)
- [ ] Event names use past tense (e.g., `OrderCreated`)
- [ ] Event handlers are idempotent
- [ ] Proper use of `@ApplicationModuleListener`

### 3. Database & JPA Review

**Entity Design:**
- [ ] Proper JPA annotations usage
- [ ] Appropriate relationship mappings
- [ ] Correct cascade types
- [ ] Proper equals/hashCode implementation
- [ ] Audit fields included (created_at, updated_at)

**Repository Pattern:**
- [ ] Extends appropriate Spring Data interfaces
- [ ] Custom queries use `@Query` when needed
- [ ] No business logic in repositories
- [ ] Proper query optimization

**Flyway Migrations:**
- [ ] Migration files follow naming conventions
- [ ] Backward compatible changes
- [ ] Proper indexing strategy
- [ ] Migration comments and documentation
- [ ] Rollback procedures documented

### 4. Security Review (OWASP Compliance)

**Input Validation:**
- [ ] All input validated at service boundaries
- [ ] Parameterized queries used (no string concatenation)
- [ ] XSS prevention in output
- [ ] File upload validation if applicable

**Authentication & Authorization:**
- [ ] Proper use of Spring Security
- [ ] Method-level security where needed
- [ ] Role-based access control implemented
- [ ] Session management configured securely

**Data Protection:**
- [ ] No secrets hardcoded in source code
- [ ] Sensitive data properly encrypted
- [ ] Secure communication (HTTPS) enforced
- [ ] Proper error handling (no information disclosure)

### 5. Performance Considerations

**Database Performance:**
- [ ] No N+1 query problems
- [ ] Proper use of pagination for large datasets
- [ ] Appropriate fetch strategies
- [ ] Database indexes for common queries

**Caching:**
- [ ] Appropriate caching strategy implemented
- [ ] Cache eviction policies defined
- [ ] No cache-related data inconsistencies

**Async Processing:**
- [ ] Long-running operations made asynchronous
- [ ] Proper thread pool configuration
- [ ] Event-driven architecture used appropriately

### 6. Testing Review

**Test Coverage:**
- [ ] Unit tests for business logic
- [ ] Integration tests with Testcontainers
- [ ] Event-driven scenarios tested
- [ ] Edge cases and error conditions covered

**Test Quality:**
- [ ] Tests are isolated and repeatable
- [ ] Meaningful test names and assertions
- [ ] Proper use of test data builders
- [ ] No test dependencies on external systems

### 7. Code Quality

**Java Best Practices:**
- [ ] Modern Java features used appropriately (records, pattern matching)
- [ ] Proper exception handling
- [ ] Resource management (try-with-resources)
- [ ] No code smells (magic numbers, duplicated code)

**Logging:**
- [ ] Appropriate logging levels used
- [ ] Structured logging format
- [ ] No sensitive information logged
- [ ] Performance impact considered

**Documentation:**
- [ ] Public APIs documented with Javadoc
- [ ] Complex business logic explained
- [ ] README updated if needed
- [ ] Migration purposes documented

## Common Issues to Flag

### Critical Issues (Must Fix)

**Security Vulnerabilities:**
```java
// ❌ SQL Injection risk
String query = "SELECT * FROM users WHERE id = " + userId;

// ✅ Parameterized query
@Query("SELECT u FROM User u WHERE u.id = :userId")
User findByUserId(@Param("userId") Long userId);
```

**Spring Modulith Violations:**
```java
// ❌ Direct access to another module's internal class
import com.example.orders.internal.OrderProcessor;

// ✅ Use public API or events
@ApplicationModuleListener
void on(OrderCreated event) { ... }
```

### Major Issues (Should Fix)

**Performance Problems:**
```java
// ❌ N+1 Query problem
@OneToMany(fetch = FetchType.EAGER)
private List<OrderItem> items;

// ✅ Use appropriate fetch strategy
@OneToMany(fetch = FetchType.LAZY)
@JoinColumn(name = "order_id")
private List<OrderItem> items;
```

**Testing Issues:**
```java
// ❌ Testing implementation details
verify(orderRepository).save(any(Order.class));

// ✅ Testing behavior
assertThat(result.getStatus()).isEqualTo(OrderStatus.CREATED);
```

### Minor Issues (Consider)

**Code Style:**
```java
// ❌ Field injection
@Autowired
private OrderService orderService;

// ✅ Constructor injection
private final OrderService orderService;

public OrderController(OrderService orderService) {
    this.orderService = orderService;
}
```

## Review Process

### 1. Automated Checks First
- Run build and tests: `./gradlew build`
- Check for compilation errors
- Review test coverage reports
- Run static analysis tools if available

### 2. Manual Review
- Review code changes line by line
- Check adherence to project conventions
- Verify business logic correctness
- Assess security implications

### 3. Architecture Review
- Verify module boundaries maintained
- Check event-driven patterns usage
- Review database design decisions
- Assess performance implications

### 4. Testing Review
- Ensure new functionality is tested
- Review test quality and coverage
- Check integration test completeness
- Verify Testcontainers usage

## Feedback Guidelines

### Constructive Comments
- Be specific about issues and provide solutions
- Reference project conventions or documentation
- Explain the reasoning behind suggestions
- Acknowledge good practices when observed

### Comment Examples

**Security Issue:**
```
🔴 SECURITY: This code is vulnerable to SQL injection. Use parameterized queries instead.

Current:
String sql = "SELECT * FROM orders WHERE customer_id = " + customerId;

Suggested:
@Query("SELECT o FROM Order o WHERE o.customerId = :customerId")
List<Order> findByCustomerId(@Param("customerId") Long customerId);

Reference: [Security Guidelines](../instructions/security.instructions.md)
```

**Performance Concern:**
```
⚠️ PERFORMANCE: This could cause N+1 queries. Consider using @EntityGraph or a custom query.

Reference: [Performance Guidelines](../instructions/performance.instructions.md)
```

**Best Practice:**
```
💡 SUGGESTION: Consider using constructor injection instead of field injection for better testability.

Reference: [Spring Boot Guidelines](../instructions/springboot.instructions.md)
```

### Final Checklist

Before approving:
- [ ] All critical and major issues addressed
- [ ] Tests pass and provide adequate coverage
- [ ] Documentation updated as needed
- [ ] Code follows project conventions
- [ ] No security vulnerabilities introduced
- [ ] Performance implications considered
- [ ] Spring Modulith boundaries respected