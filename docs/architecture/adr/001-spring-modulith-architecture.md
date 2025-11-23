# ADR-001: Adopt Spring Modulith for Modular Monolith Architecture

**Status**: Accepted  
**Date**: 2025-11-09  
**Deciders**: Architecture Team, Development Team  
**Technical Story**: Spot Application MVP Architecture

## Context

We are building a Spot application that stores location details (name, description, coordinates) with the following requirements:

**Business Drivers**:
- Rapid MVP delivery (4-6 weeks)
- Low development and operational costs (<$100/month infrastructure)
- Extensibility for future features (reviews, filtering, images)
- Simple maintenance (single developer initially)
- Geographic search performance (sub-200ms radius searches)

**Technical Context**:
- Spring Boot 3.5.7 application with Spring Modulith already configured
- Single full-stack developer initially, may grow to 2-3 developers
- Gradle build system, Java 21
- Requirement for RESTful API with OpenAPI specification

**Domain Structure**:
- Core Spot entity (CRUD operations)
- Geospatial search functionality (radius-based queries)
- Future: Reviews, content management, advanced filtering

**Architecture Characteristics Priority**:
1. Simplicity (High) - Minimal operational complexity
2. Modifiability/Agility (High) - Easy to add features
3. Performance (High) - Fast geospatial queries
4. Deployability (Medium) - Simple deployment model
5. Testability (Medium) - Automated testing capability

## Decision

We will adopt **Spring Modulith as our architecture framework**, implementing a modular monolith with the following structure:

```
com.humansreadcode.springboot_exemplar/
├── spots/                    # Core spot management module
│   ├── SpotController.java   # REST endpoints
│   ├── SpotService.java      # Business logic
│   ├── SpotRepository.java   # Data access
│   ├── dto/                  # Request/Response DTOs
│   └── events/               # Domain events
├── search/                   # Geospatial search module
│   ├── SearchController.java # Search endpoints
│   ├── GeoSearchService.java # Search algorithms
│   └── internal/             # Search implementation details
└── future modules: reviews/, content/, analytics/
```

**Key architectural principles**:
- Event-driven communication between modules
- Shared database with module-owned schemas
- Enforced module boundaries via Spring Modulith verification
- Single deployable artifact

## Rationale

### Business Value Alignment
- **Rapid MVP Delivery**: Single deployment model eliminates operational complexity, allowing focus on feature development
- **Low Cost**: Minimal infrastructure (single application instance + database) fits budget constraints
- **Extensibility**: Module boundaries provide safe extension points for reviews, images, filtering
- **Simple Maintenance**: Single developer can understand and maintain entire system

### Technical Excellence
- **Domain Isomorphism**: Module boundaries align naturally with domain contexts (spots, search, reviews)
- **Performance**: Shared database enables efficient geospatial queries without network overhead
- **Existing Investment**: Leverages already-configured Spring Modulith setup
- **Team Scaling**: Module boundaries provide structure for future team growth

### Risk Mitigation
- **Architectural Decay Prevention**: Automated module boundary verification prevents coupling
- **Evolution Path**: Can migrate to microservices if business needs require it
- **Technology Risk**: Uses mature, well-understood Spring Boot patterns

### Architecture Characteristics Satisfaction

| Characteristic | Rating | Justification |
|----------------|---------|---------------|
| Simplicity | ⭐⭐⭐⭐⭐ | Single deployment, shared database, minimal ops |
| Modifiability | ⭐⭐⭐⭐⭐ | Enforced boundaries, event-driven communication |
| Performance | ⭐⭐⭐⭐ | No network overhead, optimized database queries |
| Deployability | ⭐⭐⭐⭐⭐ | Single artifact deployment |
| Testability | ⭐⭐⭐⭐ | Module isolation, Spring Boot test slices |

## Alternatives Considered

### Alternative 1: Traditional Layered Monolith
**Description**: Standard Spring Boot layered architecture (Controller → Service → Repository)  
**Pros**: 
- Zero learning curve, familiar patterns
- Maximum simplicity for small scope
- Fast initial development
**Cons**: 
- No enforced boundaries (architectural decay risk)
- Difficult to add features without cross-cutting changes
- No natural extension points for future modules
- Team scaling challenges
**Why Not Chosen**: High risk of technical debt accumulation. History shows layered monoliths become unmaintainable as features are added. Spring Modulith provides same simplicity with enforced structure.

### Alternative 2: Microservices Architecture
**Description**: Decompose into independently deployable services (SpotService, SearchService, ReviewService)  
**Pros**: 
- Independent service scaling
- Clear service boundaries
- Technology diversity possible
- Team independence
**Cons**: 
- High operational complexity (service discovery, monitoring, coordination)
- Distributed system challenges (network reliability, consistency)
- Over-engineering for current team size (1 developer)
- Geospatial queries across services add complexity
- Infrastructure costs exceed budget
**Why Not Chosen**: Operational complexity doesn't align with business drivers (simplicity, low cost). Domain isn't complex enough to justify distributed system overhead.

### Alternative 3: Hexagonal Architecture (Ports & Adapters)
**Description**: Domain-centric architecture with ports for external adapters  
**Pros**: 
- Excellent domain isolation and testing
- Flexible adapter swapping
- Clean architecture principles
**Cons**: 
- More abstraction overhead for simple CRUD domain
- Doesn't solve module boundary problem
- Additional interfaces and mapping complexity
**Why Not Chosen**: Over-engineered for current domain complexity. Can be applied within Spring Modulith modules if needed, but doesn't address the primary need for module boundaries.

### Alternative 4: Event-Driven Architecture
**Description**: Async, event-based communication between components  
**Pros**: 
- Loose coupling through events
- High throughput potential
- Real-time capabilities
**Cons**: 
- Async complexity for primarily synchronous use cases
- Message broker infrastructure required
- Event ordering and idempotency challenges
- Overkill for simple CRUD operations
**Why Not Chosen**: Adds unnecessary complexity. Most Spot operations are request-response patterns. Spring Modulith provides event-driven capabilities when needed without forcing everything to be async.

## Consequences

### Positive
- **Fast MVP delivery**: Architecture eliminates operational overhead, enabling focus on features
- **Module boundaries enforced**: Automated verification prevents architectural decay
- **Evolution path**: Can migrate to microservices if business needs change
- **Team scaling support**: Module ownership provides structure for team growth
- **Performance**: Single deployment eliminates network latency between components
- **Cost efficiency**: Minimal infrastructure meets budget constraints

### Negative
- **Shared database coupling**: All modules share database schema (mitigated by module-owned schemas)
- **Single deployment coupling**: All modules deploy together (acceptable for MVP, can evolve later)
- **Learning curve**: Team needs to understand Spring Modulith concepts (minimal compared to alternatives)

### Neutral
- **Technology constraint**: Committed to Spring ecosystem (acceptable given existing expertise)
- **Database technology**: Requires PostgreSQL for geospatial features (planned anyway)

## Compliance

### Architecture Characteristics
- ✅ **Simplicity**: Single deployment model, minimal moving parts
- ✅ **Modifiability**: Event-driven module communication, enforced boundaries
- ✅ **Performance**: Shared database enables efficient geospatial queries
- ✅ **Deployability**: Standard Spring Boot deployment patterns
- ✅ **Testability**: Module isolation supports focused testing

### NFRs
- **Performance**: Supports <200ms search response time through shared database
- **Scalability**: Adequate for MVP scale, can evolve for growth
- **Availability**: Simple failure modes, standard monitoring
- **Security**: Spring Security integration, standard patterns

### Fitness Functions
```java
// Module boundary enforcement
@Test
void shouldRespectModuleBoundaries() {
    ApplicationModules modules = ApplicationModules.of(SpringbootExemplarApplication.class);
    modules.verify();
}

// Performance fitness function
@Test
void spotSearchShouldCompleteUnder200ms() {
    // Test implementation
}
```

### Risk Mitigation
- **PostGIS learning curve**: Mitigated by Spring Data JPA abstraction
- **Shared database**: Mitigated by module-owned schemas and event-driven sync
- **Architectural decay**: Mitigated by automated boundary verification

## Implementation Notes

### Phase 1: Core Module Structure (Week 1)
1. Define `spots` module with CRUD operations
2. Define `search` module with geospatial queries
3. Implement basic REST endpoints
4. Set up module boundary verification tests

### Phase 2: Event-Driven Patterns (Week 2)
1. Define domain events (SpotCreated, SpotUpdated, SpotDeleted)
2. Implement event-driven search index updates
3. Add comprehensive integration tests
4. Set up performance monitoring

### Phase 3: Production Readiness (Week 3-4)
1. Add OpenAPI specification
2. Implement error handling and validation
3. Set up deployment pipeline
4. Add operational monitoring

### Key Implementation Considerations
- Use module-owned database schemas (spots, search)
- Implement events as immutable records
- Use `@ApplicationModuleListener` for cross-module communication
- Keep module APIs minimal and focused
- Use database views for cross-module read access

### Pitfalls to Avoid
- Don't access another module's repository directly
- Don't reference internal classes from other modules  
- Don't create circular module dependencies
- Don't share entities between modules (use events/DTOs)

## Related Decisions

- **Related to**: ADR-002 (PostgreSQL with PostGIS for geospatial data)
- **Related to**: ADR-003 (Module structure and responsibility definition)
- **Depends on**: None (foundational architectural decision)

## References

- [Spring Modulith Documentation](https://docs.spring.io/spring-modulith/reference/)
- [Architecture Tradeoff Analysis](../architecture-tradeoff-analysis/README.md)
- [Business Drivers Analysis](../architecture-tradeoff-analysis/01-business-drivers.md)
- [Domain Isomorphism Analysis](../architecture-tradeoff-analysis/04-domain-isomorphism.md)