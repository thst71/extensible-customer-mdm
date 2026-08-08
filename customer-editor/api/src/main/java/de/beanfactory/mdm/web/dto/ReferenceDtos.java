package de.beanfactory.mdm.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

/** DTOs for controlled reference/master data (R-03). */
public final class ReferenceDtos {
    private ReferenceDtos() { }

    // --- Country -----------------------------------------------------------
    public record CountryCreateRequest(
            @NotBlank @Pattern(regexp = "^[A-Z]{3}$", message = "iso_code must match ^[A-Z]{3}$") String isoCode,
            @NotBlank String defaultName
    ) { }

    public record CountryUpdateRequest(
            @NotBlank @Pattern(regexp = "^[A-Z]{3}$", message = "iso_code must match ^[A-Z]{3}$") String isoCode,
            @NotBlank String defaultName,
            @NotNull Long version
    ) { }

    public record CountryResponse(UUID id, String isoCode, String defaultName, Long version, AuditDto audit) { }

    // --- Generic name-only lookups (State/AddressType/OrganizationType) -----
    public record NamedCreateRequest(@NotBlank String defaultName) { }

    public record NamedUpdateRequest(@NotBlank String defaultName, @NotNull Long version) { }

    public record NamedResponse(UUID id, String defaultName, Long version, AuditDto audit) { }
}

