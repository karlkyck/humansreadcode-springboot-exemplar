# Flyway Database Migration Best Practices

## Overview

Flyway is a database migration tool that enables version control for your database schema. It applies versioned SQL scripts in order, tracking which migrations have been executed in a schema history table.

## Migration File Structure

### Location

```
src/main/resources/db/migration/
├── V1__initial_schema.sql
├── V2__add_orders_table.sql
├── V3__add_customer_index.sql
├── V4__add_order_status.sql
└── R__refresh_customer_view.sql
```

### Naming Convention

Flyway uses a strict naming pattern:

**Versioned Migrations:**
```
V{version}__{description}.sql

Examples:
V1__initial_schema.sql
V2__add_users_table.sql
V2.1__add_email_column.sql
V2.2__add_user_index.sql
V20251109_1430__add_payment_table.sql
```

**Repeatable Migrations:**
```
R__{description}.sql

Examples:
R__create_customer_summary_view.sql
R__update_product_search_function.sql
```

### Naming Rules

1. **Prefix** - `V` for versioned, `R` for repeatable, `U` for undo
2. **Version** - Use numbers (1, 2, 3) or semantic versioning (1.0, 1.1, 2.0)
3. **Separator** - Double underscore `__` between version and description
4. **Description** - Use underscores for spaces, be descriptive but concise
5. **Extension** - `.sql` for SQL scripts, `.java` for Java-based migrations

## Version Numbering Strategies

### Sequential Numbers (Recommended for Small Teams)

```
V1__initial_schema.sql
V2__add_orders.sql
V3__add_products.sql
V4__add_inventory.sql
```

**Pros:** Simple, easy to understand  
**Cons:** Can cause conflicts in parallel development

### Timestamp-Based (Recommended for Large Teams)

```
V20251109140000__create_users_table.sql
V20251109141500__add_user_email_index.sql
V20251109143000__create_orders_table.sql

Format: VYYYYMMDDHHmmss__description.sql
```

**Pros:** Avoids version conflicts, clear chronological order  
**Cons:** Longer filenames, harder to read

### Semantic Versioning

```
V1.0__initial_schema.sql
V1.1__add_users.sql
V1.2__add_orders.sql
V2.0__major_refactoring.sql
V2.1__add_indexes.sql
```

**Pros:** Indicates significance of changes  
**Cons:** Requires coordination on major/minor classification

## Migration Content Best Practices

### DDL Migrations (Schema Changes)

```sql
-- V1__initial_schema.sql
-- Description: Create initial database schema with core tables

-- Create users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create index on email for faster lookups
CREATE INDEX idx_users_email ON users(email);

-- Add comments for documentation
COMMENT ON TABLE users IS 'Application users with authentication credentials';
COMMENT ON COLUMN users.email IS 'User email address, must be unique';
```

### Adding Columns with Defaults

```sql
-- V5__add_user_status.sql
-- Description: Add status column to users table with default value

-- Add column with default for existing rows
ALTER TABLE users 
ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';

-- Add check constraint
ALTER TABLE users 
ADD CONSTRAINT chk_user_status 
CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED'));

-- Create index if needed for queries
CREATE INDEX idx_users_status ON users(status);
```

### Renaming Columns (Safe Approach)

```sql
-- V6__rename_user_field.sql
-- Description: Rename 'username' to 'user_name' for consistency

-- Step 1: Add new column
ALTER TABLE users ADD COLUMN user_name VARCHAR(100);

-- Step 2: Copy data
UPDATE users SET user_name = username WHERE user_name IS NULL;

-- Step 3: Add NOT NULL constraint
ALTER TABLE users ALTER COLUMN user_name SET NOT NULL;

-- Step 4: Add unique constraint
ALTER TABLE users ADD CONSTRAINT uk_users_user_name UNIQUE (user_name);

-- Step 5: Drop old column (do this in a later migration after deploy)
-- ALTER TABLE users DROP COLUMN username;
```

### Foreign Keys and Relationships

```sql
-- V7__add_orders_table.sql
-- Description: Create orders table with foreign key to users

CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key with explicit name
    CONSTRAINT fk_orders_user 
        FOREIGN KEY (user_id) 
        REFERENCES users(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

-- Indexes for foreign keys (always index FK columns)
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_created_at ON orders(created_at);
```

### Data Migrations

```sql
-- V8__populate_default_settings.sql
-- Description: Insert default application settings

INSERT INTO settings (key, value, description) VALUES
    ('max_login_attempts', '5', 'Maximum failed login attempts before lockout'),
    ('session_timeout_minutes', '30', 'User session timeout in minutes'),
    ('password_min_length', '8', 'Minimum password length requirement')
ON CONFLICT (key) DO NOTHING; -- Idempotent: won't fail if re-run
```

### Conditional Migrations

```sql
-- V9__add_column_if_not_exists.sql
-- Description: Add audit columns if they don't exist

-- Check and add created_by column
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'orders' AND column_name = 'created_by'
    ) THEN
        ALTER TABLE orders ADD COLUMN created_by BIGINT;
    END IF;
END $$;

-- Check and add updated_by column
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'orders' AND column_name = 'updated_by'
    ) THEN
        ALTER TABLE orders ADD COLUMN updated_by BIGINT;
    END IF;
END $$;
```

## Repeatable Migrations

### Views

```sql
-- R__customer_order_summary_view.sql
-- Description: Customer order summary view (repeatable)

CREATE OR REPLACE VIEW customer_order_summary AS
SELECT 
    u.id AS customer_id,
    u.user_name,
    u.email,
    COUNT(o.id) AS total_orders,
    COALESCE(SUM(o.total_amount), 0) AS total_spent,
    MAX(o.created_at) AS last_order_date
FROM users u
LEFT JOIN orders o ON u.id = o.user_id
GROUP BY u.id, u.user_name, u.email;

-- Add comment
COMMENT ON VIEW customer_order_summary IS 'Summary of customer orders with totals';
```

### Stored Procedures/Functions

```sql
-- R__calculate_order_total_function.sql
-- Description: Function to calculate order total with tax

CREATE OR REPLACE FUNCTION calculate_order_total(
    p_subtotal DECIMAL,
    p_tax_rate DECIMAL DEFAULT 0.10
)
RETURNS DECIMAL
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN ROUND(p_subtotal * (1 + p_tax_rate), 2);
END;
$$;

COMMENT ON FUNCTION calculate_order_total IS 'Calculate order total including tax';
```

## Spring Boot Integration

### Configuration

```yaml
# application.yaml
spring:
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true
    baseline-version: 0
    validate-on-migrate: true
    clean-disabled: true  # NEVER enable clean in production
    out-of-order: false   # Strict ordering
    schemas:
      - public
```

### Environment-Specific Configuration

```yaml
# application-dev.yaml
spring:
  flyway:
    clean-disabled: false  # Allow clean in dev only
    
# application-prod.yaml
spring:
  flyway:
    clean-disabled: true   # Always disabled in production
    validate-on-migrate: true
    out-of-order: false
```

### Conditional Migration Execution

```yaml
# application.yaml
spring:
  flyway:
    enabled: true
    # Only run specific migrations
    locations: classpath:db/migration,classpath:db/migration/common
    
# application-test.yaml
spring:
  flyway:
    locations: classpath:db/migration,classpath:db/migration/testdata
```

## Testing Migrations

### Test Class

```java
package com.humansreadcode.springboot_exemplar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class FlywayMigrationTests {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Test
    void migrationsApplySuccessfully() {
        // If the context loads, Flyway migrations succeeded
        Long count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM flyway_schema_history", 
            Long.class
        );
        assertThat(count).isGreaterThan(0);
    }
    
    @Test
    void allTablesCreated() {
        // Verify expected tables exist
        Boolean usersExists = jdbcTemplate.queryForObject(
            "SELECT EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'users')",
            Boolean.class
        );
        assertThat(usersExists).isTrue();
    }
}
```

### Test Data Migrations

```sql
-- src/test/resources/db/migration/V999__test_data.sql
-- Description: Insert test data for integration tests

INSERT INTO users (user_name, email, status) VALUES
    ('testuser1', 'test1@example.com', 'ACTIVE'),
    ('testuser2', 'test2@example.com', 'ACTIVE'),
    ('testuser3', 'test3@example.com', 'INACTIVE');
```

## Migration Strategies

### Zero-Downtime Deployments

**Phase 1: Add New Column (Optional)**
```sql
-- V10__add_new_column.sql
ALTER TABLE users ADD COLUMN full_name VARCHAR(200);
```

**Phase 2: Deploy Application (Reads both old and new)**
```java
// Application code handles both scenarios
String name = user.getFullName() != null ? user.getFullName() : user.getFirstName() + " " + user.getLastName();
```

**Phase 3: Populate New Column**
```sql
-- V11__populate_full_name.sql
UPDATE users 
SET full_name = CONCAT(first_name, ' ', last_name)
WHERE full_name IS NULL;
```

**Phase 4: Make Required**
```sql
-- V12__make_full_name_required.sql
ALTER TABLE users ALTER COLUMN full_name SET NOT NULL;
```

**Phase 5: Remove Old Columns (Later Release)**
```sql
-- V13__remove_old_name_columns.sql
ALTER TABLE users DROP COLUMN first_name;
ALTER TABLE users DROP COLUMN last_name;
```

### Breaking Changes

```sql
-- V14__breaking_change_order_status.sql
-- Description: Change order status from VARCHAR to ENUM type

-- Step 1: Add new column
ALTER TABLE orders ADD COLUMN status_new VARCHAR(20);

-- Step 2: Migrate data with transformation
UPDATE orders 
SET status_new = CASE 
    WHEN status = 'P' THEN 'PENDING'
    WHEN status = 'C' THEN 'COMPLETED'
    WHEN status = 'X' THEN 'CANCELLED'
    ELSE 'PENDING'
END;

-- Step 3: Make new column NOT NULL
ALTER TABLE orders ALTER COLUMN status_new SET NOT NULL;

-- Step 4: Drop old column
ALTER TABLE orders DROP COLUMN status;

-- Step 5: Rename new column
ALTER TABLE orders RENAME COLUMN status_new TO status;

-- Step 6: Add constraint
ALTER TABLE orders ADD CONSTRAINT chk_order_status 
CHECK (status IN ('PENDING', 'COMPLETED', 'CANCELLED', 'SHIPPED'));
```

## Error Handling

### Failed Migration Recovery

**Scenario: Migration fails mid-execution**

1. **Identify Failed Migration**
```sql
SELECT * FROM flyway_schema_history 
WHERE success = false 
ORDER BY installed_rank DESC 
LIMIT 1;
```

2. **Manual Rollback (if needed)**
```sql
-- Manually undo changes from failed migration
-- Then delete the failed entry
DELETE FROM flyway_schema_history 
WHERE version = '15' AND success = false;
```

3. **Fix Migration Script**
- Correct the SQL in the migration file
- Ensure it's idempotent

4. **Re-run Flyway**
```bash
./gradlew flywayMigrate
```

### Out-of-Order Migrations (Emergency)

```yaml
# application.yaml - Only for emergencies
spring:
  flyway:
    out-of-order: true  # Allow out-of-order migration execution
```

## Module-Specific Migrations

### Organizing by Module

```
src/main/resources/db/migration/
├── common/
│   ├── V1__initial_schema.sql
│   └── V2__add_audit_tables.sql
├── orders/
│   ├── V10__create_orders_module.sql
│   └── V11__add_order_items.sql
└── inventory/
    ├── V20__create_inventory_module.sql
    └── V21__add_stock_tracking.sql
```

### Configuration for Modules

```yaml
spring:
  flyway:
    locations: 
      - classpath:db/migration/common
      - classpath:db/migration/orders
      - classpath:db/migration/inventory
```

### Module Migration Naming

```
V{module_prefix}{version}__{description}.sql

Examples:
V100__orders_initial_schema.sql      # Orders module: 100-199
V101__orders_add_shipping.sql
V200__inventory_initial_schema.sql   # Inventory module: 200-299
V201__inventory_add_warehouses.sql
```

## Performance Considerations

### Indexing Strategy

```sql
-- V30__add_performance_indexes.sql
-- Description: Add indexes to improve query performance

-- Index for frequently queried columns
CREATE INDEX CONCURRENTLY idx_orders_user_status 
ON orders(user_id, status);

-- Partial index for active records only
CREATE INDEX CONCURRENTLY idx_orders_active 
ON orders(created_at) 
WHERE status NOT IN ('COMPLETED', 'CANCELLED');

-- Full-text search index
CREATE INDEX CONCURRENTLY idx_users_search 
ON users USING gin(to_tsvector('english', user_name || ' ' || email));
```

**Note:** `CONCURRENTLY` prevents table locking but requires manual error handling if it fails.

### Large Data Migrations

```sql
-- V31__migrate_large_dataset.sql
-- Description: Migrate large dataset in batches

DO $$
DECLARE
    batch_size INTEGER := 10000;
    processed INTEGER := 0;
    total INTEGER;
BEGIN
    SELECT COUNT(*) INTO total FROM old_table WHERE migrated = false;
    
    WHILE processed < total LOOP
        -- Process in batches to avoid long locks
        UPDATE new_table nt
        SET value = ot.value
        FROM old_table ot
        WHERE nt.id = ot.id 
        AND ot.migrated = false
        AND ot.id IN (
            SELECT id FROM old_table 
            WHERE migrated = false 
            LIMIT batch_size
        );
        
        -- Mark as migrated
        UPDATE old_table
        SET migrated = true
        WHERE id IN (
            SELECT id FROM old_table 
            WHERE migrated = false 
            LIMIT batch_size
        );
        
        processed := processed + batch_size;
        
        -- Commit batch
        COMMIT;
        
        -- Brief pause to reduce load
        PERFORM pg_sleep(0.1);
    END LOOP;
END $$;
```

## Best Practices Checklist

### Before Creating a Migration

- [ ] Understand the current schema state
- [ ] Plan for zero-downtime deployment
- [ ] Consider rollback strategy
- [ ] Review naming convention
- [ ] Check for conflicts with parallel development
- [ ] Verify migration is idempotent where possible

### Migration Content

- [ ] Use explicit constraint names
- [ ] Always index foreign key columns
- [ ] Add comments for complex logic
- [ ] Use transactions appropriately
- [ ] Include rollback plan in comments
- [ ] Test with production-like data volume

### After Creating a Migration

- [ ] Test migration locally
- [ ] Test migration against production copy
- [ ] Run in dev/staging environment
- [ ] Verify application works with new schema
- [ ] Document breaking changes
- [ ] Update entity classes if needed

## Common Pitfalls to Avoid

❌ **Using DROP TABLE in Production**
```sql
-- DON'T: Immediate data loss risk
DROP TABLE old_users;
```

✅ **Rename First, Drop Later**
```sql
-- DO: Rename to archive, drop in later release
ALTER TABLE old_users RENAME TO old_users_archived;
-- Drop in V50 after confirming no dependencies
```

❌ **Not Making Migrations Idempotent**
```sql
-- DON'T: Will fail if run twice
ALTER TABLE users ADD COLUMN email VARCHAR(255);
```

✅ **Check Before Adding**
```sql
-- DO: Safe to run multiple times
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'email'
    ) THEN
        ALTER TABLE users ADD COLUMN email VARCHAR(255);
    END IF;
END $$;
```

❌ **Editing Existing Migrations**
```sql
-- DON'T: Never modify a migration that's been applied
-- This breaks Flyway's checksum validation
```

✅ **Create New Migration**
```sql
-- DO: Create a new migration to fix issues
-- V16__fix_previous_migration.sql
```

❌ **Large Transactions Without Batching**
```sql
-- DON'T: Can lock tables for too long
UPDATE large_table SET new_field = old_field;
```

✅ **Batch Updates**
```sql
-- DO: Update in batches with commits
-- See "Large Data Migrations" example above
```

## Gradle Commands

```bash
# Run migrations
./gradlew flywayMigrate

# Validate migrations
./gradlew flywayValidate

# Get migration info
./gradlew flywayInfo

# Repair metadata (use with caution)
./gradlew flywayRepair

# Clean database (DEV ONLY - NEVER IN PRODUCTION)
./gradlew flywayClean
```

## Resources

- [Flyway Documentation](https://flywaydb.org/documentation/)
- [Spring Boot Flyway Integration](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.data-initialization.migration-tool.flyway)
- [Database Refactoring Best Practices](https://www.liquibase.org/get-started/best-practices)
- [Zero-Downtime Database Migrations](https://spring.io/blog/2016/05/31/zero-downtime-deployment-with-a-database)

## Quick Reference

| Migration Type | Prefix | Example | Use Case |
|---------------|--------|---------|----------|
| Versioned | V | V1__create_users.sql | Schema changes, one-time data |
| Repeatable | R | R__customer_view.sql | Views, functions, procedures |
| Undo | U | U1__drop_users.sql | Rollback versioned migrations |

| Configuration | Dev | Prod | Purpose |
|--------------|-----|------|---------|
| clean-disabled | false | true | Prevent accidental data loss |
| validate-on-migrate | true | true | Ensure migrations are valid |
| out-of-order | false | false | Maintain strict ordering |
| baseline-on-migrate | true | true | Handle existing databases |
