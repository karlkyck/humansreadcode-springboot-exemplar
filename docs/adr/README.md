# Architecture Decision Records

This directory contains Architecture Decision Records (ADRs) for the Spot application. ADRs document significant architectural decisions with their context, reasoning, and consequences.

## ADR Index

| ADR | Status | Date | Title |
|-----|--------|------|-------|
| [ADR-001](001-spring-modulith-architecture.md) | Accepted | 2025-11-09 | Adopt Spring Modulith for Modular Monolith Architecture |
| [ADR-002](002-postgresql-postgis-geospatial.md) | Accepted | 2025-11-09 | Use PostgreSQL with PostGIS for Geospatial Data |
| [ADR-003](003-module-structure-design.md) | Accepted | 2025-11-09 | Define Module Structure for Spot Application |

## ADR Process

1. **When to create an ADR**: For any architectural decision that affects system structure, technology choices, or cross-cutting concerns
2. **ADR lifecycle**: Proposed → Accepted → (optionally) Deprecated → Superseded
3. **Review process**: ADRs should be reviewed by the development team before acceptance
4. **Storage**: ADRs are stored in version control alongside code

## Template

Use the [ADR template](template.md) for creating new Architecture Decision Records.