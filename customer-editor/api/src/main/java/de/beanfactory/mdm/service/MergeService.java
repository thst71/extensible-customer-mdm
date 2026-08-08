package de.beanfactory.mdm.service;

import de.beanfactory.mdm.common.AuditContext;
import de.beanfactory.mdm.domain.Person;
import de.beanfactory.mdm.domain.PersonAddress;
import de.beanfactory.mdm.error.InvariantViolationException;
import de.beanfactory.mdm.error.NotFoundException;
import de.beanfactory.mdm.repository.PersonAddressRepository;
import de.beanfactory.mdm.repository.PersonRepository;
import de.beanfactory.mdm.security.Action;
import de.beanfactory.mdm.security.PermissionChecker;
import de.beanfactory.mdm.security.Scope;
import de.beanfactory.mdm.web.dto.PersonDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Match/Merge for Person (R-07). The {@code duplicate} is merged into the {@code survivor}:
 * all junction references are re-pointed to the survivor and the duplicate is soft-deactivated.
 *
 * <p>Survivorship rule (kept simple here): the survivor's own field values win; only
 * relationships are absorbed. A richer field-level survivorship policy is a future extension.
 */
@Service
@Transactional
public class MergeService {

    private final PersonRepository persons;
    private final PersonAddressRepository personAddresses;
    private final PermissionChecker permissions;
    private final AuditContext audit;

    public MergeService(PersonRepository persons,
                        PersonAddressRepository personAddresses,
                        PermissionChecker permissions,
                        AuditContext audit) {
        this.persons = persons;
        this.personAddresses = personAddresses;
        this.permissions = permissions;
        this.audit = audit;
    }

    public PersonDtos.Response mergePersons(UUID survivorId, UUID duplicateId) {
        if (survivorId.equals(duplicateId)) {
            throw new InvariantViolationException("duplicateId", "Survivor and duplicate must differ.");
        }
        Person survivor = persons.findById(survivorId)
                .orElseThrow(() -> new NotFoundException("Survivor person not found: " + survivorId));
        Person duplicate = persons.findById(duplicateId)
                .orElseThrow(() -> new NotFoundException("Duplicate person not found: " + duplicateId));

        // PERMISSION-CHECK: merge is a sensitive stewardship action.
        permissions.require(Action.MERGE, Scope.customer(survivor.getCustomerId()));

        // Invariant (R-05/R-07): only merge within the same tenant.
        if (!survivor.getCustomerId().equals(duplicate.getCustomerId())) {
            throw new InvariantViolationException("duplicateId",
                    "Cannot merge persons from different customers.");
        }

        // Re-point PersonAddress links (composite PK => delete + re-insert on survivor).
        for (PersonAddress link : personAddresses.findByIdPersonId(duplicateId)) {
            UUID addressId = link.getId().getAddressId();
            personAddresses.deleteById(new PersonAddress.Id(duplicateId, addressId));
            PersonAddress.Id survivorLinkId = new PersonAddress.Id(survivorId, addressId);
            if (!personAddresses.existsById(survivorLinkId)) {
                PersonAddress moved = new PersonAddress();
                moved.setId(survivorLinkId);
                moved.getAudit().onCreate(audit.actor());
                personAddresses.save(moved);
            }
        }

        // Soft-deactivate the duplicate (no orphaned references remain).
        duplicate.setActive(false);
        duplicate.getAudit().onUpdate(audit.actor());
        persons.save(duplicate);

        survivor.getAudit().onUpdate(audit.actor());
        return PersonService.toDto(persons.save(survivor));
    }
}

