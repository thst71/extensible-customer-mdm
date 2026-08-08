package de.beanfactory.mdm.domain;

import de.beanfactory.mdm.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Polymorphic cross-system identity mapping (R-09). {@code entityId} is a polymorphic anchor
 * (no FK by design); uniqueness of (system_name, entity_type, external_id) is DB-enforced.
 */
@Entity
@Table(name = "externalreference")
public class ExternalReference extends BaseEntity {

    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private UUID entityId;

    @Column(name = "system_name", nullable = false)
    private String systemName;

    @Column(name = "external_id", nullable = false)
    private String externalId;

    @Column(name = "external_context")
    private String externalContext;

    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public UUID getEntityId() { return entityId; }
    public void setEntityId(UUID entityId) { this.entityId = entityId; }
    public String getSystemName() { return systemName; }
    public void setSystemName(String systemName) { this.systemName = systemName; }
    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }
    public String getExternalContext() { return externalContext; }
    public void setExternalContext(String externalContext) { this.externalContext = externalContext; }
}

