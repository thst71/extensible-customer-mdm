package de.beanfactory.mdm.security;

/**
 * Central authorization enforcement point for the domain layer (R-10).
 *
 * <p><b>PERMISSION-CHECK:</b> Services call {@link #require(Action, Scope)} at the start of
 * every mutation (and sensitive reads). In this iteration the only wired implementation is
 * {@link AllowAllPermissionChecker}, which permits everything. Replace it with a real
 * implementation (role + scope evaluation against the authenticated principal) to switch on
 * authorization — no service code needs to change.
 */
public interface PermissionChecker {

    /**
     * @throws de.beanfactory.mdm.error.ForbiddenException if the current principal may not
     *         perform {@code action} within {@code scope}.
     */
    void require(Action action, Scope scope);
}

