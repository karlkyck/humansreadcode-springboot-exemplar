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

### V. Modern Java Standards
Java 21 features and Spring Boot 3.5.7 best practices mandatory:
- Records for DTOs and immutable data structures
- Pattern matching and sealed classes for domain modeling
- Text blocks for multi-line SQL and documentation
- Constructor injection with `private final` fields
- Flyway for all database schema changes

**Rationale**: Modern language features improve code readability, safety, and maintainability while reducing boilerplate.

## Technology Stack Requirements

All features MUST use the approved technology stack:

**Core Framework**: Spring Boot 3.5.7 with Java 21 on Gradle 8.x build system
**Architecture**: Spring Modulith 1.4.4 for modular monolith with event-driven communication
**Database**: PostgreSQL with PostGIS for geospatial data, Flyway for migrations
**Messaging**: Apache Kafka via Spring Kafka and Spring Modulith integration
**Testing**: JUnit 5, Testcontainers, Spring Boot Test, Spring Modulith Test
**Code Quality**: Constructor injection, JSR-380 validation, SLF4J logging
**Documentation**: OpenAPI 3.0 specification, Spring Modulith generated module docs

Deviation from this stack requires explicit architectural decision record (ADR) with justification.

## Development Workflow

**AI-Augmented Development**: GitHub Copilot configuration provides comprehensive guidance
- Use `.github/instructions/*.md` files for development standards
- Leverage `.github/prompts/*.md` for common tasks (component setup, testing, migrations)
- Apply `.github/chatmodes/*.md` for specialized workflows (architecture, review, debugging)

**Module Development Process**:
1. Define module boundaries following domain-driven design principles
2. Implement public service interfaces before internal implementations
3. Use events for cross-module communication - never direct dependencies
4. Write module verification tests to validate boundaries
5. Generate module documentation using Spring Modulith tooling

**Quality Gates**:
- All builds MUST pass module boundary verification
- Test coverage MUST exceed 80% for service layers
- Security scans MUST pass OWASP compliance checks
- Performance tests MUST meet sub-200ms response time targets
- Database migrations MUST be backward compatible

## Governance

This constitution supersedes all other development practices and is enforced through:

**Automated Enforcement**:
- Gradle build fails if module boundaries are violated
- CI/CD pipeline blocks deployment if tests fail or coverage drops below 80%
- Security scanning integrated into build process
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
