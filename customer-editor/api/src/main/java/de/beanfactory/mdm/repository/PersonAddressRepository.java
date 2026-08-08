package de.beanfactory.mdm.repository;

import de.beanfactory.mdm.domain.PersonAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PersonAddressRepository extends JpaRepository<PersonAddress, PersonAddress.Id> {
    List<PersonAddress> findByIdPersonId(UUID personId);
    List<PersonAddress> findByIdAddressId(UUID addressId);
}

