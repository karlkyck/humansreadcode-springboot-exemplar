# Quickstart - Spot Management Feature

## Branch
`001-spot-management`

## Contracts
- OpenAPI: specs/001-spot-management/contracts/spots-api.yaml

## Run Locally

```bash
# Build & run
./gradlew bootRun

# Create a spot
curl -X POST http://localhost:8080/api/v1/spots \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "Central Park",
    "shortDescription": "Iconic park in NYC",
    "description": "Large public park in Manhattan.",
    "latitude": 40.785091,
    "longitude": -73.968285
  }'

# Get a spot
curl http://localhost:8080/api/v1/spots/550e8400-e29b-41d4-a716-446655440000

# Search spots
curl "http://localhost:8080/api/v1/spots?lat=40.785091&lng=-73.968285&radiusMeters=1000&limit=50"
```

## Testing
- Contract tests (Specmatic): Specmatic validates OpenAPI at controller boundaries.
  - Add `src/test/resources/specmatic.yaml` referencing [contracts/spots-api.yaml](contracts/spots-api.yaml).
  - Implement `ContractTestApplication` (controllers only) and `SpotsContractTests` using Specmatic JUnit support.

```bash
./gradlew test --tests "*SpotsContractTests"
```

- Integration tests (TestContainers PostgreSQL): repository radius search against PostGIS.
  - Use `PostgreSQLContainer` (PostGIS image) with `@Testcontainers`, `@ServiceConnection`.
  - Implement `IsolationTestApplication` and `SpotsRepositoryIntegrationTest`.

```bash
./gradlew test --tests "*SpotsRepositoryIntegrationTest"
```

- Modulith tests: Module verification for `spots` boundaries.

## Notes
- MVP endpoints are unauthenticated; production auth requires clarification.
- Geospatial backed by PostGIS `geography` type; indexes required.
