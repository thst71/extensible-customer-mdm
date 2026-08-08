package de.beanfactory.mdm.service;

import de.beanfactory.mdm.common.AuditContext;
import de.beanfactory.mdm.domain.Customer;
import de.beanfactory.mdm.error.ConflictException;
import de.beanfactory.mdm.error.NotFoundException;
import de.beanfactory.mdm.repository.CustomerRepository;
import de.beanfactory.mdm.security.Action;
import de.beanfactory.mdm.security.PermissionChecker;
import de.beanfactory.mdm.security.Scope;
import de.beanfactory.mdm.web.dto.AuditDto;
import de.beanfactory.mdm.web.dto.CustomerDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customers;
    private final PermissionChecker permissions;
    private final AuditContext audit;

    public CustomerService(CustomerRepository customers, PermissionChecker permissions, AuditContext audit) {
        this.customers = customers;
        this.permissions = permissions;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<CustomerDtos.Response> list() {
        // PERMISSION-CHECK: read access to the customer list.
        permissions.require(Action.READ, Scope.global());
        return customers.findAll().stream().map(CustomerService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CustomerDtos.Response get(UUID id) {
        Customer c = load(id);
        // PERMISSION-CHECK: read access scoped to this customer.
        permissions.require(Action.READ, Scope.customer(id));
        return toDto(c);
    }

    public CustomerDtos.Response create(CustomerDtos.CreateRequest req) {
        // PERMISSION-CHECK: creating a new customer (tenant) is typically an admin action.
        permissions.require(Action.CREATE, Scope.global());
        Customer c = new Customer();
        c.setId(UUID.randomUUID());
        c.setName(req.name());
        c.setActive(true);
        c.getAudit().onCreate(audit.actor());
        return toDto(customers.save(c));
    }

    public CustomerDtos.Response update(UUID id, CustomerDtos.UpdateRequest req) {
        Customer c = load(id);
        // PERMISSION-CHECK: update scoped to this customer.
        permissions.require(Action.UPDATE, Scope.customer(id));
        requireVersion(c.getVersion(), req.version());
        c.setName(req.name());
        c.getAudit().onUpdate(audit.actor());
        return toDto(customers.save(c));
    }

    /** Soft-deactivate instead of hard delete (R-01). */
    public void deactivate(UUID id, Long version) {
        Customer c = load(id);
        // PERMISSION-CHECK: deactivation scoped to this customer.
        permissions.require(Action.DEACTIVATE, Scope.customer(id));
        requireVersion(c.getVersion(), version);
        c.setActive(false);
        c.getAudit().onUpdate(audit.actor());
        customers.save(c);
    }

    private Customer load(UUID id) {
        return customers.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + id));
    }

    static void requireVersion(Long actual, Long expected) {
        if (expected != null && !expected.equals(actual)) {
            throw new ConflictException("Stale update: expected version " + expected + " but was " + actual);
        }
    }

    static CustomerDtos.Response toDto(Customer c) {
        return new CustomerDtos.Response(
                c.getId(), c.getName(), c.isActive(), c.getVersion(), AuditDto.of(c.getAudit()));
    }
}

