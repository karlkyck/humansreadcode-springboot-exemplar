# C4 Level 3: Component Diagram - Spot Management System

**Focus**: Spring Modulith Application Internal Structure  
**Modules**: spots, search, api, shared  
**Last Updated**: 2025-11-09

## Component View

This diagram shows the major structural building blocks within the Spring Boot application and how they interact through interfaces and events.

```mermaid
C4Component
    title Component Diagram - Spot Management API
    
    Container_Boundary(api_container, "Spot Management API") {
        
        Component_Ext(load_balancer, "Load Balancer", "External")
        
        Boundary(api_module, "API Module") {
            Component(spot_controller, "SpotController", "@RestController", "REST endpoints for spot operations")
            Component(search_controller, "SearchController", "@RestController", "REST endpoints for geospatial search")
            Component(openapi_spec, "OpenAPI Specification", "Contract-First", "API contract definition (spots.yaml)")
            Component(exception_handler, "GlobalExceptionHandler", "@ControllerAdvice", "Centralized error handling")
        }
        
        Boundary(contract_testing, "Contract Testing") {
            Component(contract_tests, "ContractTests", "Specmatic", "Consumer/producer contract validation")
            Component(specmatic_stubs, "Specmatic Stubs", "Virtualisation", "REST/Kafka mock services")
            Component(testcontainers, "TestContainers", "Integration", "PostgreSQL narrow integration tests")
        }
        
        Boundary(performance_testing, "Performance Testing") {
            Component(k6_tests, "k6 Tests", "Load Testing", "Smoke, load, stress, and spike tests")
            Component(performance_metrics, "Performance Metrics", "Monitoring", "Response time, throughput, error rates")
            Component(perf_testcontainers, "Performance TestContainers", "Database Stubbing", "Real PostgreSQL with performance test data")
        }
        
        Boundary(spots_module, "Spots Module") {
            Component(spot_service, "SpotService", "@Service Interface", "Business logic interface")
            Component(spot_service_impl, "SpotServiceImpl", "@Service", "Spot lifecycle management")
            Component(spot_repository, "SpotRepository", "@Repository", "Data access for spots")
            Component(spot_entity, "Spot Entity", "@Entity", "Core domain entity")
            Component(spot_events, "Spot Events", "Domain Events", "SpotCreated, SpotUpdated, SpotDeleted")
        }
        
        Boundary(search_module, "Search Module") {
            Component(geo_search_service, "GeoSearchService", "@Service", "Geospatial search operations")
            Component(search_event_handler, "SearchEventHandler", "@ApplicationModuleListener", "Handles spot change events")
            Component(distance_calc, "DistanceCalculator", "Internal Component", "Geographic distance algorithms")
        }
        
        Boundary(shared_module, "Shared Module") {
            Component(event_publisher, "EventPublisher", "@Component", "Application event publishing")
            Component(validation_config, "ValidationConfig", "@Configuration", "Custom validators")
            Component(database_config, "DatabaseConfig", "@Configuration", "DataSource configuration")
        }
    }
    
    ContainerDb(database, "PostgreSQL + PostGIS", "Spatial Database")
    
    Rel(load_balancer, spot_controller, "Routes to", "HTTP/HTTPS")
    Rel(load_balancer, search_controller, "Routes to", "HTTP/HTTPS")
    
    Rel(spot_controller, spot_service, "Calls", "Method invocation")
    Rel(search_controller, geo_search_service, "Calls", "Method invocation")
    
    Rel(spot_service_impl, spot_repository, "Uses", "JPA operations")
    Rel(spot_service_impl, event_publisher, "Publishes via", "Application events")
    
    Rel(event_publisher, search_event_handler, "Notifies", "@ApplicationModuleListener")
    Rel(search_event_handler, geo_search_service, "Updates search data")
    
    Rel(geo_search_service, distance_calc, "Uses", "Internal call")
    
    Rel(spot_repository, database, "Queries", "JDBC/JPA + PostGIS")
    Rel(geo_search_service, database, "Spatial queries", "PostGIS functions")
    
    Rel(contract_tests, openapi_spec, "Validates against", "Contract testing")
    Rel(contract_tests, spot_controller, "Tests", "HTTP requests")
    Rel(contract_tests, search_controller, "Tests", "HTTP requests")
    Rel(specmatic_stubs, contract_tests, "Provides mocks", "Test doubles")
    Rel(testcontainers, database, "Narrow integration", "Real PostgreSQL")
    
    Rel(k6_tests, spot_controller, "Load tests", "HTTP load")
    Rel(k6_tests, search_controller, "Load tests", "HTTP load")
    Rel(performance_metrics, k6_tests, "Collects from", "Test results")
    Rel(perf_testcontainers, database, "Performance testing", "Real PostgreSQL with test data")
    Rel(k6_tests, perf_testcontainers, "Uses for testing", "Database performance validation")
    
    UpdateRelStyle(spot_service_impl, event_publisher, $offsetX="-50", $offsetY="-20")
    UpdateRelStyle(event_publisher, search_event_handler, $offsetX="-10", $offsetY="-30")
```

## Module Interaction Patterns

### 1. Contract-First API Design
**Pattern**: OpenAPI specification drives development and testing

```yaml
# spots-api.yaml - Contract definition
openapi: 3.0.3
info:
  title: Spot Management API
  version: 1.0.0
paths:
  /spots:
    post:
      requestBody:
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateSpotRequest'
      responses:
        '201':
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/SpotResponse'
```

```kotlin
// Contract test implementation
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class ContractTests : SpecmaticContractTest {
    companion object {
        @JvmStatic
        @BeforeAll
        fun setUp() {
            System.setProperty("host", "localhost")
            System.setProperty("port", "8080")
            // Setup Specmatic stubs for external dependencies
        }
    }
}
```

### 2. Synchronous Communication
**Pattern**: Direct service interface calls within bounded contexts

```java
// API → Spots Module
@RestController
public class SpotController {
    private final SpotService spotService;
    
    @PostMapping("/spots")
    public ResponseEntity<SpotResponse> createSpot(
            @Valid @RequestBody SpotRequest request) {
        return ResponseEntity.ok(spotService.createSpot(request));
    }
}
```

### 2. Asynchronous Communication (Events)
**Pattern**: Loose coupling through domain events

```java
// Spots Module publishes events
@Service
public class SpotServiceImpl {
    @Override
    @Transactional
    public SpotResponse createSpot(SpotRequest request) {
        Spot spot = // ... create and save spot
        
        // Publish event for other modules
        events.publishEvent(new SpotCreated(
            spot.getId(), spot.getLocation(), spot.getName()
        ));
        
        return SpotResponse.from(spot);
    }
}

// Search Module listens to events
@Component
public class SearchEventHandler {
    @ApplicationModuleListener
    @Async
    void on(SpotCreated event) {
        // Update search indexes or caches
        geoSearchService.indexSpot(event);
    }
}
```

## Component Responsibilities

### API Module Components
- **SpotController**: REST endpoints for CRUD operations, input validation
- **SearchController**: Geospatial search endpoints, query parameter validation
- **OpenAPI Specification**: Contract-first API definition, drives implementation
- **GlobalExceptionHandler**: Centralized error handling, standard error responses

### Contract Testing Components
- **ContractTests**: Specmatic-based consumer/producer contract validation
- **Specmatic Stubs**: Virtualised REST/Kafka dependencies for narrow integration
- **TestContainers**: Real PostgreSQL instances for database integration tests

### Performance Testing Components
- **k6 Tests**: Load, stress, spike, and volume testing with realistic scenarios
- **Performance Metrics**: Response time, throughput, error rate collection and analysis
- **Performance TestContainers**: Real PostgreSQL instances with production-like test data for accurate database performance validation

### Spots Module Components  
- **SpotService/Impl**: Core business logic, validation, transaction management
- **SpotRepository**: Data access abstraction, JPA operations
- **Spot Entity**: Domain model with JPA/PostGIS annotations
- **Spot Events**: Domain events (SpotCreated, SpotUpdated, SpotDeleted)

### Search Module Components
- **GeoSearchService**: Geospatial query operations, distance calculations
- **SearchEventHandler**: Event-driven search index updates
- **DistanceCalculator**: Geographic distance algorithms (internal)

### Shared Module Components
- **EventPublisher**: Spring ApplicationEventPublisher wrapper
- **ValidationConfig**: Custom validators, coordinate validation
- **DatabaseConfig**: DataSource, JPA, and PostGIS configuration

## Architecture Enforcement

### Module Boundaries
```java
// Automated verification in tests
@Test
void shouldRespectModuleBoundaries() {
    ApplicationModules modules = ApplicationModules
        .of(SpringbootExemplarApplication.class);
    modules.verify(); // Fails if boundaries violated
}
```

### Allowed Dependencies
- ✅ API module → Spots/Search service interfaces
- ✅ All modules → Shared module components  
- ✅ Internal components → Same module only
- ❌ Direct repository access across modules
- ❌ Internal class access from other modules

## Performance Considerations

### Database Access Patterns
- **Spots Module**: Optimized for transactional CRUD operations
- **Search Module**: Optimized for read-heavy geospatial queries
- **Shared Database**: Single connection pool, spatial indexing

### Event-Driven Performance
- **Async Event Handling**: Non-blocking event processing
- **Event Ordering**: Not guaranteed, handlers must be idempotent
- **Error Handling**: Failed events don't affect primary operations