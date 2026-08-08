package de.beanfactory.mdm.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/** DTOs for the Organization aggregate and its tree (R-02). */
public final class OrganizationDtos {
    private OrganizationDtos() { }

    public record CreateRequest(
            @NotNull UUID customerId,
            @NotNull UUID organizationTypeId,
            UUID superOrganizationId   // null => root
    ) { }

    public record UpdateRequest(
            @NotNull UUID organizationTypeId,
            @NotNull Long version
    ) { }

    public record ReparentRequest(
            UUID newSuperOrganizationId, // null => make root
            @NotNull Long version
    ) { }

    public record Response(
            UUID id,
            UUID customerId,
            UUID organizationTypeId,
            UUID superOrganizationId,
            boolean active,
            Long version,
            AuditDto audit
    ) { }

    /** Recursive node for the tree view (R-02). */
    public record TreeNode(
            UUID id,
            UUID organizationTypeId,
            List<TreeNode> children
    ) { }
}

