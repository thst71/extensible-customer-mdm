package de.beanfactory.mdm.domain;

import de.beanfactory.mdm.common.CoreEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Node in the self-referencing organization tree (R-02). FK columns are mapped as plain
 * UUIDs on purpose — cross-table invariants are enforced in the service layer, not by JPA
 * associations (see PERFORMANCE_CONSIDERATIONS.md).
 */
@Entity
@Table(name = "organization")
public class Organization extends CoreEntity {

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "organizationtype_id", nullable = false)
    private UUID organizationTypeId;

    /** Null for the tree root. */
    @Column(name = "super_organization_id")
    private UUID superOrganizationId;

    public UUID getCustomerId() { return customerId; }
    public void setCustomerId(UUID customerId) { this.customerId = customerId; }
    public UUID getOrganizationTypeId() { return organizationTypeId; }
    public void setOrganizationTypeId(UUID organizationTypeId) { this.organizationTypeId = organizationTypeId; }
    public UUID getSuperOrganizationId() { return superOrganizationId; }
    public void setSuperOrganizationId(UUID superOrganizationId) { this.superOrganizationId = superOrganizationId; }
}

