package de.beanfactory.mdm.domain;

import de.beanfactory.mdm.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** ISO-3166 country master data (R-03). {@code iso_code} is DB-checked against ^[A-Z]{3}$. */
@Entity
@Table(name = "country")
public class Country extends BaseEntity {

    // DDL declares CHAR(3) (bpchar); map the JDBC type explicitly so schema validation passes.
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "iso_code", nullable = false, length = 3, columnDefinition = "char(3)")
    private String isoCode;

    @Column(name = "default_name", nullable = false)
    private String defaultName;

    public String getIsoCode() { return isoCode; }
    public void setIsoCode(String isoCode) { this.isoCode = isoCode; }
    public String getDefaultName() { return defaultName; }
    public void setDefaultName(String defaultName) { this.defaultName = defaultName; }
}

