# Data Model - Spot Management

## Entities

### Spot
- id: UUID (PK)
- name: String (required, 1..100)
- description: Text (optional, up to 2000)
- shortDescription: String (optional, up to 255)
- latitude: Double (required, range -90..90)
- longitude: Double (required, range -180..180)
- location: geography(Point, 4326) (derived from lat/lng)
- createdAt: Instant (server-generated)

### Search Projection (DB-calculated)
- id: UUID
- name: String
- shortDescription: String
- latitude: Double
- longitude: Double
- distanceMeters: Double (computed by PostGIS `ST_Distance` on `geography`) 

## Relationships
- None in MVP. Future links to categories/tags/users possible.

## Validation Rules
- name: non-empty, trimmed, length <= 100
- latitude: -90 <= lat <= 90
- longitude: -180 <= lng <= 180
- shortDescription: length <= 255; description length <= 2000

## State Transitions
- Created → Retrieved; update/delete deferred (not in MVP).

## Indexes
- GIST index on `location`
- BTree indexes on `createdAt` and `name` (optional)

## Notes
- Store both `lat/lng` and `location` to balance operational simplicity and geospatial performance.
- Distance must be computed in the database (PostGIS) and returned by repository queries; application code will not calculate geodesic distances.
