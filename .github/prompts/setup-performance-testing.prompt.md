---
mode: 'agent'
model: Claude Sonnet 4
tools: ['codebase', 'semantic_search', 'create_file', 'edit_file']
description: 'Setup k6 performance testing for Spring Boot applications'
---

# Setup k6 Performance Testing

You are tasked with setting up comprehensive k6 performance testing for a Spring Boot application following established patterns and requirements.

## Information Required

Ask for the following if not provided:

1. **API Endpoints**: Which endpoints need performance testing (critical paths)
2. **Performance Requirements**: Response time targets, throughput requirements, concurrent user limits
3. **Test Types**: Which types of tests needed (smoke, load, stress, spike, volume)
4. **Environment**: Test environment configuration and external dependencies
5. **CI/CD Integration**: How tests should integrate with build pipeline

## Performance Testing Setup Process

### Step 1: Create Performance Test Structure

Create comprehensive performance test directory structure:

```
src/test/performance/
├── tests/
│   ├── smoke/           # Basic functionality validation
│   ├── load/            # Normal expected load
│   ├── stress/          # Above-normal load  
│   ├── spike/           # Sudden load increases
│   └── volume/          # Large data volumes
├── data/
│   ├── test-data.json   # Test datasets
│   └── coordinates.csv  # Geographic test data
├── utils/
│   ├── config.js        # Test configuration
│   ├── helpers.js       # Common utilities
│   ├── metrics.js       # Custom metrics
│   └── thresholds.js    # Performance thresholds
├── scripts/
│   └── run-tests.sh     # Test execution scripts
└── reports/
    └── html/            # Generated reports
```

### Step 2: Define Performance Requirements

Establish clear performance targets:

```javascript
// utils/thresholds.js
export const performanceThresholds = {
  // Critical endpoints - stricter requirements
  critical: {
    http_req_duration: ['p(95)<200'],     // 95% under 200ms
    http_req_failed: ['rate<0.001'],      // 0.1% error rate
    http_reqs: ['rate>100'],              // Min 100 RPS
  },
  
  // Standard endpoints
  standard: {
    http_req_duration: ['p(95)<500'],     // 95% under 500ms
    http_req_failed: ['rate<0.01'],       // 1% error rate
    http_reqs: ['rate>50'],               // Min 50 RPS
  },
  
  // Batch/reporting endpoints
  batch: {
    http_req_duration: ['p(95)<2000'],    // 95% under 2s
    http_req_failed: ['rate<0.05'],       // 5% error rate
  }
};
```

### Step 3: Create Base Test Configuration

```javascript
// utils/config.js
export const config = {
  // Environment configuration
  baseUrl: __ENV.BASE_URL || 'http://localhost:8080',
  apiVersion: __ENV.API_VERSION || 'v1',
  
  // Test data configuration
  testData: {
    // Define realistic test data based on your domain
    defaultSpot: {
      name: 'Performance Test Location',
      latitude: 40.785091,
      longitude: -73.968285,
      category: 'PARK'
    }
  },
  
  // Load test configuration
  loadTest: {
    stages: [
      { duration: '2m', target: 10 },   // Ramp up
      { duration: '5m', target: 10 },   // Steady state
      { duration: '2m', target: 0 },    // Ramp down
    ]
  }
};
```

### Step 4: Implement Test Utilities

```javascript
// utils/helpers.js
import { check } from 'k6';
import { Rate } from 'k6/metrics';

export const errorRate = new Rate('error_rate');

export function checkResponse(response, expectedStatus = 200, testName = 'request') {
  const result = check(response, {
    [`${testName} - status is ${expectedStatus}`]: (r) => r.status === expectedStatus,
    [`${testName} - response time acceptable`]: (r) => r.timings.duration < 1000,
    [`${testName} - has response body`]: (r) => r.body && r.body.length > 0,
  });
  
  errorRate.add(!result);
  return result;
}

export function generateTestData() {
  // Generate realistic test data for your domain
  return {
    name: `Test Item ${Math.random().toString(36).substr(2, 9)}`,
    // Add domain-specific fields
  };
}

export function makeAuthenticatedRequest(url, method = 'GET', payload = null) {
  const params = {
    headers: {
      'Content-Type': 'application/json',
      // Add authentication headers if needed
    },
  };
  
  switch (method.toUpperCase()) {
    case 'GET':
      return http.get(url, params);
    case 'POST':
      return http.post(url, JSON.stringify(payload), params);
    case 'PUT':
      return http.put(url, JSON.stringify(payload), params);
    case 'DELETE':
      return http.del(url, null, params);
    default:
      throw new Error(`Unsupported HTTP method: ${method}`);
  }
}
```

### Step 5: Create Test Implementations

#### Smoke Test

```javascript
// tests/smoke/api-smoke.js
import http from 'k6/http';
import { config } from '../../utils/config.js';
import { checkResponse, generateTestData } from '../../utils/helpers.js';
import { performanceThresholds } from '../../utils/thresholds.js';

export let options = {
  vus: 1,
  duration: '1m',
  thresholds: performanceThresholds.critical,
};

export default function () {
  const baseUrl = `${config.baseUrl}/api/${config.apiVersion}`;
  
  // Test critical endpoints
  testHealthCheck(baseUrl);
  testCreateEndpoint(baseUrl);
  testReadEndpoint(baseUrl);
  testSearchEndpoint(baseUrl);
}

function testHealthCheck(baseUrl) {
  const response = http.get(`${config.baseUrl}/actuator/health`);
  checkResponse(response, 200, 'Health check');
}

function testCreateEndpoint(baseUrl) {
  const testData = generateTestData();
  const response = http.post(`${baseUrl}/items`, JSON.stringify(testData), {
    headers: { 'Content-Type': 'application/json' },
  });
  checkResponse(response, 201, 'Create item');
  return response.json();
}

function testReadEndpoint(baseUrl) {
  // Test with known ID or create item first
  const response = http.get(`${baseUrl}/items/1`);
  checkResponse(response, [200, 404], 'Read item');
}

function testSearchEndpoint(baseUrl) {
  const response = http.get(`${baseUrl}/items/search?query=test`);
  checkResponse(response, 200, 'Search items');
}
```

#### Load Test

```javascript
// tests/load/api-load.js
import http from 'k6/http';
import { config } from '../../utils/config.js';
import { checkResponse, generateTestData } from '../../utils/helpers.js';
import { performanceThresholds } from '../../utils/thresholds.js';

export let options = {
  stages: [
    { duration: '2m', target: 50 },   // Ramp up to 50 users
    { duration: '5m', target: 50 },   // Stay at 50 users  
    { duration: '2m', target: 100 },  // Ramp up to 100 users
    { duration: '5m', target: 100 },  // Stay at 100 users
    { duration: '2m', target: 0 },    // Ramp down
  ],
  thresholds: performanceThresholds.standard,
};

export default function () {
  const baseUrl = `${config.baseUrl}/api/${config.apiVersion}`;
  
  // Simulate realistic user behavior with weighted scenarios
  const scenario = Math.random();
  
  if (scenario < 0.7) {
    // 70% - Read operations (typical read-heavy workload)
    performReadOperations(baseUrl);
  } else if (scenario < 0.9) {
    // 20% - Search operations
    performSearchOperations(baseUrl);
  } else {
    // 10% - Write operations
    performWriteOperations(baseUrl);
  }
}

function performReadOperations(baseUrl) {
  const itemId = Math.floor(Math.random() * 1000) + 1;
  const response = http.get(`${baseUrl}/items/${itemId}`);
  checkResponse(response, [200, 404], 'Load test read');
}

function performSearchOperations(baseUrl) {
  const searchTerms = ['test', 'sample', 'demo', 'example'];
  const term = searchTerms[Math.floor(Math.random() * searchTerms.length)];
  const response = http.get(`${baseUrl}/items/search?query=${term}&limit=20`);
  checkResponse(response, 200, 'Load test search');
}

function performWriteOperations(baseUrl) {
  const testData = generateTestData();
  const response = http.post(`${baseUrl}/items`, JSON.stringify(testData), {
    headers: { 'Content-Type': 'application/json' },
  });
  checkResponse(response, 201, 'Load test create');
}
```

### Step 6: TestContainers Database Integration

#### Performance Test Configuration with Real Database

**Directory Structure for Shared Isolation Testing:**
```
src/test/
├── java/
│   └── isolation/                        # Shared test scaffolding
│       ├── IsolationTestApplication.java # Spring Boot app for performance/component/security
│       ├── IsolationTestConfiguration.java # TestContainers and configurations
│       ├── ExternalServiceConfiguration.java # Specmatic stubs setup
│       └── TestSecurityConfiguration.java # Security configuration
└── resources/
    └── isolation/
        ├── application-isolation-test.yaml # Shared test profile
        └── performance-test-data.sql      # Database setup script
```

```java
// src/test/java/isolation/IsolationTestConfiguration.java (shared for performance/component/security)
@TestConfiguration
@Testcontainers
public class IsolationTestConfiguration {
    
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgis/postgis:15-3.4")
            .withDatabaseName("perf_test")
            .withUsername("perf_user")
            .withPassword("perf_pass")
            .withInitScript("performance-test-data.sql")
            .withReuse(true);
    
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

#### Performance Test Data Setup

```sql
-- performance-test-data.sql
-- Create performance test dataset
CREATE EXTENSION IF NOT EXISTS postgis;

-- Insert test data for performance testing (100k+ records)
INSERT INTO your_table (id, name, location, category, created_at) 
SELECT 
    gen_random_uuid(),
    'Performance Record ' || i,
    ST_SetSRID(ST_MakePoint(
        -180 + (random() * 360),
        -90 + (random() * 180)
    ), 4326),
    (ARRAY['TYPE1', 'TYPE2', 'TYPE3', 'TYPE4'])[floor(random() * 4) + 1],
    NOW() - (random() * INTERVAL '365 days')
FROM generate_series(1, 100000) AS i;

-- Create performance indexes
CREATE INDEX IF NOT EXISTS idx_location_gist ON your_table USING GIST (location);
CREATE INDEX IF NOT EXISTS idx_category ON your_table(category);
CREATE INDEX IF NOT EXISTS idx_created_at ON your_table(created_at);

-- Update statistics
ANALYZE your_table;
```

#### Spring Boot Test Profile

```yaml
# application-performance-test.yaml
spring:
  datasource:
    # TestContainers will override these with @ServiceConnection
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
```

### Step 7: CI/CD Integration

#### Test Execution Script

```bash
#!/bin/bash
# scripts/run-performance-tests.sh

set -e

# Configuration
APP_PORT=${APP_PORT:-8080}
BASE_URL="http://localhost:${APP_PORT}"
RESULTS_DIR="src/test/performance/reports"

# Create results directory
mkdir -p "${RESULTS_DIR}"

echo "🚀 Starting performance test suite..."

# Start application in background
echo "📦 Starting Spring Boot application..."
./gradlew bootRun &
APP_PID=$!

# Wait for application to be ready
echo "⏳ Waiting for application to start..."
timeout 120 bash -c "
  until curl -f ${BASE_URL}/actuator/health >/dev/null 2>&1; do 
    echo 'Waiting for app...'
    sleep 2
  done
"

if ! curl -f "${BASE_URL}/actuator/health" >/dev/null 2>&1; then
  echo "❌ Application failed to start"
  kill $APP_PID 2>/dev/null || true
  exit 1
fi

echo "✅ Application is ready"

# Run performance tests based on context
if [[ "${CI_COMMIT_REF_NAME}" == "main" ]] || [[ "${GITHUB_REF}" == "refs/heads/main" ]]; then
  echo "🔥 Running full performance test suite (main branch)..."
  
  # Smoke tests
  echo "💨 Running smoke tests..."
  k6 run --out json="${RESULTS_DIR}/smoke-results.json" \
    --env BASE_URL="${BASE_URL}" \
    performance/tests/smoke/api-smoke.js
  
  # Load tests
  echo "⚡ Running load tests..."
  k6 run --out json="${RESULTS_DIR}/load-results.json" \
    --env BASE_URL="${BASE_URL}" \
    src/test/performance/tests/load/api-load.js

elif [[ "${CI_PIPELINE_SOURCE}" == "schedule" ]] || [[ "${GITHUB_EVENT_NAME}" == "schedule" ]]; then
  echo "🌙 Running nightly performance tests..."
  
  # Full test suite including stress tests
  k6 run --out json="${RESULTS_DIR}/stress-results.json" \
    --env BASE_URL="${BASE_URL}" \
    src/test/performance/tests/stress/api-stress.js

else
  echo "🏃 Running smoke tests for PR/feature branch..."
  k6 run --out json="${RESULTS_DIR}/smoke-results.json" \
    --env BASE_URL="${BASE_URL}" \
    src/test/performance/tests/smoke/api-smoke.js
fi

# Cleanup
echo "🧹 Cleaning up..."
kill $APP_PID 2>/dev/null || true
wait $APP_PID 2>/dev/null || true

echo "✅ Performance tests completed. Results in ${RESULTS_DIR}/"
```

#### Gradle Integration with TestContainers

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
    description = "Run smoke tests only"
    group = "verification"
    
    dependsOn("build")
    
    doLast {
        val baseUrl = project.findProperty("baseUrl") ?: "http://localhost:8080"
        exec {
            commandLine("k6", "run", 
                "--env", "BASE_URL=$baseUrl",
                "src/test/performance/tests/smoke/api-smoke.js")
        }
    }
}
```

## Required Deliverables

When setting up k6 performance testing, create:

**Directory Structure:**
```
src/test/
├── performance/                          # k6 test scripts
│   ├── tests/smoke/                     # Smoke tests
│   ├── tests/load/                      # Load tests  
│   ├── tests/stress/                    # Stress tests
│   └── utils/                           # Test utilities
├── java/isolation/                       # Shared test scaffolding
│   ├── IsolationTestApplication.java    # Spring Boot app for performance/component/security
│   └── IsolationTestConfiguration.java  # TestContainers PostgreSQL setup
└── resources/isolation/                  # Shared test resources
    └── performance-test-data.sql        # Database setup script
```

**Required Deliverables:**
1. **Performance Test Structure** - k6 test directories in `src/test/performance/`
2. **IsolationTestApplication Integration** - Shared Spring Boot test app in `src/test/java/isolation/`
3. **TestContainers Configuration** - PostgreSQL setup in `src/test/java/isolation/IsolationTestConfiguration.java`
4. **Base Configuration** - Environment and threshold configurations  
5. **Test Utilities** - Common functions and helpers
6. **Smoke Tests** - Basic functionality validation
7. **Load Tests** - Normal expected load simulation with real database
8. **CI/CD Integration** - Automated test execution scripts
9. **Database Performance Tests** - Volume and geospatial query validation
10. **Monitoring Setup** - Metrics collection and reporting
11. **Documentation** - Test execution and maintenance guides

## Best Practices

### Test Design
- Start with smoke tests for all critical endpoints
- Use realistic test data and user scenarios
- Implement gradual load ramping to avoid overwhelming the system
- Weight test scenarios based on production usage patterns
- Include both read and write operations in appropriate ratios

### Performance Targets
- Set specific, measurable performance requirements
- Use percentile-based metrics (P95, P99) rather than averages
- Include both response time and throughput requirements
- Account for error rates under different load conditions
- Plan for peak usage scenarios

### Test Environment
- **TestContainers Database**: Use real PostgreSQL with PostGIS for accurate performance testing
- **Production-like Data**: 100k+ records seeded via TestContainers init scripts
- **Database Optimization**: Connection pooling, indexing, and query optimization
- **Container Reuse**: Enable TestContainers reuse for faster test execution
- **Network Conditions**: Test with realistic network latency between app and database
- **Data Consistency**: TestContainers ensures clean state for each test run
- Monitor system resources during test execution
- Document baseline performance metrics with real database load

### Continuous Testing
- Run smoke tests on every commit/PR
- Execute load tests on main branch merges
- Schedule stress tests during off-peak hours
- Set up alerts for performance regressions
- Track performance trends over time

### Maintenance
- Update tests when APIs change
- Review and adjust thresholds based on system evolution
- Clean up test data after execution
- Version test scenarios with application releases
- Document test scenarios and expected outcomes

k6 performance testing ensures your Spring Boot application meets performance requirements under various load conditions and prevents performance regressions in production.