package de.beanfactory.mdm.domain;

import de.beanfactory.mdm.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Sub-national state master data (R-03). Use the N/A sentinel for stateless countries. */
@Entity
@Table(name = "state")
public class State extends BaseEntity {

    @Column(name = "default_name", nullable = false)
    private String defaultName;

    public String getDefaultName() { return defaultName; }
    public void setDefaultName(String defaultName) { this.defaultName = defaultName; }
}

