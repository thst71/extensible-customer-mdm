package de.beanfactory.mdm.web.dto;

import java.util.UUID;

/** DTOs for M:N assignment management (R-04) and match/merge (R-07). */
public final class AssignmentDtos {
    private AssignmentDtos() { }

    public record LinkResponse(UUID leftId, UUID rightId, boolean created) { }

    /** Merge two Persons: {@code duplicateId} is merged into {@code survivorId} (R-07). */
    public record MergePersonsRequest(UUID survivorId, UUID duplicateId) { }

    public record DuplicateGroup(String key, java.util.List<UUID> memberIds) { }
}

