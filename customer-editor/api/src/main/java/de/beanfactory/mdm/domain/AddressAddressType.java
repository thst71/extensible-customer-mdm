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

/** M:N link Address &lt;-&gt; AddressType (R-04): an address may carry several types. */
@Entity
@Table(name = "addressaddresstype")
public class AddressAddressType extends BaseJunction {

    @EmbeddedId
    private Id id;

    public Id getId() { return id; }
    public void setId(Id id) { this.id = id; }

    @Embeddable
    public static class Id implements Serializable {
        @Column(name = "address_type_id", nullable = false)
        private UUID addressTypeId;
        @Column(name = "address_id", nullable = false)
        private UUID addressId;

        public Id() { }
        public Id(UUID addressTypeId, UUID addressId) {
            this.addressTypeId = addressTypeId;
            this.addressId = addressId;
        }
        public UUID getAddressTypeId() { return addressTypeId; }
        public UUID getAddressId() { return addressId; }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id id)) return false;
            return Objects.equals(addressTypeId, id.addressTypeId) && Objects.equals(addressId, id.addressId);
        }
        @Override public int hashCode() { return Objects.hash(addressTypeId, addressId); }
    }
}


