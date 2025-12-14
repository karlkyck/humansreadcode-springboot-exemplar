<!--
Sync Impact Report:
Constitution version: 1.0.0
Template alignment: Spring Boot Exemplar constitution compliance
Modified sections: Constitution Check, Technical Context, Project Structure
Constitution requirements: Spring Modulith architecture, Test-First development, Security-First, Event-Driven design, Modern Java
Follow-up TODOs: None
-->

# Implementation Plan: Spot Management

**Branch**: `001-spot-management` | **Date**: 2025-12-14 | **Spec**: specs/001-spot-management/spec.md
**Input**: Feature specification from `/specs/001-spot-management/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/commands/plan.md` for the execution workflow.

## Summary

- Primary requirement: Provide RESTful APIs to create a `Spot`, retrieve a spot by ID, and list spots within a radius, with OpenAPI contract-first design.
- Technical approach: Spring Boot 3.5.7 (Java 21) using Spring Modulith module `spots`, JPA with PostgreSQL/PostGIS for geospatial queries executed in-database. The `SpotsRepository` will use PostGIS functions (`ST_DWithin`, `ST_Distance`) to both filter by radius and return `distanceMeters` computed by the database as part of the query result, ordered by proximity. Flyway for schema, contract-first via OpenAPI and Specmatic (controller-layer validation). Validation via JSR-380, constructor injection, event-driven publication of `SpotCreated` for future cross-module use. Integration tests will use TestContainers PostgreSQL to validate repository geospatial queries.

## Technical Context

<!--
  ACTION REQUIRED: Replace the content in this section with the technical details
  for the project. The structure here is presented in advisory capacity to guide
  the iteration process.
-->

**Language/Version**: Java 21 with Spring Boot 3.5.7  
**Primary Dependencies**: Spring Modulith 1.4.4, Spring Data JPA, Spring Kafka (planned future), Spring Security  
**Storage**: PostgreSQL with PostGIS for geospatial data, Flyway for migrations (initial table + indexes)  
**Testing**: JUnit 5, Testcontainers (PostgreSQL, Kafka), Spring Boot Test, Spring Modulith Test  
**Target Platform**: JVM-based microservices architecture (deployable as modular monolith)
**Project Type**: Enterprise web backend with RESTful APIs and event-driven architecture  
**Performance Goals**: <200ms API response times, 1000+ concurrent users, efficient geospatial queries  
**Constraints**: OWASP security compliance, module boundary enforcement, backward-compatible migrations  
**Scale/Scope**: Modular monolith supporting future microservices migration, comprehensive audit trails

NEEDS CLARIFICATION:
- Exact geodesic calculation method for distance (Haversine vs PostGIS ST_DWithin with geography).
- Maximum result size and pagination strategy for radius search.
- Authentication/authorization requirements for MVP (public vs protected endpoints).
- Error model shape for validation and not-found (standardized error schema).

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

**Spring Modulith Architecture**: ✅ Module boundaries defined | ✅ No cross-module dependencies | ✔ PASS  
**Test-First Development**: ✅ Unit + Contract (Specmatic) + Integration tests planned | ✅ Testcontainers (PostgreSQL) for DB integration | ✔ PASS  
**Security-First**: ✅ JSR-380 validation, constructor injection | ⚠️ MVP endpoints assumed public; auth NEEDS CLARIFICATION  
**Event-Driven Design**: ✅ `SpotCreated` event designed | ✅ No direct inter-module calls | ✔ PASS  
**Modern Java Standards**: ✅ Java 21 records for DTO/events | ✅ Stream/Optional usage | ✔ PASS

## Project Structure

### Documentation (this feature)

```text
specs/[###-feature]/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)
<!--
  ACTION REQUIRED: Replace the placeholder tree below with the concrete layout
  for this feature. Delete unused options and expand the chosen structure with
  real paths (e.g., apps/admin, packages/something). The delivered plan must
  not include Option labels.
-->

```text
# Spring Boot Modulith Structure (planned additions)
src/main/java/com/humansreadcode/springboot_exemplar/
├── spots/
│   ├── SpotsController.java
│   ├── SpotsService.java
│   ├── SpotsServiceImpl.java
│   ├── SpotsRepository.java
│   ├── SpotEntity.java
│   ├── dto/
│   │   ├── CreateSpotRequest.java
│   │   └── SpotResponse.java
│   ├── events/
│   │   └── SpotCreated.java
│   └── internal/
│       └── GeoCalculator.java

src/main/resources/
├── db/migration/
│   ├── V1__initial_schema.sql
│   └── V2__spots_table_and_indexes.sql
└── application.yaml

src/test/java/com/humansreadcode/springboot_exemplar/
├── spots/
│   ├── SpotsControllerTest.java
│   ├── SpotsServiceTest.java
│   ├── SpotsRepositoryIntegrationTest.java
│   └── SpotsModuleTests.java
└── ModularityTests.java
```

### Contract & Integration Testing Plan (Spec-level)

- Contract Testing (Specmatic):
  - Place Specmatic config at `src/test/resources/specmatic.yaml` referencing [contracts/spots-api.yaml](contracts/spots-api.yaml).
  - Create `src/test/java/contract/SpotsContractTests.java` implementing Specmatic’s JUnit support, running against real controllers with mocked services.
  - Use `ContractTestApplication` to start only controllers; mock `SpotsService` responses aligned to OpenAPI examples.

- Integration Testing (TestContainers PostgreSQL):
  - Create `src/test/java/isolation/IsolationTestApplication.java` with real services.
  - Use `@Testcontainers` and `@ServiceConnection` with `PostgreSQLContainer` (PostGIS image) for repository tests.
  - Seed spatial test data; validate `ST_DWithin` queries and ordering.

**Structure Decision**: Adopt a single `spots` module under `com.humansreadcode.springboot_exemplar`, with DTOs and events as Java 21 records, JPA entity for persistence, and PostGIS-backed repository queries. Tests follow the constitution’s testing pyramid and shared scaffolding.

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| Geodesic calculations in DB | Accuracy + performance | App-layer Haversine lacks spatial index utilization |
| PostGIS dependency | Efficient radius search | Plain PostgreSQL requires complex math and is slower |

## Testing Artifacts to be created (implementation phase)
- `src/test/resources/specmatic.yaml` pointing to `specs/001-spot-management/contracts/spots-api.yaml`
- `src/test/java/contract/ContractTestApplication.java`, `ContractTestConfiguration.java`, `SpotsContractTests.java`
- `src/test/java/isolation/IsolationTestApplication.java`, `IsolationTestConfiguration.java`, `SpotsRepositoryIntegrationTest.java`
