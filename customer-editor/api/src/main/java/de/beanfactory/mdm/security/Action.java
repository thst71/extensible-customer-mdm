package de.beanfactory.mdm.security;

/**
 * Coarse actions used at permission-enforcement points. Kept minimal on purpose.
 */
public enum Action {
    READ,
    CREATE,
    UPDATE,
    DEACTIVATE,
    MERGE,
    MANAGE_REFERENCE_DATA,
    MANAGE_EXTERNAL_REFERENCE
}

