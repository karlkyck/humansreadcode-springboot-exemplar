# Research Summary - Spot Management

## Decisions

- Geospatial Search: Use PostGIS `geography` type with `ST_DWithin` for accurate radius search on a spherical model; order by `ST_Distance` for proximity.
- Pagination: Default `limit=50`, `offset`-based with optional `page/size` query; include reasonable max (e.g., 200) to protect performance.
- Validation & Error Model: Adopt standardized error schema: `{ error, message, timestamp, details[] }`; use JSR-380 for validation.
- IDs: Use UUIDs for `Spot` identifiers to avoid predictability and simplify distribution.
- Coordinates: Store as `geography(Point, 4326)` plus denormalized latitude/longitude numeric columns for simple reads and debugging.
- OpenAPI First: Define contracts before implementation; examples curated for create, get, and search.
- Events: Publish `SpotCreated` as immutable record; handlers idempotent. Externalized events can be added later.
- Security (MVP): Endpoints public for MVP; add authentication later. Note NEEDS CLARIFICATION for production.

## Rationale

- PostGIS `geography` gives accurate geodesic computations and leverages spatial indexes, meeting performance goals and SC-007 accuracy.
- UUIDs fit distributed use-cases and simplify client-side caching.
- Standard error schema improves consumer experience and aligns with contract testing.
- Pagination caps prevent excessive memory and CPU under large radii.

## Alternatives Considered

- Haversine in application layer: simpler but less efficient and harder to index; rejected due to performance/scalability.
- Using only numeric lat/lng: acceptable for CRUD, insufficient for radius search with accuracy requirements.
- Sequential IDs: simpler, but weaker for public APIs; UUID preferred.
- Auth required from start: adds friction to MVP delivery; deferred with explicit note and future ADR.
