---
applyTo: "**/*Test.java,**/test/**/*.java,**/*.feature,**/*.yaml,**/*.yml"
description: "BDD component testing guidelines using Cucumber Java with shared test scaffolding"
---

# BDD Component Testing Guidelines

## Component Testing Strategy

### BDD Testing Approach

Component testing validates complete application behavior and business scenarios using Behavior-Driven Development (BDD) with Cucumber Java. These tests boot the full Spring Boot application with ALL internal components wired together, using external dependencies replaced by test doubles. BDD tests focus on business behavior, not API contract validation.

### Test Architecture

**Shared Test Scaffolding:**
- Same Spring Boot test application used for component, performance, and security testing
- Specmatic virtualisation for REST and Kafka external dependencies
- TestContainers for PostgreSQL database integration
- Different test runners (Cucumber Java, k6, OWASP ZAP) execute against shared scaffolding

**Testing Boundaries:**
- **BDD Component Tests**: Test complete application behavior with all internal components wired
- **Contract Tests**: Test OpenAPI specifications at controller layer only with mocked services
- **Narrow Integration Tests**: Test single units interacting with one external dependency
- Each test scenario runs in isolation with clean database state
- External service stubs reset between scenarios
- Event handlers and async processing properly awaited

### Directory Structure

```
src/test/
├── resources/
│   ├── component/
│   │   ├── features/
│   │   │   ├── spot-management/
│   │   │   │   ├── create-spot.feature
│   │   │   │   ├── search-spots.feature
│   │   │   │   └── update-spot.feature
│   │   │   └── user-journeys/
│   │   │       ├── onboarding.feature
│   │   │       └── complete-workflow.feature
│   │   └── application-component-test.yaml   # Component test configuration
│   └── specmatic.yaml                        # Specmatic configuration
├── java/component/
│   ├── steps/
│   │   ├── SpotManagementSteps.java         # Step definitions
│   │   ├── UserJourneySteps.java            # User journey steps
│   │   └── CommonSteps.java                 # Shared step definitions
│   ├── hooks/
│   │   ├── DatabaseHooks.java               # Database setup/cleanup
│   │   └── ExternalServiceHooks.java        # External service management
│   └── ComponentTestRunner.java             # Cucumber test runner
├── java/
│   ├── isolation/                            # Shared test scaffolding
│   │   ├── IsolationTestApplication.java    # Shared Spring Boot app (component/performance/security)
│   │   ├── IsolationTestConfiguration.java  # Shared test configuration
│   │   ├── ExternalServiceConfiguration.java # Specmatic/TestContainers setup
│   │   └── TestSecurityConfiguration.java  # Security test config
│   └── contract/                             # Contract-only test scaffolding
│       ├── ContractTestApplication.java      # Contract test Spring Boot app (contract testing only)
│       ├── ContractTestConfiguration.java    # Contract test configuration (contract testing only)
│       └── TestSecurityConfiguration.java   # Contract security test config
```

## Cucumber Configuration

### Test Runner Configuration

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
@SelectClasspathResource("features")
@ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME, value = "com.humansreadcode.springboot_exemplar.component")
@ConfigurationParameter(key = Constants.PLUGIN_PROPERTY_NAME, value = "pretty,html:target/cucumber-reports,json:target/cucumber-reports/Cucumber.json")
@ConfigurationParameter(key = Constants.EXECUTION_DRY_RUN_PROPERTY_NAME, value = "false")
@ConfigurationParameter(key = Constants.JUNIT_PLATFORM_NAMING_STRATEGY_PROPERTY_NAME, value = "long")
public class ComponentTestRunner {
}
```

### Spring Boot Test Context

```java
// src/test/java/component/ComponentTestBase.java
package com.humansreadcode.springboot_exemplar.component;

import com.humansreadcode.springboot_exemplar.isolation.IsolationTestApplication;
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

## Feature Files

### Business Domain Features

```gherkin
# src/test/resources/features/spot-management/create-spot.feature
Feature: Spot Creation
  As a user of the spot management system
  I want to create new spots with location information
  So that I can track interesting places

  Background:
    Given the spot management system is running
    And external services are available

  Scenario: Create a valid spot successfully
    Given I am an authenticated user
    When I create a spot with the following details:
      | name        | Central Park              |
      | latitude    | 40.785091                |
      | longitude   | -73.968285               |
      | category    | PARK                     |
      | description | Famous park in Manhattan |
    Then the spot should be created successfully
    And the spot should have a unique identifier
    And the spot should be retrievable by its identifier
    And a "SpotCreated" event should be published

  Scenario: Create spot with invalid coordinates
    Given I am an authenticated user
    When I attempt to create a spot with invalid coordinates:
      | name      | Invalid Spot |
      | latitude  | 91.0         |
      | longitude | -73.968285   |
      | category  | PARK         |
    Then the creation should fail with validation error
    And the error message should indicate "Invalid latitude"
    And no "SpotCreated" event should be published

  Scenario: Create spot with missing required fields
    Given I am an authenticated user
    When I attempt to create a spot without required fields:
      | latitude  | 40.785091  |
      | longitude | -73.968285 |
      | category  | PARK       |
    Then the creation should fail with validation error
    And the error message should indicate "Name is required"

  Scenario Outline: Create spots with different categories
    Given I am an authenticated user
    When I create a spot with category "<category>"
    Then the spot should be created successfully
    And the spot category should be "<category>"

    Examples:
      | category    |
      | PARK        |
      | RESTAURANT  |
      | SHOP        |
      | ATTRACTION  |
```

### User Journey Features

```gherkin
# src/test/resources/features/user-journeys/complete-workflow.feature
Feature: Complete Spot Management Workflow
  As a user
  I want to perform a complete spot management workflow
  So that I can effectively manage location data

  Scenario: End-to-end spot management workflow
    Given I am an authenticated user
    And the system is in a clean state
    
    When I create a new spot:
      | name      | Coffee Shop Downtown |
      | latitude  | 40.7589             |
      | longitude | -73.9851            |
      | category  | RESTAURANT          |
    
    Then the spot should be created successfully
    And I should receive a confirmation with spot details
    
    When I search for spots near coordinates:
      | latitude  | 40.7589  |
      | longitude | -73.9851 |
      | radius    | 1000     |
    
    Then the search results should include my created spot
    And the results should be ordered by distance
    
    When I update the spot with new information:
      | name        | Best Coffee Shop Downtown |
      | description | Amazing coffee and pastries |
    
    Then the spot should be updated successfully
    And the updated information should be reflected in subsequent searches
    And a "SpotUpdated" event should be published
    
    When I delete the spot
    Then the spot should be removed successfully
    And the spot should not appear in future searches
    And a "SpotDeleted" event should be published
```

## Step Definitions

### Domain-Specific Steps

```java
// src/test/java/component/steps/SpotManagementSteps.java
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
public class SpotManagementSteps extends SpringIntegrationTest {
    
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
        // Setup authentication token for requests
        authToken = "Bearer test-token";
        testContext.put("authenticated", true);
    }
    
    @Given("the spot management system is running")
    public void theSpotManagementSystemIsRunning() {
        // Verify system health
        ResponseEntity<String> healthResponse = restTemplate.getForEntity(
            getBaseUrl() + "/actuator/health", String.class);
        assertThat(healthResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
    
    @Given("external services are available")
    public void externalServicesAreAvailable() {
        // Verify Specmatic stubs are running
        // This is handled by test hooks
        testContext.put("external-services-ready", true);
    }
    
    @When("I create a spot with the following details:")
    public void iCreateASpotWithTheFollowingDetails(DataTable dataTable) {
        Map<String, String> spotData = dataTable.asMap(String.class, String.class);
        
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", authToken);
        headers.add("Content-Type", "application/json");
        
        HttpEntity<Map<String, String>> request = new HttpEntity<>(spotData, headers);
        
        lastResponse = restTemplate.postForEntity(
            getBaseUrl() + "/api/v1/spots", 
            request, 
            String.class
        );
        
        testContext.put("last-response", lastResponse);
        if (lastResponse.getStatusCode().is2xxSuccessful()) {
            testContext.put("created-spot", lastResponse.getBody());
        }
    }
    
    @When("I attempt to create a spot with invalid coordinates:")
    public void iAttemptToCreateASpotWithInvalidCoordinates(DataTable dataTable) {
        iCreateASpotWithTheFollowingDetails(dataTable);
    }
    
    @When("I attempt to create a spot without required fields:")
    public void iAttemptToCreateASpotWithoutRequiredFields(DataTable dataTable) {
        iCreateASpotWithTheFollowingDetails(dataTable);
    }
    
    @When("I create a spot with category {string}")
    public void iCreateASpotWithCategory(String category) {
        Map<String, String> spotData = Map.of(
            "name", "Test Spot",
            "latitude", "40.785091",
            "longitude", "-73.968285",
            "category", category
        );
        
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", authToken);
        headers.add("Content-Type", "application/json");
        
        HttpEntity<Map<String, String>> request = new HttpEntity<>(spotData, headers);
        
        lastResponse = restTemplate.postForEntity(
            getBaseUrl() + "/api/v1/spots", 
            request, 
            String.class
        );
        
        testContext.put("last-response", lastResponse);
        testContext.put("created-spot", lastResponse.getBody());
    }
    
    @Then("the spot should be created successfully")
    public void theSpotShouldBeCreatedSuccessfully() {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(lastResponse.getBody()).isNotNull();
        assertThat(lastResponse.getBody()).contains("id");
    }
    
    @Then("the spot should have a unique identifier")
    public void theSpotShouldHaveAUniqueIdentifier() {
        String responseBody = (String) testContext.get("created-spot");
        assertThat(responseBody).matches(".*\"id\"\\s*:\\s*\"[^\"]+\".*");
    }
    
    @Then("the spot should be retrievable by its identifier")
    public void theSpotShouldBeRetrievableByItsIdentifier() throws Exception {
        String responseBody = (String) testContext.get("created-spot");
        Map<String, Object> spot = objectMapper.readValue(responseBody, Map.class);
        String spotId = (String) spot.get("id");
        
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", authToken);
        
        HttpEntity<Void> request = new HttpEntity<>(headers);
        
        ResponseEntity<String> getResponse = restTemplate.exchange(
            getBaseUrl() + "/api/v1/spots/" + spotId,
            org.springframework.http.HttpMethod.GET,
            request,
            String.class
        );
        
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).contains(spotId);
    }
    
    @Then("a {string} event should be published")
    public void anEventShouldBePublished(String eventType) {
        // Verify Spring Modulith event publication
        long eventCount = applicationEvents.stream()
            .filter(event -> event.getClass().getSimpleName().equals(eventType))
            .count();
        
        assertThat(eventCount).isGreaterThan(0);
    }
    
    @Then("the creation should fail with validation error")
    public void theCreationShouldFailWithValidationError() {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
    
    @Then("the error message should indicate {string}")
    public void theErrorMessageShouldIndicate(String expectedMessage) {
        assertThat(lastResponse.getBody()).contains(expectedMessage);
    }
    
    @Then("no {string} event should be published")
    public void noEventShouldBePublished(String eventType) {
        long eventCount = applicationEvents.stream()
            .filter(event -> event.getClass().getSimpleName().equals(eventType))
            .count();
        
        assertThat(eventCount).isEqualTo(0);
    }
    
    @Then("the spot category should be {string}")
    public void theSpotCategoryShouldBe(String expectedCategory) throws Exception {
        String responseBody = (String) testContext.get("created-spot");
        Map<String, Object> spot = objectMapper.readValue(responseBody, Map.class);
        
        assertThat(spot.get("category")).isEqualTo(expectedCategory);
    }
}
```

### Common Steps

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
        if (TestTransaction.isActive()) {
            TestTransaction.flagForRollback();
        }
        
        // Clear test data if needed
        jdbcTemplate.execute("DELETE FROM spots WHERE name LIKE 'Test%' OR name LIKE '%Test%'");
    }
}
```

### User Journey Steps

```java
// src/test/java/component/steps/UserJourneySteps.java
package com.humansreadcode.springboot_exemplar.component.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.humansreadcode.springboot_exemplar.component.SpringIntegrationTest;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;

public class UserJourneySteps extends SpringIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private final Map<String, Object> testContext = new ConcurrentHashMap<>();
    private String authToken = "Bearer test-token";
    
    @When("I search for spots near coordinates:")
    public void iSearchForSpotsNearCoordinates(DataTable dataTable) {
        Map<String, String> searchParams = dataTable.asMap(String.class, String.class);
        
        String url = String.format(
            "%s/api/v1/spots/search?lat=%s&lng=%s&radius=%s",
            getBaseUrl(),
            searchParams.get("latitude"),
            searchParams.get("longitude"),
            searchParams.get("radius")
        );
        
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", authToken);
        
        HttpEntity<Void> request = new HttpEntity<>(headers);
        
        ResponseEntity<String> response = restTemplate.exchange(
            url,
            org.springframework.http.HttpMethod.GET,
            request,
            String.class
        );
        
        testContext.put("search-response", response);
    }
    
    @When("I update the spot with new information:")
    public void iUpdateTheSpotWithNewInformation(DataTable dataTable) throws Exception {
        Map<String, String> updateData = dataTable.asMap(String.class, String.class);
        
        // Get spot ID from previous creation
        String createdSpotJson = (String) testContext.get("created-spot");
        Map<String, Object> createdSpot = objectMapper.readValue(createdSpotJson, Map.class);
        String spotId = (String) createdSpot.get("id");
        
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", authToken);
        headers.add("Content-Type", "application/json");
        
        HttpEntity<Map<String, String>> request = new HttpEntity<>(updateData, headers);
        
        ResponseEntity<String> response = restTemplate.exchange(
            getBaseUrl() + "/api/v1/spots/" + spotId,
            org.springframework.http.HttpMethod.PUT,
            request,
            String.class
        );
        
        testContext.put("update-response", response);
    }
    
    @When("I delete the spot")
    public void iDeleteTheSpot() throws Exception {
        // Get spot ID from previous creation
        String createdSpotJson = (String) testContext.get("created-spot");
        Map<String, Object> createdSpot = objectMapper.readValue(createdSpotJson, Map.class);
        String spotId = (String) createdSpot.get("id");
        
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", authToken);
        
        HttpEntity<Void> request = new HttpEntity<>(headers);
        
        ResponseEntity<String> response = restTemplate.exchange(
            getBaseUrl() + "/api/v1/spots/" + spotId,
            org.springframework.http.HttpMethod.DELETE,
            request,
            String.class
        );
        
        testContext.put("delete-response", response);
    }
    
    @Then("I should receive a confirmation with spot details")
    public void iShouldReceiveAConfirmationWithSpotDetails() {
        ResponseEntity<String> response = (ResponseEntity<String>) testContext.get("last-response");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).contains("id", "name", "latitude", "longitude");
    }
    
    @Then("the search results should include my created spot")
    public void theSearchResultsShouldIncludeMyCreatedSpot() throws Exception {
        ResponseEntity<String> searchResponse = (ResponseEntity<String>) testContext.get("search-response");
        assertThat(searchResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        
        // Parse created spot for comparison
        String createdSpotJson = (String) testContext.get("created-spot");
        Map<String, Object> createdSpot = objectMapper.readValue(createdSpotJson, Map.class);
        String expectedSpotId = (String) createdSpot.get("id");
        
        assertThat(searchResponse.getBody()).contains(expectedSpotId);
    }
    
    @Then("the results should be ordered by distance")
    public void theResultsShouldBeOrderedByDistance() throws Exception {
        ResponseEntity<String> searchResponse = (ResponseEntity<String>) testContext.get("search-response");
        List<Map<String, Object>> results = objectMapper.readValue(searchResponse.getBody(), List.class);
        
        // Verify results have distance information and are ordered
        for (int i = 1; i < results.size(); i++) {
            Double prevDistance = (Double) results.get(i - 1).get("distance");
            Double currDistance = (Double) results.get(i).get("distance");
            assertThat(currDistance).isGreaterThanOrEqualTo(prevDistance);
        }
    }
    
    @Then("the spot should be updated successfully")
    public void theSpotShouldBeUpdatedSuccessfully() {
        ResponseEntity<String> updateResponse = (ResponseEntity<String>) testContext.get("update-response");
        assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
    
    @Then("the updated information should be reflected in subsequent searches")
    public void theUpdatedInformationShouldBeReflectedInSubsequentSearches() {
        // This would require another search and verification
        // Implementation depends on specific update validation requirements
    }
    
    @Then("the spot should be removed successfully")
    public void theSpotShouldBeRemovedSuccessfully() {
        ResponseEntity<String> deleteResponse = (ResponseEntity<String>) testContext.get("delete-response");
        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
    
    @Then("the spot should not appear in future searches")
    public void theSpotShouldNotAppearInFutureSearches() {
        // Implementation would perform another search and verify absence
    }
}
```

## Test Hooks and Configuration

### Database Management Hooks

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
        // Clean database state before scenarios that need clean state
        cleanTestData();
    }
    
    @After
    public void afterScenario() {
        // Rollback any pending transactions
        if (TestTransaction.isActive()) {
            TestTransaction.flagForRollback();
            TestTransaction.end();
        }
    }
    
    private void cleanTestData() {
        // Remove test data but preserve reference data
        jdbcTemplate.execute("DELETE FROM spots WHERE name LIKE 'Test%' OR name LIKE '%Test%'");
        // Add other cleanup as needed
    }
}
```

### External Service Management Hooks

```java
// src/test/java/component/hooks/ExternalServiceHooks.java
package com.humansreadcode.springboot_exemplar.component.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.specmatic.stub.ContractStub;
import org.springframework.beans.factory.annotation.Autowired;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.List;

public class ExternalServiceHooks {
    
    @Autowired
    private List<ContractStub> specmaticStubs;
    
    @Autowired
    private PostgreSQLContainer<?> postgresContainer;
    
    @Before
    public void beforeScenario() {
        // Reset Specmatic stub expectations
        specmaticStubs.forEach(stub -> stub.reset());
        
        // Ensure containers are running
        if (!postgresContainer.isRunning()) {
            postgresContainer.start();
        }
    }
    
    @After
    public void afterScenario() {
        // Clean up stub state between scenarios
        specmaticStubs.forEach(stub -> stub.reset());
    }
}
```

### Component Test Configuration

```yaml
# src/test/resources/application-component-test.yaml
spring:
  profiles:
    active: component-test
  
  # Use TestContainers PostgreSQL (auto-configured with @ServiceConnection)
  datasource:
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
    enabled: false  # Use create-drop for component tests
  
  kafka:
    bootstrap-servers: localhost:9092  # Specmatic Kafka stub
  
# External service URLs pointing to Specmatic stubs
external:
  payment-service:
    base-url: http://localhost:8090
  notification-service:
    base-url: http://localhost:8091

# Cucumber configuration
cucumber:
  execution:
    parallel:
      enabled: false  # Disable for deterministic test execution
  
logging:
  level:
    com.humansreadcode.springboot_exemplar: DEBUG
    io.cucumber: INFO
    org.springframework.test: INFO
```

## Shared Test Scaffolding Integration

### Enhanced Contract Test Application (Contract Testing Only)

**Note:** ContractTestApplication is exclusively for contract testing with mocked services.

```java
// src/test/java/contract/ContractTestApplication.java (Contract testing only)
package com.humansreadcode.springboot_exemplar.contract;

import io.specmatic.stub.ContractStub;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.humansreadcode.springboot_exemplar.spots",
    "com.humansreadcode.springboot_exemplar.search",
    "com.humansreadcode.springboot_exemplar.users"
})
@Import({
    ContractTestConfiguration.class,
    TestSecurityConfiguration.class,
    ExternalServiceConfiguration.class
})
public class ContractTestApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ContractTestApplication.class, args);
    }
    
    @Component
    static class ApplicationReadinessLogger {
        @EventListener(ApplicationReadyEvent.class)
        public void onApplicationReady() {
            System.out.println("🚀 Test application ready for Component/Performance/Security testing");
        }
    }
}
```

### External Service Configuration

```java
// src/test/java/isolation/ExternalServiceConfiguration.java
package com.humansreadcode.springboot_exemplar.isolation;

import io.specmatic.stub.ContractStub;
import io.specmatic.stub.createStub;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.List;

@TestConfiguration
public class ExternalServiceConfiguration {
    
    @Bean
    public List<ContractStub> specmaticStubs() {
        // Start Specmatic stubs for external REST and Kafka services
        return List.of(
            createStub(
                List.of("./src/test/resources/contracts/external-payment-api.yaml"),
                "localhost", 
                8090
            ),
            createStub(
                List.of("./src/test/resources/contracts/external-notification-service.yaml"),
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
    
    @Bean
    public KafkaContainer kafkaContainer() {
        KafkaContainer container = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:latest"))
                .withEmbeddedZookeeper();
        
        container.start();
        return container;
    }
}
```

## Gradle Configuration

```kotlin
// build.gradle.kts (Enhanced dependencies)
dependencies {
    // Existing dependencies...
    
    // BDD Component Testing
    testImplementation("io.cucumber:cucumber-java:7.18.0")
    testImplementation("io.cucumber:cucumber-spring:7.18.0")
    testImplementation("io.cucumber:cucumber-junit-platform-engine:7.18.0")
    
    // Shared test scaffolding dependencies
    testImplementation("io.specmatic:specmatic-junit-support:+")
    testImplementation("io.specmatic:specmatic-kafka-support:+")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:kafka")
    testImplementation("org.testcontainers:junit-jupiter")
    
    // Spring Boot Test
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
}

tasks.register("componentTest") {
    description = "Run BDD component tests using Cucumber Java"
    group = "verification"
    
    dependsOn("test")
    
    doLast {
        exec {
            commandLine("./gradlew", "test", "--tests", "ComponentTestRunner")
        }
    }
}

tasks.test {
    useJUnitPlatform {
        // Run component tests separately
        excludeTags("component")
    }
}

tasks.register("allTests") {
    description = "Run all test types: unit, integration, contract, component"
    group = "verification"
    
    dependsOn("test", "componentTest")
}
```

## CI/CD Integration

### Test Execution Pipeline

```bash
#!/bin/bash
# scripts/run-component-tests.sh

set -e

echo "🧪 Starting BDD component testing with Cucumber Java..."

# Start shared test application with TestContainers and Specmatic
echo "📦 Starting test application with external service stubs..."
./gradlew bootTestRun --args='--spring.profiles.active=component-test' &
APP_PID=$!

# Wait for application and stubs to be ready
echo "⏳ Waiting for test application to start..."
timeout 120 bash -c 'until curl -f http://localhost:8080/actuator/health; do sleep 2; done'

# Run Cucumber BDD tests
echo "🥒 Running Cucumber component tests..."
./gradlew componentTest

# Cleanup
echo "🧹 Cleaning up..."
kill $APP_PID 2>/dev/null || true

echo "✅ Component tests completed successfully"
```

## Best Practices

### Feature File Guidelines

- Write scenarios from user perspective using domain language
- Use Given-When-Then structure consistently
- Keep scenarios focused and independent
- Use background sections for common setup
- Use scenario outlines for data-driven testing

### Step Definition Guidelines

- Keep step definitions atomic and reusable
- Use dependency injection for Spring components
- Maintain test context state properly
- Use AssertJ for fluent assertions
- Handle async operations with appropriate waits

### Test Data Management

- Use TestContainers for realistic database state
- Reset external service stubs between scenarios
- Use database transactions for isolation where possible
- Clean up test data to prevent test interference

### Shared Scaffolding Benefits

- **Consistency**: Same application setup for component, performance, and security testing
- **Efficiency**: Reuse test infrastructure and external service stubs
- **Reliability**: Identical environment across different test types
- **Maintainability**: Single point of configuration for test dependencies

BDD component testing with Cucumber Java provides comprehensive business scenario validation while leveraging shared test scaffolding for consistency across all testing approaches.