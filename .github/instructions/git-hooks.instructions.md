---
applyTo: "**/*"
description: "Git hooks strategy with pre-commit framework for quality automation"
---

# Git Hooks Strategy

## Overview

This project uses Gradle-native Git hooks to implement a comprehensive multi-stage quality enforcement strategy. By leveraging Gradle tasks and build automation, we eliminate external dependencies while providing consistent cross-platform execution and seamless integration with the existing build system.

## Gradle-Native Architecture

### Installation and Setup

**No additional installation required** - Git hooks are managed entirely through Gradle:
```bash
# One-time setup (automatically runs on project configuration)
./gradlew installGitHooks

# Verify installation
ls -la .git/hooks/
```

### Gradle Configuration Structure

Add Git hooks configuration to `build.gradle`:

```gradle
// Git Hooks Configuration
ext {
    gitHooksDir = file('.git/hooks')
    projectHooksDir = file('gradle/git-hooks')
}

// Install Git hooks task
task installGitHooks(type: Copy) {
    description = 'Install Git hooks'
    group = 'git hooks'
    
    from projectHooksDir
    into gitHooksDir
    fileMode = 0755
    
    doLast {
        println "✅ Git hooks installed successfully"
    }
}

// Secrets scanning with Gitleaks
task secretsCheck(type: Exec) {
    description = 'Scan for secrets using Gitleaks'
    group = 'git hooks'
    
    commandLine 'gitleaks', 'detect', '--source', '.', '--verbose'
    ignoreExitValue = false
}

// Code formatting with Spotless
task formatCheck(type: Task) {
    description = 'Check code formatting with Spotless'
    group = 'git hooks'
    
    dependsOn 'spotlessCheck'
}

task formatApply(type: Task) {
    description = 'Apply code formatting with Spotless'
    group = 'git hooks'
    
    dependsOn 'spotlessApply'
}

// Static analysis with PMD
task codeQualityCheck(type: Task) {
    description = 'Run PMD static analysis'
    group = 'git hooks'
    
    dependsOn 'pmdMain', 'pmdTest'
}

// Code style with Checkstyle
task codeStyleCheck(type: Task) {
    description = 'Run Checkstyle code style validation'
    group = 'git hooks'
    
    dependsOn 'checkstyleMain', 'checkstyleTest'
}

// Commit message validation
task commitMsgCheck(type: Exec) {
    description = 'Validate commit message format'
    group = 'git hooks'
    
    commandLine 'bash', '-c', '''#!/bin/bash
        commit_regex="^(feat|fix|docs|style|refactor|test|chore)(\\(.+\\))?!?: .{1,50}"
        if ! grep -qE "$commit_regex" "$1"; then
            echo "❌ Invalid commit message format"
            echo "Expected: type(scope): description"
            echo "Example: feat(auth): add user authentication"
            exit 1
        fi
    ''', args[0] ?: '.git/COMMIT_EDITMSG'
    ignoreExitValue = false
}
        
  # Code formatting with Spotless
  - repo: local
    hooks:
      - id: spotless-check
        name: Spotless format check
        description: Check code formatting with Spotless
        entry: ./gradlew spotlessCheck
        language: system
        pass_filenames: false
        files: \.(java|kt|kts|gradle)$
        
  # Static analysis tools
  - repo: local
    hooks:
      - id: pmd
        name: PMD static analysis
        description: Run PMD static analysis
        entry: ./gradlew pmdMain pmdTest
        language: system
        pass_filenames: false
        files: \.java$
        
      - id: checkstyle
        name: Checkstyle code style
        description: Run Checkstyle analysis
        entry: ./gradlew checkstyleMain checkstyleTest
        language: system
        pass_filenames: false
        files: \.java$
        
      - id: spotbugs
        name: SpotBugs bug detection
        description: Run SpotBugs analysis
        entry: ./gradlew spotbugsMain spotbugsTest
        language: system
        pass_filenames: false
        files: \.java$

# Performance optimization
default_install_hook_types: [pre-commit, commit-msg, pre-push]
default_stages: [commit, manual]
minimum_pre_commit_version: 3.0.0

# Execution configuration
ci:
  autofix_commit_msg: |
    [pre-commit.ci] auto fixes from pre-commit hooks
    
    for more information, see https://pre-commit.ci
  skip: [pmd, checkstyle, spotbugs]  # Skip heavy analysis in CI pre-commit
```

## Multi-Stage Execution Strategy

### Stage 1: Pre-Commit (Fast Quality Checks)

**Purpose**: Catch common issues quickly before commit
**Execution Time**: < 30 seconds
**Scope**: Changed files only

**Tools Executed**:
- **Gitleaks**: Secrets scanning for immediate security feedback
- **Spotless**: Code formatting validation and auto-fixing
- **Contract Tests**: Fast API contract validation

**Gradle Configuration**:
```gradle
// Pre-commit quality checks
task preCommitChecks {
    description = 'Fast quality checks for pre-commit'
    group = 'git hooks'
    
    dependsOn 'spotlessCheck'
    dependsOn 'secretsCheck'
    dependsOn 'testContract'
    
    doLast {
        println "✅ Pre-commit checks passed"
    }
}
```

### Stage 2: Pre-Push (Comprehensive Analysis)

**Purpose**: Run comprehensive quality checks before sharing code
**Execution Time**: 2-5 minutes
**Scope**: All changed files in push

**Tools Executed**:
- **PMD**: Static analysis for code quality issues
- **Checkstyle**: Comprehensive style validation
- **SpotBugs**: Bug pattern detection
- **Unit Tests**: Fast test suite execution
- **Integration Tests**: Component and integration validation

**Gradle Configuration**:
```gradle
// Pre-push comprehensive checks
task prePushChecks {
    description = 'Comprehensive checks for pre-push'
    group = 'git hooks'
    
    dependsOn 'check'
    dependsOn 'codeQualityCheck'
    dependsOn 'codeStyleCheck'
    dependsOn 'testIntegration'
    dependsOn 'testComponent'
    dependsOn 'flywayValidate'
    
    doLast {
        println "✅ Pre-push checks passed"
    }
}
```

## Tool Integration

### Spotless Configuration

**Purpose**: Automatic code formatting with Google Java Format
**Configuration**: `build.gradle` integration

```gradle
// build.gradle
plugins {
    id 'com.diffplug.spotless' version '6.22.0'
}

spotless {
    java {
        googleJavaFormat()
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
        
        // Custom formatting rules
        custom 'noWildcardImports', {
            if (it.contains('*;\n')) {
                throw new AssertionError('No wildcard imports allowed')
            }
        }
    }
    
    gradle {
        greclipse()
    }
}
```

### Gitleaks Configuration

**Purpose**: Comprehensive secrets scanning for Spring Boot applications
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

# Allowlist for false positives
[allowlist]
description = "Allowlist for test files and documentation"
paths = [
  ".*_test\.java$",
  ".*Test\.java$", 
  ".*/test/.*",
  "README\.md$",
  ".*\.example$"
]
```

### PMD Configuration

**Purpose**: Static analysis for code quality and best practices
**Configuration**: `build.gradle` integration

```gradle
// build.gradle
plugins {
    id 'pmd'
}

pmd {
    consoleOutput = true
    toolVersion = "6.55.0"
    rulesMinimumPriority = 5
    ruleSetFiles = files("config/pmd/pmd-rules.xml")
    ignoreFailures = false
}

pmdMain {
    reports {
        xml.required = true
        html.required = true
    }
}
```

### Checkstyle Configuration

**Purpose**: Code style validation and formatting standards
**Configuration**: `build.gradle` integration

```gradle
// build.gradle  
plugins {
    id 'checkstyle'
}

checkstyle {
    toolVersion = '10.12.4'
    configFile = file("config/checkstyle/checkstyle.xml")
    ignoreFailures = false
}

checkstyleMain {
    reports {
        xml.required = false
        html.required = true
    }
}
```

### Commitizen Integration

**Purpose**: Conventional commit message format enforcement
**Configuration**: Git hook script with regex validation

```bash
#!/bin/bash
# commit-msg hook for conventional commits

commit_regex="^(feat|fix|docs|style|refactor|test|chore)(\(.+\))?!?: .{1,50}"

if ! grep -qE "$commit_regex" "$1"; then
    echo "❌ Invalid commit message format"
    echo "Expected: type(scope): description"
    echo "Examples:"
    echo "  feat(auth): add user authentication"
    echo "  fix(api): resolve null pointer exception"
    echo "  docs(readme): update installation guide"
    exit 1
fi

echo "✅ Commit message format valid"
```

### Stage 3: Commit-Msg (Commit Standards)

**Purpose**: Enforce commit message standards and conventions
**Execution Time**: < 5 seconds

**Tools Executed**:
- **Conventional Commits**: Enforce commit message format
- **Issue Linking**: Validate ticket references
- **Message Quality**: Check commit message quality

**Configuration Example**:
```yaml
repos:
  - repo: https://github.com/commitizen-tools/commitizen
    rev: v3.12.0
    hooks:
      - id: commitizen
        stages: [commit-msg]
        
  - repo: local
    hooks:
      - id: commit-msg-format
        name: Commit message format
        entry: bash -c 'python3 scripts/validate-commit-msg.py'
        language: system
        stages: [commit-msg]
```

## Tool Integration

### Gitleaks (Secrets Scanning)

**Purpose**: Prevent secrets from being committed to repository
**Configuration File**: `.gitleaks.toml`

```toml
# .gitleaks.toml
title = "Gitleaks Configuration"

[extend]
useDefault = true

[[rules]]
description = "AWS Access Key"
id = "aws-access-key"
regex = '''AKIA[0-9A-Z]{16}'''
secretGroup = 1
severity = "high"
keywords = ["aws", "key"]

[[rules]]
description = "Database Password"
id = "database-password"
regex = '''password\s*=\s*["'][^"']{8,}["']'''
secretGroup = 1
severity = "medium"

# Allowlist for false positives
[allowlist]
description = "Allowlist for test files and documentation"
paths = [
  ".*_test\\.java$",
  ".*Test\\.java$", 
  ".*/test/.*",
  "README\\.md$",
  ".*\\.example$"
]

commits = [
  "commit-hash-of-historical-false-positive"
]
```

**False Positive Management**:
```bash
# Add specific commit to allowlist
gitleaks detect --baseline-path .gitleaks-baseline.json

# Ignore specific line
# gitleaks:allow - Add this comment to ignore line

# Update allowlist configuration
echo "commit-hash" >> .gitleaks.toml
```

### Spotless (Code Formatting)

**Purpose**: Maintain consistent code formatting automatically
**Configuration**: `build.gradle` integration

```gradle
// build.gradle
plugins {
    id 'com.diffplug.spotless' version '6.22.0'
}

spotless {
    java {
        googleJavaFormat()
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
        
        // Custom formatting rules
        custom 'noWildcardImports', {
            if (it.contains('*;\n')) {
                throw new AssertionError('No wildcard imports allowed')
            }
        }
    }
    
    kotlin {
        ktlint()
    }
    
    gradle {
        greclipse()
    }
}
```

**Integration with Pre-Commit**:
```yaml
- repo: local
  hooks:
    - id: spotless-apply
      name: Apply code formatting
      entry: ./gradlew spotlessApply
      language: system
      pass_filenames: false
      stages: [commit]
      
    - id: spotless-check
      name: Check code formatting
      entry: ./gradlew spotlessCheck
      language: system
      pass_filenames: false
      stages: [push]
```

### Static Analysis Tools Integration

**PMD Configuration**:
```gradle
// build.gradle
plugins {
    id 'pmd'
}

pmd {
    consoleOutput = true
    toolVersion = "6.55.0"
    rulesMinimumPriority = 5
    ruleSetFiles = files("config/pmd/pmd-rules.xml")
    ignoreFailures = false
}

pmdMain {
    reports {
        xml.required = true
        html.required = true
    }
}
```

**Checkstyle Configuration**:
```gradle
// build.gradle  
plugins {
    id 'checkstyle'
}

checkstyle {
    toolVersion = '10.12.4'
    configFile = file("config/checkstyle/checkstyle.xml")
    ignoreFailures = false
}

checkstyleMain {
    reports {
        xml.required = false
        html.required = true
    }
}
```

## Performance Optimization

### Execution Time Optimization

**File-Based Execution**:
```yaml
# Only run on relevant files
- repo: local
  hooks:
    - id: java-analysis
      name: Java static analysis
      entry: ./gradlew pmdMain checkstyleMain
      language: system
      files: \.java$  # Only run on Java files
      pass_filenames: false
```

**Parallel Execution**:
```bash
# Enable Gradle parallel execution
echo "org.gradle.parallel=true" >> gradle.properties
echo "org.gradle.caching=true" >> gradle.properties
echo "org.gradle.configureondemand=true" >> gradle.properties
```

**Caching Strategy**:
```yaml
# Cache tool installations
repos:
  - repo: https://github.com/gitleaks/gitleaks
    rev: v8.18.0
    hooks:
      - id: gitleaks
        additional_dependencies: []  # Cache dependencies
```

### Selective Hook Execution

**Skip Hooks for Emergency Commits**:
```bash
# Skip all hooks
git commit --no-verify -m "Emergency fix"

# Skip specific hooks
SKIP=gitleaks,pmd git commit -m "Skip heavy analysis"

# Run specific hooks only
pre-commit run --hook-stage manual gitleaks
```

**Conditional Execution**:
```bash
# Run only on certain branches
if [[ $(git branch --show-current) == "main" ]]; then
    pre-commit run --all-files
fi
```

## Developer Experience

### Setup Automation

**New Developer Onboarding**:
```bash
#!/bin/bash
# scripts/setup-git-hooks.sh

echo "🔧 Setting up Git hooks..."

# Install pre-commit if not present
if ! command -v pre-commit &> /dev/null; then
    echo "Installing pre-commit..."
    if command -v brew &> /dev/null; then
        brew install pre-commit
    else
        pip install pre-commit
    fi
fi

# Install hooks
pre-commit install --install-hooks
pre-commit install --hook-type commit-msg
pre-commit install --hook-type pre-push

# Run initial check
echo "🧪 Running initial validation..."
pre-commit run --all-files

echo "✅ Git hooks setup complete!"
```

**IDE Integration**:
```bash
# Configure IntelliJ IDEA
echo "Configuring IDE integration..."

# Add pre-commit as external tool
cat > .idea/tools/pre-commit.xml << EOF
<application>
  <component name="ToolManager">
    <tool name="pre-commit" description="Run pre-commit hooks" showInMainMenu="true" showInEditor="true" showInProject="true" showInSearchPopup="true" disabled="false" useConsole="true" showConsoleOnStdOut="false" showConsoleOnStdErr="false" synchronizeAfterExecution="true">
      <exec>
        <option name="COMMAND" value="pre-commit" />
        <option name="PARAMETERS" value="run --all-files" />
        <option name="WORKING_DIRECTORY" value="\$ProjectFileDir\$" />
      </exec>
    </tool>
  </component>
</application>
EOF
```

### Feedback and Reporting

**Clear Error Messages**:
```yaml
repos:
  - repo: local
    hooks:
      - id: custom-validation
        name: Custom validation with clear feedback
        entry: bash -c 'echo "❌ Validation failed. Run: ./gradlew spotlessApply"'
        language: system
        verbose: true
```

**Integration with CI/CD**:
```yaml
# .github/workflows/quality.yml
name: Quality Checks
on: [push, pull_request]

jobs:
  pre-commit:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-python@v4
        with:
          python-version: '3.11'
      - uses: pre-commit/action@v3.0.0
        with:
          extra_args: --all-files --verbose
```

## Testing Integration

### Hook Testing Strategy

**Test Hook Configuration**:
```bash
# Test specific hook
pre-commit try-repo . gitleaks --verbose

# Test all hooks on specific files  
pre-commit run --files src/main/java/example/Test.java

# Test commit message validation
echo "feat: add new feature" | pre-commit run --hook-stage commit-msg
```

**Mock Testing**:
```bash
# Test with mock commits
git add .
git commit -m "test: validate hooks" --dry-run
```

### Integration with Project Testing

**Gradle Integration**:
```gradle
// build.gradle
task preCommitCheck(type: Exec) {
    description = 'Run pre-commit hooks'
    group = 'verification'
    commandLine 'pre-commit', 'run', '--all-files'
}

check.dependsOn preCommitCheck
```

**Test Commands Integration**:
```bash
# Add to project test commands
./gradlew testContract     # Includes pre-commit validation
./gradlew testComponent    # Includes code quality checks
./gradlew testSecurity     # Includes secrets scanning
```

## Maintenance and Updates

### Tool Updates

**Update Pre-Commit Hooks**:
```bash
# Update hook versions
pre-commit autoupdate

# Update specific tool
pre-commit autoupdate --repo https://github.com/gitleaks/gitleaks
```

**Version Pinning Strategy**:
```yaml
# Pin specific versions for stability
repos:
  - repo: https://github.com/gitleaks/gitleaks
    rev: v8.18.0  # Pin to specific version
    hooks:
      - id: gitleaks
```

### Configuration Management

**Environment-Specific Configs**:
```bash
# Development environment
cp .pre-commit-config.dev.yaml .pre-commit-config.yaml

# CI environment  
cp .pre-commit-config.ci.yaml .pre-commit-config.yaml
```

**Hook Customization**:
```yaml
# Custom hooks for project-specific needs
repos:
  - repo: local
    hooks:
      - id: spring-modulith-validation
        name: Validate Spring Modulith boundaries
        entry: ./gradlew verifyModuleBoundaries
        language: system
        pass_filenames: false
        
      - id: api-contract-validation
        name: Validate OpenAPI contracts
        entry: ./gradlew contractTest
        language: system
        files: .*\.(yaml|yml|json)$
```

## Best Practices

### Hook Development Guidelines

**Keep Hooks Fast**: Aim for < 30 seconds for pre-commit hooks
**Provide Clear Feedback**: Include helpful error messages and fix suggestions
**Make Hooks Idempotent**: Running multiple times should be safe
**Use Appropriate Stages**: Place heavy analysis in pre-push, not pre-commit
**Test Hook Changes**: Validate hook modifications before deploying

### Security Considerations

**Secrets Management**:
- Never commit secrets detection rules that expose secrets
- Use allowlist carefully and document exceptions
- Regularly audit allowlist entries
- Rotate any secrets detected in history

**Tool Security**:
- Pin tool versions to prevent supply chain attacks
- Verify tool checksums when possible
- Use official repositories only
- Monitor for security updates

### Documentation Standards

**Developer Documentation**:
- Include setup instructions in project README
- Document custom hooks and their purpose
- Provide troubleshooting guide for common issues
- Maintain changelog for hook configuration changes

**Team Communication**:
- Announce hook changes with adequate notice
- Provide migration guides for breaking changes
- Share performance impact assessments
- Document bypass procedures for emergencies

This comprehensive Git hooks strategy ensures code quality while maintaining developer productivity through intelligent staging and performance optimization.