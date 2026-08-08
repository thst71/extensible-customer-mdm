package de.beanfactory.mdm.repository;

import de.beanfactory.mdm.domain.ExternalReference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExternalReferenceRepository extends JpaRepository<ExternalReference, UUID> {

    /** Reverse lookup: all external ids for one MDM entity (R-09). */
    List<ExternalReference> findByEntityTypeAndEntityId(String entityType, UUID entityId);

    /** Race-safe dedup helper backing the DB UNIQUE (system_name, entity_type, external_id). */
    Optional<ExternalReference> findBySystemNameAndEntityTypeAndExternalId(
            String systemName, String entityType, String externalId);

    List<ExternalReference> findByEntityId(UUID entityId);
}

