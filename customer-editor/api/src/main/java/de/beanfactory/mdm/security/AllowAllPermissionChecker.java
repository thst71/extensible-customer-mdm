package de.beanfactory.mdm.security;

import org.springframework.stereotype.Component;

/**
 * STUB implementation of {@link PermissionChecker}: allows every action in every scope.
 *
 * <p><b>PERMISSION-CHECK (STUB):</b> This is the single place that makes the system run
 * without authorization. To enable RBAC, provide an alternative {@link PermissionChecker}
 * bean (e.g. {@code RbacPermissionChecker}) and remove/annotate-out this one.
 */
@Component
public class AllowAllPermissionChecker implements PermissionChecker {

    @Override
    public void require(Action action, Scope scope) {
        // PERMISSION-CHECK: intentionally a no-op in this iteration.
    }
}


