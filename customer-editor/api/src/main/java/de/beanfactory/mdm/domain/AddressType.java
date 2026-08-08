package de.beanfactory.mdm.domain;

import de.beanfactory.mdm.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Controlled vocabulary for address usage, e.g. Billing/Shipping (R-03). */
@Entity
@Table(name = "addresstype")
public class AddressType extends BaseEntity {

    @Column(name = "default_name", nullable = false)
    private String defaultName;

    public String getDefaultName() { return defaultName; }
    public void setDefaultName(String defaultName) { this.defaultName = defaultName; }
}

