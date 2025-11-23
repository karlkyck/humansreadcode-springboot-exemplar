# C4 Level 2: Container Diagram - Spot Management System

**Architecture**: Spring Modulith Modular Monolith  
**Database**: PostgreSQL with PostGIS  
**Last Updated**: 2025-11-09

## Container View

This diagram shows the high-level technology choices and how responsibilities are distributed across containers, including the modular monolith structure and external systems.

```mermaid
C4Container
    title Container Diagram - Spot Management System
    
    Person(user, "API Consumer", "Mobile app, web client, or third-party system")
    Person(admin, "System Administrator", "Manages system configuration and monitoring")
    
    System_Boundary(spot_system, "Spot Management System") {
        Container(web_app, "Spot Management API", "Spring Boot 3.5.7 + Spring Modulith 1.4.4", "Provides RESTful API for spot management and geospatial search. Modular monolith with enforced boundaries.")
        Container(database, "Geospatial Database", "PostgreSQL 15 + PostGIS 3.3", "Stores spot data with spatial indexing for efficient geographic queries")
    }
    
    System_Ext(monitoring, "Monitoring System", "Application and infrastructure monitoring")
    System_Ext(deployment, "Deployment Platform", "Cloud platform for application hosting")
    
    Rel(user, web_app, "Uses", "HTTPS/REST API")
    Rel(admin, web_app, "Monitors", "Health endpoints")
    Rel(web_app, database, "Reads from and writes to", "JDBC/JPA + PostGIS")
    Rel(web_app, monitoring, "Sends metrics to", "Micrometer/Prometheus")
    Rel(deployment, web_app, "Hosts", "Container runtime")
    
    UpdateElementStyle(user, $fontColor="#FFFFFF", $bgColor="#1f2937")
    UpdateElementStyle(admin, $fontColor="#FFFFFF", $bgColor="#1f2937")
    UpdateElementStyle(web_app, $fontColor="#FFFFFF", $bgColor="#10b981")
    UpdateElementStyle(database, $fontColor="#FFFFFF", $bgColor="#3b82f6")
```

## Container Responsibilities

### Spot Management API (Spring Boot + Spring Modulith)
- **Technology**: Java 21, Spring Boot 3.5.7, Spring Modulith 1.4.4
- **Responsibilities**:
  - RESTful API endpoints for spot CRUD operations
  - Geospatial search functionality with radius queries
  - OpenAPI specification generation
  - Input validation and error handling
  - Event-driven inter-module communication
  - Security and authentication
- **Module Structure**: 4 core modules (spots, search, api, shared)
- **Deployment**: Single JAR file, stateless design

### Geospatial Database (PostgreSQL + PostGIS)
- **Technology**: PostgreSQL 15 with PostGIS 3.3 extension
- **Responsibilities**:
  - Persistent storage for spot data
  - Spatial indexing for efficient geographic queries
  - ACID transactions for data consistency
  - Geographic calculations (distance, radius searches)
- **Schema Structure**: Module-owned schemas (spots, search)
- **Performance**: GiST spatial indexing for sub-200ms queries

## Key Architectural Decisions

1. **Single Container Deployment**: Modular monolith reduces operational complexity while maintaining module boundaries
2. **Shared Database**: Enables efficient geospatial queries without network overhead
3. **Event-Driven Modules**: Internal events provide loose coupling for future extensibility
4. **PostgreSQL + PostGIS**: Industry-standard geospatial database with Spring Boot integration

## Non-Functional Characteristics

- **Performance**: <200ms for geospatial queries, <100ms for CRUD operations
- **Scalability**: Supports 1,000+ concurrent users, 10,000+ spots
- **Availability**: 99% uptime target with health check endpoints
- **Cost**: <$100/month infrastructure costs
- **Security**: HTTPS, input validation, OWASP compliance

## Future Evolution

- **Horizontal Scaling**: Load balancer + multiple application instances
- **Read Replicas**: PostgreSQL read replicas for query-heavy workloads
- **Microservices Migration**: Module boundaries support future service extraction
- **Caching Layer**: Redis/Hazelcast for frequently accessed data