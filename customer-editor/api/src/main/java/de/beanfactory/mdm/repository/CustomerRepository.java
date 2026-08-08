package de.beanfactory.mdm.repository;

import de.beanfactory.mdm.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    List<Customer> findByActiveTrue();
    List<Customer> findByNameContainingIgnoreCase(String name);
}

