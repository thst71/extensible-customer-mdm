package de.beanfactory.mdm.repository;

import de.beanfactory.mdm.domain.AddressType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AddressTypeRepository extends JpaRepository<AddressType, UUID> {
}

