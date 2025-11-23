---
mode: 'agent'
model: Claude Sonnet 4
tools: ['codebase', 'semantic_search', 'create_file', 'edit_file']
description: 'Setup contract testing with Specmatic for consumer/producer driven development'
---

# Setup Contract Testing

You are tasked with setting up contract-first API development with Specmatic for consumer/producer driven contract testing.

## Information Required

Ask for the following if not provided:

1. **API Domain**: The business domain for the API (e.g., spots, orders, users)
2. **External Dependencies**: REST APIs and Kafka topics that need mocking
3. **Contract Source**: Git repository or local files for contract specifications
4. **Test Scenarios**: Specific API endpoints and scenarios to cover

## Contract-First Development Process

### Step 1: Define OpenAPI Specification

Create comprehensive OpenAPI 3.0+ specification:

```yaml
# src/main/resources/contracts/{domain}-api.yaml
openapi: 3.0.3
info:
  title: {Domain} Management API
  version: 1.0.0
  description: API for managing {domain} resources

servers:
  - url: http://localhost:8080
    description: Development server

paths:
  /{domain}:
    post:
      operationId: create{Domain}
      summary: Create a new {domain}
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/Create{Domain}Request'
            examples:
              valid_{domain}:
                summary: Valid {domain} creation
                value:
                  # Realistic example data

components:
  schemas:
    Create{Domain}Request:
      type: object
      required: [name]
      properties:
        name:
          type: string
          minLength: 1
          maxLength: 100
    {Domain}Response:
      type: object
      properties:
        id:
          type: string
          format: uuid
        name:
          type: string
        createdAt:
          type: string
          format: date-time
```

### Step 2: Configure Specmatic

Create `specmatic.yaml` in `src/test/resources/`:

```yaml
version: 2
contracts:
  - git:
      url: {contract-repo-url}
      branch: main
    provides:
      - contracts/{domain}-api.yaml
    consumes:
      - contracts/external-{service}-api.yaml

environments:
  test:
    baseurls:
      {domain}-api: http://localhost:8080
    variables:
      auth_token: "test-token"

report:
  formatters:
    - type: text
      layout: table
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

### Step 3: Create Contract Tests

#### Directory Structure

```
src/test/
├── resources/
│   └── specmatic.yaml                    # Specmatic configuration
└── java/
    └── contract/
        ├── {Domain}ContractTests.java        # Contract test implementation
        ├── ContractTestApplication.java      # Test Spring Boot application
        ├── ContractTestConfiguration.java    # Test configuration and mocks
        └── TestSecurityConfiguration.java   # Security configuration for tests
```

#### Main Contract Test Class

```java
// src/test/java/contract/{Domain}ContractTests.java
package com.humansreadcode.springboot_exemplar.contract;

import io.specmatic.test.SpecmaticContractTest;
import io.specmatic.stub.ContractStub;
import io.specmatic.stub.createStub;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
    classes = ContractTestApplication.class
)
@ActiveProfiles("contract-test")
public class {Domain}ContractTests implements SpecmaticContractTest {
    
    companion object {
        private lateinit var externalStubs: List<ContractStub>
        
        @JvmStatic
        @BeforeAll
        fun setUp() {
            System.setProperty("host", "localhost")
            System.setProperty("port", "8080")
            System.setProperty("filter", "PATH!='/actuator/health'")
            
            // Setup external service stubs
            externalStubs = listOf(
                createStub(
                    listOf("./src/test/resources/contracts/external-service.yaml"),
                    "localhost", 
                    8090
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

```java
// src/test/java/contract/ContractTestApplication.java
package com.humansreadcode.springboot_exemplar.contract;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.humansreadcode.springboot_exemplar.{domain}" // Real controllers only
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

// src/test/java/contract/ContractTestConfiguration.java
package com.humansreadcode.springboot_exemplar.contract;

@TestConfiguration
public class ContractTestConfiguration {
    
    @Bean
    @Primary
    public {Domain}Service mock{Domain}Service() {
        {Domain}Service mock = Mockito.mock({Domain}Service.class);
        
        // Setup canned responses aligned with OpenAPI examples
        when(mock.create{Domain}(any({Domain}Request.class)))
            .thenReturn({Domain}Response.builder()
                .id(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"))
                .name("Test {Domain}")
                .createdAt(Instant.parse("2024-11-23T10:30:00Z"))
                .build());
                
        return mock;
    }
}
```

### Step 4: Create Narrow Integration Tests

#### Specmatic Virtualisation for External APIs

```java
@SpringBootTest
class {Domain}ExternalIntegrationTest {
    
    private ContractStub externalApiStub;
    
    @BeforeEach
    void setUp() {
        externalApiStub = createStub(
            listOf("./src/test/resources/contracts/external-api.yaml"),
            "localhost",
            8090
        );
    }
    
    @Test
    void shouldIntegrateWithExternalApiSuccessfully() {
        // Test only the service that calls external API
        ExternalApiClient client = new ExternalApiClient(restTemplate);
        
        ExternalResponse response = client.callExternalService(request);
        
        assertThat(response.getStatus()).isEqualTo(ExpectedStatus.SUCCESS);
    }
    
    @AfterEach
    void tearDown() {
        externalApiStub.close();
    }
}
```

#### TestContainers for PostgreSQL Only

```java
@DataJpaTest
@Testcontainers
class {Domain}RepositoryIntegrationTest {
    
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("{domain}_test")
            .withUsername("test")
            .withPassword("test");
    
    @Autowired
    private {Domain}Repository {domain}Repository;
    
    @Test
    void shouldPersist{Domain}Successfully() {
        {Domain} {domain} = {Domain}.builder()
            .name("Test {Domain}")
            .build();
        
        {Domain} saved{Domain} = {domain}Repository.save({domain});
        
        assertThat(saved{Domain}.getId()).isNotNull();
        assertThat(saved{Domain}.getName()).isEqualTo("Test {Domain}");
    }
}
```

### Step 5: Configure Test Profiles

```yaml
# application-contract-test.yaml
spring:
  datasource:
    url: jdbc:h2:mem:contract-test
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
  flyway:
    enabled: false

external:
  service-url: http://localhost:8090

logging:
  level:
    com.humansreadcode.springboot_exemplar: DEBUG
    io.specmatic: INFO
```

### Step 6: Update Gradle Configuration

```kotlin
// build.gradle.kts
dependencies {
    testImplementation("io.specmatic:specmatic-junit-support:+")
    testImplementation("io.specmatic:specmatic-kafka-support:+") // If Kafka needed
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.mockito:mockito-core")
}

tasks.test {
    useJUnitPlatform()
    systemProperty("host", "localhost")
    systemProperty("port", "8080")
}
```

## Required Deliverables

When setting up contract testing, create:

1. **OpenAPI Specification** - Complete API contract with examples
2. **Specmatic Configuration** - `specmatic.yaml` in `src/test/resources/`
3. **Contract Test Class** - Implements `SpecmaticContractTest` in `src/test/java/contract/`
4. **Test Application** - Minimal Spring Boot app with real controllers in `src/test/java/contract/`
5. **Mock Configuration** - Canned responses aligned with examples in `src/test/java/contract/`
6. **Test Scaffolding** - Supporting configuration and security setup in `src/test/java/contract/`
7. **Narrow Integration Tests** - Focused tests for external dependencies
8. **Test Profiles** - Configuration for contract test environment

## Best Practices

### Contract Design
- Define contracts BEFORE implementation
- Use realistic examples in all schemas
- Include comprehensive error scenarios
- Follow semantic versioning for APIs
- Document all constraints and validations

### Test Implementation
- Mock only controller dependencies in contract tests
- Use Specmatic stubs for external REST/Kafka dependencies
- Use TestContainers only for PostgreSQL integration
- Keep narrow integration tests focused and fast
- Align mock responses with OpenAPI examples

### Performance
- Start Specmatic stubs once per test class
- Use minimal Spring Boot context for tests
- Prefer test slices over full application context
- Keep test data minimal but realistic
- Monitor test execution time

### Maintenance
- Version contracts with semantic versioning
- Update tests when contracts change
- Validate contract changes don't break consumers
- Generate contract test reports for visibility
- Use contracts as quality gates in CI/CD

Contract-first development with Specmatic ensures API consistency, enables parallel development, and provides automated validation of contracts against implementations.