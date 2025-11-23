---
applyTo: "**/*.js,**/*.ts,**/*.json,**/performance/**"
description: "k6 performance testing guidelines and standards"
---

# k6 Performance Testing Guidelines

## Performance Testing Strategy

### Testing Types

- **Smoke Tests** - Minimal load to verify system functionality
- **Load Tests** - Normal expected load to validate performance under typical conditions
- **Stress Tests** - Above-normal load to find breaking points
- **Spike Tests** - Sudden load increases to test auto-scaling and resilience
- **Volume Tests** - Large amounts of data to test database and memory performance

### Performance Requirements

- **Response Time**: P95 < 200ms for critical endpoints
- **Throughput**: Support 1000+ concurrent users
- **Availability**: 99.9% uptime under normal load
- **Resource Usage**: CPU < 70%, Memory < 80% under normal load
- **Error Rate**: < 0.1% for successful operations

## k6 Test Structure

### Project Organization

```
src/test/performance/
├── tests/
│   ├── smoke/
│   │   ├── spots-smoke.js
│   │   └── search-smoke.js
│   ├── load/
│   │   ├── spots-load.js
│   │   └── search-load.js
│   ├── stress/
│   │   ├── spots-stress.js
│   │   └── search-stress.js
│   └── spike/
│       ├── spots-spike.js
│       └── search-spike.js
├── data/
│   ├── test-spots.json
│   └── test-coordinates.csv
├── utils/
│   ├── config.js
│   ├── helpers.js
│   └── thresholds.js
└── reports/
    └── html/
```

### Base Configuration

```javascript
// utils/config.js
export const config = {
  baseUrl: __ENV.BASE_URL || 'http://localhost:8080',
  apiPath: '/api/v1',
  
  // Common thresholds
  thresholds: {
    http_req_duration: ['p(95)<200'], // 95% of requests under 200ms
    http_req_failed: ['rate<0.01'],   // Error rate under 1%
    http_reqs: ['rate>100'],          // Minimum 100 RPS
  },
  
  // Test data
  testData: {
    spots: {
      validSpot: {
        name: 'Performance Test Park',
        latitude: 40.785091,
        longitude: -73.968285,
        category: 'PARK'
      }
    }
  }
};
```

### Common Utilities

```javascript
// utils/helpers.js
import { check } from 'k6';
import { Rate } from 'k6/metrics';

export const errorRate = new Rate('error_rate');

export function checkResponse(response, expectedStatus = 200, checkName = 'status check') {
  const result = check(response, {
    [`${checkName} - status is ${expectedStatus}`]: (r) => r.status === expectedStatus,
    [`${checkName} - response time < 200ms`]: (r) => r.timings.duration < 200,
  });
  
  errorRate.add(!result);
  return result;
}

export function generateSpotData() {
  const categories = ['PARK', 'RESTAURANT', 'SHOP', 'ATTRACTION'];
  return {
    name: `Test Spot ${Math.random().toString(36).substr(2, 9)}`,
    latitude: (Math.random() * 180) - 90,
    longitude: (Math.random() * 360) - 180,
    category: categories[Math.floor(Math.random() * categories.length)]
  };
}

export function getRandomCoordinate() {
  return {
    lat: (Math.random() * 180) - 90,
    lng: (Math.random() * 360) - 180,
    radius: Math.random() * 10000 + 1000 // 1km to 10km
  };
}
```

## Test Implementation Examples

### Smoke Test

```javascript
// tests/smoke/spots-smoke.js
import http from 'k6/http';
import { config } from '../../utils/config.js';
import { checkResponse, generateSpotData } from '../../utils/helpers.js';

export let options = {
  vus: 1, // 1 virtual user
  duration: '30s',
  thresholds: config.thresholds,
};

export default function () {
  const baseUrl = `${config.baseUrl}${config.apiPath}`;
  
  // Test spot creation
  const spotData = generateSpotData();
  const createResponse = http.post(`${baseUrl}/spots`, JSON.stringify(spotData), {
    headers: { 'Content-Type': 'application/json' },
  });
  
  checkResponse(createResponse, 201, 'Create spot');
  
  if (createResponse.status === 201) {
    const createdSpot = JSON.parse(createResponse.body);
    
    // Test spot retrieval
    const getResponse = http.get(`${baseUrl}/spots/${createdSpot.id}`);
    checkResponse(getResponse, 200, 'Get spot');
    
    // Test spot search
    const searchResponse = http.get(
      `${baseUrl}/spots/search?lat=${spotData.latitude}&lng=${spotData.longitude}&radius=1000`
    );
    checkResponse(searchResponse, 200, 'Search spots');
  }
}
```

### Load Test

```javascript
// tests/load/spots-load.js
import http from 'k6/http';
import { config } from '../../utils/config.js';
import { checkResponse, generateSpotData, getRandomCoordinate } from '../../utils/helpers.js';

export let options = {
  stages: [
    { duration: '2m', target: 100 },  // Ramp up to 100 users
    { duration: '5m', target: 100 },  // Stay at 100 users
    { duration: '2m', target: 200 },  // Ramp up to 200 users
    { duration: '5m', target: 200 },  // Stay at 200 users
    { duration: '2m', target: 0 },    // Ramp down
  ],
  thresholds: {
    http_req_duration: ['p(95)<200'],
    http_req_failed: ['rate<0.01'],
    http_reqs: ['rate>50'],
  },
};

export default function () {
  const baseUrl = `${config.baseUrl}${config.apiPath}`;
  
  // Weighted scenarios
  const scenario = Math.random();
  
  if (scenario < 0.6) {
    // 60% - Search operations (read-heavy workload)
    const coords = getRandomCoordinate();
    const searchResponse = http.get(
      `${baseUrl}/spots/search?lat=${coords.lat}&lng=${coords.lng}&radius=${coords.radius}`
    );
    checkResponse(searchResponse, 200, 'Load test search');
    
  } else if (scenario < 0.9) {
    // 30% - Get specific spot
    // In real scenario, use existing spot IDs from test data
    const getResponse = http.get(`${baseUrl}/spots/550e8400-e29b-41d4-a716-446655440000`);
    checkResponse(getResponse, [200, 404], 'Load test get'); // Accept 404 for non-existent
    
  } else {
    // 10% - Create new spot (write operations)
    const spotData = generateSpotData();
    const createResponse = http.post(`${baseUrl}/spots`, JSON.stringify(spotData), {
      headers: { 'Content-Type': 'application/json' },
    });
    checkResponse(createResponse, 201, 'Load test create');
  }
}
```

### Stress Test

```javascript
// tests/stress/spots-stress.js
import http from 'k6/http';
import { config } from '../../utils/config.js';
import { checkResponse, generateSpotData } from '../../utils/helpers.js';

export let options = {
  stages: [
    { duration: '2m', target: 100 },   // Normal load
    { duration: '5m', target: 100 },
    { duration: '2m', target: 200 },   // Above normal load
    { duration: '5m', target: 200 },
    { duration: '2m', target: 300 },   // High load
    { duration: '5m', target: 300 },
    { duration: '2m', target: 400 },   // Stress load
    { duration: '5m', target: 400 },
    { duration: '10m', target: 0 },    // Recovery
  ],
  thresholds: {
    http_req_duration: ['p(95)<500'],   // More lenient under stress
    http_req_failed: ['rate<0.05'],     // Higher error tolerance
  },
};

export default function () {
  const baseUrl = `${config.baseUrl}${config.apiPath}`;
  
  // Stress test with spot creation
  const spotData = generateSpotData();
  const createResponse = http.post(`${baseUrl}/spots`, JSON.stringify(spotData), {
    headers: { 'Content-Type': 'application/json' },
  });
  
  checkResponse(createResponse, 201, 'Stress test create');
}
```

### Spike Test

```javascript
// tests/spike/spots-spike.js
import http from 'k6/http';
import { config } from '../../utils/config.js';
import { checkResponse, getRandomCoordinate } from '../../utils/helpers.js';

export let options = {
  stages: [
    { duration: '10s', target: 100 },  // Normal load
    { duration: '1m', target: 100 },
    { duration: '10s', target: 1400 }, // Sudden spike
    { duration: '3m', target: 1400 },
    { duration: '10s', target: 100 },  // Return to normal
    { duration: '3m', target: 100 },
    { duration: '10s', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<1000'], // Very lenient during spike
    http_req_failed: ['rate<0.1'],
  },
};

export default function () {
  const baseUrl = `${config.baseUrl}${config.apiPath}`;
  
  // Focus on read operations during spike
  const coords = getRandomCoordinate();
  const searchResponse = http.get(
    `${baseUrl}/spots/search?lat=${coords.lat}&lng=${coords.lng}&radius=${coords.radius}`
  );
  
  checkResponse(searchResponse, 200, 'Spike test search');
}
```

## Database Performance Testing with TestContainers

### TestContainers Integration for k6 Tests

```java
// K6PerformanceTestRunner.java
@SpringBootTest(
    classes = IsolationTestApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT
)
@ActiveProfiles("performance-test")
@Testcontainers
public class K6PerformanceTestRunner {
    
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgis/postgis:15-3.4")
            .withDatabaseName("perf_test")
            .withUsername("perf_user")
            .withPassword("perf_pass")
            .withInitScript("performance-test-data.sql")
            .withReuse(true);
    
    @Test
    void runK6PerformanceTests() throws IOException, InterruptedException {
        // Ensure application is ready
        await().atMost(Duration.ofSeconds(60))
               .until(() -> isApplicationReady());
        
        // Run k6 tests with TestContainers database
        ProcessBuilder k6Process = new ProcessBuilder(
            "k6", "run", 
            "--env", "BASE_URL=http://localhost:8080",
            "--env", "DB_URL=" + postgres.getJdbcUrl(),
            "src/test/performance/tests/load/database-load.js"
        );
        
        Process process = k6Process.start();
        int exitCode = process.waitFor();
        
        assertThat(exitCode).isEqualTo(0);
    }
    
    private boolean isApplicationReady() {
        try {
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:8080/actuator/health", String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }
}
```

### Volume Test with Large Datasets

```javascript
// tests/volume/large-dataset.js
import http from 'k6/http';
import { SharedArray } from 'k6/data';
import { config } from '../../utils/config.js';
import { checkResponse } from '../../utils/helpers.js';

// TestContainers provides real database with large dataset
// No need to load from JSON - data is already in database

export let options = {
  vus: 50,
  duration: '10m',
  thresholds: {
    http_req_duration: ['p(95)<300'], // TestContainers database performance
    http_req_failed: ['rate<0.01'],
  },
};

export default function () {
  const baseUrl = `${config.baseUrl}${config.apiPath}`;
  
  // Test with large TestContainers dataset (100k+ spots)
  const lat = -90 + (Math.random() * 180);
  const lng = -180 + (Math.random() * 360);
  const searchResponse = http.get(
    `${baseUrl}/spots/search?lat=${lat}&lng=${lng}&radius=5000&limit=100`
  );
  
  checkResponse(searchResponse, 200, 'Volume test search with real DB');
  
  // Test geospatial queries with PostGIS
  const geoResponse = http.get(
    `${baseUrl}/spots/nearby?lat=${lat}&lng=${lng}&distance=10km`
  );
  
  checkResponse(geoResponse, 200, 'PostGIS geospatial query');
}
```

## Event-Driven Performance Testing

### Kafka Performance Test

```javascript
// tests/events/kafka-performance.js
import http from 'k6/http';
import { config } from '../../utils/config.js';
import { checkResponse, generateSpotData } from '../../utils/helpers.js';

export let options = {
  vus: 100,
  duration: '5m',
  thresholds: {
    http_req_duration: ['p(95)<200'],
    http_req_failed: ['rate<0.01'],
  },
};

export default function () {
  const baseUrl = `${config.baseUrl}${config.apiPath}`;
  
  // Create spot (triggers events)
  const spotData = generateSpotData();
  const createResponse = http.post(`${baseUrl}/spots`, JSON.stringify(spotData), {
    headers: { 'Content-Type': 'application/json' },
  });
  
  if (checkResponse(createResponse, 201, 'Event test create')) {
    const createdSpot = JSON.parse(createResponse.body);
    
    // Update spot (triggers more events)
    const updateData = { ...spotData, name: `${spotData.name} - Updated` };
    const updateResponse = http.put(`${baseUrl}/spots/${createdSpot.id}`, JSON.stringify(updateData), {
      headers: { 'Content-Type': 'application/json' },
    });
    
    checkResponse(updateResponse, 200, 'Event test update');
  }
}
```

## TestContainers Database Integration

### Performance Testing with Real Database

Use TestContainers to provide a real PostgreSQL database for performance testing:

```java
// src/test/java/isolation/IsolationTestConfiguration.java (shared for performance/component/security)
@TestConfiguration
public class IsolationTestConfiguration {
    
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgis/postgis:15-3.4")
            .withDatabaseName("perf_test")
            .withUsername("perf_user")
            .withPassword("perf_pass")
            .withInitScript("performance-test-data.sql")
            .withReuse(true); // Reuse container across tests for performance
    
    static {
        postgres.start();
    }
    
    @Bean
    @Primary
    public DataSource performanceDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(postgres.getJdbcUrl());
        config.setUsername(postgres.getUsername());
        config.setPassword(postgres.getPassword());
        
        // Optimize for performance testing
        config.setMaximumPoolSize(50);
        config.setMinimumIdle(10);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        
        return new HikariDataSource(config);
    }
}
```

### Performance Test Data Setup

```sql
-- performance-test-data.sql
-- Create performance test dataset
CREATE EXTENSION IF NOT EXISTS postgis;

-- Insert test spots for performance testing
INSERT INTO spots (id, name, location, category, created_at) 
SELECT 
    gen_random_uuid(),
    'Performance Spot ' || i,
    ST_SetSRID(ST_MakePoint(
        -180 + (random() * 360),
        -90 + (random() * 180)
    ), 4326),
    (ARRAY['PARK', 'RESTAURANT', 'SHOP', 'ATTRACTION'])[floor(random() * 4) + 1],
    NOW() - (random() * INTERVAL '365 days')
FROM generate_series(1, 100000) AS i;

-- Create indexes for performance testing
CREATE INDEX IF NOT EXISTS idx_spots_location_gist ON spots USING GIST (location);
CREATE INDEX IF NOT EXISTS idx_spots_category ON spots(category);
CREATE INDEX IF NOT EXISTS idx_spots_created_at ON spots(created_at);

-- Update table statistics
ANALYZE spots;
```

### Spring Boot Performance Test Profile

```yaml
# application-performance-test.yaml
spring:
  datasource:
    # TestContainers will override these automatically with @ServiceConnection
    url: jdbc:postgresql://localhost:5432/perf_test
    username: perf_user
    password: perf_pass
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.spatial.dialect.postgis.PostgisPG95Dialect
        jdbc:
          batch_size: 50
        order_inserts: true
        order_updates: true
  flyway:
    enabled: true
    locations: classpath:db/migration,classpath:db/performance
    
# Performance optimizations
server:
  tomcat:
    threads:
      max: 200
      min-spare: 10
    connection-timeout: 20000
    
logging:
  level:
    org.hibernate.SQL: WARN
    org.springframework.web: WARN
```

## CI/CD Integration

### Performance Test Execution with TestContainers

```bash
#!/bin/bash
# scripts/run-performance-tests.sh

set -e

# Start TestContainers PostgreSQL and application
echo "Starting application with TestContainers database..."
./gradlew bootRun --args='--spring.profiles.active=performance-test' &
APP_PID=$!

# Wait for application to be ready
echo "Waiting for application to start..."
timeout 120 bash -c 'until curl -f http://localhost:8080/actuator/health; do sleep 2; done'

# Run performance tests
echo "Running performance tests..."

# Smoke tests (always run)
k6 run --out json=reports/smoke-results.json src/test/performance/tests/smoke/spots-smoke.js

# Load tests (if not PR)
if [[ "${CI_COMMIT_REF_NAME}" != "main" ]]; then
  k6 run --out json=reports/load-results.json src/test/performance/tests/load/spots-load.js
fi

# Stress tests (nightly only)
if [[ "${CI_PIPELINE_SOURCE}" == "schedule" ]]; then
  k6 run --out json=reports/stress-results.json src/test/performance/tests/stress/spots-stress.js
fi

# Cleanup
echo "Cleaning up..."
kill $APP_PID
```

### Gradle Integration with TestContainers

```kotlin
// build.gradle.kts
dependencies {
    // Add TestContainers for performance testing
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:junit-jupiter")
    testRuntimeOnly("org.postgresql:postgresql")
}

tasks.register("performanceTest") {
    description = "Run k6 performance tests with TestContainers PostgreSQL"
    group = "verification"
    
    dependsOn("build")
    
    doLast {
        exec {
            commandLine("bash", "scripts/run-performance-tests.sh")
        }
    }
}

tasks.register("smokeTest") {
    description = "Run k6 smoke tests only"
    group = "verification"
    
    dependsOn("bootJar")
    
    doLast {
        exec {
            commandLine("k6", "run", "src/test/performance/tests/smoke/spots-smoke.js")
        }
    }
}
```

## Monitoring and Reporting

### Performance Metrics

```javascript
// utils/metrics.js
import { Counter, Rate, Trend } from 'k6/metrics';

export const errorRate = new Rate('error_rate');
export const spotCreations = new Counter('spot_creations_total');
export const searchRequests = new Counter('search_requests_total');
export const databaseResponseTime = new Trend('database_response_time');

export function recordSpotCreation() {
  spotCreations.add(1);
}

export function recordSearchRequest() {
  searchRequests.add(1);
}
```

### HTML Report Generation

```javascript
// Generate HTML reports
k6 run --out json=results.json test.js
k6 run --out csv=results.csv test.js

# Use k6-reporter or custom script to generate HTML
npm install -g k6-html-reporter
k6-html-reporter results.json
```

## Best Practices

### Test Design

- **Start Small**: Begin with smoke tests, gradually increase load
- **Realistic Data**: Use production-like test data volumes
- **Scenario Weighting**: Match production usage patterns (read/write ratios)
- **Gradual Ramp**: Avoid sudden load spikes unless testing spike scenarios
- **Resource Monitoring**: Monitor CPU, memory, database connections during tests

### Performance Targets

- **Response Time**: P95 < 200ms for critical endpoints
- **Throughput**: Baseline from production metrics
- **Resource Usage**: Leave headroom for traffic spikes
- **Error Rates**: < 0.1% under normal load, < 1% under stress
- **Recovery Time**: Return to normal performance within 2 minutes after spike

### Test Environment

- **TestContainers Database**: Use real PostgreSQL with PostGIS for accurate performance testing
- **Production-like Data**: 100k+ records seeded via TestContainers init scripts
- **Database Optimization**: Connection pooling, indexing, and query optimization
- **Container Reuse**: Enable TestContainers reuse for faster test execution
- **Network Conditions**: Test with realistic network latency between app and database
- **Data Consistency**: TestContainers ensures clean state for each test run

### Continuous Performance Testing

- **Smoke Tests**: Every commit/PR
- **Load Tests**: Daily on main branch
- **Stress Tests**: Weekly or before releases
- **Performance Regression**: Compare against baseline metrics
- **Alerts**: Notify team if performance degrades beyond thresholds

Performance testing with k6 ensures the application meets performance requirements under various load conditions and prevents performance regressions.