---
mode: 'agent'
model: Claude Sonnet 4
tools: ['codebase', 'semantic_search', 'create_file', 'edit_file']
description: 'Generate comprehensive tests for Spring Boot components using Testcontainers'
---

# Write Tests

You are tasked with writing comprehensive tests for Spring Boot components following the project's testing standards.

## Information Required

Ask for the following if not provided:

1. **Component to Test**: Which class or module needs tests
2. **Test Types**: Unit tests, integration tests, or both
3. **Test Scenarios**: Specific scenarios to cover (happy path, edge cases, errors)
4. **Dependencies**: External dependencies that need mocking or Testcontainers

## Testing Strategy

### Test Pyramid Structure

**Unit Tests:**
- Service layer business logic
- Utility classes and helper methods
- Validation logic
- Exception handling

**Integration Tests:**
- Controller endpoints with MockMvc
- Repository layer with @DataJpaTest
- Full application flow with @SpringBootTest
- Event-driven scenarios with Spring Modulith

**Container Tests:**
- Database integration with Testcontainers
- Kafka integration for event testing
- External service integration

### Testing Conventions

**Naming:**
- Test classes: `{ComponentName}Test`
- Integration tests: `{ComponentName}IntegrationTest`
- Test methods: `should_{expected_behavior}_when_{condition}()`

**Structure:**
- Use `@DisplayName` for readable descriptions
- Group related tests with `@Nested` classes
- Use `@ParameterizedTest` for multiple scenarios
- Follow Arrange-Act-Assert (AAA) pattern

**Assertions:**
- Use AssertJ fluent assertions
- Be specific about expected outcomes
- Test both success and failure paths
- Verify exception types and messages

### Spring Boot Test Annotations

**@SpringBootTest:**
```java
@SpringBootTest
@Testcontainers
class OrderServiceIntegrationTest {
    // Full application context tests
}
```

**@WebMvcTest:**
```java
@WebMvcTest(OrderController.class)
class OrderControllerTest {
    // Controller layer tests
}
```

**@DataJpaTest:**
```java
@DataJpaTest
class OrderRepositoryTest {
    // Repository layer tests
}
```

**@ApplicationModuleTest:**
```java
@ApplicationModuleTest
class OrderModuleTest {
    // Spring Modulith module tests
}
```

### Testcontainers Integration

**Database Testing:**
```java
@Testcontainers
class DatabaseIntegrationTest {
    
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");
}
```

**Kafka Testing:**
```java
@Testcontainers
class EventIntegrationTest {
    
    @Container
    @ServiceConnection
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:latest"));
}
```

### Test Data Management

**Test Data Builders:**
```java
public class OrderTestDataBuilder {
    public static Order.OrderBuilder defaultOrder() {
        return Order.builder()
                .customerId(1L)
                .status(OrderStatus.PENDING)
                .total(BigDecimal.valueOf(100.00));
    }
}
```

**Factory Methods:**
```java
public class TestDataFactory {
    public static OrderRequest validOrderRequest() {
        return new OrderRequest(1L, List.of(
            new OrderItem("PRODUCT1", 2, BigDecimal.valueOf(50.00))
        ));
    }
}
```

### Spring Modulith Event Testing

**Event Publication Testing:**
```java
@Test
void shouldPublishOrderCreatedEvent(Scenario scenario) {
    // Given
    OrderRequest request = TestDataFactory.validOrderRequest();
    
    // When & Then
    scenario.stimulate(() -> orderService.createOrder(request))
            .andWaitForEventOfType(OrderCreated.class)
            .toArriveAndVerify(event -> {
                assertThat(event.orderId()).isNotNull();
                assertThat(event.customerId()).isEqualTo(1L);
            });
}
```

### Mock Management

**Service Layer Mocking:**
```java
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    
    @Mock
    private OrderRepository orderRepository;
    
    @InjectMocks
    private OrderServiceImpl orderService;
    
    @Test
    void should_create_order_when_valid_request() {
        // Given
        given(orderRepository.save(any(Order.class)))
                .willReturn(savedOrder);
        
        // When
        OrderResponse response = orderService.createOrder(request);
        
        // Then
        assertThat(response.id()).isNotNull();
        verify(orderRepository).save(any(Order.class));
    }
}
```

### Error Testing

**Exception Testing:**
```java
@Test
void should_throw_exception_when_invalid_order() {
    // Given
    OrderRequest invalidRequest = new OrderRequest(null, emptyList());
    
    // When & Then
    assertThatThrownBy(() -> orderService.createOrder(invalidRequest))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Customer ID is required");
}
```

### Performance Testing

**Performance Assertions:**
```java
@Test
void should_complete_order_creation_within_time_limit() {
    // Given
    OrderRequest request = TestDataFactory.validOrderRequest();
    
    // When & Then
    assertThatCode(() -> orderService.createOrder(request))
            .doesNotThrowAnyException();
    
    // Verify performance
    StopWatch stopWatch = new StopWatch();
    stopWatch.start();
    orderService.createOrder(request);
    stopWatch.stop();
    
    assertThat(stopWatch.getTotalTimeMillis()).isLessThan(1000);
}
```

## Required Test Coverage

### Unit Tests
- All public service methods
- Validation logic
- Business rule enforcement
- Exception handling paths
- Edge cases and boundary conditions

### Integration Tests
- Controller endpoints (success/error responses)
- Repository operations with database
- Event publication and handling
- Cross-module interactions
- External service integrations

### Contract Tests
- API request/response validation
- Event schema validation
- Database constraint validation

## Test Organization

Create tests in appropriate packages:
```
src/test/
├── java/
│   ├── {domain}/
│   │   ├── {Domain}ControllerTest.java
│   │   ├── {Domain}ServiceTest.java
│   │   ├── {Domain}RepositoryTest.java
│   │   └── {Domain}IntegrationTest.java
│   ├── isolation/                        # Shared test scaffolding
│   │   ├── IsolationTestApplication.java
│   │   └── IsolationTestConfiguration.java
│   └── contract/                         # Contract-only scaffolding
│       ├── ContractTestApplication.java
│       └── ContractTestConfiguration.java
└── resources/
    └── testdata/
        └── {Domain}TestDataFactory.java
```

Ensure all tests are fast, reliable, isolated, and provide clear feedback when they fail.