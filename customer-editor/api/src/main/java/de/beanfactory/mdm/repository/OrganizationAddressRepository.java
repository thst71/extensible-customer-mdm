package de.beanfactory.mdm.repository;

import de.beanfactory.mdm.domain.OrganizationAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrganizationAddressRepository extends JpaRepository<OrganizationAddress, OrganizationAddress.Id> {
    List<OrganizationAddress> findByIdOrganizationId(UUID organizationId);
    List<OrganizationAddress> findByIdAddressId(UUID addressId);
}

