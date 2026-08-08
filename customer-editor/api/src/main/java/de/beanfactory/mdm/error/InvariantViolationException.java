package de.beanfactory.mdm.error;

/**
 * A cross-table / business invariant was violated (R-05, R-02) -> HTTP 422.
 * Carries the offending field so the UI can render a field-level message.
 */
public class InvariantViolationException extends RuntimeException {
    private final String field;

    public InvariantViolationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() { return field; }
}

