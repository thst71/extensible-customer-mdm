package de.beanfactory.mdm.repository;

import de.beanfactory.mdm.domain.AddressAddressType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AddressAddressTypeRepository extends JpaRepository<AddressAddressType, AddressAddressType.Id> {
    List<AddressAddressType> findByIdAddressId(UUID addressId);
    List<AddressAddressType> findByIdAddressTypeId(UUID addressTypeId);
}

