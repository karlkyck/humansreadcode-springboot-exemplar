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

## Secrets Scanning with Gitleaks

### Overview

Gitleaks is integrated into the Git hooks strategy to prevent secrets from being committed to the repository. It provides comprehensive scanning for various secret patterns including API keys, passwords, tokens, and credentials.

### Gitleaks Configuration

**Configuration File**: `.gitleaks.toml`

```toml
# .gitleaks.toml
title = "Spring Boot Exemplar Secrets Detection"

[extend]
useDefault = true

# Custom rules for Spring Boot applications
[[rules]]
description = "Spring Datasource Password"
id = "spring-datasource-password"
regex = '''spring\.datasource\.password\s*[=:]\s*["'][^"']{3,}["']'''
secretGroup = 1
severity = "high"
keywords = ["spring.datasource.password", "password"]

[[rules]]
description = "JWT Secret Key"
id = "jwt-secret"
regex = '''jwt\.secret\s*[=:]\s*["'][^"']{16,}["']'''
secretGroup = 1
severity = "high"
keywords = ["jwt.secret", "jwt_secret"]

[[rules]]
description = "AWS Access Key"
id = "aws-access-key"
regex = '''AKIA[0-9A-Z]{16}'''
secretGroup = 0
severity = "critical"
keywords = ["aws", "akia"]

[[rules]]
description = "Database Connection String with Password"
id = "database-connection"
regex = '''jdbc:[^:]+://[^:]+:[^@]+@[^/]+'''
secretGroup = 0
severity = "medium"
keywords = ["jdbc", "password"]

[[rules]]
description = "Generic API Key Pattern"
id = "api-key-pattern"
regex = '''[aA][pP][iI][-_]?[kK][eE][yY]\s*[=:]\s*["'][^"']{12,}["']'''
secretGroup = 1
severity = "high"
keywords = ["api-key", "api_key", "apikey"]

# Allowlist for false positives
[allowlist]
description = "Allowlist for test files and documentation"
paths = [
  ".*_test\\.java$",
  ".*Test\\.java$", 
  ".*/test/.*",
  ".*TestConfiguration\\.java$",
  "README\\.md$",
  ".*\\.example$",
  ".*\\.template$",
  ".*/instructions/.*\\.md$",
  ".*/prompts/.*\\.md$"
]

# Allow specific patterns in test contexts
regexes = [
  "test[-_]?password",
  "example[-_]?key",
  "dummy[-_]?token",
  "fake[-_]?secret"
]

# Historical commits that contain false positives
commits = []
```

### Git Hooks Integration

**Gradle Task Configuration**:
```gradle
// Gitleaks secrets scanning task
task secretsCheck(type: Exec) {
    description = 'Scan for secrets using Gitleaks'
    group = 'git hooks'
    
    commandLine 'gitleaks', 'detect', '--source', '.', '--verbose'
    ignoreExitValue = false
}

// Pre-commit quality checks including secrets scanning
task preCommitChecks {
    description = 'Fast quality checks for pre-commit'
    group = 'git hooks'
    
    dependsOn 'secretsCheck'
    dependsOn 'spotlessCheck'
    dependsOn 'testContract'
}
```

### False Positive Management

**Temporary Bypass**:
```bash
# Skip all hooks for specific commit (emergency only)
git commit --no-verify -m "Emergency fix - hooks bypassed"

# Run manual scan to verify
./gradlew secretsCheck
```

**Permanent Allowlist**:
```toml
# Add to .gitleaks.toml allowlist section
[allowlist]
paths = [
  "src/test/resources/test-data.sql",  # Test data with dummy secrets
  "docs/api-examples.md"               # Documentation with example keys
]

regexes = [
  "test_api_key_12345",               # Specific test key pattern
  "dummy_jwt_token_.*"                # Test JWT tokens
]
```

**Baseline for Historical Issues**:
```bash
# Create baseline to ignore existing issues
gitleaks detect --baseline-path .gitleaks-baseline.json

# Add baseline to Gradle task configuration
task secretsCheck(type: Exec) {
    commandLine 'gitleaks', 'detect', '--baseline-path', '.gitleaks-baseline.json'
}
```

### OWASP Compliance Integration

**OWASP Top 10 Alignment**:

**A02: Cryptographic Failures Prevention**:
- Detect hardcoded encryption keys and passwords
- Identify weak cryptographic implementations
- Scan for exposed SSL/TLS certificates

**A05: Security Misconfiguration Prevention**:
- Detect default credentials in configuration files
- Identify exposed debug tokens and API keys
- Scan for configuration secrets

**A07: Identification and Authentication Failures**:
- Prevent hardcoded authentication credentials
- Detect session tokens and JWT secrets
- Identify OAuth client secrets

### Spring Boot Specific Patterns

**Application Properties Scanning**:
```yaml
# Secure configuration examples
spring:
  datasource:
    url: ${DB_URL}                    # Environment variable
    username: ${DB_USERNAME}          # Environment variable  
    password: ${DB_PASSWORD}          # Environment variable - NOT hardcoded

jwt:
  secret: ${JWT_SECRET_KEY}          # Environment variable - NOT hardcoded
  
external:
  api:
    key: ${EXTERNAL_API_KEY}         # Environment variable - NOT hardcoded
```

**Detection Rules for Configuration**:
```toml
[[rules]]
description = "Spring Boot Application Properties Secrets"
id = "spring-properties-secrets" 
regex = '''(?i)(password|secret|key|token)\s*[=:]\s*[^$\s][^\s]*'''
path = '''application.*\.(yml|yaml|properties)$'''
severity = "high"
```

### Development Workflow Integration

**IDE Integration**:
```bash
# Add Gitleaks as external tool in IntelliJ IDEA
# Tools -> External Tools -> Add:
# Name: Gitleaks Scan
# Program: gitleaks
# Arguments: detect --source $ProjectFileDir$ --verbose
# Working Directory: $ProjectFileDir$
```

**CI/CD Integration**:
```yaml
# .github/workflows/security.yml
name: Security Scanning
on: [push, pull_request]

jobs:
  secrets-scan:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
        with:
          fetch-depth: 0  # Full history for comprehensive scan
      - uses: gitleaks/gitleaks-action@v2
        env:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
          GITLEAKS_LICENSE: ${{ secrets.GITLEAKS_LICENSE }}
```

### Monitoring and Reporting

**Scan Reports**:
```bash
# Generate detailed report
gitleaks detect --report-path gitleaks-report.json --report-format json

# Generate SARIF format for GitHub Security tab
gitleaks detect --report-path gitleaks-report.sarif --report-format sarif
```

**Security Metrics**:
- Number of secrets detected per scan
- False positive rate monitoring  
- Time to remediation tracking
- Coverage of secret patterns

### Incident Response

**Secret Detection Response**:
1. **Immediate**: Stop the commit, don't push to remote
2. **Assess**: Determine if secret is real or false positive
3. **Rotate**: If real secret, immediately rotate/revoke it
4. **Clean**: Remove secret from code and commit history if necessary
5. **Update**: Add pattern to allowlist if false positive

**History Cleaning (if needed)**:
```bash
# Use BFG Repo Cleaner for history rewriting
java -jar bfg-1.14.0.jar --replace-text passwords.txt my-repo.git
cd my-repo.git
git reflog expire --expire=now --all && git gc --prune=now --aggressive
```

### Best Practices

**Prevention**:
- Use environment variables for all sensitive configuration
- Implement `@ConfigurationProperties` for type-safe configuration binding
- Never commit `.env` files or local configuration with secrets
- Use Spring Profiles for environment-specific configuration
- Implement proper secret rotation policies

**Configuration Security**:
```java
// Secure configuration binding
@ConfigurationProperties(prefix = "external.api")
public record ExternalApiProperties(
    String baseUrl,
    String apiKey    // Injected from environment: EXTERNAL_API_APIKEY
) {}

// Usage in service
@Service
public class ExternalApiService {
    private final ExternalApiProperties properties;
    
    public ExternalApiService(ExternalApiProperties properties) {
        this.properties = properties;
    }
    
    // Use properties.apiKey() - never hardcoded
}
```

**Testing with Secrets**:
```java
// Use test-specific configuration
@TestPropertySource(properties = {
    "external.api.key=test-api-key-12345",  # gitleaks:allow
    "jwt.secret=test-jwt-secret-for-testing" # gitleaks:allow
})
class ExternalApiServiceTest {
    // Tests with dummy secrets
}
```

This comprehensive secrets scanning strategy ensures OWASP compliance while maintaining developer productivity through intelligent pattern detection and false positive management.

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