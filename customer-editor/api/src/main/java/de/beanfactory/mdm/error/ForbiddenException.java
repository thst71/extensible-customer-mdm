package de.beanfactory.mdm.error;

/**
 * Raised by a real {@link de.beanfactory.mdm.security.PermissionChecker} -> HTTP 403.
 * Never thrown by the allow-all stub, but wired into the error contract already.
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) { super(message); }
}

