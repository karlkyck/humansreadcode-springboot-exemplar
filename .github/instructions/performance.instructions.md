---
applyTo: "**/*.java,**/*.sql"
description: "Performance optimization guidelines for Spring Boot applications"
---

# Performance Guidelines

## Database Performance

### JPA Optimization

- Use `@Query` with JPQL for complex queries instead of method queries
- Implement pagination with `Pageable` for large datasets
- Use `@EntityGraph` to control fetch strategies
- Avoid N+1 queries by using appropriate fetch types
- Use projection interfaces for read-only queries

### Query Optimization

- Create database indexes for frequently queried columns
- Use composite indexes for multi-column queries
- Analyze query execution plans regularly
- Avoid `SELECT *` queries in production code
- Use batch operations for bulk inserts/updates

### Connection Management

- Configure connection pool sizes appropriately
- Use connection pool monitoring
- Implement connection timeout settings
- Use read replicas for read-heavy operations

## Application Performance

### Caching Strategy

- Use Spring Cache for frequently accessed data
- Implement cache eviction strategies
- Use Redis or Hazelcast for distributed caching
- Cache expensive computations and external API calls
- Monitor cache hit ratios

### Asynchronous Processing

- Use `@Async` for long-running operations
- Implement event-driven architecture with Spring Modulith
- Use CompletableFuture for parallel processing
- Configure thread pools appropriately
- Avoid blocking operations in request threads

### Memory Management

- Monitor heap usage and garbage collection
- Use object pooling for expensive objects
- Avoid memory leaks in event listeners
- Use weak references for caches when appropriate
- Profile memory usage regularly

## Spring Boot Optimization

### Startup Performance

- Use lazy initialization where appropriate
- Minimize bean creation during startup
- Use conditional bean creation with `@ConditionalOnProperty`
- Optimize classpath scanning
- Use GraalVM native image for faster startup

### HTTP Performance

- Enable HTTP/2 support
- Use compression for responses
- Implement proper HTTP caching headers
- Use CDN for static resources
- Optimize JSON serialization/deserialization

### Monitoring

- Use Micrometer for application metrics
- Monitor JVM metrics (heap, CPU, threads)
- Track business metrics and SLA compliance
- Use APM tools for performance monitoring
- Implement health checks for dependencies

## Kafka Performance

### Producer Optimization

- Configure batch size and linger time appropriately
- Use async sending for high throughput
- Implement proper error handling and retries
- Monitor producer metrics

### Consumer Optimization

- Configure fetch sizes for optimal throughput
- Use manual commit for better control
- Implement proper offset management
- Scale consumers based on partition count

## Testing Performance

- Use k6 for load testing, stress testing, and performance validation
- Implement smoke tests for every API endpoint
- Create load tests that simulate realistic usage patterns
- Use stress tests to find system breaking points
- Mock external dependencies or use dedicated test instances
- Profile application performance under load
- Set up continuous performance testing in CI/CD pipeline

## Deployment Performance

- Use appropriate JVM flags for production
- Configure garbage collector for workload
- Use container resource limits appropriately
- Implement proper load balancing
- Use blue-green deployment for zero downtime