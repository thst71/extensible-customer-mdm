package de.beanfactory.mdm.error;

/** Optimistic-concurrency or uniqueness conflict (R-10, R-09) -> HTTP 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}

