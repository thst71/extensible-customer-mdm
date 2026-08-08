package de.beanfactory.mdm.common;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDateTime;

/**
 * Audit metadata carried by every entity (R-08).
 * {@code updatedAt} is additionally maintained by a DB trigger; JPA keeps it in sync on write.
 */
@Embeddable
public class AuditFields {

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false, updatable = false)
    private String createdBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", nullable = false)
    private String updatedBy;

    public void onCreate(String actor) {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = actor;
        this.updatedAt = now;
        this.updatedBy = actor;
    }

    public void onUpdate(String actor) {
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = actor;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getCreatedBy() { return createdBy; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getUpdatedBy() { return updatedBy; }
}


