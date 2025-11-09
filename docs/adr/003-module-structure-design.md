# ADR-003: Define Module Structure for Spot Application

**Status**: Accepted  
**Date**: 2025-11-09  
**Deciders**: Architecture Team, Development Team  
**Technical Story**: Spring Modulith Module Organization

## Context

Following the decision to adopt Spring Modulith architecture (ADR-001), we need to define the specific module structure for the Spot application that:

**Supports Domain Boundaries**:
- Spot lifecycle management (CRUD operations)
- Geospatial search functionality (radius-based queries)
- Future extensibility (reviews, content management, analytics)

**Aligns with Team Structure**:
- Single developer initially, growing to 2-3 developers
- Module ownership can align with developer specialization
- Clear boundaries prevent development conflicts

**Enables Performance**:
- Efficient data access patterns
- Optimized for geospatial queries
- Minimal cross-module coupling

**Architecture Constraints**:
- Spring Modulith module verification requirements
- Shared PostgreSQL database with PostGIS
- Event-driven inter-module communication
- RESTful API with OpenAPI specification

## Decision

We will structure the Spot application using **four distinct modules** with clear responsibilities and boundaries:

### Module 1: `spots` - Core Spot Management
**Responsibility**: Owns the Spot aggregate lifecycle and business rules  
**Scope**: CRUD operations, data validation, core business logic  
**API**: Provides SpotService interface for other modules

### Module 2: `search` - Geospatial Search  
**Responsibility**: Handles all location-based queries and search algorithms  
**Scope**: Radius searches, distance calculations, search optimization  
**API**: Provides SearchService interface for controllers

### Module 3: `api` - REST API Layer
**Responsibility**: HTTP endpoints, request/response handling, OpenAPI specification  
**Scope**: Controllers, DTOs, validation, error handling  
**API**: External REST API for clients

### Module 4: `shared` - Cross-Cutting Concerns
**Responsibility**: Common utilities, events, shared DTOs  
**Scope**: Domain events, validation utilities, common configurations  
**API**: Shared libraries for other modules

### Future Modules (Post-MVP):
- `reviews` - Review and rating system
- `content` - Image and media management  
- `analytics` - Usage tracking and insights

## Detailed Module Structure

```
src/main/java/com/humansreadcode/springboot_exemplar/
├── spots/                              # Core Spot Management Module
│   ├── SpotController.java             # REST endpoints for spot CRUD
│   ├── SpotService.java                # Service interface
│   ├── SpotServiceImpl.java            # Business logic implementation
│   ├── SpotRepository.java             # Data access layer
│   ├── Spot.java                       # Core entity
│   ├── dto/                            # Module-specific DTOs
│   │   ├── SpotRequest.java            # Create/update requests
│   │   ├── SpotResponse.java           # API responses
│   │   └── SpotSummary.java            # Lightweight view
│   ├── events/                         # Domain events
│   │   ├── SpotCreated.java
│   │   ├── SpotUpdated.java
│   │   └── SpotDeleted.java
│   └── internal/                       # Internal implementation
│       ├── SpotValidator.java          # Validation logic
│       └── SpotMapper.java             # Entity/DTO mapping
│
├── search/                             # Geospatial Search Module  
│   ├── SearchController.java           # Search REST endpoints
│   ├── GeoSearchService.java           # Search service interface
│   ├── GeoSearchServiceImpl.java       # Search implementation  
│   ├── SearchCriteria.java             # Search parameters
│   ├── SearchResult.java               # Search response model
│   ├── dto/                            # Search-specific DTOs
│   │   ├── RadiusSearchRequest.java
│   │   └── SearchResponse.java
│   └── internal/                       # Search implementation details
│       ├── DistanceCalculator.java     # Distance algorithms
│       ├── SearchQueryBuilder.java     # Query optimization
│       └── SearchEventHandler.java     # Handles spot changes
│
├── api/                                # REST API Module
│   ├── OpenApiConfiguration.java       # OpenAPI/Swagger config
│   ├── GlobalExceptionHandler.java     # Error handling
│   ├── ValidationConfiguration.java    # Validation setup
│   ├── dto/                            # Shared API DTOs
│   │   ├── ErrorResponse.java          # Error responses
│   │   ├── PageResponse.java           # Pagination wrapper
│   │   └── ApiResponse.java            # Standard response wrapper
│   └── config/                         # API configuration
│       ├── CorsConfiguration.java
│       └── WebMvcConfiguration.java
│
├── shared/                             # Shared Components Module
│   ├── events/                         # Common domain events  
│   │   └── DomainEvent.java            # Base event interface
│   ├── dto/                            # Shared DTOs
│   │   ├── Location.java               # Geographic coordinate
│   │   └── TimeRange.java              # Date/time utilities
│   ├── validation/                     # Custom validators
│   │   ├── ValidCoordinate.java        # Coordinate validation
│   │   └── CoordinateValidator.java
│   └── config/                         # Shared configuration
│       ├── DatabaseConfiguration.java  # DataSource setup
│       └── EventConfiguration.java     # Event publishing setup
│
└── SpringbootExemplarApplication.java  # Main application class
```

## Rationale

### Domain-Driven Boundaries
- **`spots` module**: Maps directly to Spot aggregate, owns entity lifecycle
- **`search` module**: Separate concern with different performance characteristics
- **Clear separation**: CRUD vs. Query responsibilities (CQRS-like pattern)
- **Future growth**: Reviews, content naturally separate from core spot management

### Team Scalability
```
Current (1 developer):
├── Can work across all modules
└── Module boundaries provide structure without overhead

Future (2-3 developers):
├── Developer A: spots module (domain expert)  
├── Developer B: search module (geospatial specialist)
├── Developer C: api + shared (full-stack/integration focus)
└── Minimal coordination overhead through events
```

### Performance Optimization
- **`search` module**: Can optimize for read-heavy geospatial queries
- **`spots` module**: Can optimize for transactional CRUD operations
- **Data access patterns**: Each module can have specialized repositories
- **Caching strategies**: Module-specific caching without interference

### Technical Benefits
- **Event-driven communication**: Loose coupling between modules
- **Independent testing**: Each module can be tested in isolation
- **Clear APIs**: Well-defined interfaces between modules
- **Refactoring safety**: Changes contained within module boundaries

## Module Interaction Patterns

### 1. Synchronous Communication (Service Interfaces)
```java
// API module calls spots module directly
@RestController
public class SpotController {
    private final SpotService spotService;
    
    @PostMapping("/spots")
    public ResponseEntity<SpotResponse> createSpot(@Valid @RequestBody SpotRequest request) {
        SpotResponse response = spotService.createSpot(request);
        return ResponseEntity.created().body(response);
    }
}
```

### 2. Asynchronous Communication (Events)
```java
// Spots module publishes events
@Service
public class SpotServiceImpl implements SpotService {
    private final ApplicationEventPublisher events;
    
    @Override
    @Transactional
    public SpotResponse createSpot(SpotRequest request) {
        Spot spot = // ... create spot
        Spot savedSpot = spotRepository.save(spot);
        
        // Publish event for search module
        events.publishEvent(new SpotCreated(
            savedSpot.getId(), 
            savedSpot.getLocation(), 
            savedSpot.getName()
        ));
        
        return SpotResponse.from(savedSpot);
    }
}

// Search module listens for events
@Service
public class SearchEventHandler {
    
    @ApplicationModuleListener
    @Async
    void on(SpotCreated event) {
        // Update search indexes or caches
        searchIndexService.indexSpot(event);
    }
}
```

### 3. Database Access Pattern
```sql
-- Module-owned schema approach
CREATE SCHEMA spots;    -- Owned by spots module
CREATE SCHEMA search;   -- Owned by search module

-- Spots module tables
CREATE TABLE spots.spots (...);

-- Search module can use views for read access
CREATE VIEW search.searchable_spots AS 
SELECT id, name, location, created_at 
FROM spots.spots 
WHERE status = 'ACTIVE';
```

## Alternatives Considered

### Alternative 1: Single Module (Traditional Layered)
**Description**: Everything in single module with traditional layers  
**Pros**: 
- Maximum simplicity initially
- No module coordination overhead
- Familiar Spring Boot pattern
**Cons**: 
- No enforced boundaries (architectural decay risk)
- All developers work in same codebase area
- Cross-cutting changes affect everything
- No natural extension points for features
**Why Not Chosen**: High risk of becoming unmaintainable big ball of mud as features are added.

### Alternative 2: Feature-Based Modules
**Description**: Modules organized by feature (spots-crud, spots-search, spots-reviews)  
**Pros**: 
- Very fine-grained separation
- Each feature completely isolated
**Cons**: 
- Over-modularization for current domain
- Complex coordination between related features
- More modules than team can effectively own
- Potential duplication across feature modules
**Why Not Chosen**: Too fine-grained for current team size and domain complexity.

### Alternative 3: Layer-Based Modules  
**Description**: Modules by architectural layer (web, service, data)  
**Pros**: 
- Clear technical separation
- Traditional enterprise pattern
**Cons**: 
- Doesn't align with domain boundaries
- Changes often require touching multiple modules
- No business-focused module ownership
- Doesn't prevent coupling within layers
**Why Not Chosen**: Doesn't leverage domain-driven benefits of modular architecture.

### Alternative 4: Database-Per-Module
**Description**: Each module has its own database schema/instance  
**Pros**: 
- Maximum data isolation
- Independent scaling per module
- Clear data ownership
**Cons**: 
- Complex geospatial queries across databases
- Distributed transaction challenges
- Higher operational complexity
- Increased infrastructure costs
**Why Not Chosen**: Geospatial queries are most efficient with shared database. Adds unnecessary complexity for MVP.

## Consequences

### Positive
- **Clear ownership**: Each module has well-defined responsibilities
- **Team scaling**: Module boundaries align with future team structure
- **Independent development**: Minimal coordination required between modules
- **Event-driven evolution**: New features can integrate through events
- **Performance optimization**: Each module can optimize for its access patterns
- **Testing isolation**: Modules can be tested independently
- **Future flexibility**: Can split modules into services if needed

### Negative
- **Initial overhead**: More structure than single module approach
- **Event complexity**: Async communication requires careful error handling
- **Database coordination**: Schema changes may affect multiple modules
- **Learning curve**: Team needs to understand module interaction patterns

### Neutral
- **Module count**: 4 modules manageable for small team
- **Event dependency**: Modules coupled through event contracts (acceptable)

## Compliance

### Spring Modulith Requirements
- ✅ **Package structure**: Each module in separate package
- ✅ **Internal packages**: Implementation details in `internal` sub-packages
- ✅ **Public APIs**: Clear service interfaces between modules
- ✅ **Event-driven**: Async communication through Spring events
- ✅ **Verification**: Module boundaries enforced at build time

### Architecture Characteristics
- ✅ **Modifiability**: Clear extension points for new features
- ✅ **Simplicity**: Balanced structure without over-engineering
- ✅ **Performance**: Module boundaries don't hinder geospatial queries
- ✅ **Testability**: Each module can be tested in isolation

### Non-Functional Requirements
- **Development speed**: Module structure accelerates parallel development
- **Maintenance**: Clear boundaries reduce maintenance overhead
- **Evolution**: Can add new modules without affecting existing ones

## Implementation Notes

### Phase 1: Core Modules (Week 1-2)
1. Implement `spots` module with basic CRUD operations
2. Implement `search` module with radius-based queries
3. Implement `api` module with REST endpoints
4. Set up basic event communication

### Phase 2: Enhancement (Week 3-4)
1. Add comprehensive validation in `shared` module
2. Implement OpenAPI specification in `api` module
3. Add performance monitoring and error handling
4. Complete integration testing across modules

### Module Development Guidelines
```java
// Module public API example
package com.humansreadcode.springboot_exemplar.spots;

public interface SpotService {
    SpotResponse createSpot(SpotRequest request);
    Optional<SpotResponse> findSpot(Long id);
    SpotResponse updateSpot(Long id, SpotRequest request);
    void deleteSpot(Long id);
}

// Implementation in internal package
package com.humansreadcode.springboot_exemplar.spots.internal;

@Service
class SpotServiceImpl implements SpotService {
    // Implementation details hidden from other modules
}
```

### Testing Strategy
```java
// Module-specific tests
@ApplicationModuleTest
class SpotsModuleTest {
    // Test spots module in isolation
}

// Cross-module integration tests
@SpringBootTest
class SpotSearchIntegrationTest {
    // Test event-driven communication between modules
}
```

### Database Migration Coordination
```sql
-- Use module prefixes in migration files
V001__spots_create_table.sql     -- Spots module schema
V002__search_create_views.sql    -- Search module views
V003__shared_create_events.sql   -- Shared event tables
```

## Related Decisions

- **Depends on**: ADR-001 (Spring Modulith Architecture) - provides framework
- **Depends on**: ADR-002 (PostgreSQL PostGIS) - influences data access patterns
- **Influences**: Future module additions (reviews, content, analytics)

## References

- [Spring Modulith Module Documentation](https://docs.spring.io/spring-modulith/reference/fundamentals.html#modules)
- [Domain-Driven Design Module Patterns](https://martinfowler.com/bliki/BoundedContext.html)
- [Architecture Analysis](../architecture-tradeoff-analysis/04-domain-isomorphism.md)