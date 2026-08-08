package de.beanfactory.mdm.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** DTOs for the Person aggregate (R-01, R-05, R-06). */
public final class PersonDtos {
    private PersonDtos() { }

    public record CreateRequest(
            @NotBlank String name,
            @NotBlank String lastname,
            @NotNull UUID organizationId,
            @NotNull UUID customerId
    ) { }

    public record UpdateRequest(
            @NotBlank String name,
            @NotBlank String lastname,
            @NotNull UUID organizationId,
            @NotNull Long version
    ) { }

    public record Response(
            UUID id,
            String name,
            String lastname,
            UUID organizationId,
            UUID customerId,
            boolean active,
            Long version,
            AuditDto audit
    ) { }
}

