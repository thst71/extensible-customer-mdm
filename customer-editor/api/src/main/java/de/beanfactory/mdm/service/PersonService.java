package de.beanfactory.mdm.service;

import de.beanfactory.mdm.common.AuditContext;
import de.beanfactory.mdm.domain.Organization;
import de.beanfactory.mdm.domain.Person;
import de.beanfactory.mdm.error.InvariantViolationException;
import de.beanfactory.mdm.error.NotFoundException;
import de.beanfactory.mdm.repository.OrganizationRepository;
import de.beanfactory.mdm.repository.PersonRepository;
import de.beanfactory.mdm.security.Action;
import de.beanfactory.mdm.security.PermissionChecker;
import de.beanfactory.mdm.security.Scope;
import de.beanfactory.mdm.web.dto.AuditDto;
import de.beanfactory.mdm.web.dto.PersonDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PersonService {

    private final PersonRepository persons;
    private final OrganizationRepository organizations;
    private final PermissionChecker permissions;
    private final AuditContext audit;

    public PersonService(PersonRepository persons,
                         OrganizationRepository organizations,
                         PermissionChecker permissions,
                         AuditContext audit) {
        this.persons = persons;
        this.organizations = organizations;
        this.permissions = permissions;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<PersonDtos.Response> listByCustomer(UUID customerId) {
        permissions.require(Action.READ, Scope.customer(customerId));
        return persons.findByCustomerId(customerId).stream().map(PersonService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public PersonDtos.Response get(UUID id) {
        Person p = load(id);
        permissions.require(Action.READ, Scope.customer(p.getCustomerId()));
        return toDto(p);
    }

    public PersonDtos.Response create(PersonDtos.CreateRequest req) {
        permissions.require(Action.CREATE, Scope.customer(req.customerId()));
        // Invariant (R-05): Person.customer_id must equal the owning Organization's customer_id.
        assertTenantConsistency(req.organizationId(), req.customerId());
        Person p = new Person();
        p.setId(UUID.randomUUID());
        p.setName(req.name());
        p.setLastname(req.lastname());
        p.setOrganizationId(req.organizationId());
        p.setCustomerId(req.customerId());
        p.setActive(true);
        p.getAudit().onCreate(audit.actor());
        return toDto(persons.save(p));
    }

    public PersonDtos.Response update(UUID id, PersonDtos.UpdateRequest req) {
        Person p = load(id);
        permissions.require(Action.UPDATE, Scope.customer(p.getCustomerId()));
        CustomerService.requireVersion(p.getVersion(), req.version());
        // Invariant (R-05): re-assigning to another organization must stay within the tenant.
        assertTenantConsistency(req.organizationId(), p.getCustomerId());
        p.setName(req.name());
        p.setLastname(req.lastname());
        p.setOrganizationId(req.organizationId());
        p.getAudit().onUpdate(audit.actor());
        return toDto(persons.save(p));
    }

    public void deactivate(UUID id, Long version) {
        Person p = load(id);
        permissions.require(Action.DEACTIVATE, Scope.customer(p.getCustomerId()));
        CustomerService.requireVersion(p.getVersion(), version);
        p.setActive(false);
        p.getAudit().onUpdate(audit.actor());
        persons.save(p);
    }

    private void assertTenantConsistency(UUID organizationId, UUID customerId) {
        Organization org = organizations.findById(organizationId)
                .orElseThrow(() -> new NotFoundException("Organization not found: " + organizationId));
        if (!org.getCustomerId().equals(customerId)) {
            throw new InvariantViolationException("customerId",
                    "Person.customer_id must equal the organization's customer_id.");
        }
    }

    private Person load(UUID id) {
        return persons.findById(id)
                .orElseThrow(() -> new NotFoundException("Person not found: " + id));
    }

    static PersonDtos.Response toDto(Person p) {
        return new PersonDtos.Response(
                p.getId(), p.getName(), p.getLastname(), p.getOrganizationId(), p.getCustomerId(),
                p.isActive(), p.getVersion(), AuditDto.of(p.getAudit()));
    }
}

