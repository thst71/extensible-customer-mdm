package de.beanfactory.mdm.service;

import de.beanfactory.mdm.common.AuditContext;
import de.beanfactory.mdm.domain.Address;
import de.beanfactory.mdm.domain.AddressAddressType;
import de.beanfactory.mdm.domain.Organization;
import de.beanfactory.mdm.domain.OrganizationAddress;
import de.beanfactory.mdm.domain.Person;
import de.beanfactory.mdm.domain.PersonAddress;
import de.beanfactory.mdm.error.InvariantViolationException;
import de.beanfactory.mdm.error.NotFoundException;
import de.beanfactory.mdm.repository.AddressAddressTypeRepository;
import de.beanfactory.mdm.repository.AddressRepository;
import de.beanfactory.mdm.repository.OrganizationAddressRepository;
import de.beanfactory.mdm.repository.OrganizationRepository;
import de.beanfactory.mdm.repository.PersonAddressRepository;
import de.beanfactory.mdm.repository.PersonRepository;
import de.beanfactory.mdm.security.Action;
import de.beanfactory.mdm.security.PermissionChecker;
import de.beanfactory.mdm.security.Scope;
import de.beanfactory.mdm.web.dto.AssignmentDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * M:N assignment management (R-04) with tenant-consistency validation (R-05) and
 * duplicate-assignment protection via the composite primary keys.
 */
@Service
@Transactional
public class AssignmentService {

    private final PersonAddressRepository personAddresses;
    private final OrganizationAddressRepository organizationAddresses;
    private final AddressAddressTypeRepository addressAddressTypes;
    private final PersonRepository persons;
    private final OrganizationRepository organizations;
    private final AddressRepository addresses;
    private final PermissionChecker permissions;
    private final AuditContext audit;

    public AssignmentService(PersonAddressRepository personAddresses,
                             OrganizationAddressRepository organizationAddresses,
                             AddressAddressTypeRepository addressAddressTypes,
                             PersonRepository persons,
                             OrganizationRepository organizations,
                             AddressRepository addresses,
                             PermissionChecker permissions,
                             AuditContext audit) {
        this.personAddresses = personAddresses;
        this.organizationAddresses = organizationAddresses;
        this.addressAddressTypes = addressAddressTypes;
        this.persons = persons;
        this.organizations = organizations;
        this.addresses = addresses;
        this.permissions = permissions;
        this.audit = audit;
    }

    // ---- Person <-> Address ----------------------------------------------
    public AssignmentDtos.LinkResponse attachPersonAddress(UUID personId, UUID addressId) {
        Person p = requirePerson(personId);
        Address a = requireAddress(addressId);
        // PERMISSION-CHECK: mutate assignments within the tenant.
        permissions.require(Action.UPDATE, Scope.customer(p.getCustomerId()));
        // Invariant (R-05): address and person must share the tenant.
        if (!a.getCustomerId().equals(p.getCustomerId())) {
            throw new InvariantViolationException("addressId",
                    "Address belongs to a different customer than the person.");
        }
        PersonAddress.Id id = new PersonAddress.Id(personId, addressId);
        if (personAddresses.existsById(id)) {
            return new AssignmentDtos.LinkResponse(personId, addressId, false);
        }
        PersonAddress link = new PersonAddress();
        link.setId(id);
        link.getAudit().onCreate(audit.actor());
        personAddresses.save(link);
        return new AssignmentDtos.LinkResponse(personId, addressId, true);
    }

    public void detachPersonAddress(UUID personId, UUID addressId) {
        Person p = requirePerson(personId);
        permissions.require(Action.UPDATE, Scope.customer(p.getCustomerId()));
        personAddresses.deleteById(new PersonAddress.Id(personId, addressId));
    }

    // ---- Organization <-> Address ----------------------------------------
    public AssignmentDtos.LinkResponse attachOrganizationAddress(UUID organizationId, UUID addressId) {
        Organization o = requireOrganization(organizationId);
        Address a = requireAddress(addressId);
        permissions.require(Action.UPDATE, Scope.organization(o.getCustomerId(), organizationId));
        if (!a.getCustomerId().equals(o.getCustomerId())) {
            throw new InvariantViolationException("addressId",
                    "Address belongs to a different customer than the organization.");
        }
        OrganizationAddress.Id id = new OrganizationAddress.Id(organizationId, addressId);
        if (organizationAddresses.existsById(id)) {
            return new AssignmentDtos.LinkResponse(organizationId, addressId, false);
        }
        OrganizationAddress link = new OrganizationAddress();
        link.setId(id);
        link.getAudit().onCreate(audit.actor());
        organizationAddresses.save(link);
        return new AssignmentDtos.LinkResponse(organizationId, addressId, true);
    }

    public void detachOrganizationAddress(UUID organizationId, UUID addressId) {
        Organization o = requireOrganization(organizationId);
        permissions.require(Action.UPDATE, Scope.organization(o.getCustomerId(), organizationId));
        organizationAddresses.deleteById(new OrganizationAddress.Id(organizationId, addressId));
    }

    // ---- Address <-> AddressType -----------------------------------------
    public AssignmentDtos.LinkResponse addAddressType(UUID addressId, UUID addressTypeId) {
        Address a = requireAddress(addressId);
        permissions.require(Action.UPDATE, Scope.customer(a.getCustomerId()));
        AddressAddressType.Id id = new AddressAddressType.Id(addressTypeId, addressId);
        if (addressAddressTypes.existsById(id)) {
            return new AssignmentDtos.LinkResponse(addressId, addressTypeId, false);
        }
        AddressAddressType link = new AddressAddressType();
        link.setId(id);
        link.getAudit().onCreate(audit.actor());
        addressAddressTypes.save(link);
        return new AssignmentDtos.LinkResponse(addressId, addressTypeId, true);
    }

    public void removeAddressType(UUID addressId, UUID addressTypeId) {
        Address a = requireAddress(addressId);
        permissions.require(Action.UPDATE, Scope.customer(a.getCustomerId()));
        addressAddressTypes.deleteById(new AddressAddressType.Id(addressTypeId, addressId));
    }

    private Person requirePerson(UUID id) {
        return persons.findById(id).orElseThrow(() -> new NotFoundException("Person not found: " + id));
    }

    private Organization requireOrganization(UUID id) {
        return organizations.findById(id).orElseThrow(() -> new NotFoundException("Organization not found: " + id));
    }

    private Address requireAddress(UUID id) {
        return addresses.findById(id).orElseThrow(() -> new NotFoundException("Address not found: " + id));
    }
}

