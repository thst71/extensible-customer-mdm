package de.beanfactory.mdm.service;

import de.beanfactory.mdm.common.AuditContext;
import de.beanfactory.mdm.domain.AddressType;
import de.beanfactory.mdm.domain.Country;
import de.beanfactory.mdm.domain.OrganizationType;
import de.beanfactory.mdm.domain.State;
import de.beanfactory.mdm.error.NotFoundException;
import de.beanfactory.mdm.repository.AddressTypeRepository;
import de.beanfactory.mdm.repository.CountryRepository;
import de.beanfactory.mdm.repository.OrganizationTypeRepository;
import de.beanfactory.mdm.repository.StateRepository;
import de.beanfactory.mdm.security.Action;
import de.beanfactory.mdm.security.PermissionChecker;
import de.beanfactory.mdm.security.Scope;
import de.beanfactory.mdm.web.dto.AuditDto;
import de.beanfactory.mdm.web.dto.ReferenceDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Controlled reference/master data (R-03). All mutations require the
 * {@code MANAGE_REFERENCE_DATA} action, which a real permission checker maps to the
 * REFERENCE_DATA_STEWARD role.
 */
@Service
@Transactional
public class ReferenceDataService {

    private final CountryRepository countries;
    private final StateRepository states;
    private final AddressTypeRepository addressTypes;
    private final OrganizationTypeRepository organizationTypes;
    private final PermissionChecker permissions;
    private final AuditContext audit;

    public ReferenceDataService(CountryRepository countries,
                                StateRepository states,
                                AddressTypeRepository addressTypes,
                                OrganizationTypeRepository organizationTypes,
                                PermissionChecker permissions,
                                AuditContext audit) {
        this.countries = countries;
        this.states = states;
        this.addressTypes = addressTypes;
        this.organizationTypes = organizationTypes;
        this.permissions = permissions;
        this.audit = audit;
    }

    // ---- Country ----------------------------------------------------------
    @Transactional(readOnly = true)
    public List<ReferenceDtos.CountryResponse> listCountries() {
        permissions.require(Action.READ, Scope.global());
        return countries.findAll().stream().map(ReferenceDataService::toCountryDto).toList();
    }

    public ReferenceDtos.CountryResponse createCountry(ReferenceDtos.CountryCreateRequest req) {
        // PERMISSION-CHECK: reference-data editing (REFERENCE_DATA_STEWARD).
        permissions.require(Action.MANAGE_REFERENCE_DATA, Scope.global());
        Country c = new Country();
        c.setId(UUID.randomUUID());
        c.setIsoCode(req.isoCode());
        c.setDefaultName(req.defaultName());
        c.getAudit().onCreate(audit.actor());
        return toCountryDto(countries.save(c));
    }

    public ReferenceDtos.CountryResponse updateCountry(UUID id, ReferenceDtos.CountryUpdateRequest req) {
        permissions.require(Action.MANAGE_REFERENCE_DATA, Scope.global());
        Country c = countries.findById(id).orElseThrow(() -> new NotFoundException("Country not found: " + id));
        CustomerService.requireVersion(c.getVersion(), req.version());
        c.setIsoCode(req.isoCode());
        c.setDefaultName(req.defaultName());
        c.getAudit().onUpdate(audit.actor());
        return toCountryDto(countries.save(c));
    }

    // ---- State ------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<ReferenceDtos.NamedResponse> listStates() {
        permissions.require(Action.READ, Scope.global());
        return states.findAll().stream()
                .map(s -> new ReferenceDtos.NamedResponse(s.getId(), s.getDefaultName(), s.getVersion(), AuditDto.of(s.getAudit())))
                .toList();
    }

    public ReferenceDtos.NamedResponse createState(ReferenceDtos.NamedCreateRequest req) {
        permissions.require(Action.MANAGE_REFERENCE_DATA, Scope.global());
        State s = new State();
        s.setId(UUID.randomUUID());
        s.setDefaultName(req.defaultName());
        s.getAudit().onCreate(audit.actor());
        s = states.save(s);
        return new ReferenceDtos.NamedResponse(s.getId(), s.getDefaultName(), s.getVersion(), AuditDto.of(s.getAudit()));
    }

    // ---- AddressType ------------------------------------------------------
    @Transactional(readOnly = true)
    public List<ReferenceDtos.NamedResponse> listAddressTypes() {
        permissions.require(Action.READ, Scope.global());
        return addressTypes.findAll().stream()
                .map(t -> new ReferenceDtos.NamedResponse(t.getId(), t.getDefaultName(), t.getVersion(), AuditDto.of(t.getAudit())))
                .toList();
    }

    public ReferenceDtos.NamedResponse createAddressType(ReferenceDtos.NamedCreateRequest req) {
        permissions.require(Action.MANAGE_REFERENCE_DATA, Scope.global());
        AddressType t = new AddressType();
        t.setId(UUID.randomUUID());
        t.setDefaultName(req.defaultName());
        t.getAudit().onCreate(audit.actor());
        t = addressTypes.save(t);
        return new ReferenceDtos.NamedResponse(t.getId(), t.getDefaultName(), t.getVersion(), AuditDto.of(t.getAudit()));
    }

    // ---- OrganizationType -------------------------------------------------
    @Transactional(readOnly = true)
    public List<ReferenceDtos.NamedResponse> listOrganizationTypes() {
        permissions.require(Action.READ, Scope.global());
        return organizationTypes.findAll().stream()
                .map(t -> new ReferenceDtos.NamedResponse(t.getId(), t.getDefaultName(), t.getVersion(), AuditDto.of(t.getAudit())))
                .toList();
    }

    public ReferenceDtos.NamedResponse createOrganizationType(ReferenceDtos.NamedCreateRequest req) {
        permissions.require(Action.MANAGE_REFERENCE_DATA, Scope.global());
        OrganizationType t = new OrganizationType();
        t.setId(UUID.randomUUID());
        t.setDefaultName(req.defaultName());
        t.getAudit().onCreate(audit.actor());
        t = organizationTypes.save(t);
        return new ReferenceDtos.NamedResponse(t.getId(), t.getDefaultName(), t.getVersion(), AuditDto.of(t.getAudit()));
    }

    static ReferenceDtos.CountryResponse toCountryDto(Country c) {
        return new ReferenceDtos.CountryResponse(c.getId(), c.getIsoCode(), c.getDefaultName(), c.getVersion(), AuditDto.of(c.getAudit()));
    }
}

