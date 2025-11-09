<!-- Based on: https://github.com/github/awesome-copilot/blob/main/instructions/security-and-owasp.instructions.md -->
---
applyTo: "**/*.java,**/*.yaml,**/*.yml"
description: "Security best practices based on OWASP guidelines for Spring Boot applications"
---

# Security Guidelines

## OWASP Top 10 Compliance

### A01: Broken Access Control

- Use Spring Security for authentication and authorization
- Implement method-level security with `@PreAuthorize`
- Follow principle of least privilege
- Validate user permissions for every resource access
- Use role-based and resource-based access control

### A02: Cryptographic Failures

- Use BCrypt for password hashing with proper salt rounds
- Never store passwords in plain text
- Use HTTPS for all communications
- Encrypt sensitive data at rest using AES-256
- Store secrets in environment variables or secret management systems

### A03: Injection

- Always use parameterized queries with JPA/JDBC
- Never concatenate user input into SQL strings
- Validate and sanitize all input data
- Use `@Valid` and custom validation annotations
- Escape output in templates to prevent XSS

### A05: Security Misconfiguration

- Disable debug mode in production
- Set appropriate security headers (CSP, HSTS, X-Frame-Options)
- Use secure session configuration
- Configure CORS properly for API endpoints
- Enable actuator security for production

### A06: Vulnerable Components

- Keep dependencies up to date
- Run security scans with `./gradlew dependencyCheckAnalyze`
- Review new dependencies for security issues
- Use Snyk or similar tools for vulnerability scanning

### A07: Authentication Failures

- Implement account lockout after failed attempts
- Use strong password policies
- Implement proper session management
- Use secure cookie attributes (HttpOnly, Secure, SameSite)
- Implement proper logout functionality

### A08: Software Integrity Failures

- Avoid deserializing untrusted data
- Use JSON over Java serialization
- Validate data integrity with checksums
- Implement proper input validation

### A09: Logging Failures

- Log security-relevant events
- Never log sensitive information (passwords, tokens)
- Implement proper log monitoring
- Use structured logging for security analysis
- Set appropriate log levels for production

### A10: Server-Side Request Forgery

- Validate and whitelist URLs for external requests
- Use allowlists for permitted domains
- Implement network segmentation
- Validate redirect URLs

## Spring Boot Specific Security

### Configuration Security

- Use `@ConfigurationProperties` for type-safe configuration
- Never hardcode secrets in application properties
- Use Spring Profiles for environment-specific settings
- Secure actuator endpoints appropriately

### Data Access Security

- Use Spring Security with JPA for row-level security
- Implement audit trails for sensitive operations
- Use database connection pooling securely
- Implement proper transaction boundaries

### Event Security

- Validate event payloads in Spring Modulith
- Implement event authentication for Kafka
- Use encrypted channels for sensitive events
- Log security-relevant events appropriately

### Testing Security

- Include security tests in test suite
- Test authentication and authorization scenarios
- Use security-focused integration tests
- Test input validation and sanitization

## Implementation Guidelines

- Always validate input at service boundaries
- Use Spring Security's built-in protection mechanisms
- Implement proper error handling without information disclosure
- Use secure random generators for tokens and IDs
- Implement rate limiting for API endpoints
- Use HTTPS-only cookies in production
- Implement proper CSRF protection for forms
- Use Content Security Policy headers
- Validate file uploads thoroughly
- Implement proper session timeout