package de.beanfactory.mdm.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

/** DTOs for cross-system identity mapping (R-09). */
public final class ExternalReferenceDtos {
    private ExternalReferenceDtos() { }

    public record CreateRequest(
            @NotBlank @Pattern(regexp = "Customer|Organization|Person|Address",
                    message = "entityType must be one of Customer|Organization|Person|Address")
            String entityType,
            @NotNull UUID entityId,
            @NotBlank String systemName,
            @NotBlank String externalId,
            String externalContext
    ) { }

    public record Response(
            UUID id,
            String entityType,
            UUID entityId,
            String systemName,
            String externalId,
            String externalContext,
            Long version,
            AuditDto audit
    ) { }
}

