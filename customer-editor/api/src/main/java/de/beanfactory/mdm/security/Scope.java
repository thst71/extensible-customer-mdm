package de.beanfactory.mdm.security;

import java.util.UUID;

/**
 * Authorization scope. Permissions anchor to a Customer and optionally an Organization
 * (R-10). A scope with no customer and no organization is considered global (reference-data
 * actions).
 */
public record Scope(UUID customerId, UUID organizationId) {

    public boolean isGlobal() {
        return customerId == null && organizationId == null;
    }

    public static Scope global() {
        return new Scope(null, null);
    }

    public static Scope customer(UUID customerId) {
        return new Scope(customerId, null);
    }

    public static Scope organization(UUID customerId, UUID organizationId) {
        return new Scope(customerId, organizationId);
    }
}


