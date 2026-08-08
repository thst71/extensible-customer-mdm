package de.beanfactory.mdm.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** DTOs for the Customer aggregate (R-01). */
public final class CustomerDtos {
    private CustomerDtos() { }

    public record CreateRequest(
            @NotBlank String name
    ) { }

    public record UpdateRequest(
            @NotBlank String name,
            @NotNull Long version   // optimistic concurrency (R-10)
    ) { }

    public record Response(
            UUID id,
            String name,
            boolean active,
            Long version,
            AuditDto audit
    ) { }
}

