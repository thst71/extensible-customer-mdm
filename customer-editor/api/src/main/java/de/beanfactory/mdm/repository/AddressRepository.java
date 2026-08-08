package de.beanfactory.mdm.repository;

import de.beanfactory.mdm.domain.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AddressRepository extends JpaRepository<Address, UUID> {
    List<Address> findByCustomerId(UUID customerId);
    List<Address> findByCityContainingIgnoreCase(String city);
}

