package de.beanfactory.mdm.repository;

import de.beanfactory.mdm.domain.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
    List<Organization> findByCustomerId(UUID customerId);
    List<Organization> findByCustomerIdAndActiveTrue(UUID customerId);
    List<Organization> findBySuperOrganizationId(UUID superOrganizationId);
    long countBySuperOrganizationId(UUID superOrganizationId);
}

