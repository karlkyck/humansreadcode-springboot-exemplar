<!--
Sync Impact Report:
Version change: INITIAL → 1.0.0
Modified principles: N/A (Initial creation)
Added sections: All sections (initial constitution)
Removed sections: N/A
Templates requiring updates: 
  ✅ .specify/templates/plan-template.md - Updated constitution check section
  ✅ .specify/templates/spec-template.md - Aligned with modular testing requirements
  ⚠ .specify/templates/tasks-template.md - PENDING: May require updates for Spring Modulith task categorization
Follow-up TODOs: None
-->

# Spring Boot Exemplar Constitution

## Core Principles

### I. Spring Modulith Architecture (NON-NEGOTIABLE)
Every feature MUST be implemented within the Spring Modulith framework with enforced boundaries:
- All modules organized under `com.humansreadcode.springboot_exemplar` with clear separation
- Internal implementation details placed in `internal` sub-packages, never accessed from other modules
- Inter-module communication via events using `@ApplicationModuleListener`
- Module verification tests MUST pass - architectural boundaries are automatically enforced

**Rationale**: Prevents architectural decay while maintaining monolith simplicity. Enables future migration to microservices without refactoring.

### II. Test-First Development (NON-NEGOTIABLE)
Comprehensive testing strategy with Testcontainers integration:
- Unit tests MUST cover all service layer business logic with 80%+ coverage
- Integration tests MUST use Testcontainers for real dependencies (PostgreSQL, Kafka)
- Spring Modulith `@ApplicationModuleTest` for module boundary validation
- Event-driven scenarios tested using Spring Modulith Scenario API

**Rationale**: Testcontainers eliminates environment inconsistencies. Spring Modulith testing validates architectural decisions at build time.

### III. Security-First (NON-NEGOTIABLE)
OWASP Top 10 compliance built into every feature:
- Constructor injection ONLY - no field injection
- Input validation using JSR-380 annotations on all endpoints
- Parameterized queries ONLY - no string concatenation in JPA/JDBC
- Secrets externalized to environment variables via `@ConfigurationProperties`
- Spring Security patterns for authentication and authorization

**Rationale**: Security vulnerabilities are expensive to fix post-deployment. OWASP compliance ensures enterprise-grade security standards.

### IV. Event-Driven Design
Loose coupling through domain events and message-driven architecture:
- Cross-module communication via Spring Modulith events (never direct service calls)
- Events as immutable records using Java 21 record syntax
- Kafka integration for external event publishing using Spring Modulith externalization
- Idempotent event handlers to ensure reliability

**Rationale**: Event-driven design enables independent module evolution and supports future scaling requirements.

### V. Contract-First API Design (NON-NEGOTIABLE)
OpenAPI specification drives development with Specmatic for contract testing:
- OpenAPI specifications defined FIRST before implementation begins
- Specmatic configuration in `src/test/resources/specmatic.yaml`
- Contract test Java files in `src/test/java/contract` package
- Contract test scaffolding (ContractTestApplication, ContractTestConfiguration for mocked controller dependencies) in `src/test/contract` - exclusively for contract testing
- Shared test scaffolding (IsolationTestApplication, IsolationTestConfiguration) in `src/test/isolation` - shared by component, performance, and security testing
- Specmatic used for consumer & producer driven contract testing with external examples
- Contract tests use test Spring Boot application with real controllers and mocked dependencies
- Specmatic virtualisation for narrow integration tests with REST/Kafka dependencies
- TestContainers for narrow integration tests with PostgreSQL dependencies
- Contract tests implement Specmatic `ContractTest` interface with JUnit support

**Rationale**: Contract-first design ensures API consistency, enables parallel development, and provides automated contract validation.

### VI. Modern Java Standards
Java 21 features and Spring Boot 3.5.7 best practices mandatory:
- Records for DTOs and immutable data structures
- Pattern matching and sealed classes for domain modeling
- Text blocks for multi-line SQL and documentation
- Constructor injection with `private final` fields
- Flyway for all database schema changes

**Rationale**: Modern language features improve code readability, safety, and maintainability while reducing boilerplate.

## Testing Strategy

### Test Pyramid Approach

This project implements a comprehensive test pyramid strategy that ensures quality at multiple levels while optimizing test execution speed and feedback cycles:

```
                    🔒 Security Testing (OWASP ZAP)
                   ┌─────────────────────────────────┐
                   │   End-to-End Security Scans     │
                   └─────────────────────────────────┘
                  ⚡ Performance Testing (k6)
                ┌───────────────────────────────────────┐
                │     Load, Stress, Spike Testing       │
                └───────────────────────────────────────┘
              🥒 Component Testing (Cucumber Java BDD)
            ┌─────────────────────────────────────────────┐
            │   Complete Application Behavior Testing     │
            │   All Internal Components Wired Together    │
            └─────────────────────────────────────────────┘
          🔗 Integration Testing (Narrow Integration)
        ┌───────────────────────────────────────────────────┐
        │   Single Unit + External Dependency Testing       │
        │   Specmatic (REST/Kafka) | TestContainers (DB)    │
        └───────────────────────────────────────────────────┘
      📋 Contract Testing (Specmatic)
    ┌─────────────────────────────────────────────────────────┐
    │          OpenAPI Specification Validation               │
    │         Controller Layer Only + Mocked Services         │
    └─────────────────────────────────────────────────────────┘
  🧪 Unit Testing (JUnit 5 + Spring Boot Test)
┌───────────────────────────────────────────────────────────────┐
│              Business Logic + Service Layer Testing           │
│                    Fast, Isolated, Deterministic              │
└──────---──────────────────────────────────────────────────────┘
```

### Testing Layer Responsibilities

**🧪 Unit Tests (Base Layer)**
- **Purpose**: Test business logic in isolation with maximum speed and reliability
- **Scope**: Individual methods, classes, and service layer components
- **Dependencies**: Mocked using Mockito or Spring Boot Test slices
- **Execution**: Milliseconds per test, run on every code change
- **Coverage**: 80%+ of service layer business logic

**📋 Contract Tests (API Validation)**
- **Purpose**: Validate OpenAPI specifications at controller boundaries only
- **Scope**: REST API endpoints with request/response validation
- **Dependencies**: Service layer mocked, external services ignored
- **Execution**: Seconds per test suite, validates API contracts
- **Tools**: Specmatic with JUnit integration

**🔗 Integration Tests (External Boundaries)**
- **Purpose**: Test single units interacting with ONE external dependency
- **Scope**: Repository-Database, Service-ExternalAPI, Producer-Kafka
- **Dependencies**: One real external dependency, others mocked
- **Execution**: Seconds to minutes, validates integration points
- **Tools**: Specmatic virtualisation (REST/Kafka), TestContainers (PostgreSQL)

**🥒 Component Tests (Complete Behavior)**
- **Purpose**: Validate complete application behavior using business scenarios
- **Scope**: Full Spring Boot application with ALL internal components wired
- **Dependencies**: External services stubbed, database real via TestContainers
- **Execution**: Minutes per test suite, validates business workflows
- **Tools**: Cucumber Java BDD with shared test scaffolding

**⚡ Performance Tests (Non-Functional)**
- **Purpose**: Validate response times, throughput, and scalability requirements
- **Scope**: Complete application under load with realistic data volumes
- **Dependencies**: Same as component tests but with performance data sets
- **Execution**: Minutes to hours, validates performance SLAs
- **Tools**: k6 load testing with TestContainers PostgreSQL

**🔒 Security Tests (Security Validation)**
- **Purpose**: Validate OWASP compliance and security vulnerability detection
- **Scope**: Complete application with security-focused scanning
- **Dependencies**: Same as component tests with security test configurations
- **Execution**: Minutes to hours, validates security requirements
- **Tools**: OWASP ZAP automated security scanning

### Test Pyramid Benefits

**Speed Optimization**: Tests become slower but more comprehensive as you move up the pyramid
**Feedback Quality**: Fast unit tests catch logic errors, higher levels catch integration issues
**Cost Efficiency**: Shared test scaffolding (IsolationTestApplication) for component/performance/security layers
**Risk Mitigation**: Multiple validation layers ensure quality at different architectural boundaries
**Maintenance Balance**: More unit tests (fast/cheap) vs fewer end-to-end tests (slow/expensive)

## Technology Stack Requirements

All features MUST use the approved technology stack:

**Core Framework**: Spring Boot 3.5.7 with Java 21 on Gradle 8.x build system
**Architecture**: Spring Modulith 1.4.4 for modular monolith with event-driven communication
**Database**: PostgreSQL with PostGIS for geospatial data, Flyway for migrations
**Messaging**: Apache Kafka via Spring Kafka and Spring Modulith integration
**API Design**: OpenAPI 3.0 specification-first design, Specmatic for contract testing
**Contract Testing**: Specmatic for consumer/producer driven contracts with virtualised stubs
**Performance Testing**: k6 for load testing, stress testing, and performance regression validation with TestContainers PostgreSQL in src/test/performance
**Component Testing**: Cucumber Java for BDD component testing with shared test scaffolding using Specmatic virtualisation and TestContainers
**Testing**: JUnit 5, Testcontainers (PostgreSQL for integration and performance testing), Specmatic (REST/Kafka mocks), Spring Boot Test, Spring Modulith Test, Cucumber Java
**Code Quality**: Constructor injection, JSR-380 validation, SLF4J logging
**Documentation**: OpenAPI 3.0 specification, Spring Modulith generated module docs

## Testing Strategy Directory Structure

All testing follows this standardized directory structure:

```
src/test/
├── performance/                              # k6 performance tests
│   ├── tests/smoke/                         # Smoke test scripts
│   ├── tests/load/                          # Load test scripts  
│   ├── tests/stress/                        # Stress test scripts
│   └── utils/                               # k6 utilities and helpers
├── resources/
│   ├── component/                           # Component-specific resources
│   │   ├── features/{domain}/              # Gherkin feature files by domain
│   │   ├── application-component-test.yaml # Component test profile
│   │   └── component-test-data.sql        # Component test data
│   ├── isolation/                          # Shared test resources
│   │   ├── application-isolation-test.yaml # Shared test profile
│   │   └── performance-test-data.sql      # Database setup script
│   └── specmatic.yaml                     # Shared Specmatic configuration
└── java/
    ├── component/                          # Component test Java code
    │   ├── ComponentTestRunner.java        # Cucumber test runner
    │   ├── ComponentTestBase.java          # Spring Boot test context
    │   ├── steps/                          # Step definitions
    │   └── hooks/                          # Database & service hooks
    ├── isolation/                          # Shared test scaffolding
    │   ├── IsolationTestApplication.java   # Shared Spring Boot app
    │   ├── IsolationTestConfiguration.java # Shared configurations
    │   ├── ExternalServiceConfiguration.java # Specmatic/TestContainers setup
    │   └── TestSecurityConfiguration.java # Security config
    └── contract/                           # Contract-only test scaffolding
        ├── ContractTestApplication.java    # Contract test Spring Boot app
        ├── ContractTestConfiguration.java  # Contract test configurations
        └── TestSecurityConfiguration.java # Contract security config
```

**Directory Rules**:
- All Java files under `src/test/java/{package}/`
- All resources (YAML, feature files, SQL) under `src/test/resources/{package}/`
- Contract testing uses dedicated `ContractTestApplication` with mocked services
- Component/Performance/Security testing shares `IsolationTestApplication` with real services
- k6 performance scripts organized by test type in `src/test/performance/`

Deviation from this stack requires explicit architectural decision record (ADR) with justification.

## Development Workflow

**AI-Augmented Development**: GitHub Copilot configuration provides comprehensive guidance
- Use `.github/instructions/*.md` files for development standards
- Leverage `.github/prompts/*.md` for common tasks (component setup, testing, migrations)
- Apply `.github/agents/*.md` for specialized workflows (architecture, review, debugging)

**Module Development Process**:
1. Define OpenAPI specification BEFORE any implementation begins
2. Define module boundaries following domain-driven design principles
3. Implement contract tests using Specmatic with external examples
4. Implement public service interfaces before internal implementations
5. Use events for cross-module communication - never direct dependencies
6. Write narrow integration tests using Specmatic virtualisation (REST/Kafka) or Testcontainers (PostgreSQL)
7. Write BDD component tests using Cucumber Java to validate complete application behavior with all internal components wired
8. Write k6 performance tests for critical API endpoints
9. Write module verification tests to validate boundaries
10. Generate module documentation using Spring Modulith tooling

**Quality Gates**:
- Git hooks MUST pass all pre-commit, pre-push, and commit-msg validations
- Secrets scanning MUST detect no secrets using Gitleaks with comprehensive rule configuration
- Code formatting MUST conform to Spotless standards with Google Java Format and automatic application
- Static analysis MUST pass PMD and Checkstyle validation without violations
- Commit messages MUST follow Conventional Commits format validated by Commitizen
- All builds MUST pass module boundary verification
- Contract tests MUST pass Specmatic validation against OpenAPI specifications at controller layer only
- BDD component tests MUST pass using Cucumber Java testing complete application behavior with all internal components
- Narrow integration tests MUST validate single units interacting with external dependencies
- Test coverage MUST exceed 80% for service layers
- Security scans MUST pass OWASP compliance checks
- k6 performance tests MUST meet sub-200ms P95 response time targets for critical endpoints
- k6 load tests MUST demonstrate 1000+ concurrent users without degradation using TestContainers PostgreSQL
- Database performance MUST be validated with TestContainers using production-like data volumes
- Database migrations MUST be backward compatible
- API implementations MUST conform to OpenAPI specifications

## Git Hooks Quality Strategy (NON-NEGOTIABLE)

Automated quality enforcement through Gradle-native Git hooks with multi-stage execution:
- **Pre-commit stage**: Secrets scanning (Gitleaks), code formatting (Spotless), contract validation - execution < 30 seconds
- **Pre-push stage**: Static analysis (PMD, Checkstyle), comprehensive testing, build validation - execution 2-5 minutes  
- **Commit-msg stage**: Conventional commit format enforcement (Commitizen), issue linking validation - execution < 5 seconds
- **Gradle integration**: Native build system integration, incremental execution, cross-platform consistency
- **Zero dependencies**: No external frameworks required beyond Gradle and Git, simplified onboarding

**Quality Tools Integration**:
- **Spotless**: Automatic code formatting with Google Java Format and import organization
- **Gitleaks**: Comprehensive secrets scanning with Spring Boot patterns and false positive management
- **PMD**: Static analysis for code quality issues, complexity metrics, and best practice violations
- **Checkstyle**: Code style validation with comprehensive rule enforcement
- **Commitizen**: Conventional commit message format validation and issue linking

**Rationale**: Gradle-native hooks with industry-standard tools ensure consistent execution across all development environments without additional tooling requirements while providing immediate quality feedback and preventing quality debt accumulation.

## Governance

This constitution supersedes all other development practices and is enforced through:

**Automated Enforcement**:
- Git hooks validate quality standards at commit/push time using Gradle-native approach with Spotless, Gitleaks, PMD, Checkstyle, and Commitizen
- Gradle build fails if module boundaries are violated or static analysis violations detected
- CI/CD pipeline blocks deployment if tests fail or coverage drops below 80%
- Security scanning integrated into build process and Git hooks via Gitleaks
- Performance fitness functions validate response time requirements

**Review Process**:
- All code changes MUST be reviewed using `.github/chatmodes/reviewer.chatmode.md` standards
- Architecture changes require ADR documentation following established template
- New modules require architecture team approval and alignment with constitution

**Amendment Process**:
- Constitution changes follow semantic versioning (MAJOR.MINOR.PATCH)
- MAJOR: Backward incompatible changes requiring migration
- MINOR: New principles or enhanced guidance
- PATCH: Clarifications and refinements
- All amendments documented with rationale and migration guidance

**Compliance Reviews**:
- Monthly architecture reviews validate adherence to Spring Modulith principles
- Quarterly security audits ensure OWASP compliance maintenance
- Performance reviews validate fitness function effectiveness
- Constitution effectiveness reviewed after each major feature delivery

Use `.github/copilot-instructions.md` for runtime development guidance and `.github/instructions/*.md` for detailed implementation standards.

**Version**: 1.0.0 | **Ratified**: 2025-11-09 | **Last Amended**: 2025-11-09
