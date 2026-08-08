package de.beanfactory.mdm.service;

import de.beanfactory.mdm.common.AuditContext;
import de.beanfactory.mdm.domain.Address;
import de.beanfactory.mdm.error.NotFoundException;
import de.beanfactory.mdm.repository.AddressRepository;
import de.beanfactory.mdm.security.Action;
import de.beanfactory.mdm.security.PermissionChecker;
import de.beanfactory.mdm.security.Scope;
import de.beanfactory.mdm.web.dto.AddressDtos;
import de.beanfactory.mdm.web.dto.AuditDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AddressService {

    private final AddressRepository addresses;
    private final PermissionChecker permissions;
    private final AuditContext audit;

    public AddressService(AddressRepository addresses, PermissionChecker permissions, AuditContext audit) {
        this.addresses = addresses;
        this.permissions = permissions;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<AddressDtos.Response> listByCustomer(UUID customerId) {
        permissions.require(Action.READ, Scope.customer(customerId));
        return addresses.findByCustomerId(customerId).stream().map(AddressService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AddressDtos.Response get(UUID id) {
        Address a = load(id);
        permissions.require(Action.READ, Scope.customer(a.getCustomerId()));
        return toDto(a);
    }

    public AddressDtos.Response create(AddressDtos.CreateRequest req) {
        permissions.require(Action.CREATE, Scope.customer(req.customerId()));
        Address a = new Address();
        a.setId(UUID.randomUUID());
        a.setCustomerId(req.customerId());
        a.setLabel(req.label() == null || req.label().isBlank() ? "unnamed" : req.label());
        a.setAddress1(req.address1());
        a.setAddress2(req.address2());
        a.setAddress3(req.address3());
        a.setZip(req.zip());
        a.setCity(req.city());
        a.setCountryId(req.countryId());
        a.setStateId(req.stateId());
        a.setActive(true);
        a.getAudit().onCreate(audit.actor());
        return toDto(addresses.save(a));
    }

    public AddressDtos.Response update(UUID id, AddressDtos.UpdateRequest req) {
        Address a = load(id);
        permissions.require(Action.UPDATE, Scope.customer(a.getCustomerId()));
        CustomerService.requireVersion(a.getVersion(), req.version());
        a.setLabel(req.label() == null || req.label().isBlank() ? "unnamed" : req.label());
        a.setAddress1(req.address1());
        a.setAddress2(req.address2());
        a.setAddress3(req.address3());
        a.setZip(req.zip());
        a.setCity(req.city());
        a.setCountryId(req.countryId());
        a.setStateId(req.stateId());
        a.getAudit().onUpdate(audit.actor());
        return toDto(addresses.save(a));
    }

    public void deactivate(UUID id, Long version) {
        Address a = load(id);
        permissions.require(Action.DEACTIVATE, Scope.customer(a.getCustomerId()));
        CustomerService.requireVersion(a.getVersion(), version);
        a.setActive(false);
        a.getAudit().onUpdate(audit.actor());
        addresses.save(a);
    }

    private Address load(UUID id) {
        return addresses.findById(id)
                .orElseThrow(() -> new NotFoundException("Address not found: " + id));
    }

    static AddressDtos.Response toDto(Address a) {
        return new AddressDtos.Response(
                a.getId(), a.getCustomerId(), a.getLabel(), a.getAddress1(), a.getAddress2(), a.getAddress3(),
                a.getZip(), a.getCity(), a.getCountryId(), a.getStateId(),
                a.isActive(), a.getVersion(), AuditDto.of(a.getAudit()));
    }
}

