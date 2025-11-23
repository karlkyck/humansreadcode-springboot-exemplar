---
mode: 'agent'
model: Claude Sonnet 4
tools: ['codebase', 'semantic_search', 'create_file', 'run_in_terminal']
description: 'Setup comprehensive Git hooks strategy with Gradle-native approach for automated quality enforcement'
---

# Setup Git Hooks

You are tasked with setting up a comprehensive Git hooks strategy using Gradle-native approach that enforces code quality, security, and consistency standards while maintaining developer productivity and eliminating external dependencies.

## Information Required

Ask for the following if not provided:

1. **Project Requirements**: Which quality checks are needed (secrets scanning, formatting, static analysis)
2. **Performance Preferences**: Execution time constraints and staging preferences
3. **Tool Preferences**: Specific tools to integrate (Gitleaks, Spotless, PMD, Checkstyle, SpotBugs)
4. **Developer Experience**: IDE integration and emergency bypass requirements

## Git Hooks Setup Process

### Step 1: Configure Gradle Build Script

Add Git hooks configuration to `build.gradle` with quality task integration:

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

// Auto-install hooks on project configuration
gradle.projectsEvaluated {
    if (!file('.git/hooks/pre-commit').exists()) {
        installGitHooks.execute()
    }
}
```

### Step 2: Create Hook Script Directory

Create `gradle/git-hooks/` directory with executable hook scripts:

```bash
# Create hook scripts directory
mkdir -p gradle/git-hooks

# Create pre-commit hook script
cat > gradle/git-hooks/pre-commit << 'EOF'
#!/bin/sh
# Pre-commit hook: Fast quality checks (< 30 seconds)

echo "🔍 Running pre-commit quality checks..."
exec ./gradlew preCommitChecks --console=plain
EOF

# Create pre-push hook script  
cat > gradle/git-hooks/pre-push << 'EOF'
#!/bin/sh
# Pre-push hook: Comprehensive analysis (2-5 minutes)

echo "🚀 Running comprehensive quality analysis..."
exec ./gradlew prePushChecks --console=plain
EOF
        name: Detect secrets and credentials
        description: Scan for secrets using Gitleaks
        entry: gitleaks detect --source . --verbose
        language: golang
        pass_filenames: false
        stages: [commit, manual]
        
  # Code formatting with Spotless (Stage 1: Pre-Commit)
  - repo: local
    hooks:
      - id: spotless-apply
        name: Apply code formatting
        description: Auto-apply Spotless formatting
        entry: ./gradlew spotlessApply
        language: system
        pass_filenames: false
        files: \.(java|kt|kts|gradle)$
        stages: [commit]
        
      - id: spotless-check
        name: Check code formatting
        description: Validate Spotless formatting
        entry: ./gradlew spotlessCheck
        language: system
        pass_filenames: false
        files: \.(java|kt|kts|gradle)$
        stages: [push]
        
  # Static analysis tools (Stage 2: Pre-Push)
  - repo: local
    hooks:
      - id: pmd-analysis
        name: PMD static analysis
        description: Run PMD static analysis
        entry: ./gradlew pmdMain pmdTest
        language: system
        pass_filenames: false
        files: \.java$
        stages: [push]
        
      - id: checkstyle-validation
        name: Checkstyle code style
        description: Run Checkstyle validation
        entry: ./gradlew checkstyleMain checkstyleTest
        language: system
        pass_filenames: false
        files: \.java$
        stages: [push]
        
      - id: spotbugs-analysis
        name: SpotBugs bug detection
        description: Run SpotBugs analysis
        entry: ./gradlew spotbugsMain spotbugsTest
        language: system
        pass_filenames: false
        files: \.java$
        stages: [push]
        
  # Unit tests (Stage 2: Pre-Push)
  - repo: local
    hooks:
      - id: unit-tests
        name: Run unit tests
        description: Execute fast unit test suite
        entry: ./gradlew test --parallel
        language: system
        pass_filenames: false
        stages: [push]
        
  # Commit message validation (Stage 3: Commit-Msg)
  - repo: https://github.com/commitizen-tools/commitizen
    rev: v3.12.0
    hooks:
      - id: commitizen
        stages: [commit-msg]

# Performance optimization configuration
default_install_hook_types: [pre-commit, commit-msg, pre-push]
default_stages: [commit, manual]
minimum_pre_commit_version: 3.0.0

# CI integration
ci:
  autofix_commit_msg: |
    [pre-commit.ci] auto fixes from pre-commit hooks
    
    for more information, see https://pre-commit.ci
  skip: [pmd-analysis, checkstyle-validation, spotbugs-analysis, unit-tests]
```

### Step 3: Configure Gitleaks for Secrets Scanning

Create `.gitleaks.toml` configuration file:

```toml
# .gitleaks.toml
title = "Project Secrets Detection Configuration"

[extend]
useDefault = true

# Spring Boot specific rules
[[rules]]
description = "Spring Boot Database Password"
id = "spring-db-password"
regex = '''spring\.datasource\.password\s*[=:]\s*["'][^"']{3,}["']'''
secretGroup = 1
severity = "high"
keywords = ["spring.datasource", "password"]

[[rules]]
description = "JWT Secret Key"
id = "jwt-secret"
regex = '''jwt\.secret\s*[=:]\s*["'][^"']{16,}["']'''
secretGroup = 1
severity = "high"
keywords = ["jwt.secret", "jwt_secret"]

[[rules]]
description = "API Key Pattern"
id = "api-key"
regex = '''[aA][pP][iI][-_]?[kK][eE][yY]\s*[=:]\s*["'][^"']{12,}["']'''
secretGroup = 1
severity = "medium"
keywords = ["api-key", "apikey"]

# Allowlist for legitimate cases
[allowlist]
description = "Allowlist for test files and documentation"
paths = [
  ".*_test\\.java$",
  ".*Test\\.java$",
  ".*/test/.*",
  "README\\.md$",
  ".*\\.example$",
  ".*/instructions/.*\\.md$",
  ".*/prompts/.*\\.md$"
]

regexes = [
  "test[-_]?password",
  "example[-_]?key",
  "dummy[-_]?token"
]
```

### Step 4: Configure Gradle for Static Analysis

Add static analysis tools to `build.gradle`:

```gradle
// build.gradle
plugins {
    id 'com.diffplug.spotless' version '6.22.0'
    id 'pmd'
    id 'checkstyle' 
    id 'com.github.spotbugs' version '5.0.14'
}

// Spotless configuration for code formatting
spotless {
    java {
        googleJavaFormat('1.17.0')
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
        
        // Spring Boot specific formatting
        custom 'noWildcardImports', {
            if (it.contains('*;\n')) {
                throw new AssertionError('No wildcard imports allowed')
            }
        }
        
        // License header if needed
        licenseHeader '/* Licensed under Apache-2.0 */'
    }
    
    kotlin {
        ktlint('0.50.0')
    }
    
    gradle {
        greclipse()
    }
}

// PMD configuration
pmd {
    consoleOutput = true
    toolVersion = "6.55.0"
    rulesMinimumPriority = 5
    ruleSetFiles = files("config/pmd/pmd-rules.xml")
    ignoreFailures = false
}

pmdMain {
    reports {
        xml.required = false
        html.required = true
    }
}

// Checkstyle configuration
checkstyle {
    toolVersion = '10.12.4'
    configFile = file("config/checkstyle/checkstyle.xml")
    ignoreFailures = false
    maxErrors = 0
    maxWarnings = 0
}

checkstyleMain {
    reports {
        xml.required = false
        html.required = true
    }
}

// SpotBugs configuration
spotbugs {
    ignoreFailures = false
    showStackTraces = true
    showProgress = true
    effort = 'max'
    reportLevel = 'medium'
}

spotbugsMain {
    reports {
        html {
            required = true
            outputLocation = file("$buildDir/reports/spotbugs/main/spotbugs.html")
        }
        xml.required = false
    }
}
```

### Step 5: Create Tool Configuration Files

**PMD Rules Configuration** (`config/pmd/pmd-rules.xml`):
```xml
<?xml version="1.0"?>
<ruleset name="Project PMD Rules"
    xmlns="http://pmd.sourceforge.net/ruleset/2.0.0"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://pmd.sourceforge.net/ruleset/2.0.0 
    https://pmd.sourceforge.io/ruleset_2_0_0.xsd">
    
    <description>PMD rules for Spring Boot project</description>
    
    <!-- Code Style Rules -->
    <rule ref="category/java/codestyle.xml">
        <exclude name="AtLeastOneConstructor"/>
        <exclude name="OnlyOneReturn"/>
        <exclude name="CallSuperInConstructor"/>
        <exclude name="CommentDefaultAccessModifier"/>
    </rule>
    
    <!-- Design Rules -->
    <rule ref="category/java/design.xml">
        <exclude name="LawOfDemeter"/>
        <exclude name="LoosePackageCoupling"/>
    </rule>
    
    <!-- Performance Rules -->
    <rule ref="category/java/performance.xml"/>
    
    <!-- Error Prone Rules -->
    <rule ref="category/java/errorprone.xml">
        <exclude name="BeanMembersShouldSerialize"/>
        <exclude name="DataflowAnomalyAnalysis"/>
    </rule>
    
    <!-- Security Rules -->
    <rule ref="category/java/security.xml"/>
    
    <!-- Best Practices Rules -->
    <rule ref="category/java/bestpractices.xml">
        <exclude name="JUnitTestsShouldIncludeAssert"/>
    </rule>
</ruleset>
```

**Checkstyle Configuration** (`config/checkstyle/checkstyle.xml`):
```xml
<?xml version="1.0"?>
<!DOCTYPE module PUBLIC
    "-//Checkstyle//DTD Checkstyle Configuration 1.3//EN"
    "https://checkstyle.org/dtds/configuration_1_3.dtd">

<module name="Checker">
    <property name="charset" value="UTF-8"/>
    <property name="severity" value="warning"/>
    <property name="fileExtensions" value="java, properties, xml"/>
    
    <!-- Excludes all 'module-info.java' files -->
    <module name="BeforeExecutionExclusionFileFilter">
        <property name="fileNamePattern" value="module\-info\.java$"/>
    </module>
    
    <!-- Tree Walker for Java source files -->
    <module name="TreeWalker">
        <!-- Naming Conventions -->
        <module name="ConstantName"/>
        <module name="LocalFinalVariableName"/>
        <module name="LocalVariableName"/>
        <module name="MemberName"/>
        <module name="MethodName"/>
        <module name="PackageName"/>
        <module name="ParameterName"/>
        <module name="StaticVariableName"/>
        <module name="TypeName"/>
        
        <!-- Imports -->
        <module name="AvoidStarImport"/>
        <module name="IllegalImport"/>
        <module name="RedundantImport"/>
        <module name="UnusedImports"/>
        
        <!-- Size Violations -->
        <module name="MethodLength">
            <property name="max" value="150"/>
        </module>
        <module name="ParameterNumber">
            <property name="max" value="7"/>
        </module>
        
        <!-- Whitespace -->
        <module name="EmptyForIteratorPad"/>
        <module name="GenericWhitespace"/>
        <module name="MethodParamPad"/>
        <module name="NoWhitespaceAfter"/>
        <module name="NoWhitespaceBefore"/>
        <module name="OperatorWrap"/>
        <module name="ParenPad"/>
        <module name="TypecastParenPad"/>
        <module name="WhitespaceAfter"/>
        <module name="WhitespaceAround"/>
        
        <!-- Modifier Checks -->
        <module name="ModifierOrder"/>
        <module name="RedundantModifier"/>
        
        <!-- Blocks -->
        <module name="AvoidNestedBlocks"/>
        <module name="EmptyBlock"/>
        <module name="LeftCurly"/>
        <module name="NeedBraces"/>
        <module name="RightCurly"/>
        
        <!-- Common Coding Problems -->
        <module name="EmptyStatement"/>
        <module name="EqualsHashCode"/>
        <module name="HiddenField">
            <property name="ignoreConstructorParameter" value="true"/>
            <property name="ignoreSetter" value="true"/>
        </module>
        <module name="IllegalInstantiation"/>
        <module name="InnerAssignment"/>
        <module name="MissingSwitchDefault"/>
        <module name="SimplifyBooleanExpression"/>
        <module name="SimplifyBooleanReturn"/>
        
        <!-- Class Design -->
        <module name="DesignForExtension"/>
        <module name="FinalClass"/>
        <module name="HideUtilityClassConstructor"/>
        <module name="InterfaceIsType"/>
        <module name="VisibilityModifier"/>
        
        <!-- Miscellaneous -->
        <module name="ArrayTypeStyle"/>
        <module name="FinalParameters"/>
        <module name="TodoComment"/>
        <module name="UpperEll"/>
    </module>
    
    <!-- File Tab Character -->
    <module name="FileTabCharacter"/>
    
    <!-- Size Violations -->
    <module name="FileLength">
        <property name="max" value="2000"/>
    </module>
</module>
```

### Step 6: Initialize Git Hooks

Install and configure pre-commit hooks in the repository:

```bash
# Install hooks in repository
pre-commit install --install-hooks
pre-commit install --hook-type commit-msg  
pre-commit install --hook-type pre-push

# Test hook installation
pre-commit run --all-files --verbose

# Verify hook installation
ls -la .git/hooks/
```

### Step 7: Create Setup Automation Script

Create `scripts/setup-git-hooks.sh` for new developer onboarding:

```bash
#!/bin/bash
# scripts/setup-git-hooks.sh
# Automated Git hooks setup for new developers

set -e

echo "🔧 Setting up Git hooks with pre-commit framework..."

# Check if pre-commit is installed
if ! command -v pre-commit &> /dev/null; then
    echo "📦 Installing pre-commit..."
    
    # Try different installation methods
    if command -v brew &> /dev/null; then
        echo "Installing via Homebrew..."
        brew install pre-commit
    elif command -v pip &> /dev/null; then
        echo "Installing via pip..."
        pip install pre-commit
    elif command -v pip3 &> /dev/null; then
        echo "Installing via pip3..."
        pip3 install pre-commit
    else
        echo "❌ Could not install pre-commit. Please install manually:"
        echo "   - macOS: brew install pre-commit"
        echo "   - Python: pip install pre-commit"
        exit 1
    fi
fi

echo "✅ Pre-commit version: $(pre-commit --version)"

# Install git hooks
echo "🪝 Installing Git hooks..."
pre-commit install --install-hooks --overwrite
pre-commit install --hook-type commit-msg --overwrite
pre-commit install --hook-type pre-push --overwrite

# Verify installation
echo "🧪 Testing hook installation..."
if pre-commit run --all-files --show-diff-on-failure; then
    echo "✅ All hooks passed initial validation!"
else
    echo "⚠️  Some hooks failed - this is normal for initial setup"
    echo "   Run 'pre-commit run --all-files' to see details"
fi

# Create performance optimization settings
echo "⚡ Configuring performance optimizations..."
if [ ! -f "gradle.properties" ]; then
    echo "Creating gradle.properties with performance settings..."
    cat > gradle.properties << EOF
# Gradle performance optimizations
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configureondemand=true
org.gradle.jvmargs=-Xmx2g -XX:MaxMetaspaceSize=512m -XX:+HeapDumpOnOutOfMemoryError
EOF
fi

# IDE integration setup
echo "🔧 Setting up IDE integration..."
if command -v code &> /dev/null; then
    echo "Configuring VS Code integration..."
    mkdir -p .vscode
    cat > .vscode/tasks.json << EOF
{
    "version": "2.0.0",
    "tasks": [
        {
            "label": "Pre-commit: Run all hooks",
            "type": "shell",
            "command": "pre-commit",
            "args": ["run", "--all-files"],
            "group": "test",
            "presentation": {
                "echo": true,
                "reveal": "always",
                "focus": false,
                "panel": "shared"
            }
        },
        {
            "label": "Pre-commit: Run on staged files",
            "type": "shell",
            "command": "pre-commit",
            "args": ["run"],
            "group": "test"
        }
    ]
}
EOF
fi

echo "🎉 Git hooks setup complete!"
echo ""
echo "📋 Next steps:"
echo "   1. Commit changes to activate hooks: git add . && git commit -m 'feat: setup git hooks'"
echo "   2. Test pre-push hooks: git push origin main"
echo "   3. Emergency bypass: git commit --no-verify (use sparingly)"
echo "   4. Manual execution: pre-commit run --all-files"
echo ""
echo "📖 For more information, see .github/instructions/git-hooks.instructions.md"
```

### Step 8: Integration with Project Test Commands

Update `build.gradle` to integrate Git hooks with existing test commands:

```gradle
// Add Git hooks integration to existing test tasks
tasks.register('preCommitCheck', Exec) {
    description = 'Run pre-commit hooks validation'
    group = 'verification'
    commandLine 'pre-commit', 'run', '--all-files'
}

tasks.named('testContract') {
    dependsOn 'preCommitCheck'
}

tasks.named('testComponent') {
    dependsOn 'preCommitCheck'
}

tasks.named('testSecurity') {
    dependsOn 'preCommitCheck'
}

// Add to check task for CI/CD integration
tasks.named('check') {
    dependsOn 'preCommitCheck'
}
```

### Step 9: CI/CD Integration

Create `.github/workflows/quality.yml` for CI/CD integration:

```yaml
name: Quality Assurance
on: [push, pull_request]

jobs:
  pre-commit:
    runs-on: ubuntu-latest
    name: Pre-commit hooks validation
    steps:
      - uses: actions/checkout@v4
        with:
          fetch-depth: 0
          
      - uses: actions/setup-python@v4
        with:
          python-version: '3.11'
          
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
          
      - name: Setup Gradle
        uses: gradle/gradle-build-action@v2
        
      - uses: pre-commit/action@v3.0.0
        with:
          extra_args: --all-files --verbose
        env:
          SKIP: unit-tests  # Skip tests in pre-commit, run separately
          
  comprehensive-testing:
    runs-on: ubuntu-latest
    needs: pre-commit
    name: Comprehensive test suite
    steps:
      - uses: actions/checkout@v4
        
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
          
      - name: Run comprehensive tests
        run: |
          ./gradlew clean testContract testIntegration testComponent test
```

## Developer Experience Enhancements

### IDE Integration Templates

**IntelliJ IDEA External Tools**:
```xml
<!-- Add to .idea/tools/precommit.xml -->
<application>
  <component name="ToolManager">
    <tool name="Pre-commit: All hooks" description="Run all pre-commit hooks" 
          showInMainMenu="true" showInEditor="true" showInProject="true" 
          showInSearchPopup="true" disabled="false" useConsole="true" 
          showConsoleOnStdOut="true" showConsoleOnStdErr="true" 
          synchronizeAfterExecution="true">
      <exec>
        <option name="COMMAND" value="pre-commit" />
        <option name="PARAMETERS" value="run --all-files --verbose" />
        <option name="WORKING_DIRECTORY" value="$ProjectFileDir$" />
      </exec>
    </tool>
  </component>
</application>
```

### Documentation Integration

Create or update project documentation:

1. **Update README.md** with Git hooks section
2. **Add troubleshooting guide** for common hook failures
3. **Document emergency procedures** for critical fixes
4. **Include performance optimization tips** for developers

## Required Deliverables

When setting up Git hooks, create:

1. **Pre-Commit Configuration** - `.pre-commit-config.yaml` with multi-stage execution
2. **Gitleaks Configuration** - `.gitleaks.toml` with project-specific rules
3. **Static Analysis Setup** - Gradle configuration for PMD, Checkstyle, SpotBugs
4. **Tool Configuration Files** - Rule sets and configuration for all analysis tools
5. **Setup Automation Script** - `scripts/setup-git-hooks.sh` for developer onboarding
6. **CI/CD Integration** - GitHub Actions workflow for automated validation
7. **IDE Integration** - Templates and configuration for development environments
8. **Documentation Updates** - README and instruction file updates
9. **Performance Optimization** - Gradle properties and caching configuration
10. **Emergency Procedures** - Bypass mechanisms and troubleshooting guides

## Best Practices

### Hook Development
- **Keep Pre-Commit Hooks Fast** - Target < 30 seconds execution time
- **Use Appropriate Staging** - Heavy analysis in pre-push, light validation in pre-commit
- **Provide Clear Feedback** - Include fix suggestions in error messages
- **Make Hooks Idempotent** - Safe to run multiple times
- **Test Hook Changes** - Validate modifications before deploying

### Performance Optimization
- **File-Based Execution** - Run tools only on relevant file types
- **Parallel Execution** - Enable Gradle parallel builds and task execution
- **Intelligent Caching** - Use Gradle build cache and pre-commit caching
- **Selective Execution** - Allow skipping specific hooks for emergency commits
- **Resource Management** - Configure appropriate JVM settings for analysis tools

### Security Considerations
- **Regular Updates** - Keep tool versions current for security patches
- **Baseline Management** - Document and review allowlist entries regularly
- **Secret Rotation** - Implement procedures for handling detected secrets
- **Access Control** - Secure hook configuration and bypass procedures
- **Audit Trail** - Log hook execution and bypass usage

### Team Adoption
- **Comprehensive Onboarding** - Automated setup scripts for new developers
- **Clear Communication** - Document changes and provide migration guides
- **Training Materials** - Troubleshooting guides and best practices documentation
- **Feedback Mechanisms** - Channels for reporting hook issues and improvements
- **Gradual Rollout** - Phase in new hooks to minimize disruption

Git hooks setup provides immediate quality feedback while maintaining developer productivity through intelligent staging and comprehensive automation.