package de.beanfactory.mdm.domain;

import de.beanfactory.mdm.common.BaseJunction;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** M:N link Person &lt;-&gt; Address (R-04). */
@Entity
@Table(name = "personaddress")
public class PersonAddress extends BaseJunction {

    @EmbeddedId
    private Id id;

    public Id getId() { return id; }
    public void setId(Id id) { this.id = id; }

    @Embeddable
    public static class Id implements Serializable {
        @Column(name = "person_id", nullable = false)
        private UUID personId;
        @Column(name = "address_id", nullable = false)
        private UUID addressId;

        public Id() { }
        public Id(UUID personId, UUID addressId) {
            this.personId = personId;
            this.addressId = addressId;
        }
        public UUID getPersonId() { return personId; }
        public UUID getAddressId() { return addressId; }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id id)) return false;
            return Objects.equals(personId, id.personId) && Objects.equals(addressId, id.addressId);
        }
        @Override public int hashCode() { return Objects.hash(personId, addressId); }
    }
}


