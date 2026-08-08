package de.beanfactory.mdm.web.dto;

import de.beanfactory.mdm.common.AuditFields;

import java.time.LocalDateTime;

/** Read-only audit projection returned with every entity (R-08). */
public record AuditDto(
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static AuditDto of(AuditFields a) {
        if (a == null) return null;
        return new AuditDto(a.getCreatedAt(), a.getCreatedBy(), a.getUpdatedAt(), a.getUpdatedBy());
    }
}


