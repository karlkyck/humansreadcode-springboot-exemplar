---
mode: 'agent'
model: Claude Sonnet 4  
tools: ['codebase', 'semantic_search', 'get_errors', 'run_in_terminal']
description: 'Debug issues in Spring Boot applications with systematic troubleshooting approach'
---

# Debug Issue

You are tasked with debugging issues in a Spring Boot application using systematic troubleshooting techniques.

## Information Required

Ask for the following if not provided:

1. **Issue Description**: What is the problem or unexpected behavior
2. **Error Messages**: Any stack traces, logs, or error messages
3. **Steps to Reproduce**: How to trigger the issue
4. **Environment**: Development, testing, or production environment
5. **Recent Changes**: Any code changes that might have caused the issue

## Debugging Strategy

### 1. Gather Information

**Application Logs:**
```bash
# Check application logs
./gradlew bootRun --debug

# Check specific log files
tail -f logs/application.log

# Search for specific errors
grep -r "ERROR" logs/
```

**System Information:**
```bash
# Check Java version
java -version

# Check memory usage
jps -v

# Check database connectivity
./gradlew flywayInfo
```

### 2. Common Spring Boot Issues

**Startup Issues:**

*Bean Creation Failures:*
```java
// Common cause: Circular dependency
@Service
public class OrderService {
    private final PaymentService paymentService; // Depends on PaymentService
}

@Service  
public class PaymentService {
    private final OrderService orderService; // Depends on OrderService - CIRCULAR!
}

// Solution: Break circular dependency
@Service
public class OrderService {
    private final ApplicationEventPublisher events;
    
    public void processOrder(Order order) {
        // Process order
        events.publishEvent(new OrderProcessed(order.getId()));
    }
}

@Service
public class PaymentService {
    @ApplicationModuleListener
    void on(OrderProcessed event) {
        // Handle payment asynchronously
    }
}
```

*Configuration Issues:*
```yaml
# Common issue: Missing configuration
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/mydb
    username: ${DB_USERNAME:postgres}  # Use environment variable with fallback
    password: ${DB_PASSWORD:password}

# Missing Flyway configuration
  flyway:
    enabled: true
    locations: classpath:db/migration
```

**Database Issues:**

*Connection Problems:*
```bash
# Test database connection
./gradlew flywayValidate

# Check migration status  
./gradlew flywayInfo

# Repair migration issues
./gradlew flywayRepair
```

*JPA/Hibernate Issues:*
```java
// Common issue: LazyInitializationException
@Entity
public class Order {
    @OneToMany(fetch = FetchType.LAZY)
    private List<OrderItem> items; // Accessed outside transaction
}

// Solution: Use @Transactional or JOIN FETCH
@Transactional(readOnly = true)
public OrderResponse getOrderWithItems(Long orderId) {
    return orderRepository.findByIdWithItems(orderId)
            .map(OrderResponse::from)
            .orElseThrow(() -> new OrderNotFoundException(orderId));
}
```

### 3. Spring Modulith Debugging

**Module Boundary Violations:**
```java
// Run module verification
@Test
void verifyModuleStructure() {
    ApplicationModules modules = ApplicationModules.of(SpringbootExemplarApplication.class);
    modules.verify(); // Will fail if boundaries are violated
}
```

**Event Publishing Issues:**
```java
// Debug event publication
@Component
public class EventDebugger {
    private static final Logger logger = LoggerFactory.getLogger(EventDebugger.class);
    
    @ApplicationModuleListener
    void onAnyEvent(Object event) {
        logger.info("Event published: {} at {}", 
                   event.getClass().getSimpleName(), 
                   Instant.now());
    }
}
```

### 4. Performance Debugging

**Database Performance:**
```yaml
# Enable SQL logging
spring:
  jpa:
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        use_sql_comments: true
        
logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

**N+1 Query Detection:**
```java
// Add this to test to detect N+1 queries
@Test
void shouldNotHaveNPlusOneQueries() {
    Statistics stats = entityManagerFactory.unwrap(SessionFactory.class)
            .getStatistics();
    stats.setStatisticsEnabled(true);
    stats.clear();
    
    // Execute your code
    orderService.getAllOrdersWithItems();
    
    // Check query count
    long queryCount = stats.getQueryExecutionCount();
    assertThat(queryCount).isLessThanOrEqualTo(2); // Should be 1 or 2, not N+1
}
```

**Memory Issues:**
```bash
# Generate heap dump
jcmd <pid> GC.run_finalization
jcmd <pid> VM.classloader_stats

# Analyze with tools like VisualVM or Eclipse MAT
```

### 5. Testing Issues

**Testcontainers Problems:**
```java
// Common issue: Container not starting
@Testcontainers
class DatabaseIntegrationTest {
    
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test") 
            .withPassword("test")
            .withInitScript("init-test.sql"); // Make sure script exists
    
    @Test
    void shouldConnectToDatabase() {
        assertTrue(postgres.isRunning());
        assertNotNull(postgres.getJdbcUrl());
    }
}
```

**Test Isolation Issues:**
```java
// Use @DirtiesContext sparingly, prefer @Transactional
@Test
@Transactional
@Rollback
void shouldNotAffectOtherTests() {
    // Test code that modifies database
    // Changes will be rolled back automatically
}
```

### 6. Runtime Debugging

**Logging Strategy:**
```java
@Service
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    public OrderResponse createOrder(OrderRequest request) {
        logger.debug("Creating order for customer: {}", request.customerId());
        
        try {
            Order order = processOrder(request);
            logger.info("Order created successfully: {}", order.getId());
            return OrderResponse.from(order);
        } catch (Exception e) {
            logger.error("Failed to create order for customer: {}", 
                        request.customerId(), e);
            throw e;
        }
    }
}
```

**Actuator Endpoints:**
```yaml
# Enable debugging endpoints
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,loggers,beans,env
  endpoint:
    health:
      show-details: always
```

**Health Checks:**
```java
@Component
public class DatabaseHealthIndicator implements HealthIndicator {
    private final DataSource dataSource;
    
    @Override
    public Health health() {
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(1)) {
                return Health.up()
                        .withDetail("database", "Available")
                        .build();
            }
        } catch (SQLException e) {
            return Health.down()
                    .withDetail("database", "Unavailable")
                    .withDetail("error", e.getMessage())
                    .build();
        }
        return Health.down().build();
    }
}
```

### 7. Security Debugging

**Authentication Issues:**
```java
// Debug security configuration
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                // Add debug logging
                .build();
    }
}

# Enable security debugging
logging:
  level:
    org.springframework.security: DEBUG
```

### 8. Debugging Tools and Techniques

**Remote Debugging:**
```bash
# Start application with debug port
./gradlew bootRun --debug-jvm

# Or with specific port
export JAVA_TOOL_OPTIONS="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005"
./gradlew bootRun
```

**Profiling:**
```bash
# Use JProfiler, YourKit, or async-profiler
java -jar async-profiler.jar -e cpu -d 30 -f profile.html <pid>
```

**Load Testing:**
```bash
# Use Artillery, JMeter, or simple curl
for i in {1..100}; do
  curl -X POST http://localhost:8080/api/orders \
       -H "Content-Type: application/json" \
       -d '{"customerId":1,"items":[]}' &
done
```

## Systematic Debugging Process

### Step 1: Reproduce the Issue
- Create minimal test case
- Document exact steps to reproduce  
- Verify issue exists in clean environment

### Step 2: Collect Evidence
- Gather all error messages and stack traces
- Check application and database logs
- Review recent code changes
- Check system resources (memory, CPU, disk)

### Step 3: Form Hypothesis
- Based on evidence, form hypothesis about root cause
- Consider common issues for the symptom
- Think about recent changes that might cause issue

### Step 4: Test Hypothesis
- Create focused test to verify hypothesis
- Use debugging tools to inspect state
- Add targeted logging if needed
- Isolate the problematic component

### Step 5: Implement Fix
- Make minimal change to fix root cause
- Add tests to prevent regression
- Verify fix resolves original issue
- Test for unintended side effects

### Step 6: Verify Resolution
- Run full test suite
- Deploy to test environment
- Monitor for related issues
- Document the fix and prevention

## Common Debugging Commands

```bash
# Build and test
./gradlew clean build

# Run with debug logging
./gradlew bootRun --debug

# Check dependencies
./gradlew dependencies

# Analyze build issues
./gradlew build --stacktrace --info

# Database operations
./gradlew flywayInfo
./gradlew flywayValidate  
./gradlew flywayRepair

# Generate test reports
./gradlew test jacocoTestReport

# Check for security vulnerabilities
./gradlew dependencyCheckAnalyze
```

## Documentation

Always document:
- Root cause of the issue
- Steps taken to debug
- Final solution implemented
- Prevention measures added
- Any configuration changes made

Create or update troubleshooting guides for common issues to help future debugging efforts.