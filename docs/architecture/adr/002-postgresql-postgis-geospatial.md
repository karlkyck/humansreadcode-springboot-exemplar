# ADR-002: Use PostgreSQL with PostGIS for Geospatial Data

**Status**: Accepted  
**Date**: 2025-11-09  
**Deciders**: Architecture Team, Development Team  
**Technical Story**: Spot Application Geospatial Data Storage

## Context

The Spot application requires storage and querying of geospatial data with the following requirements:

**Core Geospatial Requirements**:
- Store location coordinates (latitude, longitude) for each spot
- Perform radius-based searches ("find spots within 10km of my location")
- Calculate distances between points accurately
- Support up to 10,000+ spots with efficient queries
- Response time <200ms for geospatial searches

**Performance Requirements**:
- Concurrent search requests (100+ simultaneous users)
- Database queries complete under 50ms (p95)
- Index-optimized queries for geographic data
- Efficient spatial indexing

**Technical Context**:
- Spring Boot 3.5.7 with Spring Data JPA
- Spring Modulith modular monolith architecture
- Shared database approach (module-owned schemas)
- Single database deployment for simplicity

**Constraint Analysis**:
- Budget: Minimal database costs (<$50/month)
- Team expertise: Limited geospatial database experience
- Operational simplicity: Prefer well-known, mature solutions
- Integration: Must work seamlessly with Spring Data JPA

## Decision

We will use **PostgreSQL with PostGIS extension** as our database solution for geospatial data storage and querying.

**Database Configuration**:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/spots_db
    username: ${DB_USERNAME:spots_user}
    password: ${DB_PASSWORD:spots_password}
  jpa:
    database-platform: org.hibernate.spatial.dialect.postgis.PostgisPG95Dialect
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.spatial.dialect.postgis.PostgisPG95Dialect
```

**Spatial Data Model**:
```sql
-- Module-owned schema structure
CREATE EXTENSION IF NOT EXISTS postgis;

CREATE SCHEMA spots;
CREATE SCHEMA search;

-- Spots table with PostGIS geometry
CREATE TABLE spots.spots (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    short_description VARCHAR(500),
    location GEOMETRY(POINT, 4326) NOT NULL,  -- WGS84 coordinate system
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT valid_coordinates CHECK (
        ST_X(location) BETWEEN -180 AND 180 AND 
        ST_Y(location) BETWEEN -90 AND 90
    )
);

-- Spatial indexing for performance
CREATE INDEX idx_spots_location_gist ON spots.spots USING GIST (location);
```

## Rationale

### Business Value Alignment
- **Performance**: PostGIS provides industry-leading geospatial query performance
- **Cost efficiency**: PostgreSQL is open-source with excellent cloud provider support
- **Simplicity**: Single database deployment aligns with modular monolith architecture
- **Reliability**: Mature, battle-tested solution with extensive documentation

### Technical Excellence
- **Spring Integration**: Hibernate Spatial provides seamless JPA integration
- **Query Performance**: GiST indexing optimizes radius-based searches
- **Data Accuracy**: Native geospatial calculations (haversine distance, etc.)
- **Scalability**: Handles 10k+ spots with sub-200ms query times

### Geospatial Capabilities
- **Spatial Types**: Native GEOMETRY and GEOGRAPHY types
- **Functions**: Rich set of spatial functions (ST_Distance, ST_DWithin, etc.)
- **Indexing**: Advanced spatial indexing (GiST, SP-GiST)
- **Standards Compliance**: OGC (Open Geospatial Consortium) compliant

### Operational Benefits
- **Mature Ecosystem**: Extensive tooling, monitoring, backup solutions
- **Cloud Support**: Available on all major cloud providers (AWS RDS, Azure, GCP)
- **Team Learning**: PostgreSQL skills transferable beyond geospatial use cases

## Alternatives Considered

### Alternative 1: MySQL with Spatial Extensions
**Description**: MySQL 8.0+ with spatial data types and functions  
**Pros**: 
- Team may have existing MySQL experience
- Good cloud provider support
- Spatial data types available
**Cons**: 
- Less mature spatial capabilities than PostGIS
- Limited spatial function library
- Weaker spatial indexing performance
- Less accurate distance calculations
- Hibernate Spatial support not as robust
**Why Not Chosen**: PostGIS significantly superior for geospatial operations. Performance benchmarks show 2-3x better query times for radius searches.

### Alternative 2: MongoDB with Geospatial Queries
**Description**: MongoDB with 2dsphere indexes for geospatial data  
**Pros**: 
- Excellent geospatial query performance
- Flexible document structure for spots
- Good horizontal scaling capabilities
**Cons**: 
- Requires switching from relational to document model
- No Spring Data JPA (would need Spring Data MongoDB)
- Team lacks NoSQL experience
- Adds learning curve complexity
- Less mature transaction support
**Why Not Chosen**: Switching data paradigms adds unnecessary complexity for MVP. Spring Data JPA expertise more valuable for team.

### Alternative 3: Elasticsearch with Geo Queries
**Description**: Elasticsearch for both search and geospatial queries  
**Pros**: 
- Excellent full-text search capabilities
- Good geospatial query performance
- Could handle future advanced search features
**Cons**: 
- Over-engineering for current requirements
- Additional infrastructure complexity
- No ACID transactions
- Would need separate transactional database
- Higher operational overhead
**Why Not Chosen**: Adds significant complexity without clear benefit for MVP. Could be added later for advanced search features.

### Alternative 4: Specialized Geospatial Database (e.g., CartoDB, PostGIS Cloud)
**Description**: Purpose-built geospatial database services  
**Pros**: 
- Optimized specifically for geospatial use cases
- Advanced geospatial analytics capabilities
- Managed service options
**Cons**: 
- Higher costs (typically >$100/month)
- Vendor lock-in concerns
- Over-engineered for simple radius searches
- Additional service to manage and monitor
**Why Not Chosen**: Cost exceeds budget constraints. Simple radius searches don't require specialized services.

### Alternative 5: SQLite with SpatiaLite
**Description**: Embedded SQLite database with spatial extension  
**Pros**: 
- Extremely simple deployment
- No separate database server needed
- Good for development and testing
**Cons**: 
- Not suitable for concurrent production use
- Limited scalability
- No built-in replication or backup
- Single file database limitations
**Why Not Chosen**: Not suitable for production multi-user application. No scaling path.

## Consequences

### Positive
- **Excellent geospatial performance**: Sub-200ms radius searches with proper indexing
- **Rich spatial functions**: Native distance calculations, area computations, spatial relationships
- **Seamless Spring integration**: Hibernate Spatial provides transparent JPA mapping
- **Cost-effective**: Open-source database with reasonable cloud hosting costs
- **Future-proof**: Can handle advanced geospatial features (polygons, complex spatial queries)
- **Operational simplicity**: Single database aligns with modular monolith architecture
- **ACID compliance**: Full transactional support for data consistency

### Negative
- **Learning curve**: Team needs to learn PostGIS spatial functions and concepts
- **Migration complexity**: Future migration away from PostgreSQL requires spatial data conversion
- **Storage overhead**: Spatial indexes require additional disk space

### Neutral
- **Technology commitment**: PostgreSQL ecosystem choice (acceptable given benefits)
- **Cloud dependency**: Requires PostgreSQL-compatible hosting (widely available)

## Compliance

### Architecture Characteristics
- ✅ **Performance**: PostGIS provides industry-leading geospatial query performance
- ✅ **Simplicity**: Single database deployment, no additional services
- ✅ **Cost**: Open-source, fits within budget constraints
- ✅ **Modifiability**: Schema evolution supported through Flyway migrations

### NFRs Addressed
- **Search Performance**: <200ms radius searches with GiST indexing
- **Query Performance**: <50ms database queries with spatial optimization
- **Scalability**: Handles 10k+ spots efficiently
- **Data Accuracy**: Native spatial calculations ensure accuracy
- **Concurrent Users**: PostgreSQL handles 100+ concurrent connections

### Integration Requirements
- **Spring Data JPA**: Hibernate Spatial provides seamless integration
- **Module Architecture**: Schema-per-module pattern supported
- **Event-Driven**: Triggers and notifications available for module coordination

## Implementation Notes

### Database Setup
```sql
-- Enable PostGIS extension
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS postgis_topology;

-- Verify installation
SELECT PostGIS_Version();
```

### Spring Data JPA Integration
```java
// Entity with spatial data
@Entity
@Table(name = "spots", schema = "spots")
public class Spot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String description;
    
    @Column(columnDefinition = "geometry(Point,4326)")
    private Point location;
    
    // Standard getters/setters
}

// Repository with spatial queries
public interface SpotRepository extends JpaRepository<Spot, Long> {
    
    @Query(value = """
        SELECT s FROM Spot s 
        WHERE ST_DWithin(s.location, ST_Point(:longitude, :latitude), :radiusMeters)
        ORDER BY ST_Distance(s.location, ST_Point(:longitude, :latitude))
        """)
    List<Spot> findSpotsWithinRadius(
        @Param("latitude") double latitude,
        @Param("longitude") double longitude, 
        @Param("radiusMeters") double radiusMeters);
}
```

### Performance Optimization
```sql
-- Essential indexes for geospatial queries
CREATE INDEX idx_spots_location_gist ON spots.spots USING GIST (location);

-- Additional performance indexes
CREATE INDEX idx_spots_created_at ON spots.spots (created_at);
CREATE INDEX idx_spots_name ON spots.spots (name);

-- Analyze performance
ANALYZE spots.spots;
```

### Migration Strategy
```sql
-- V001__create_spots_table.sql
CREATE EXTENSION IF NOT EXISTS postgis;

CREATE SCHEMA spots;

CREATE TABLE spots.spots (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    short_description VARCHAR(500),
    latitude DECIMAL(10, 8) NOT NULL,  -- Temporary columns
    longitude DECIMAL(11, 8) NOT NULL, -- for migration
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- V002__add_spatial_columns.sql  
ALTER TABLE spots.spots 
ADD COLUMN location GEOMETRY(POINT, 4326);

-- Populate from lat/lng
UPDATE spots.spots 
SET location = ST_Point(longitude, latitude);

-- Add constraints and indexes
ALTER TABLE spots.spots 
ALTER COLUMN location SET NOT NULL;

CREATE INDEX idx_spots_location_gist 
ON spots.spots USING GIST (location);

-- V003__remove_legacy_columns.sql
ALTER TABLE spots.spots 
DROP COLUMN latitude,
DROP COLUMN longitude;
```

### Testing Strategy
```java
// Integration test with Testcontainers
@SpringBootTest
@Testcontainers
class SpotRepositoryIntegrationTest {
    
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgis/postgis:15-3.3")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");
    
    @Test
    void shouldFindSpotsWithinRadius() {
        // Test spatial queries with real PostGIS
    }
}
```

### Error Handling
```java
@Service
public class GeoSearchService {
    
    public List<SpotSearchResult> findSpotsWithinRadius(
            double latitude, double longitude, double radiusKm) {
        
        // Validate coordinates
        if (latitude < -90 || latitude > 90) {
            throw new InvalidCoordinateException("Invalid latitude: " + latitude);
        }
        if (longitude < -180 || longitude > 180) {
            throw new InvalidCoordinateException("Invalid longitude: " + longitude);
        }
        
        // Convert km to meters for PostGIS
        double radiusMeters = radiusKm * 1000;
        
        try {
            return spotRepository.findSpotsWithinRadius(latitude, longitude, radiusMeters)
                    .stream()
                    .map(this::toSearchResult)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Geospatial query failed for lat={}, lng={}, radius={}km", 
                     latitude, longitude, radiusKm, e);
            throw new GeospatialQueryException("Search temporarily unavailable", e);
        }
    }
}
```

## Related Decisions

- **Depends on**: ADR-001 (Spring Modulith Architecture) - shared database approach
- **Related to**: ADR-003 (Module Structure) - database schema organization
- **Influences**: Future decisions about caching, read replicas, data archiving

## References

- [PostGIS Documentation](https://postgis.net/documentation/)
- [Hibernate Spatial Documentation](https://docs.jboss.org/hibernate/orm/6.2/userguide/html_single/Hibernate_User_Guide.html#spatial)
- [Spring Data JPA Spatial Support](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#spatial)
- [Performance Analysis](../architecture-tradeoff-analysis/07-nfrs-fitness-functions.md)