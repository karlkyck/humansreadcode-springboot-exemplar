---
mode: 'agent'
model: Claude Sonnet 4
tools: ['codebase', 'semantic_search', 'create_file', 'edit_file']
description: 'Setup BDD component testing using Cucumber Java with shared test scaffolding'
---

# Setup BDD Component Testing

You are tasked with setting up comprehensive BDD component testing using Cucumber Java that tests complete application behavior with all internal components wired, sharing test scaffolding with performance and security testing.

## Information Required

Ask for the following if not provided:

1. **Domain Features**: Which business domains need BDD testing (e.g., spot management, user management)
2. **User Journeys**: Key end-to-end workflows to test as complete scenarios
3. **Business Rules**: Specific business logic that needs BDD validation
4. **External Dependencies**: REST APIs and Kafka topics requiring Specmatic stubs

## BDD Component Testing Setup Process

### Step 1: Create Shared Test Architecture

The test scaffolding is organized with clear separation between contract testing and shared isolation testing:

**Isolation Test Scaffolding (Shared for Component/Performance/Security):**
- `src/test/java/isolation/IsolationTestApplication.java` - Spring Boot test application with real services
- `src/test/java/isolation/IsolationTestConfiguration.java` - TestContainers and service configurations
- `src/test/java/isolation/ExternalServiceConfiguration.java` - Specmatic and TestContainers setup
- `src/test/java/isolation/TestSecurityConfiguration.java` - Security configuration for tests

**Contract Test Scaffolding (Exclusive to Contract Testing):**
- `src/test/java/contract/ContractTestApplication.java` - Spring Boot app with mocked services
- `src/test/java/contract/ContractTestConfiguration.java` - Mock service configurations
- `src/test/java/contract/TestSecurityConfiguration.java` - Contract security configuration

**Test Type Differentiation:**
- **Component Tests**: Cucumber Java executes Gherkin scenarios using IsolationTestApplication with complete application behavior
- **Contract Tests**: Specmatic validates OpenAPI specifications using ContractTestApplication with mocked services
- **Performance Tests**: k6 executes load tests against IsolationTestApplication with real database
- **Security Tests**: OWASP ZAP executes security scans against IsolationTestApplication

### Step 2: Setup Directory Structure

Create comprehensive BDD testing structure:

```
src/test/
├── resources/
│   ├── component/
│   │   ├── features/
│   │   │   ├── {domain}/
│   │   │   │   ├── create-{entity}.feature
│   │   │   │   ├── update-{entity}.feature
│   │   │   │   ├── search-{entities}.feature
│   │   │   │   └── delete-{entity}.feature
│   │   │   └── user-journeys/
│   │   │       ├── onboarding.feature
│   │   │       ├── complete-workflow.feature
│   │   │       └── error-scenarios.feature
│   │   ├── application-component-test.yaml   # Component test profile
│   │   └── component-test-data.sql          # Test data setup
│   └── specmatic.yaml                        # Shared Specmatic configuration
└── java/
    ├── component/
    │   ├── ComponentTestRunner.java         # Cucumber test runner
    │   ├── ComponentTestBase.java           # Spring Boot test context
    │   ├── steps/
    │   │   ├── {Domain}Steps.java           # Domain-specific step definitions
    │   │   ├── UserJourneySteps.java        # End-to-end workflow steps
    │   │   └── CommonSteps.java             # Shared step definitions
    │   └── hooks/
    │       ├── DatabaseHooks.java           # Database setup/cleanup
    │       └── ExternalServiceHooks.java    # External service management
    ├── isolation/                            # Shared test scaffolding
    │   ├── IsolationTestApplication.java    # Shared Spring Boot app (component/performance/security)
    │   ├── IsolationTestConfiguration.java  # Shared configurations
    │   ├── ExternalServiceConfiguration.java # Specmatic/TestContainers setup
    │   └── TestSecurityConfiguration.java  # Security config
    └── contract/                             # Contract-only test scaffolding
        ├── ContractTestApplication.java      # Contract test Spring Boot app (contract testing only)
        ├── ContractTestConfiguration.java    # Contract test configurations (contract testing only)
        └── TestSecurityConfiguration.java   # Contract security config
```

### Step 3: Create Feature Files

#### Business Domain Features

```gherkin
# src/test/resources/features/{domain}/create-{entity}.feature
Feature: {Entity} Creation
  As a user of the {domain} system
  I want to create new {entities} with valid information
  So that I can manage {domain} data effectively

  Background:
    Given the {domain} system is running
    And external services are available
    And I am an authenticated user

  Scenario: Create {entity} with valid data
    When I create a {entity} with the following details:
      | field1    | value1      |
      | field2    | value2      |
      | field3    | value3      |
    Then the {entity} should be created successfully
    And the {entity} should have a unique identifier
    And the {entity} should be retrievable by its identifier
    And a "{Entity}Created" event should be published

  Scenario: Create {entity} with invalid data
    When I attempt to create a {entity} with invalid data:
      | field1    | invalid_value |
      | field2    | value2       |
    Then the creation should fail with validation error
    And the error message should indicate "Invalid field1"
    And no "{Entity}Created" event should be published

  Scenario Outline: Create {entities} with different categories
    When I create a {entity} with category "<category>"
    Then the {entity} should be created successfully
    And the {entity} category should be "<category>"

    Examples:
      | category   |
      | CATEGORY1  |
      | CATEGORY2  |
      | CATEGORY3  |
```

#### User Journey Features

```gherkin
# src/test/resources/features/user-journeys/complete-workflow.feature
Feature: Complete {Domain} Management Workflow
  As a user
  I want to perform a complete {domain} management workflow
  So that I can effectively manage {domain} data

  @database-cleanup
  Scenario: End-to-end {domain} management workflow
    Given I am an authenticated user
    And the system is in a clean state
    And external services are properly configured
    
    When I create a new {entity}:
      | field1    | Test Value 1     |
      | field2    | Test Value 2     |
      | field3    | CATEGORY1        |
    
    Then the {entity} should be created successfully
    And I should receive a confirmation with {entity} details
    And the external notification service should be called
    
    When I search for {entities} with criteria:
      | field1    | Test Value 1 |
      | field3    | CATEGORY1    |
    
    Then the search results should include my created {entity}
    And the results should be properly formatted
    
    When I update the {entity} with new information:
      | field1        | Updated Test Value 1      |
      | description   | Updated description text  |
    
    Then the {entity} should be updated successfully
    And the updated information should be reflected in subsequent searches
    And a "{Entity}Updated" event should be published
    And the external audit service should be notified
    
    When I delete the {entity}
    Then the {entity} should be removed successfully
    And the {entity} should not appear in future searches
    And a "{Entity}Deleted" event should be published
```

### Step 4: Create Cucumber Test Runner

```java
// src/test/java/component/ComponentTestRunner.java
package com.humansreadcode.springboot_exemplar.component;

import io.cucumber.junit.platform.engine.Constants;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("component/features")
@ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME, value = "com.humansreadcode.springboot_exemplar.component")
@ConfigurationParameter(key = Constants.PLUGIN_PROPERTY_NAME, value = "pretty,html:target/cucumber-reports,json:target/cucumber-reports/Cucumber.json,junit:target/cucumber-reports/Cucumber.xml")
@ConfigurationParameter(key = Constants.EXECUTION_DRY_RUN_PROPERTY_NAME, value = "false")
@ConfigurationParameter(key = Constants.JUNIT_PLATFORM_NAMING_STRATEGY_PROPERTY_NAME, value = "long")
public class ComponentTestRunner {
}

// src/test/java/component/SpringIntegrationTest.java
package com.humansreadcode.springboot_exemplar.component;

import com.humansreadcode.springboot_exemplar.contract.ContractTestApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

@CucumberContextConfiguration
@SpringBootTest(
    classes = IsolationTestApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("component-test")
@Testcontainers
public class ComponentTestBase {
    
    @LocalServerPort
    protected int port;
    
    protected String getBaseUrl() {
        return "http://localhost:" + port;
    }
}
```

### Step 5: Create Step Definitions

#### Domain-Specific Steps

```java
// src/test/java/component/steps/{Domain}Steps.java
package com.humansreadcode.springboot_exemplar.component.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.humansreadcode.springboot_exemplar.component.SpringIntegrationTest;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;

@RecordApplicationEvents
public class {Domain}Steps extends ComponentTestBase {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private ApplicationEvents applicationEvents;
    
    private final Map<String, Object> testContext = new ConcurrentHashMap<>();
    private ResponseEntity<String> lastResponse;
    private String authToken;
    
    @Given("I am an authenticated user")
    public void iAmAnAuthenticatedUser() {
        authToken = "Bearer test-token";
        testContext.put("authenticated", true);
    }
    
    @Given("the {domain} system is running")
    public void theSystemIsRunning() {
        ResponseEntity<String> healthResponse = restTemplate.getForEntity(
            getBaseUrl() + "/actuator/health", String.class);
        assertThat(healthResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
    
    @Given("external services are available")
    public void externalServicesAreAvailable() {
        testContext.put("external-services-ready", true);
    }
    
    @When("I create a {entity} with the following details:")
    public void iCreateEntityWithDetails(DataTable dataTable) {
        Map<String, String> entityData = dataTable.asMap(String.class, String.class);
        
        HttpHeaders headers = createAuthenticatedHeaders();
        HttpEntity<Map<String, String>> request = new HttpEntity<>(entityData, headers);
        
        lastResponse = restTemplate.postForEntity(
            getBaseUrl() + "/api/v1/{entities}", 
            request, 
            String.class
        );
        
        testContext.put("last-response", lastResponse);
        if (lastResponse.getStatusCode().is2xxSuccessful()) {
            testContext.put("created-entity", lastResponse.getBody());
        }
    }
    
    @Then("the {entity} should be created successfully")
    public void theEntityShouldBeCreatedSuccessfully() {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(lastResponse.getBody()).isNotNull();
        assertThat(lastResponse.getBody()).contains("id");
    }
    
    @Then("a \"{string}\" event should be published")
    public void anEventShouldBePublished(String eventType) {
        long eventCount = applicationEvents.stream()
            .filter(event -> event.getClass().getSimpleName().equals(eventType))
            .count();
        
        assertThat(eventCount).isGreaterThan(0);
    }
    
    private HttpHeaders createAuthenticatedHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", authToken);
        headers.add("Content-Type", "application/json");
        return headers;
    }
}
```

#### Common Steps

```java
// src/test/java/component/steps/CommonSteps.java
package com.humansreadcode.springboot_exemplar.component.steps;

import com.humansreadcode.springboot_exemplar.component.SpringIntegrationTest;
import io.cucumber.java.en.Given;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.transaction.TestTransaction;

public class CommonSteps extends ComponentTestBase {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Given("the system is in a clean state")
    public void theSystemIsInACleanState() {
        // Clean database state for test isolation
        cleanTestData();
    }
    
    @Given("external services are properly configured")
    public void externalServicesAreProperlyConfigured() {
        // Verify Specmatic stubs are responsive
        // This is handled by ExternalServiceHooks
    }
    
    private void cleanTestData() {
        // Clean test data while preserving reference data
        jdbcTemplate.execute("DELETE FROM entities WHERE name LIKE 'Test%' OR name LIKE '%Test%'");
    }
}
```

### Step 6: Create Test Hooks

#### Database Hooks

```java
// src/test/java/component/hooks/DatabaseHooks.java
package com.humansreadcode.springboot_exemplar.component.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.transaction.TestTransaction;

public class DatabaseHooks {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Before("@database-cleanup")
    public void beforeScenarioWithDatabaseCleanup() {
        cleanTestData();
    }
    
    @After
    public void afterScenario() {
        if (TestTransaction.isActive()) {
            TestTransaction.flagForRollback();
            TestTransaction.end();
        }
    }
    
    private void cleanTestData() {
        jdbcTemplate.execute("DELETE FROM entities WHERE name LIKE 'Test%'");
    }
}
```

#### External Service Hooks

```java
// src/test/java/component/hooks/ExternalServiceHooks.java
package com.humansreadcode.springboot_exemplar.component.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.specmatic.stub.ContractStub;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class ExternalServiceHooks {
    
    @Autowired
    private List<ContractStub> specmaticStubs;
    
    @Before
    public void beforeScenario() {
        // Reset Specmatic stub expectations
        specmaticStubs.forEach(ContractStub::reset);
    }
    
    @After
    public void afterScenario() {
        // Clean up stub state between scenarios
        specmaticStubs.forEach(ContractStub::reset);
    }
}
```

### Step 7: Enhanced Shared Test Scaffolding

#### Extended Contract Test Application

```java
// src/test/contract/ContractTestApplication.java (Enhanced)
package com.humansreadcode.springboot_exemplar.contract;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.humansreadcode.springboot_exemplar.{domain}",
    // Include ALL internal components for complete application behavior testing
    // Add other domains as needed
})
@Import({
    ContractTestConfiguration.class,
    ExternalServiceConfiguration.class,
    TestSecurityConfiguration.java
})
public class ContractTestApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ContractTestApplication.class, args);
    }
    
    @Component
    static class TestApplicationLogger {
        @EventListener(ApplicationReadyEvent.class)
        public void onReady() {
            System.out.println("🚀 Shared test application ready for Component/Performance/Security testing");
        }
    }
}
```

#### External Service Configuration

```java
// src/test/contract/ExternalServiceConfiguration.java
package com.humansreadcode.springboot_exemplar.contract;

import io.specmatic.stub.ContractStub;
import io.specmatic.stub.createStub;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.List;

@TestConfiguration
public class ExternalServiceConfiguration {
    
    @Bean
    public List<ContractStub> specmaticStubs() {
        return List.of(
            createStub(
                List.of("./src/test/resources/contracts/external-service-1.yaml"),
                "localhost", 
                8090
            ),
            createStub(
                List.of("./src/test/resources/contracts/external-service-2.yaml"),
                "localhost",
                8091
            )
        );
    }
    
    @Bean
    public PostgreSQLContainer<?> postgresContainer() {
        PostgreSQLContainer<?> container = new PostgreSQLContainer<>("postgis/postgis:15-3.4")
                .withDatabaseName("component_test")
                .withUsername("test")
                .withPassword("test")
                .withInitScript("component-test-data.sql");
        
        container.start();
        return container;
    }
}
```

### Step 8: Configuration and Dependencies

#### Component Test Profile

```yaml
# src/test/resources/application-component-test.yaml
spring:
  profiles:
    active: component-test
  
  datasource:
    # TestContainers PostgreSQL (auto-configured)
    url: jdbc:postgresql://localhost:5432/component_test
    username: test
    password: test
  
  jpa:
    hibernate:
      ddl-auto: create-drop
    properties:
      hibernate:
        dialect: org.hibernate.spatial.dialect.postgis.PostgisPG95Dialect
  
  flyway:
    enabled: false
  
external:
  service-1:
    base-url: http://localhost:8090  # Specmatic stub
  service-2:
    base-url: http://localhost:8091  # Specmatic stub

cucumber:
  execution:
    parallel:
      enabled: false

logging:
  level:
    com.humansreadcode.springboot_exemplar: DEBUG
    io.cucumber: INFO
```

#### Gradle Configuration

```kotlin
// build.gradle.kts (Additional dependencies)
dependencies {
    // BDD Testing
    testImplementation("io.cucumber:cucumber-java:7.18.0")
    testImplementation("io.cucumber:cucumber-spring:7.18.0")
    testImplementation("io.cucumber:cucumber-junit-platform-engine:7.18.0")
    
    // Shared scaffolding (already included for contract/performance testing)
    testImplementation("io.specmatic:specmatic-junit-support:+")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.register("componentTest") {
    description = "Run BDD component tests using Cucumber Java"
    group = "verification"
    
    dependsOn("compileTestJava")
    
    doLast {
        exec {
            commandLine("./gradlew", "test", "--tests", "ComponentTestRunner")
        }
    }
}
```

## Required Deliverables

When setting up BDD component testing, create:

1. **Feature Files** - Gherkin scenarios in `src/test/resources/component/features/`
2. **Cucumber Runner** - Test runner configuration in `src/test/java/component/`
3. **Step Definitions** - Business logic step implementations in `src/test/java/component/steps/`
4. **Test Hooks** - Database and external service management hooks in `src/test/java/component/hooks/`
5. **Isolation Test Scaffolding** - Shared application for component/performance/security in `src/test/java/isolation/`
6. **Contract Test Scaffolding** - Dedicated application for contract testing only in `src/test/java/contract/`
7. **Test Configuration** - Component test profile and dependencies in `src/test/resources/component/`
8. **CI/CD Integration** - Automated test execution scripts
9. **Documentation** - BDD testing guidelines and maintenance procedures

## Best Practices

### Feature Writing
- Use business language, not technical implementation details
- Focus on user outcomes and business value
- Keep scenarios independent and atomic
- Use descriptive scenario and feature names
- Leverage backgrounds for common setup

### Step Definition Implementation
- Keep steps atomic and reusable across features
- Use dependency injection for Spring components
- Implement proper test context management
- Use meaningful assertion messages
- Handle async operations appropriately

### Testing Approach Benefits
- **BDD Component Testing**: Validates complete application behavior with all internal components wired using business scenarios
- **Contract Testing**: Validates OpenAPI specifications at controller layer only with mocked dependencies
- **Narrow Integration Testing**: Validates single units with external dependencies in isolation
- **Shared Scaffolding**: Identical application setup for component, performance, and security testing
- **Efficiency**: Reuse external service stubs and database configuration across test types
- **Maintainability**: Single configuration point for test infrastructure

### Test Isolation
- Use database transactions for rollback where possible
- Reset external service stubs between scenarios
- Clean test data without affecting reference data
- Use hooks for consistent setup and teardown
- Ensure scenarios can run in any order

BDD component testing with Cucumber Java provides comprehensive business scenario validation while leveraging shared test scaffolding for maximum efficiency and consistency across component, performance, and security testing approaches.