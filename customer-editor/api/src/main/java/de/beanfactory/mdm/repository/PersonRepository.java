package de.beanfactory.mdm.repository;

import de.beanfactory.mdm.domain.Person;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PersonRepository extends JpaRepository<Person, UUID> {
    List<Person> findByCustomerId(UUID customerId);
    List<Person> findByOrganizationId(UUID organizationId);
    List<Person> findByNameContainingIgnoreCaseOrLastnameContainingIgnoreCase(String name, String lastname);
}

