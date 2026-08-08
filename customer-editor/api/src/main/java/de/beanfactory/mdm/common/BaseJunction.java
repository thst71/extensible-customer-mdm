package de.beanfactory.mdm.common;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;

/**
 * Junction base: optimistic-concurrency version + audit. The composite {@code @EmbeddedId}
 * is declared by each concrete junction entity (avoids generic-id type erasure issues).
 */
@MappedSuperclass
public abstract class BaseJunction {

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Embedded
    private AuditFields audit = new AuditFields();

    public Long getVersion() { return version; }
    public AuditFields getAudit() { return audit; }
}



