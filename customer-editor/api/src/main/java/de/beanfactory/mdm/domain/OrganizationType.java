package de.beanfactory.mdm.domain;

import de.beanfactory.mdm.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Controlled vocabulary: single person, family, company, corporation (R-03). */
@Entity
@Table(name = "organizationtype")
public class OrganizationType extends BaseEntity {

    @Column(name = "default_name", nullable = false)
    private String defaultName;

    public String getDefaultName() { return defaultName; }
    public void setDefaultName(String defaultName) { this.defaultName = defaultName; }
}

