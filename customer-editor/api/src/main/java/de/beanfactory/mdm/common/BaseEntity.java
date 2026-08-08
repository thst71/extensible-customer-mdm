package de.beanfactory.mdm.common;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;

import java.util.UUID;

/**
 * Base for all single-row entities: assigned {@code uuid} PK, optimistic-concurrency
 * {@code version} (R-10) and embedded {@link AuditFields} (R-08).
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Embedded
    private AuditFields audit = new AuditFields();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Long getVersion() { return version; }
    public AuditFields getAudit() { return audit; }
}


