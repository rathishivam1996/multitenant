-- Drop the table if it exists (use with caution, especially in production)
 DROP TABLE IF EXISTS database_master;

-- Create the database_master table with all columns matching the entity
CREATE TABLE IF NOT EXISTS database_master (
    tenant_id VARCHAR(50) PRIMARY KEY, -- Matches entity size constraint
    database_type VARCHAR(20) NOT NULL, -- Matches entity Enum name size, NOT NULL as per entity
    database_url VARCHAR(255) NOT NULL, -- Corrected column name to match entity
    username VARCHAR(100) NOT NULL,     -- Matches entity size constraint
    password VARCHAR(100) NOT NULL,     -- Matches entity size constraint
    driver_class_name VARCHAR(100) NOT NULL, -- Matches entity size constraint
    hibernate_dialect VARCHAR(255) NOT NULL, -- Matches entity size constraint, NOT NULL as per entity
    schema_name VARCHAR(50),            -- Matches entity size constraint, Optional
    jdbc_connection_properties TEXT,    -- Optional, TEXT for potentially long strings
    other_jpa_properties TEXT,          -- Optional, TEXT for storing JSON string
    is_active BOOLEAN NOT NULL DEFAULT TRUE, -- Matches entity default and NOT NULL
    created_at TIMESTAMP WITH TIME ZONE NOT NULL, -- Matches entity Instant
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL  -- Matches entity Instant
);

-- Add comments for clarity (Optional but good practice)
COMMENT ON COLUMN database_master.tenant_id IS 'Unique identifier for the tenant';
COMMENT ON COLUMN database_master.database_type IS 'Type of the tenant database (e.g., POSTGRES, MYSQL)';
COMMENT ON COLUMN database_master.database_url IS 'JDBC connection URL for the tenant database';
COMMENT ON COLUMN database_master.username IS 'Username for the tenant database';
COMMENT ON COLUMN database_master.password IS 'Password for the tenant database (consider encryption)';
COMMENT ON COLUMN database_master.driver_class_name IS 'JDBC driver class name for the tenant database';
COMMENT ON COLUMN database_master.hibernate_dialect IS 'Hibernate Dialect class name for the tenant database';
COMMENT ON COLUMN database_master.schema_name IS 'Default schema name for the tenant database (optional)';
COMMENT ON COLUMN database_master.jdbc_connection_properties IS 'Additional JDBC connection properties (optional, JSON format)';
COMMENT ON COLUMN database_master.other_jpa_properties IS 'Other Hibernate/JPA properties (optional, JSON format)';
COMMENT ON COLUMN database_master.is_active IS 'Indicates if the tenant configuration is active';
COMMENT ON COLUMN database_master.created_at IS 'Timestamp when the record was created';
COMMENT ON COLUMN database_master.updated_at IS 'Timestamp when the record was last updated';
