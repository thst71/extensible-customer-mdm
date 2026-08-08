package de.beanfactory.mdm.common;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

/**
 * Core tenant-owned entities add a soft-deactivate flag (R-01): referenced records are
 * deactivated rather than hard-deleted.
 */
@MappedSuperclass
public abstract class CoreEntity extends BaseEntity {

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

