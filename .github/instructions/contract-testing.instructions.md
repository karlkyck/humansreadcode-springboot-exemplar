---
applyTo: "**/*Test.java,**/test/**/*.java,**/*.yaml,**/*.yml"
description: "Contract-first API design and Specmatic testing guidelines"
---

# Contract Testing Guidelines

## Contract-First API Design

### OpenAPI Specification Requirements

- All APIs MUST be defined in OpenAPI 3.0+ specification BEFORE implementation
- Specifications stored in `src/main/resources/contracts/` directory
- Use semantic versioning for API contracts
- Include comprehensive examples for all request/response schemas
- Define error responses with standard error schema

### Specification Structure

```yaml
# src/main/resources/contracts/spots-api.yaml
openapi: 3.0.3
info:
  title: Spot Management API
  version: 1.0.0
  description: API for managing geographical spots
servers:
  - url: http://localhost:8080
    description: Development server
paths:
  /spots:
    post:
      operationId: createSpot
      summary: Create a new spot
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateSpotRequest'
            examples:
              valid_spot:
                summary: Valid spot creation
                value:
                  name: "Central Park"
                  latitude: 40.785091
                  longitude: -73.968285
                  category: "PARK"
      responses:
        '201':
          description: Spot created successfully
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/SpotResponse'
              examples:
                created_spot:
                  summary: Created spot response
                  value:
                    id: "550e8400-e29b-41d4-a716-446655440000"
                    name: "Central Park"
                    latitude: 40.785091
                    longitude: -73.968285
                    category: "PARK"
                    createdAt: "2024-11-23T10:30:00Z"
        '400':
          $ref: '#/components/responses/BadRequest'
        '500':
          $ref: '#/components/responses/InternalServerError'
components:
  schemas:
    CreateSpotRequest:
      type: object
      required: [name, latitude, longitude, category]
      properties:
        name:
          type: string
          minLength: 1
          maxLength: 100
          example: "Central Park"
        latitude:
          type: number
          format: double
          minimum: -90
          maximum: 90
          example: 40.785091
        longitude:
          type: number
          format: double
          minimum: -180
          maximum: 180
          example: -73.968285
        category:
          type: string
          enum: [PARK, RESTAURANT, SHOP, ATTRACTION]
          example: "PARK"
    SpotResponse:
      type: object
      properties:
        id:
          type: string
          format: uuid
          example: "550e8400-e29b-41d4-a716-446655440000"
        name:
          type: string
          example: "Central Park"
        latitude:
          type: number
          format: double
          example: 40.785091
        longitude:
          type: number
          format: double
          example: -73.968285
        category:
          type: string
          enum: [PARK, RESTAURANT, SHOP, ATTRACTION]
          example: "PARK"
        createdAt:
          type: string
          format: date-time
          example: "2024-11-23T10:30:00Z"
  responses:
    BadRequest:
      description: Invalid request
      content:
        application/json:
          schema:
            $ref: '#/components/schemas/ErrorResponse'
    InternalServerError:
      description: Internal server error
      content:
        application/json:
          schema:
            $ref: '#/components/schemas/ErrorResponse'
    ErrorResponse:
      type: object
      properties:
        error:
          type: string
        message:
          type: string
        timestamp:
          type: string
          format: date-time
```

## Specmatic Contract Testing

### Configuration

Create `specmatic.yaml` in `src/test/resources/`:

```yaml
version: 2
contracts:
  - git:
      url: https://github.com/your-org/api-contracts.git
      branch: main
    provides:
      - contracts/spots-api.yaml
    consumes:
      - contracts/external-payment-api.yaml
      - contracts/external-notification-service.yaml

environments:
  test:
    baseurls:
      spots-api: http://localhost:8080
    variables:
      auth_token: "test-token"

report:
  formatters:
    - type: text
      layout: table
    - type: ctrf
  types:
    APICoverage:
      OpenAPI:
        successCriteria:
          minThresholdPercentage: 90
          maxMissedEndpointsInSpec: 0
          enforce: true

test:
  resiliencyTests:
    enable: all
```

### Contract Test Implementation

#### Test Structure

```
src/test/
├── resources/
│   └── specmatic.yaml                      # Specmatic configuration
├── java/
│   ├── contract/                           # Contract test scaffolding (exclusive)
│   │   ├── ContractTestApplication.java    # Contract test Spring Boot app
│   │   ├── ContractTestConfiguration.java  # Contract test configuration with mocks
│   │   ├── TestSecurityConfiguration.java # Contract security config
│   │   └── SpotsContractTests.java         # Contract test implementation
│   └── isolation/                          # Shared test scaffolding (component/performance/security)
│       ├── IsolationTestApplication.java   # Shared Spring Boot app with real services
│       ├── IsolationTestConfiguration.java # Shared configuration with TestContainers
│       ├── ExternalServiceConfiguration.java # Specmatic stubs for external services
│       └── TestSecurityConfiguration.java # Shared security config
```

```kotlin
package com.humansreadcode.springboot_exemplar.contract

import io.specmatic.test.SpecmaticContractTest
import io.specmatic.stub.ContractStub
import io.specmatic.stub.createStub
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
    classes = [ContractTestApplication::class]
)
@ActiveProfiles("contract-test")
class SpotManagementContractTests : SpecmaticContractTest {
    
    companion object {
        private lateinit var externalStubs: List<ContractStub>
        private const val APPLICATION_HOST = "localhost"
        private const val APPLICATION_PORT = "8080"
        private const val EXTERNAL_PAYMENT_STUB_PORT = 8090
        private const val EXTERNAL_NOTIFICATION_STUB_PORT = 8091
        
        @JvmStatic
        @BeforeAll
        fun setUp() {
            // Configure application under test
            System.setProperty("host", APPLICATION_HOST)
            System.setProperty("port", APPLICATION_PORT)
            System.setProperty("filter", "PATH!='/actuator/health,/actuator/info'")
            
            // Start external service stubs using Specmatic
            externalStubs = listOf(
                createStub(
                    listOf("./src/test/resources/contracts/external-payment-api.yaml"),
                    "localhost", 
                    EXTERNAL_PAYMENT_STUB_PORT
                ),
                createStub(
                    listOf("./src/test/resources/contracts/external-notification-service.yaml"),
                    "localhost",
                    EXTERNAL_NOTIFICATION_STUB_PORT
                )
            )
        }
        
        @JvmStatic
        @AfterAll
        fun tearDown() {
            externalStubs.forEach { it.close() }
        }
    }
}
```

#### Test Application Configuration

**Contract Test Application (Exclusive to Contract Testing):**
```java
// src/test/java/contract/ContractTestApplication.java
package com.humansreadcode.springboot_exemplar.contract;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.humansreadcode.springboot_exemplar.spots", // Real controllers only
    "com.humansreadcode.springboot_exemplar.search" // Real controllers only
})
@Import({
    ContractTestConfiguration.class,
    TestSecurityConfiguration.class
})
public class ContractTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(ContractTestApplication.class, args);
    }
}

**Contract Test Configuration (Mocked Services for Contract Validation):**
```java
// src/test/java/contract/ContractTestConfiguration.java
package com.humansreadcode.springboot_exemplar.contract;

@TestConfiguration
public class ContractTestConfiguration {
    
    @Bean
    @Primary
    public SpotService mockSpotService() {
        SpotService mock = Mockito.mock(SpotService.class);
        
        // Setup canned responses aligned with contract examples
        when(mock.createSpot(any(SpotRequest.class)))
            .thenReturn(SpotResponse.builder()
                .id(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"))
                .name("Central Park")
                .latitude(40.785091)
                .longitude(-73.968285)
                .category(SpotCategory.PARK)
                .createdAt(Instant.parse("2024-11-23T10:30:00Z"))
                .build());
                
        when(mock.findById(any(UUID.class)))
            .thenReturn(Optional.of(SpotResponse.builder()
                .id(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"))
                .name("Central Park")
                .latitude(40.785091)
                .longitude(-73.968285)
                .category(SpotCategory.PARK)
                .createdAt(Instant.parse("2024-11-23T10:30:00Z"))
                .build()));
                
        return mock;
    }
    
    @Bean
    @Primary
    public SearchService mockSearchService() {
        SearchService mock = Mockito.mock(SearchService.class);
        
        // Setup canned responses for search operations
        when(mock.searchNearby(anyDouble(), anyDouble(), anyDouble()))
            .thenReturn(List.of(
                SpotResponse.builder()
                    .id(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"))
                    .name("Central Park")
                    .latitude(40.785091)
                    .longitude(-73.968285)
                    .category(SpotCategory.PARK)
                    .createdAt(Instant.parse("2024-11-23T10:30:00Z"))
                    .build()
            ));
            
        return mock;
    }
}
```

### Test Profile Configuration

```yaml
# application-contract-test.yaml
spring:
  datasource:
    url: jdbc:h2:mem:contract-test
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  jpa:
    hibernate:
      ddl-auto: create-drop
    database-platform: org.hibernate.dialect.H2Dialect
  flyway:
    enabled: false

# External service URLs pointing to Specmatic stubs
external:
  payment-service:
    base-url: http://localhost:8090
  notification-service:
    base-url: http://localhost:8091

logging:
  level:
    com.humansreadcode.springboot_exemplar: DEBUG
    io.specmatic: INFO
```

## Narrow Integration Testing

### Specmatic Virtualisation for REST/Kafka

Use Specmatic stubs for external REST and Kafka dependencies:

```java
@SpringBootTest
@Testcontainers
class PaymentServiceIntegrationTest {
    
    @Container
    @ServiceConnection
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:latest"));
    
    private ContractStub paymentApiStub;
    private KafkaMock kafkaMock;
    
    @BeforeEach
    void setUp() {
        // Start payment API stub
        paymentApiStub = createStub(
            listOf("./src/test/resources/contracts/payment-api.yaml"),
            "localhost",
            8090
        );
        
        // Start Kafka mock
        kafkaMock = KafkaMock.startInMemoryBroker("localhost", 9092);
        kafkaMock.setExpectations(List.of(
            Expectation("payment-events", 1)
        ));
    }
    
    @Test
    void shouldIntegrateWithPaymentServiceSuccessfully() {
        // Test only the service that integrates with external payment API
        PaymentIntegrationService service = new PaymentIntegrationService(
            paymentApiClient,
            kafkaTemplate
        );
        
        PaymentResult result = service.processPayment(paymentRequest);
        
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.COMPLETED);
        // Verify Kafka message was sent
        assertThat(kafkaMock.getReceivedMessages("payment-events")).hasSize(1);
    }
    
    @AfterEach
    void tearDown() {
        paymentApiStub.close();
        kafkaMock.stop();
    }
}
```

### TestContainers for PostgreSQL

Use TestContainers ONLY for PostgreSQL database integration:

```java
@DataJpaTest
@Testcontainers
class SpotRepositoryIntegrationTest {
    
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgis/postgis:15-3.4")
            .withDatabaseName("spots_test")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("init-postgis.sql");
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private SpotRepository spotRepository;
    
    @Test
    void shouldPersistSpotWithGeospatialData() {
        // Test ONLY the repository layer with real PostgreSQL
        Spot spot = Spot.builder()
            .name("Test Park")
            .location(geometryFactory.createPoint(new Coordinate(-73.968285, 40.785091)))
            .category(SpotCategory.PARK)
            .build();
        
        Spot savedSpot = spotRepository.save(spot);
        
        assertThat(savedSpot.getId()).isNotNull();
        assertThat(savedSpot.getLocation().getX()).isEqualTo(-73.968285, within(0.000001));
        assertThat(savedSpot.getLocation().getY()).isEqualTo(40.785091, within(0.000001));
    }
    
    @Test
    void shouldFindSpotsWithinRadius() {
        // Setup test data
        entityManager.persistAndFlush(createTestSpot("Nearby Park", -73.968285, 40.785091));
        entityManager.persistAndFlush(createTestSpot("Far Park", -74.000000, 41.000000));
        
        // Test geospatial query
        List<Spot> nearbySpots = spotRepository.findWithinRadius(-73.968285, 40.785091, 1000.0);
        
        assertThat(nearbySpots).hasSize(1);
        assertThat(nearbySpots.get(0).getName()).isEqualTo("Nearby Park");
    }
}
```

## Best Practices

### Contract Design

- Use semantic versioning for API contracts
- Include comprehensive examples for all schemas
- Define standard error response schemas
- Use consistent naming conventions across APIs
- Document all constraints and validation rules

### Test Data Management

- Align mock responses with OpenAPI examples
- Use realistic test data that matches production patterns
- Keep test data minimal but comprehensive
- Use builders for complex test objects
- Version test data with contracts

### Performance Considerations

- Start Specmatic stubs once per test class (BeforeAll/AfterAll)
- Use TestContainers judiciously - only for PostgreSQL
- Prefer Specmatic virtualisation over real external services
- Keep narrow integration tests focused and fast
- Use test slices (@DataJpaTest, @WebMvcTest) appropriately

### Error Handling

- Test both success and error scenarios in contracts
- Verify error response formats match specifications
- Test edge cases and boundary conditions
- Validate HTTP status codes and headers
- Include timeout and retry scenarios

### CI/CD Integration

- Run contract tests in pipeline before deployment
- Generate contract test reports for visibility
- Fail builds on contract violations
- Use contract tests as quality gates
- Monitor contract test execution time

## Gradle Configuration

Add Specmatic dependencies:

```kotlin
// build.gradle.kts
dependencies {
    testImplementation("io.specmatic:specmatic-junit-support:+")
    testImplementation("io.specmatic:specmatic-kafka-support:+")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:junit-jupiter")
}

tasks.test {
    useJUnitPlatform()
    systemProperty("host", "localhost")
    systemProperty("port", "8080")
}
```

## Convention Over Configuration

Follow Specmatic conventions:

- Place contract files in `src/test/resources/contracts/`
- Use standard HTTP status codes and methods
- Follow OpenAPI 3.0+ specification format
- Use consistent schema naming patterns
- Leverage Specmatic auto-discovery where possible

Contract testing ensures API reliability, enables parallel development, and provides automated validation of API contracts against implementations.