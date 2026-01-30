BEGIN;

INSERT INTO database_master (
    tenant_id,
    database_type,
    database_url,
    username,
    password,
    driver_class_name,
    hibernate_dialect,
    schema_name,
    jdbc_connection_properties,
    other_jpa_properties,
    is_active,
    created_at,
    updated_at
) VALUES (
    'tenant1',
    'POSTGRES', -- Example database_type
    'jdbc:postgresql://localhost:5432/shivam_dev',
    'postgres',
    'Tant@n29',
    'org.postgresql.Driver',
    'org.hibernate.dialect.PostgreSQLDialect', -- Example hibernate_dialect
    'public', -- Example schema_name (optional, can be NULL)
    'ssl=false', -- Example jdbc_connection_properties (optional, can be NULL)
    '{"hibernate.jdbc.fetch_size": "50", "hibernate.show_sql": "true"}', -- Example other_jpa_properties (optional, can be NULL)
    TRUE, -- is_active
    NOW(), -- created_at
    NOW()  -- updated_at
),
(
    'tenant2',
    'POSTGRES', -- Example database_type (assuming it's also Postgres)
    'jdbc:postgresql://172.29.57.242:5432/ePay_SIT',
    'DEV_APP',
    'Devapp123',
    'org.postgresql.Driver',
    'org.hibernate.dialect.PostgreSQLDialect', -- Example hibernate_dialect
    NULL, -- schema_name (optional, can be NULL)
    NULL, -- jdbc_connection_properties (optional, can be NULL)
    NULL, -- other_jpa_properties (optional, can be NULL)
    TRUE, -- is_active
    NOW(), -- created_at
    NOW()  -- updated_at
);

COMMIT;