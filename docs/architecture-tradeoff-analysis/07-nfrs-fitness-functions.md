# NFRs, Fitness Functions, and Enforcement

## Non-Functional Requirements

### Performance NFRs

| Requirement | Target | Measurement | Priority |
|-------------|--------|-------------|----------|
| Spot Search by Radius (p95) | < 200ms | APM monitoring, performance tests | High |
| Spot CRUD Operations (p95) | < 100ms | Application metrics | High |
| API Response Time (p99) | < 500ms | Load testing | Medium |
| Database Query Time (p95) | < 50ms | Database monitoring | High |
| Concurrent Users | 1,000+ | Load testing | Medium |
| Search Results per Request | 100 spots max | API limiting | Medium |

### Scalability NFRs

| Requirement | Target | Measurement | Priority |
|-------------|--------|-------------|----------|
| Total Spots in Database | 10,000+ | Database metrics | High |
| Concurrent Search Requests | 100+ | Performance testing | Medium |
| Search Radius Limit | 50km max | API validation | Medium |
| Database Growth | 100MB/month | Storage monitoring | Low |
| Memory Usage | < 1GB heap | JVM monitoring | Medium |

### Availability NFRs

| Requirement | Target | Measurement | Priority |
|-------------|--------|-------------|----------|
| Uptime SLA | 95% (36h downtime/month) | Uptime monitoring | Medium |
| Mean Time to Recovery (MTTR) | < 30 minutes | Incident metrics | Medium |
| Deployment Downtime | < 5 minutes | Deployment monitoring | Medium |
| Health Check Response | < 1 second | Health endpoint | High |

### Reliability NFRs

| Requirement | Target | Measurement | Priority |
|-------------|--------|-------------|----------|
| Data Consistency | 100% ACID compliance | Database transactions | High |
| Search Accuracy | <1m distance error | Geospatial validation | High |
| Error Rate | < 1% of requests | Error monitoring | Medium |
| Data Loss Tolerance | Zero tolerance | Backup validation | High |

### Security NFRs

| Requirement | Target | Measurement | Priority |
|-------------|--------|-------------|----------|
| Input Validation | 100% of endpoints | Security scanning | High |
| SQL Injection Protection | Zero vulnerabilities | Static analysis | High |
| HTTPS Enforcement | All production traffic | Certificate monitoring | High |
| Location Data Privacy | GDPR compliant | Compliance audit | Medium |
| API Rate Limiting | 1000 requests/hour/IP | Rate limiter metrics | Low |

### Maintainability NFRs

| Requirement | Target | Measurement | Priority |
|-------------|--------|-------------|----------|
| Test Coverage | > 80% | Coverage reports | High |
| Module Boundary Compliance | 100% | Spring Modulith verification | High |
| Code Complexity | Cyclomatic complexity < 10 | Static analysis | Medium |
| Documentation Currency | < 1 week lag | Documentation reviews | Medium |
| Build Time | < 2 minutes | CI metrics | Medium |

## Fitness Functions

### Performance Fitness Functions

#### 1. Geospatial Search Performance
```java
@Test
@DisplayName("Spot search within radius should complete under 200ms")
void spotSearchShouldMeetPerformanceTarget() {
    // Given
    double latitude = 37.7749;  // San Francisco
    double longitude = -122.4194;
    double radiusKm = 10.0;
    
    // Create test data (100 spots within radius, 100 outside)
    createTestSpotsAroundLocation(latitude, longitude, radiusKm);
    
    // When & Then
    StopWatch stopWatch = new StopWatch();
    stopWatch.start();
    
    List<SpotSearchResult> results = searchService.findSpotsWithinRadius(
        latitude, longitude, radiusKm);
    
    stopWatch.stop();
    
    assertThat(stopWatch.getTotalTimeMillis())
        .as("Search should complete within 200ms")
        .isLessThan(200);
    assertThat(results).hasSizeLessThanOrEqualTo(100);
}
```

#### 2. Database Query Performance
```java
@Test
@DisplayName("Database queries should complete under 50ms")
void databaseQueriesShouldMeetPerformanceTarget() {
    Statistics stats = entityManagerFactory.unwrap(SessionFactory.class)
        .getStatistics();
    stats.setStatisticsEnabled(true);
    stats.clear();
    
    // Execute typical operations
    spotService.createSpot(validSpotRequest());
    spotService.findSpotById(1L);
    searchService.findSpotsWithinRadius(37.7749, -122.4194, 5.0);
    
    // Verify no queries exceeded threshold
    long maxQueryTime = stats.getQueryExecutionMaxTime();
    assertThat(maxQueryTime)
        .as("No database query should exceed 50ms")
        .isLessThan(50);
}
```

### Architecture Fitness Functions

#### 3. Module Boundary Verification
```java
@Test
@DisplayName("Spring Modulith module boundaries should be respected")
void shouldRespectModuleBoundaries() {
    ApplicationModules modules = ApplicationModules.of(SpringbootExemplarApplication.class);
    
    // Verify module structure
    modules.verify();
    
    // Generate documentation
    new Documenter(modules)
        .writeDocumentation()
        .writeIndividualModulesAsPlantUml();
}
```

#### 4. Cross-Module Dependency Check
```java
@Test
@DisplayName("Modules should not directly access each other's repositories")
void modulesShouldNotAccessOtherRepositories() {
    ApplicationModules modules = ApplicationModules.of(SpringbootExemplarApplication.class);
    
    modules.forEach(module -> {
        // Verify no direct repository access across modules
        assertThat(module.getBootstrapDependencies())
            .as("Module %s should not depend on other module repositories", module.getName())
            .noneMatch(dep -> dep.getName().contains("Repository") 
                && !dep.getName().startsWith(module.getName()));
    });
}
```

### Security Fitness Functions

#### 5. Input Validation Coverage
```java
@Test
@DisplayName("All REST endpoints should have input validation")
void allEndpointsShouldHaveInputValidation() {
    // Use reflection to check all @RestController methods
    ApplicationContext context = applicationContext;
    Map<String, Object> controllers = context.getBeansWithAnnotation(RestController.class);
    
    controllers.values().forEach(controller -> {
        Method[] methods = controller.getClass().getDeclaredMethods();
        Arrays.stream(methods)
            .filter(method -> method.isAnnotationPresent(PostMapping.class) 
                || method.isAnnotationPresent(PutMapping.class))
            .forEach(method -> {
                // Check that parameters have @Valid annotation
                Parameter[] parameters = method.getParameters();
                boolean hasValidation = Arrays.stream(parameters)
                    .anyMatch(param -> param.isAnnotationPresent(Valid.class));
                
                assertThat(hasValidation)
                    .as("Method %s.%s should have @Valid parameter", 
                        controller.getClass().getSimpleName(), method.getName())
                    .isTrue();
            });
    });
}
```

#### 6. SQL Injection Protection
```java
@Test
@DisplayName("Repository methods should use parameterized queries")
void repositoriesShouldUseParameterizedQueries() {
    // Verify all @Query annotations use parameters, not string concatenation
    ApplicationContext context = applicationContext;
    Map<String, JpaRepository> repositories = context.getBeansOfType(JpaRepository.class);
    
    repositories.values().forEach(repository -> {
        Method[] methods = repository.getClass().getDeclaredMethods();
        Arrays.stream(methods)
            .filter(method -> method.isAnnotationPresent(Query.class))
            .forEach(method -> {
                Query query = method.getAnnotation(Query.class);
                String queryString = query.value();
                
                // Verify no string concatenation patterns
                assertThat(queryString)
                    .as("Query in %s.%s should use parameters", 
                        repository.getClass().getSimpleName(), method.getName())
                    .doesNotContain("+ ")
                    .doesNotContain("'\" +");
            });
    });
}
```

### Data Quality Fitness Functions

#### 7. Geospatial Data Validation
```java
@Test
@DisplayName("All spots should have valid coordinates")
void allSpotsShouldHaveValidCoordinates() {
    List<Spot> allSpots = spotRepository.findAll();
    
    allSpots.forEach(spot -> {
        assertThat(spot.getLatitude())
            .as("Latitude for spot %s should be valid", spot.getName())
            .isBetween(-90.0, 90.0);
            
        assertThat(spot.getLongitude())
            .as("Longitude for spot %s should be valid", spot.getName())
            .isBetween(-180.0, 180.0);
    });
}
```

#### 8. Search Result Accuracy
```java
@Test
@DisplayName("Search results should be within specified radius")
void searchResultsShouldBeWithinRadius() {
    // Given
    double centerLat = 37.7749;
    double centerLng = -122.4194;
    double radiusKm = 5.0;
    
    // Create test spots at known distances
    createSpotAtDistance(centerLat, centerLng, 3.0); // Within radius
    createSpotAtDistance(centerLat, centerLng, 7.0); // Outside radius
    
    // When
    List<SpotSearchResult> results = searchService.findSpotsWithinRadius(
        centerLat, centerLng, radiusKm);
    
    // Then
    results.forEach(result -> {
        double distance = calculateDistance(centerLat, centerLng, 
            result.getLatitude(), result.getLongitude());
        assertThat(distance)
            .as("Result should be within %s km radius", radiusKm)
            .isLessThanOrEqualTo(radiusKm + 0.1); // Allow 100m tolerance
    });
}
```

## Enforcement Functions

### Build-Time Enforcement

#### Gradle Build Configuration
```gradle
// build.gradle enforcement rules
tasks.named('test') {
    // Fail build if fitness functions fail
    failFast = true
    
    // Require minimum test coverage
    finalizedBy jacocoTestCoverageVerification
}

jacocoTestCoverageVerification {
    violationRules {
        rule {
            limit {
                minimum = 0.80 // 80% coverage required
            }
        }
        rule {
            element = 'CLASS'
            includes = ['*Service*', '*Controller*']
            limit {
                counter = 'LINE'
                minimum = 0.90 // 90% for service and controller classes
            }
        }
    }
}

// Module verification task
tasks.register('verifyArchitecture', Test) {
    description = 'Verify architectural constraints'
    include '**/ArchitectureFitnessTests.class'
    mustRunAfter test
}

check {
    dependsOn verifyArchitecture
}
```

#### Performance Testing Integration
```gradle
// Performance testing task
tasks.register('performanceTest', Test) {
    description = 'Run performance fitness functions'
    include '**/PerformanceFitnessTests.class'
    
    // Only run on CI or when explicitly requested
    onlyIf {
        System.getenv('CI') || project.hasProperty('runPerformanceTests')
    }
}
```

### Runtime Enforcement

#### Spring Boot Configuration
```yaml
# application.yaml - Production enforcement
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      connection-timeout: 5000
      validation-timeout: 3000
  
  jpa:
    properties:
      hibernate:
        # Enforce query timeout
        javax.persistence.query.timeout: 5000
        # Enable query logging in dev
        show_sql: ${SHOW_SQL:false}

# Rate limiting configuration
server:
  tomcat:
    threads:
      max: 200
      min-spare: 10

management:
  endpoints:
    web:
      exposure:
        include: health,metrics,info
  endpoint:
    health:
      probes:
        enabled: true
  metrics:
    export:
      prometheus:
        enabled: true
```

#### API Rate Limiting
```java
@Component
public class RateLimitingFilter implements Filter {
    
    private final Map<String, AtomicInteger> requestCounts = new ConcurrentHashMap<>();
    private final Map<String, Long> lastRequestTime = new ConcurrentHashMap<>();
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                        FilterChain chain) throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String clientIp = getClientIp(httpRequest);
        
        // Enforce rate limit: 1000 requests per hour per IP
        if (isRateLimitExceeded(clientIp)) {
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            httpResponse.setStatus(429); // Too Many Requests
            httpResponse.getWriter().write("Rate limit exceeded");
            return;
        }
        
        chain.doFilter(request, response);
    }
    
    private boolean isRateLimitExceeded(String clientIp) {
        long now = System.currentTimeMillis();
        long lastRequest = lastRequestTime.getOrDefault(clientIp, 0L);
        
        // Reset counter if more than 1 hour passed
        if (now - lastRequest > 3600000) { // 1 hour
            requestCounts.put(clientIp, new AtomicInteger(0));
        }
        
        lastRequestTime.put(clientIp, now);
        return requestCounts.computeIfAbsent(clientIp, k -> new AtomicInteger(0))
                           .incrementAndGet() > 1000;
    }
}
```

### Database Enforcement

#### Flyway Migration Constraints
```sql
-- V001__create_spots_table.sql
-- Enforce data quality at database level

CREATE TABLE spots.spots (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    short_description VARCHAR(500),
    latitude DECIMAL(10, 8) NOT NULL 
        CHECK (latitude >= -90 AND latitude <= 90),
    longitude DECIMAL(11, 8) NOT NULL 
        CHECK (longitude >= -180 AND longitude <= 180),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Prevent duplicate spots at exact same location
    UNIQUE(latitude, longitude)
);

-- Enforce geospatial indexing for performance
CREATE INDEX idx_spots_location ON spots.spots USING GIST (
    ST_Point(longitude, latitude)
);

-- Enforce search performance with partial index
CREATE INDEX idx_spots_recent ON spots.spots (created_at DESC) 
WHERE created_at > CURRENT_DATE - INTERVAL '1 year';
```

### Monitoring and Alerting Enforcement

#### Prometheus Metrics
```java
@Component
public class PerformanceMetrics {
    
    private final Timer searchTimer = Timer.builder("spot.search.duration")
        .description("Time taken for spot searches")
        .register(Metrics.globalRegistry);
    
    private final Counter searchCounter = Counter.builder("spot.search.requests")
        .description("Number of search requests")
        .register(Metrics.globalRegistry);
    
    @EventListener
    public void onSearchPerformed(SpotSearchEvent event) {
        searchTimer.record(event.getDuration(), TimeUnit.MILLISECONDS);
        searchCounter.increment();
        
        // Alert if search takes too long
        if (event.getDuration() > 200) {
            log.warn("Slow search detected: {}ms for radius {}km at {},{}", 
                event.getDuration(), event.getRadius(), 
                event.getLatitude(), event.getLongitude());
        }
    }
}
```

#### Health Checks
```java
@Component
public class GeospatialHealthIndicator implements HealthIndicator {
    
    private final SearchService searchService;
    
    @Override
    public Health health() {
        try {
            // Test basic geospatial functionality
            long startTime = System.currentTimeMillis();
            List<SpotSearchResult> results = searchService.findSpotsWithinRadius(
                0.0, 0.0, 1.0); // Test query at equator
            long duration = System.currentTimeMillis() - startTime;
            
            if (duration > 500) {
                return Health.down()
                    .withDetail("search_performance", "too_slow")
                    .withDetail("duration_ms", duration)
                    .build();
            }
            
            return Health.up()
                .withDetail("search_performance", "ok")
                .withDetail("duration_ms", duration)
                .withDetail("test_results", results.size())
                .build();
                
        } catch (Exception e) {
            return Health.down()
                .withDetail("error", e.getMessage())
                .build();
        }
    }
}
```

## Enforcement Levels

| Level | Mechanism | When Applied | Can Override? | Example |
|-------|-----------|--------------|---------------|---------|
| **Hard** | Build failure | Every commit | No | Module boundary violations |
| **Hard** | Database constraints | Runtime | No | Invalid coordinates |
| **Soft** | Warning + review flag | Pull request | Yes, with justification | Test coverage < 80% |
| **Soft** | Performance alert | Runtime | Yes | Search > 200ms |
| **Advisory** | Dashboard metric | Continuous | Yes | Code complexity metrics |

## Monitoring and Alerting Configuration

```yaml
# Prometheus alerting rules
groups:
  - name: spot_application_fitness
    rules:
      - alert: SlowSpotSearch
        expr: histogram_quantile(0.95, spot_search_duration_seconds) > 0.2
        for: 5m
        annotations:
          summary: "Spot search p95 latency exceeds 200ms"
          
      - alert: HighErrorRate
        expr: rate(http_requests_total{status=~"5.."}[5m]) > 0.01
        for: 2m
        annotations:
          summary: "Error rate exceeds 1%"
          
      - alert: ModuleBoundaryViolation
        expr: increase(module_boundary_violations_total[1h]) > 0
        annotations:
          summary: "Module boundary violation detected"
```

## Fitness Function Evolution Strategy

### Quarterly Review Process
1. **Evaluate current fitness functions** - Are they still relevant?
2. **Review NFR targets** - Do they align with current business needs?
3. **Assess enforcement effectiveness** - Are violations being caught?
4. **Update based on growth** - Do thresholds need adjustment?

### Fitness Function Lifecycle
- **MVP Phase**: Focus on core performance and architecture fitness functions
- **Growth Phase**: Add scalability and reliability fitness functions  
- **Scale Phase**: Add advanced performance and cost optimization fitness functions

### Success Metrics for Fitness Functions
- **Coverage**: % of NFRs covered by automated fitness functions
- **Effectiveness**: % of issues caught before production
- **Reliability**: % of fitness functions that don't produce false positives
- **Maintainability**: Time to update fitness functions when requirements change

This comprehensive fitness function suite ensures the Spring Modulith architecture maintains its quality characteristics as the Spot application evolves from MVP through growth to scale.