# Spring Modulith Best Practices

## Overview

Spring Modulith is a framework for building well-structured modular monolithic applications. It provides tools to define, verify, and document module boundaries, enabling event-driven architectures within a monolithic deployment model.

## Module Organization

### Module Structure

```
src/main/java/com/humansreadcode/springboot_exemplar/
├── module1/
│   ├── ModuleConfiguration.java          # Module-specific configuration
│   ├── Module1Controller.java            # API layer
│   ├── Module1Service.java               # Business logic
│   ├── Module1Repository.java            # Data access
│   ├── internal/                         # Internal implementation details
│   │   ├── InternalService.java
│   │   └── InternalModel.java
│   └── events/                           # Module events
│       ├── Module1Event.java
│       └── Module1EventListener.java
└── module2/
    └── ...
```

### Module Naming Conventions

- Use lowercase package names following Java conventions
- Each module should be a single package under the application root
- Use `internal` sub-package for implementation details not exposed to other modules
- Use `events` sub-package for event definitions and handlers

## Module Boundaries

### API vs Internal

**Public API** (exposed to other modules):
```java
package com.humansreadcode.springboot_exemplar.orders;

// Public service interface
public interface OrderService {
    OrderResponse createOrder(OrderRequest request);
    Optional<OrderResponse> findOrder(Long orderId);
}
```

**Internal Implementation** (hidden from other modules):
```java
package com.humansreadcode.springboot_exemplar.orders.internal;

// Internal implementation - not accessible by other modules
@Service
class OrderServiceImpl implements OrderService {
    // Implementation details
}
```

### Rules

1. **Named Interfaces** - Mark module boundaries with explicit interfaces
2. **Internal Package** - Place implementation classes in `internal` sub-packages
3. **No Direct Dependencies** - Modules should not directly access internal classes of other modules
4. **Event-Driven Communication** - Prefer events over direct method calls between modules

## Event-Driven Architecture

### Publishing Events

```java
package com.humansreadcode.springboot_exemplar.orders;

import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    
    private final ApplicationEventPublisher events;
    
    public OrderService(ApplicationEventPublisher events) {
        this.events = events;
    }
    
    public Order createOrder(OrderRequest request) {
        Order order = // ... create order
        
        // Publish domain event
        events.publishEvent(new OrderCreated(order.getId(), order.getCustomerId()));
        
        return order;
    }
}
```

### Event Definitions

```java
package com.humansreadcode.springboot_exemplar.orders.events;

import org.springframework.modulith.events.Externalized;

// Domain event
public record OrderCreated(
    Long orderId,
    Long customerId
) {
    // Events should be immutable (records are perfect)
    // Include only necessary data, not entire entities
}

// Externalized event (published to Kafka)
@Externalized("orders::created")
public record OrderCreatedExternalized(
    Long orderId,
    Long customerId,
    String eventType
) {}
```

### Consuming Events

```java
package com.humansreadcode.springboot_exemplar.inventory;

import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;
import com.humansreadcode.springboot_exemplar.orders.events.OrderCreated;

@Service
class InventoryEventHandler {
    
    // Asynchronous event listener
    @ApplicationModuleListener
    void on(OrderCreated event) {
        // React to order creation
        // This runs asynchronously and transactionally
    }
}
```

### Event Best Practices

1. **Use Records** - Define events as immutable records
2. **Minimal Data** - Include only essential data in events, not full entities
3. **Past Tense** - Name events in past tense (e.g., `OrderCreated`, not `CreateOrder`)
4. **Asynchronous** - Use `@ApplicationModuleListener` for async processing
5. **Idempotent** - Design event handlers to be idempotent
6. **Event Store** - Events are automatically persisted with Spring Modulith JPA integration

## Persistence

### Event Persistence Configuration

Events are automatically persisted using the Spring Modulith JPA starter:

```java
// Dependency in build.gradle
implementation 'org.springframework.modulith:spring-modulith-starter-jpa'
```

### Database Schema

Spring Modulith creates an event publication log table to track event processing:

```sql
-- Migration file example: V2__create_event_publication_log.sql
-- Spring Modulith manages this automatically, but you can customize if needed
```

### Repository Patterns

```java
package com.humansreadcode.springboot_exemplar.orders.internal;

import org.springframework.data.jpa.repository.JpaRepository;

// Keep repositories in internal package
interface OrderRepository extends JpaRepository<Order, Long> {
    // Module-specific queries
}
```

## Testing Modules

### Module Structure Tests

```java
package com.humansreadcode.springboot_exemplar;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModularityTests {
    
    ApplicationModules modules = ApplicationModules.of(SpringbootExemplarApplication.class);
    
    @Test
    void verifyModuleStructure() {
        // Verify module boundaries are respected
        modules.verify();
    }
    
    @Test
    void documentModules() {
        // Generate module documentation
        new Documenter(modules)
            .writeDocumentation()
            .writeIndividualModulesAsPlantUml();
    }
}
```

### Integration Tests

```java
package com.humansreadcode.springboot_exemplar.orders;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;

@ApplicationModuleTest
class OrderModuleTests {
    
    @Test
    void shouldPublishOrderCreatedEvent(Scenario scenario) {
        scenario.stimulate(() -> orderService.createOrder(request))
                .andWaitForEventOfType(OrderCreated.class)
                .toArriveAndVerify(event -> {
                    assertThat(event.orderId()).isNotNull();
                });
    }
}
```

### Test Best Practices

1. **Verify Module Structure** - Always include module verification tests
2. **Test Event Flows** - Use `Scenario` API to test event publication and handling
3. **Module Isolation** - Use `@ApplicationModuleTest` for isolated module testing
4. **Documentation** - Generate and review module documentation regularly

## Kafka Integration

### Configuration

```yaml
# application.yaml
spring:
  modulith:
    events:
      kafka:
        enabled: true
        bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
```

### External Event Publishing

```java
package com.humansreadcode.springboot_exemplar.orders.events;

import org.springframework.modulith.events.Externalized;

// Automatically published to Kafka topic "orders.created"
@Externalized("orders::created")
public record OrderCreatedExternal(
    Long orderId,
    String status
) {}
```

### Kafka Best Practices

1. **Topic Naming** - Use clear, hierarchical topic names (e.g., `orders::created`)
2. **Separate Events** - Create separate event types for internal vs external events
3. **Schema Evolution** - Plan for backward compatibility in event schemas
4. **Testing** - Use Testcontainers Kafka module for integration tests

## Configuration

### Module-Specific Configuration

```java
package com.humansreadcode.springboot_exemplar.orders;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;

@Configuration
@ComponentScan(basePackageClasses = OrderModule.class)
public class OrderModuleConfiguration {
    // Module-specific beans and configuration
}
```

### Application Configuration

```yaml
# application.yaml
spring:
  modulith:
    # Event publication registry
    events:
      externalization:
        enabled: true
      republish-outstanding-events-on-restart: true
```

## Migration Strategy

### From Traditional Monolith

1. **Identify Bounded Contexts** - Map existing code to domain modules
2. **Create Module Packages** - Reorganize code into module structure
3. **Extract Public APIs** - Define interfaces for module boundaries
4. **Move Internals** - Move implementation to `internal` packages
5. **Replace Direct Calls** - Convert inter-module calls to events
6. **Add Verification** - Implement module structure tests
7. **Incremental Migration** - Migrate one module at a time

### To Microservices (Optional Future)

Spring Modulith prepares your codebase for potential microservices migration:

1. **Well-Defined Boundaries** - Modules become service candidates
2. **Event-Driven** - Already using async communication
3. **Independent Data** - Each module can have its own database schema
4. **Testable** - Isolated module tests translate to service tests

## Common Patterns

### Aggregate Root per Module

```java
package com.humansreadcode.springboot_exemplar.orders;

import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Aggregate root for orders module
    // All order-related data accessed through this entity
}
```

### Saga Pattern with Events

```java
@Service
class OrderSaga {
    
    @ApplicationModuleListener
    void onOrderCreated(OrderCreated event) {
        // Step 1: Reserve inventory
    }
    
    @ApplicationModuleListener
    void onInventoryReserved(InventoryReserved event) {
        // Step 2: Process payment
    }
    
    @ApplicationModuleListener
    void onPaymentFailed(PaymentFailed event) {
        // Compensating transaction: release inventory
    }
}
```

### Read Models

```java
package com.humansreadcode.springboot_exemplar.orders;

// Public read model - can be shared across modules
public record OrderSummary(
    Long id,
    String status,
    BigDecimal total
) {}

// Service provides read models, not entities
public interface OrderQueryService {
    Optional<OrderSummary> findOrderSummary(Long orderId);
}
```

## Anti-Patterns to Avoid

❌ **Direct Repository Access Across Modules**
```java
// DON'T: Module A accessing Module B's repository
@Service
class ProductService {
    private final OrderRepository orderRepository; // Wrong!
}
```

✅ **Use Events or Public Service**
```java
// DO: Use events or call public service
@Service
class ProductService {
    private final OrderService orderService; // Public API
}
```

❌ **Exposing Internal Details**
```java
// DON'T: Returning entities from public API
public interface OrderService {
    Order getOrder(Long id); // Entity exposed!
}
```

✅ **Use DTOs or Records**
```java
// DO: Return DTOs/records
public interface OrderService {
    OrderResponse getOrder(Long id); // DTO/record
}
```

❌ **Cyclic Dependencies**
```java
// DON'T: Module A depends on B, B depends on A
// This will be caught by modulith.verify()
```

✅ **Use Events for Bidirectional Communication**
```java
// DO: Use events to break cycles
// Module A publishes events
// Module B listens to events
```

## Monitoring and Observability

### Event Monitoring

```java
@Service
class EventMonitoringService {
    
    @ApplicationModuleListener
    void onEvent(Object event) {
        // Log all events for monitoring
        log.info("Event published: {}", event.getClass().getSimpleName());
    }
}
```

### Module Health

```java
@Component
class ModuleHealthIndicator implements HealthIndicator {
    
    @Override
    public Health health() {
        // Check module health
        return Health.up()
            .withDetail("module", "orders")
            .build();
    }
}
```

## Documentation

### Generate Module Documentation

```java
@Test
void generateDocumentation() {
    ApplicationModules modules = ApplicationModules.of(SpringbootExemplarApplication.class);
    
    new Documenter(modules)
        .writeDocumentation()              // AsciiDoc
        .writeIndividualModulesAsPlantUml() // PlantUML diagrams
        .writeModulesAsPlantUml();         // Overall diagram
}
```

Documentation is generated in `target/modulith-docs/`.

## Resources

- [Spring Modulith Documentation](https://docs.spring.io/spring-modulith/reference/)
- [Spring Modulith GitHub](https://github.com/spring-projects/spring-modulith)
- [Domain-Driven Design Reference](https://www.domainlanguage.com/ddd/)
- [Event-Driven Architecture Patterns](https://www.enterpriseintegrationpatterns.com/)

## Checklist

Before committing code with Spring Modulith:

- [ ] Module structure follows package conventions
- [ ] Internal classes are in `internal` sub-package
- [ ] Public API is clearly defined with interfaces
- [ ] Events are immutable (use records)
- [ ] Event names use past tense
- [ ] Module verification test passes
- [ ] No cyclic dependencies between modules
- [ ] Integration tests use `@ApplicationModuleTest`
- [ ] Event handlers are idempotent
- [ ] Documentation is generated and reviewed
