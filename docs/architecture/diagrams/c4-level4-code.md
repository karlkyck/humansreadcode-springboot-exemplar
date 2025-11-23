# C4 Level 4: Code Diagram - Spot Management System

**Focus**: Spots Module Implementation Details  
**Technology**: Java 21, Spring Boot 3.5.7, Spring Data JPA  
**Last Updated**: 2025-11-09

## Code View - Spots Module

This diagram shows the implementation details within the Spots module, including classes, interfaces, and their relationships.

```mermaid
classDiagram
    %% External Dependencies
    class ApplicationEventPublisher {
        <<Spring Framework>>
        +publishEvent(Object event)
    }
    
    class JpaRepository {
        <<Spring Data JPA>>
        +save(T entity) T
        +findById(ID id) Optional~T~
        +delete(T entity)
    }
    
    %% API Layer (from API Module)
    class SpotController {
        <<@RestController>>
        -SpotService spotService
        +createSpot(CreateSpotRequest) ResponseEntity~SpotApiResponse~
        +getSpot(Long) ResponseEntity~SpotApiResponse~
        +updateSpot(Long, CreateSpotRequest) ResponseEntity~SpotApiResponse~
        +deleteSpot(Long) ResponseEntity~Void~
        -toServiceRequest(CreateSpotRequest) SpotServiceRequest
        -toApiResponse(SpotServiceResponse) SpotApiResponse
    }
    
    %% Public Service Interface
    class SpotService {
        <<@Service Interface>>
        +createSpot(SpotServiceRequest) SpotServiceResponse
        +findSpot(Long) Optional~SpotServiceResponse~
        +updateSpot(Long, SpotServiceRequest) SpotServiceResponse
        +deleteSpot(Long)
    }
    
    %% Service Implementation (Internal)
    class SpotServiceImpl {
        <<@Service>>
        -SpotRepository spotRepository
        -ApplicationEventPublisher eventPublisher
        -SpotMapper spotMapper
        +createSpot(SpotServiceRequest) SpotServiceResponse
        +findSpot(Long) Optional~SpotServiceResponse~
        +updateSpot(Long, SpotServiceRequest) SpotServiceResponse
        +deleteSpot(Long)
        -publishSpotEvent(Spot, EventType)
    }
    
    %% Repository Layer
    class SpotRepository {
        <<@Repository>>
        +findByLocation(Point, Double) List~Spot~
        +findByNameContainingIgnoreCase(String) List~Spot~
        +existsByLocation(Point) Boolean
    }
    
    %% Domain Entity
    class Spot {
        <<@Entity>>
        -Long id
        -String name
        -String description
        -String shortDescription
        -Point location
        -LocalDateTime createdAt
        -LocalDateTime updatedAt
        +getId() Long
        +getName() String
        +getLocation() Point
        +setName(String)
        +setLocation(Point)
        -prePersist()
        -preUpdate()
    }
    
%% API Module DTOs (Controller Layer)
    class CreateSpotRequest {
        <<API DTO Record>>
        +String name
        +String description
        +String shortDescription
        +Double latitude
        +Double longitude
        +validate()
    }

    class SpotApiResponse {
        <<API DTO Record>>
        +Long id
        +String name
        +String description
        +String shortDescription
        +Double latitude
        +Double longitude
        +LocalDateTime createdAt
    }

    %% Spots Module DTOs (Service Layer)
    class SpotServiceRequest {
        <<Service DTO Record>>
        +String name
        +String description
        +String shortDescription
        +Point location
        +static from(CreateSpotRequest) SpotServiceRequest
    }

    class SpotServiceResponse {
        <<Service DTO Record>>
        +Long id
        +String name
        +String description
        +String shortDescription
        +Point location
        +LocalDateTime createdAt
        +static from(Spot) SpotServiceResponse
        +SpotApiResponse toApiResponse()
    }
    
    %% Internal Components
    class SpotMapper {
        <<@Component Internal>>
        +toEntity(SpotServiceRequest) Spot
        +toServiceResponse(Spot) SpotServiceResponse
        +updateEntity(Spot, SpotServiceRequest) Spot
        -createPoint(Double, Double) Point
    }

    class SpotValidator {
        <<@Component Internal>>
        +validateSpotRequest(SpotServiceRequest)
        +validateCoordinates(Point)
        -isValidLatitude(Double) Boolean
        -isValidLongitude(Double) Boolean
    }
    
    %% Domain Events
    class SpotCreated
    SpotCreated : <<Event>>
    SpotCreated : +Long spotId
    SpotCreated : +String name
    SpotCreated : +Point location
    SpotCreated : +LocalDateTime timestamp

    class SpotUpdated
    SpotUpdated : <<Event>>
    SpotUpdated : +Long spotId
    SpotUpdated : +String name
    SpotUpdated : +Point location
    SpotUpdated : +String changeType
    SpotUpdated : +LocalDateTime timestamp

    class SpotDeleted
    SpotDeleted : <<Event>>
    SpotDeleted : +Long spotId
    SpotDeleted : +LocalDateTime timestamp
    
    %% Relationships
    SpotController --> SpotService : uses
    SpotController --> CreateSpotRequest : uses
    SpotController --> SpotApiResponse : creates
    SpotServiceImpl ..|> SpotService : implements
    SpotServiceImpl --> SpotRepository : uses
    SpotServiceImpl --> ApplicationEventPublisher : uses
    SpotServiceImpl --> SpotMapper : uses
    SpotServiceImpl --> SpotValidator : uses
    SpotServiceImpl --> SpotServiceRequest : uses
    SpotServiceImpl --> SpotServiceResponse : creates
    SpotRepository --|> JpaRepository : extends
    SpotRepository --> Spot : manages
    SpotMapper --> Spot : creates
    SpotMapper --> SpotServiceResponse : creates
    SpotServiceImpl --> SpotCreated : publishes
    SpotServiceImpl --> SpotUpdated : publishes
    SpotServiceImpl --> SpotDeleted : publishes
    
    %% Styling
    classDef publicApi fill:#e1f5fe
    classDef internal fill:#fff3e0
    classDef entity fill:#e8f5e8
    classDef dto fill:#fce4ec
    classDef event fill:#f3e5f5
    
    class SpotController publicApi
    class SpotService publicApi
    class SpotServiceImpl internal
    class SpotMapper internal
    class SpotValidator internal
    class Spot entity
    class SpotRepository entity
    class CreateSpotRequest dto
    class SpotApiResponse dto
    class SpotServiceRequest dto
    class SpotServiceResponse dto
    class SpotCreated event
    class SpotUpdated event
    class SpotDeleted event
```

## Implementation Details

### Core Entity - Spot
```java
@Entity
@Table(name = "spots", schema = "spots")
public class Spot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    @NotBlank(message = "Name is required")
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "short_description")
    @Size(max = 500, message = "Short description must be under 500 characters")
    private String shortDescription;
    
    @Column(columnDefinition = "geometry(Point,4326)", nullable = false)
    private Point location;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

### Service Implementation
```java
@Service
@Transactional
public class SpotServiceImpl implements SpotService {
    
    private final SpotRepository spotRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final SpotMapper spotMapper;
    private final SpotValidator spotValidator;
    
    @Override
    public SpotResponse createSpot(SpotRequest request) {
        log.debug("Creating spot with name: {}", request.name());
        
        // Validate request
        spotValidator.validateSpotRequest(request);
        
        // Map to entity
        Spot spot = spotMapper.toEntity(request);
        
        // Save to database
        Spot savedSpot = spotRepository.save(spot);
        
        // Publish domain event
        eventPublisher.publishEvent(new SpotCreated(
            savedSpot.getId(),
            savedSpot.getName(),
            savedSpot.getLocation(),
            LocalDateTime.now()
        ));
        
        log.info("Spot created with ID: {}", savedSpot.getId());
        return spotMapper.toResponse(savedSpot);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SpotResponse> findSpot(Long id) {
        return spotRepository.findById(id)
                .map(spotMapper::toResponse);
    }
}
```

### Repository with Spatial Queries
```java
@Repository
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
    
    @Query("SELECT s FROM Spot s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Spot> findByNameContainingIgnoreCase(@Param("name") String name);
    
    @Query(value = """
        SELECT EXISTS(
            SELECT 1 FROM Spot s 
            WHERE ST_Equals(s.location, ST_Point(:longitude, :latitude))
        )
        """)
    Boolean existsByLocation(
        @Param("latitude") double latitude,
        @Param("longitude") double longitude);
}
```

### Domain Events
```java
// Immutable event records
public record SpotCreated(
    Long spotId,
    String name,
    Point location,
    LocalDateTime timestamp
) {}

public record SpotUpdated(
    Long spotId,
    String name,
    Point location,
    String changeType,
    LocalDateTime timestamp
) {}

public record SpotDeleted(
    Long spotId,
    String name,
    LocalDateTime timestamp
) {}
```

## Key Design Patterns

### 1. **Repository Pattern**
- Abstract data access through Spring Data JPA
- Custom spatial queries with @Query annotations
- Type-safe query methods with method naming conventions

### 2. **Service Layer Pattern**  
- Business logic encapsulation in service implementations
- Transaction management with @Transactional
- Event publishing for loose coupling

### 3. **Domain Events Pattern**
- Immutable events using Java records
- Asynchronous event handling for side effects
- Event-driven communication between modules

### 4. **DTO Pattern**
- Request/Response DTOs for API boundary
- Mapping between DTOs and entities
- Validation at DTO level

## Testing Strategy

### Unit Tests
```java
@ExtendWith(MockitoExtension.class)
class SpotServiceImplTest {
    @Mock SpotRepository spotRepository;
    @Mock ApplicationEventPublisher eventPublisher;
    @InjectMocks SpotServiceImpl spotService;
    
    @Test
    void shouldCreateSpotSuccessfully() {
        // Test implementation
    }
}
```

### Integration Tests  
```java
@SpringBootTest
@Testcontainers
class SpotRepositoryIntegrationTest {
    @Container
    static PostgreSQLContainer<?> postgres = 
        new PostgreSQLContainer<>("postgis/postgis:15-3.3");
    
    @Test
    void shouldFindSpotsWithinRadius() {
        // Test spatial queries with real PostGIS
    }
}
```