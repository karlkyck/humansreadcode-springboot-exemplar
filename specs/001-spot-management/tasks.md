# Tasks - Spot Management (Feature: 001-spot-management)

## Phase 1: Setup

- [ ] T001 Ensure Gradle dependencies include Specmatic and TestContainers in build.gradle
- [ ] T002 Configure Specmatic test config at src/test/resources/specmatic.yaml referencing specs/001-spot-management/contracts/spots-api.yaml
- [ ] T003 Add Flyway baseline and enable PostGIS extension in src/main/resources/db/migration/V1__initial_schema.sql
- [ ] T004 Prepare PostGIS container image usage for tests (postgis/postgis:15-3.4) in isolation test scaffolding files

## Phase 2: Foundational

- [ ] T005 Create module structure in src/main/java/com/humansreadcode/springboot_exemplar/spots per plan.md
- [ ] T006 Define Spot entity with geography(Point,4326) in src/main/java/com/humansreadcode/springboot_exemplar/spots/SpotEntity.java
- [ ] T007 Define repository interface and native query projections in src/main/java/com/humansreadcode/springboot_exemplar/spots/SpotsRepository.java
- [ ] T008 Define DTO records in src/main/java/com/humansreadcode/springboot_exemplar/spots/dto/*
- [ ] T009 Define SpotCreated event record in src/main/java/com/humansreadcode/springboot_exemplar/spots/events/SpotCreated.java

## Phase 3: User Story 1 (Create New Spots) [P1]

- [ ] T010 [US1] Implement create service method mapping CreateSpotRequest → SpotEntity in src/main/java/com/humansreadcode/springboot_exemplar/spots/SpotsServiceImpl.java
- [ ] T011 [US1] Implement POST /api/v1/spots controller in src/main/java/com/humansreadcode/springboot_exemplar/spots/SpotsController.java
- [ ] T012 [US1] Publish SpotCreated event after persistence in src/main/java/com/humansreadcode/springboot_exemplar/spots/SpotsServiceImpl.java
- [ ] T013 [P] [US1] Contract test scaffolding: ContractTestApplication, ContractTestConfiguration, SpotsContractTests in src/test/java/contract/
- [ ] T014 [US1] Flyway migration V2__spots_table_and_indexes.sql with geography column and GIST index in src/main/resources/db/migration/V2__spots_table_and_indexes.sql

## Phase 4: User Story 2 (Retrieve Individual Spots) [P2]

- [ ] T015 [US2] Implement get by ID service method and controller GET /api/v1/spots/{id} in src/main/java/com/humansreadcode/springboot_exemplar/spots/*
- [ ] T016 [P] [US2] Contract test cases for get endpoint in src/test/java/contract/SpotsContractTests.java

## Phase 5: User Story 3 (Discover Nearby Spots) [P3]

- [ ] T017 [US3] Implement search service using repository native query (ST_DWithin + ST_Distance) returning projection with distanceMeters in src/main/java/com/humansreadcode/springboot_exemplar/spots/*
- [ ] T018 [US3] Implement GET /api/v1/spots?lat=...&lng=...&radiusMeters=...&limit=&offset= in src/main/java/com/humansreadcode/springboot_exemplar/spots/SpotsController.java
- [ ] T019 [P] [US3] Integration test with TestContainers PostGIS validating ordering by proximity in src/test/java/isolation/SpotsRepositoryIntegrationTest.java
- [ ] T020 [P] [US3] Add projection interface/class for SpotSearchResult (id,name,shortDescription,latitude,longitude,distanceMeters) in src/main/java/com/humansreadcode/springboot_exemplar/spots/search/internal/

## Final Phase: Polish & Cross-Cutting

- [ ] T021 Add validation annotations (JSR-380) to request DTOs in src/main/java/com/humansreadcode/springboot_exemplar/spots/dto/
- [ ] T022 Add standardized ErrorResponse mapping in controller advice in src/main/java/com/humansreadcode/springboot_exemplar/spots/internal/
- [ ] T023 Add Spring Modulith verification tests in src/test/java/com/humansreadcode/springboot_exemplar/ModularityTests.java
- [ ] T024 Add k6 smoke test scaffolding for create/get/search in src/test/performance/tests/smoke/

## Dependencies

- Story order: US1 → US2 → US3
- Foundational tasks T005–T009 must be completed before story phases
- Contract tests (T013, T016) can run in parallel once Specmatic config (T002) is in place
- Integration tests (T019) depend on migration (T014) and repository implementation (T017)

## Parallel Execution Examples

- [P] T013 (contract scaffolding) can proceed while T010/T011 are implemented because services are mocked
- [P] T016 (get contract tests) can be added in parallel once OpenAPI exists
- [P] T019 (integration tests) can be prepared while T017 is developed (final verification after repo ready)
- [P] T020 (projection class) can be implemented independently of controller

## Independent Test Criteria

- US1: POST returns 201 with UUID and persisted coordinates; validation errors surface with clear messages
- US2: GET by ID returns full details; 404 path returns standardized ErrorResponse
- US3: GET search returns sorted results with `distanceMeters` computed by DB; empty list for no matches; invalid params yield ErrorResponse

## MVP Scope

- Focus on US1 (Create New Spots) to deliver immediate value, then add US2 for verification; US3 follows once foundation is stable.

## Format Validation

All tasks use the required checklist format with task IDs (T001+), [P] marker only where parallelizable, [US#] label on story tasks, and include explicit file paths.
