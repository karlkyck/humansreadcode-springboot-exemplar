---
mode: 'agent'
model: Claude Sonnet 4
tools: ['codebase', 'semantic_search', 'create_file', 'edit_file']
description: 'Create Flyway database migration following project conventions'
---

# Create Migration

You are tasked with creating a Flyway database migration following the project's established patterns and conventions.

## Information Required

Ask for the following if not provided:

1. **Migration Type**: Schema changes, data migration, index creation, or view/function updates
2. **Purpose**: What is the migration intended to accomplish
3. **Tables/Columns**: Specific database objects to create or modify
4. **Rollback Strategy**: How to reverse the changes if needed

## Migration Conventions

### Naming Convention

**Versioned Migrations:**
```
V{version}__{description}.sql

Examples:
V1__create_initial_schema.sql
V2__add_orders_table.sql
V3__add_customer_email_index.sql
V20241109_1430__add_payment_status_column.sql
```

**Repeatable Migrations:**
```
R__{description}.sql

Examples:
R__create_order_summary_view.sql
R__update_customer_search_function.sql
```

### Version Numbering Strategy

- **Sequential Numbers**: V1, V2, V3... (simple, good for small teams)
- **Timestamp-Based**: V20241109143000 (YYYYMMDDHHMISS, good for large teams)
- **Semantic**: V1.0, V1.1, V2.0 (indicates change significance)

### Migration Structure

**File Header:**
```sql
-- V{version}__{description}.sql
-- Description: Detailed explanation of what this migration does
-- Author: [Optional]
-- Ticket: [Optional reference]
-- Rollback: [Optional rollback instructions]
```

### Common Migration Patterns

**Create Table:**
```sql
-- V1__create_orders_table.sql
-- Description: Create orders table for order management

CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_amount DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_orders_customer 
        FOREIGN KEY (customer_id) 
        REFERENCES customers(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
        
    CONSTRAINT chk_order_status 
        CHECK (status IN ('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED'))
);

-- Create indexes
CREATE INDEX idx_orders_customer_id ON orders(customer_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_created_at ON orders(created_at);

-- Add comments
COMMENT ON TABLE orders IS 'Customer orders with status tracking';
COMMENT ON COLUMN orders.order_number IS 'Unique order identifier for customers';
```

**Add Column:**
```sql
-- V5__add_order_priority_column.sql
-- Description: Add priority column to orders table

-- Add column with default value
ALTER TABLE orders 
ADD COLUMN priority VARCHAR(10) NOT NULL DEFAULT 'NORMAL';

-- Add constraint
ALTER TABLE orders 
ADD CONSTRAINT chk_order_priority 
CHECK (priority IN ('LOW', 'NORMAL', 'HIGH', 'URGENT'));

-- Create index if needed for queries
CREATE INDEX idx_orders_priority ON orders(priority);

-- Update comment
COMMENT ON COLUMN orders.priority IS 'Order processing priority level';
```

**Data Migration:**
```sql
-- V8__migrate_customer_data.sql
-- Description: Migrate customer data from legacy format

-- Update customer status based on business rules
UPDATE customers 
SET status = CASE 
    WHEN last_order_date < CURRENT_DATE - INTERVAL '1 year' THEN 'INACTIVE'
    WHEN last_order_date >= CURRENT_DATE - INTERVAL '30 days' THEN 'ACTIVE'
    ELSE 'DORMANT'
END
WHERE status IS NULL;

-- Ensure data integrity
UPDATE customers 
SET updated_at = CURRENT_TIMESTAMP 
WHERE status IN ('INACTIVE', 'DORMANT');
```

**Create Index:**
```sql
-- V10__add_customer_search_indexes.sql
-- Description: Add indexes to improve customer search performance

-- Composite index for common query patterns
CREATE INDEX idx_customers_status_created_at 
ON customers(status, created_at);

-- Partial index for active customers only
CREATE INDEX idx_customers_active_email 
ON customers(email) 
WHERE status = 'ACTIVE';

-- Full-text search index
CREATE INDEX idx_customers_search 
ON customers USING gin(to_tsvector('english', 
    COALESCE(first_name, '') || ' ' || 
    COALESCE(last_name, '') || ' ' || 
    COALESCE(email, '')));
```

### Zero-Downtime Patterns

**Safe Column Addition:**
```sql
-- V12__add_customer_phone_safe.sql
-- Description: Add phone column to customers (safe for zero-downtime)

-- Step 1: Add optional column
ALTER TABLE customers 
ADD COLUMN phone VARCHAR(20);

-- Step 2: Add index
CREATE INDEX idx_customers_phone ON customers(phone);

-- Note: Application should handle NULL values
-- Make required in later migration after application deployment
```

**Safe Column Removal:**
```sql
-- V15__remove_deprecated_column.sql
-- Description: Remove deprecated column after application no longer uses it

-- Only remove after confirming application doesn't reference this column
ALTER TABLE customers 
DROP COLUMN deprecated_field;
```

### Repeatable Migrations

**Views:**
```sql
-- R__customer_order_summary_view.sql
-- Description: Customer order summary view (automatically updated)

CREATE OR REPLACE VIEW customer_order_summary AS
SELECT 
    c.id AS customer_id,
    c.email,
    c.first_name,
    c.last_name,
    COUNT(o.id) AS total_orders,
    COALESCE(SUM(o.total_amount), 0) AS total_spent,
    MAX(o.created_at) AS last_order_date,
    c.status AS customer_status
FROM customers c
LEFT JOIN orders o ON c.id = o.customer_id
GROUP BY c.id, c.email, c.first_name, c.last_name, c.status;

COMMENT ON VIEW customer_order_summary 
IS 'Summary of customer orders with spending totals';
```

### Migration Safety

**Idempotent Operations:**
```sql
-- V20__add_constraint_safe.sql
-- Description: Add constraint safely (idempotent)

-- Check if constraint exists before adding
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE table_name = 'orders' 
        AND constraint_name = 'chk_order_amount_positive'
    ) THEN
        ALTER TABLE orders 
        ADD CONSTRAINT chk_order_amount_positive 
        CHECK (total_amount > 0);
    END IF;
END $$;
```

**Large Data Migration:**
```sql
-- V25__migrate_large_dataset.sql
-- Description: Migrate large dataset in batches to avoid locks

DO $$
DECLARE
    batch_size INTEGER := 10000;
    processed INTEGER := 0;
    total INTEGER;
BEGIN
    -- Get total count
    SELECT COUNT(*) INTO total 
    FROM legacy_orders 
    WHERE migrated = false;
    
    -- Process in batches
    WHILE processed < total LOOP
        -- Migrate batch
        INSERT INTO orders (customer_id, order_number, total_amount, created_at)
        SELECT customer_id, order_number, total_amount, created_at
        FROM legacy_orders 
        WHERE migrated = false 
        LIMIT batch_size;
        
        -- Mark as migrated
        UPDATE legacy_orders 
        SET migrated = true 
        WHERE id IN (
            SELECT id FROM legacy_orders 
            WHERE migrated = false 
            LIMIT batch_size
        );
        
        processed := processed + batch_size;
        
        -- Brief pause to reduce system load
        PERFORM pg_sleep(0.1);
    END LOOP;
    
    RAISE NOTICE 'Migrated % records', total;
END $$;
```

## Migration Testing

Always create corresponding test:
```java
@Test
void shouldApplyMigrationSuccessfully() {
    // Verify migration applied
    Integer migrationCount = jdbcTemplate.queryForObject(
        "SELECT COUNT(*) FROM flyway_schema_history WHERE version = ?",
        Integer.class, "1"
    );
    assertThat(migrationCount).isEqualTo(1);
    
    // Verify table structure
    Boolean tableExists = jdbcTemplate.queryForObject(
        "SELECT EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'orders')",
        Boolean.class
    );
    assertThat(tableExists).isTrue();
}
```

## Best Practices Checklist

Before creating migration:
- [ ] Understand current database state
- [ ] Plan for zero-downtime deployment if needed
- [ ] Consider performance impact
- [ ] Plan rollback strategy
- [ ] Use appropriate naming convention
- [ ] Include comprehensive comments

After creating migration:
- [ ] Test migration locally
- [ ] Test with production-like data volume
- [ ] Verify application works with changes
- [ ] Create corresponding entity/model updates
- [ ] Update documentation if needed

## Error Handling

If migration fails:
1. Check Flyway schema history table
2. Manually rollback changes if needed
3. Fix migration script
4. Clear failed migration from history
5. Re-run migration

## File Location

Place migration files in:
```
src/main/resources/db/migration/
├── V1__initial_schema.sql
├── V2__add_orders_table.sql
├── V3__add_indexes.sql
└── R__create_views.sql
```