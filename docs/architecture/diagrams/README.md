# C4 Architecture Diagrams - Spot Management System

**Architecture Framework**: C4 Model (Context, Container, Component, Code)  
**System**: Spring Boot Modular Monolith with Spring Modulith  
**Last Updated**: 2025-11-09

## Overview

This directory contains comprehensive C4 architecture diagrams for the Spot Management System, documenting the system from high-level context down to implementation details.

## Diagram Hierarchy

### [C4 Level 2: Container Diagram](c4-level2-container.md)
**Scope**: System containers and technology choices  
**Audience**: Technical stakeholders, architects, senior developers

- Shows the Spring Boot application as a modular monolith
- PostgreSQL + PostGIS database for geospatial data
- External systems and deployment context
- Technology stack and container responsibilities

**Key Insights**:
- Single deployable container reduces operational complexity
- Shared database enables efficient geospatial queries
- Clear separation between application and data layers

### [C4 Level 3: Component Diagram](c4-level3-component.md)  
**Scope**: Internal application structure and module interactions  
**Audience**: Development team, technical leads

- Spring Modulith module boundaries (spots, search, api, shared)
- Component interactions and interfaces
- Event-driven communication patterns
- Module responsibility allocation

**Key Insights**:
- Enforced module boundaries prevent architectural decay
- Synchronous calls within modules, events between modules
- Clear separation of concerns across functional areas

### [C4 Level 4: Code Diagram](c4-level4-code.md)
**Scope**: Spots module implementation details  
**Audience**: Developers, code reviewers

- Class structure and relationships
- JPA entity design with PostGIS integration
- Service layer patterns and transaction management
- Domain events and DTO patterns

**Key Insights**:
- Rich domain model with spatial data types
- Event-driven architecture for loose coupling
- Comprehensive validation and error handling

## Architecture Principles

### Spring Modulith Modular Monolith
- **Single Deployment**: Simplified operations with single JAR
- **Module Boundaries**: Enforced at compile time and runtime
- **Event-Driven**: Loose coupling through domain events
- **Shared Database**: Optimal performance for geospatial queries

### Technology Alignment
- **Spring Boot 3.5.7**: Enterprise-grade framework
- **Spring Modulith 1.4.4**: Module boundary enforcement
- **PostgreSQL + PostGIS**: Geospatial database capabilities
- **Java 21**: Modern language features (records, pattern matching)

### Quality Attributes
- **Simplicity**: Single deployment model, minimal infrastructure
- **Performance**: <200ms geospatial queries, <100ms CRUD operations
- **Extensibility**: Module boundaries support future feature addition
- **Maintainability**: Clear module ownership and responsibilities

## Architectural Decision Records

These diagrams implement the decisions documented in:
- [ADR-001: Spring Modulith Architecture](../adr/001-spring-modulith-architecture.md)
- [ADR-002: PostgreSQL PostGIS Database](../adr/002-postgresql-postgis-geospatial.md)
- [ADR-003: Module Structure Design](../adr/003-module-structure-design.md)

## Implementation Guidance

### Module Development
1. **Start with Container diagram** to understand system boundaries
2. **Use Component diagram** to implement module interactions
3. **Follow Code diagram** for detailed class implementation
4. **Validate against ADRs** to ensure architectural compliance

### Testing Strategy
- **Container Level**: Integration tests with Testcontainers
- **Component Level**: Spring Boot test slices (@WebMvcTest, @DataJpaTest)
- **Code Level**: Unit tests with mocking frameworks

### Deployment Considerations
- **Single Container**: Deploy as Spring Boot JAR/WAR
- **Database**: PostgreSQL with PostGIS extension
- **Configuration**: Environment-specific application.yml
- **Monitoring**: Health checks, metrics, and logging

## Future Evolution

### Phase 1: MVP Implementation
- Implement core modules (spots, search, api, shared)
- Basic CRUD operations and geospatial search
- RESTful API with OpenAPI documentation

### Phase 2: Feature Extension
- Add reviews module using established patterns
- Content management for images and media
- Advanced search and filtering capabilities

### Phase 3: Scale Considerations
- Evaluate microservices migration if team grows >5 developers
- Add caching layers for performance optimization
- Consider read replicas for query-heavy workloads

## Diagram Maintenance

- **Update Frequency**: After significant architectural changes
- **Version Control**: Track changes alongside code
- **Validation**: Ensure diagrams match implementation
- **Review Process**: Include in architecture review cycles

---

**Next Steps**: Use these diagrams as implementation blueprints and maintain them as the system evolves.