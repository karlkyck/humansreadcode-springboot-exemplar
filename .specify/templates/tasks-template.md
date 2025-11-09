<!--
Sync Impact Report:
Constitution version: 1.0.0
Template alignment: Spring Boot Exemplar constitution compliance  
Modified sections: Path Conventions, Setup/Foundational phases, Test requirements, Implementation structure
Constitution requirements: Spring Modulith modules, mandatory TDD, Testcontainers integration, module boundaries
Follow-up TODOs: Specific task templates may need module-specific adjustments during /speckit.tasks command execution
-->

---
description: "Task list template for Spring Boot Modulith feature implementation"
---

# Tasks: [FEATURE NAME]

**Input**: Design documents from `/specs/[###-feature-name]/`
**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: The examples below include test tasks. Tests are OPTIONAL - only include them if explicitly requested in the feature specification.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

**Spring Boot Modulith Structure**: All paths follow Spring Modulith module organization:
- **Source**: `src/main/java/com/humansreadcode/springboot_exemplar/[module]/`
- **Resources**: `src/main/resources/` (migrations, configuration)
- **Tests**: `src/test/java/com/humansreadcode/springboot_exemplar/[module]/`
- **Module boundaries enforced**: Internal classes in `internal/` sub-packages
- **Events**: Domain events in `events/` sub-packages

<!-- 
  ============================================================================
  IMPORTANT: The tasks below are SAMPLE TASKS for illustration purposes only.
  
  The /speckit.tasks command MUST replace these with actual tasks based on:
  - User stories from spec.md (with their priorities P1, P2, P3...)
  - Feature requirements from plan.md
  - Entities from data-model.md
  - Endpoints from contracts/
  
  Tasks MUST be organized by user story so each story can be:
  - Implemented independently
  - Tested independently
  - Delivered as an MVP increment
  
  DO NOT keep these sample tasks in the generated tasks.md file.
  ============================================================================
-->

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Spring Boot project initialization and module structure

- [ ] T001 Create Spring Modulith module structure in `src/main/java/com/humansreadcode/springboot_exemplar/[module]/`
- [ ] T002 Configure Gradle dependencies for Spring Boot 3.5.7, Spring Modulith 1.4.4, PostgreSQL, Testcontainers
- [ ] T003 [P] Setup Spring Boot application configuration in `src/main/resources/application.yaml`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core Spring Boot infrastructure and module boundaries

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [ ] T004 Create Flyway database migration in `src/main/resources/db/migration/V1__initial_schema.sql`
- [ ] T005 [P] Configure Spring Security with OWASP compliance standards
- [ ] T006 [P] Setup Spring Web MVC with REST controllers and global exception handling
- [ ] T007 Create base audit entity with JPA annotations for created_at/updated_at fields
- [ ] T008 Configure SLF4J logging with structured format and security event logging
- [ ] T009 Setup Spring Boot configuration properties with environment variable externalization
- [ ] T010 [P] Create Spring Modulith module verification test in `src/test/java/.../ModularityTests.java`

**Checkpoint**: Foundation ready - user story implementation can now begin in parallel

---

## Phase 3: User Story 1 - [Title] (Priority: P1) 🎯 MVP

**Goal**: [Brief description of what this story delivers]

**Independent Test**: [How to verify this story works on its own]

### Tests for User Story 1 (MANDATORY per constitution) ⚠️

> **NOTE: Write these tests FIRST using TDD - tests must FAIL before implementation**

- [ ] T011 [P] [US1] Unit test for [Module]Service in `src/test/java/.../[module]/[Module]ServiceTest.java`
- [ ] T012 [P] [US1] Integration test with Testcontainers in `src/test/java/.../[module]/[Module]IntegrationTest.java`
- [ ] T013 [P] [US1] Controller test with MockMvc in `src/test/java/.../[module]/[Module]ControllerTest.java`
- [ ] T014 [P] [US1] Repository test with @DataJpaTest in `src/test/java/.../[module]/[Module]RepositoryTest.java`
- [ ] T015 [P] [US1] Spring Modulith event test with Scenario API

### Implementation for User Story 1

- [ ] T016 [P] [US1] Create [Module]Entity with JPA annotations in `src/main/java/.../[module]/[Module]Entity.java`
- [ ] T017 [P] [US1] Create request/response DTOs in `src/main/java/.../[module]/dto/`
- [ ] T018 [US1] Create [Module]Repository extending JpaRepository
- [ ] T019 [US1] Create [Module]Service interface and implementation with @Transactional
- [ ] T020 [US1] Create [Module]Controller with REST endpoints and input validation
- [ ] T021 [P] [US1] Create domain events in `src/main/java/.../[module]/events/`
- [ ] T022 [US1] Add JSR-380 validation annotations and error handling
- [ ] T023 [US1] Add SLF4J logging with structured format

**Checkpoint**: At this point, User Story 1 should be fully functional and testable independently

---

## Phase 4: User Story 2 - [Title] (Priority: P2)

**Goal**: [Brief description of what this story delivers]

**Independent Test**: [How to verify this story works on its own]

### Tests for User Story 2 (OPTIONAL - only if tests requested) ⚠️

- [ ] T018 [P] [US2] Contract test for [endpoint] in tests/contract/test_[name].py
- [ ] T019 [P] [US2] Integration test for [user journey] in tests/integration/test_[name].py

### Implementation for User Story 2

- [ ] T020 [P] [US2] Create [Entity] model in src/models/[entity].py
- [ ] T021 [US2] Implement [Service] in src/services/[service].py
- [ ] T022 [US2] Implement [endpoint/feature] in src/[location]/[file].py
- [ ] T023 [US2] Integrate with User Story 1 components (if needed)

**Checkpoint**: At this point, User Stories 1 AND 2 should both work independently

---

## Phase 5: User Story 3 - [Title] (Priority: P3)

**Goal**: [Brief description of what this story delivers]

**Independent Test**: [How to verify this story works on its own]

### Tests for User Story 3 (OPTIONAL - only if tests requested) ⚠️

- [ ] T024 [P] [US3] Contract test for [endpoint] in tests/contract/test_[name].py
- [ ] T025 [P] [US3] Integration test for [user journey] in tests/integration/test_[name].py

### Implementation for User Story 3

- [ ] T026 [P] [US3] Create [Entity] model in src/models/[entity].py
- [ ] T027 [US3] Implement [Service] in src/services/[service].py
- [ ] T028 [US3] Implement [endpoint/feature] in src/[location]/[file].py

**Checkpoint**: All user stories should now be independently functional

---

[Add more user story phases as needed, following the same pattern]

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Improvements that affect multiple user stories

- [ ] TXXX [P] Documentation updates in docs/
- [ ] TXXX Code cleanup and refactoring
- [ ] TXXX Performance optimization across all stories
- [ ] TXXX [P] Additional unit tests (if requested) in tests/unit/
- [ ] TXXX Security hardening
- [ ] TXXX Run quickstart.md validation

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion - BLOCKS all user stories
- **User Stories (Phase 3+)**: All depend on Foundational phase completion
  - User stories can then proceed in parallel (if staffed)
  - Or sequentially in priority order (P1 → P2 → P3)
- **Polish (Final Phase)**: Depends on all desired user stories being complete

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Foundational (Phase 2) - No dependencies on other stories
- **User Story 2 (P2)**: Can start after Foundational (Phase 2) - May integrate with US1 but should be independently testable
- **User Story 3 (P3)**: Can start after Foundational (Phase 2) - May integrate with US1/US2 but should be independently testable

### Within Each User Story

- Tests (if included) MUST be written and FAIL before implementation
- Models before services
- Services before endpoints
- Core implementation before integration
- Story complete before moving to next priority

### Parallel Opportunities

- All Setup tasks marked [P] can run in parallel
- All Foundational tasks marked [P] can run in parallel (within Phase 2)
- Once Foundational phase completes, all user stories can start in parallel (if team capacity allows)
- All tests for a user story marked [P] can run in parallel
- Models within a story marked [P] can run in parallel
- Different user stories can be worked on in parallel by different team members

---

## Parallel Example: User Story 1

```bash
# Launch all tests for User Story 1 together (if tests requested):
Task: "Contract test for [endpoint] in tests/contract/test_[name].py"
Task: "Integration test for [user journey] in tests/integration/test_[name].py"

# Launch all models for User Story 1 together:
Task: "Create [Entity1] model in src/models/[entity1].py"
Task: "Create [Entity2] model in src/models/[entity2].py"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational (CRITICAL - blocks all stories)
3. Complete Phase 3: User Story 1
4. **STOP and VALIDATE**: Test User Story 1 independently
5. Deploy/demo if ready

### Incremental Delivery

1. Complete Setup + Foundational → Foundation ready
2. Add User Story 1 → Test independently → Deploy/Demo (MVP!)
3. Add User Story 2 → Test independently → Deploy/Demo
4. Add User Story 3 → Test independently → Deploy/Demo
5. Each story adds value without breaking previous stories

### Parallel Team Strategy

With multiple developers:

1. Team completes Setup + Foundational together
2. Once Foundational is done:
   - Developer A: User Story 1
   - Developer B: User Story 2
   - Developer C: User Story 3
3. Stories complete and integrate independently

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story for traceability
- Each user story should be independently completable and testable
- Verify tests fail before implementing
- Commit after each task or logical group
- Stop at any checkpoint to validate story independently
- Avoid: vague tasks, same file conflicts, cross-story dependencies that break independence
