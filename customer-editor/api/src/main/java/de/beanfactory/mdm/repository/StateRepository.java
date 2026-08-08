package de.beanfactory.mdm.repository;

import de.beanfactory.mdm.domain.State;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StateRepository extends JpaRepository<State, UUID> {
}

