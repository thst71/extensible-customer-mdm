package de.beanfactory.mdm.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** DTOs for the Address aggregate (R-01, R-06). */
public final class AddressDtos {
    private AddressDtos() { }

    public record CreateRequest(
            @NotNull UUID customerId,
            String label,
            @NotBlank String address1,
            String address2,
            String address3,
            @NotBlank String zip,
            @NotBlank String city,
            @NotNull UUID countryId,
            @NotNull UUID stateId
    ) { }

    public record UpdateRequest(
            String label,
            @NotBlank String address1,
            String address2,
            String address3,
            @NotBlank String zip,
            @NotBlank String city,
            @NotNull UUID countryId,
            @NotNull UUID stateId,
            @NotNull Long version
    ) { }

    public record Response(
            UUID id,
            UUID customerId,
            String label,
            String address1,
            String address2,
            String address3,
            String zip,
            String city,
            UUID countryId,
            UUID stateId,
            boolean active,
            Long version,
            AuditDto audit
    ) { }
}

