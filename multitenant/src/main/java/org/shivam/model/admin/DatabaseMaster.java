package org.shivam.model.admin;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.shivam.converter.JpaJsonMapConverter;

import java.io.Serializable;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

@Getter
@Setter
@Accessors(chain = true)
@Entity
@Table(name = "database_master")
public class DatabaseMaster implements Serializable {

    @Id
    @Column(name = "tenant_id", unique = true, nullable = false, length = 50)
    private String tenantId;

    @Enumerated(EnumType.STRING)
    @Column(name = "database_type", nullable = false, length = 20)
    private DatabaseType databaseType;

    @Column(name = "database_url", nullable = false, length = 255)
    private String databaseUrl;

    @Column(name = "username", nullable = false, length = 100)
    private String username;

    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Column(name = "driver_class_name", nullable = false, length = 100)
    private String driverClassName;

    @Column(name = "hibernate_dialect", nullable = false, length = 255)
    private String hibernateDialect;

    @Column(name = "schema_name", length = 50)
    private String schemaName;

    @Column(name = "jdbc_connection_properties", columnDefinition = "TEXT")
    private String jdbcConnectionProperties;

    @Column(name = "other_jpa_properties", columnDefinition = "TEXT")
    @Convert(converter = JpaJsonMapConverter.class)
    private Map<String, String> otherJpaProperties;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DatabaseMaster)) return false;
        DatabaseMaster that = (DatabaseMaster) o;
        return Objects.equals(tenantId, that.tenantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tenantId);
    }
}
