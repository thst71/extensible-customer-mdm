package de.beanfactory.mdm.repository;

import de.beanfactory.mdm.domain.OrganizationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrganizationTypeRepository extends JpaRepository<OrganizationType, UUID> {
}

