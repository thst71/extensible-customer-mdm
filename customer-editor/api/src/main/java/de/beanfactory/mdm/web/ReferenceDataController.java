package de.beanfactory.mdm.web;

import de.beanfactory.mdm.service.ReferenceDataService;
import de.beanfactory.mdm.web.dto.ReferenceDtos;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** Controlled reference/master data (R-03). */
@RestController
@RequestMapping("/api/reference")
public class ReferenceDataController {

    private final ReferenceDataService service;

    public ReferenceDataController(ReferenceDataService service) {
        this.service = service;
    }

    // Countries
    @GetMapping("/countries")
    public List<ReferenceDtos.CountryResponse> countries() {
        return service.listCountries();
    }

    @PostMapping("/countries")
    public ResponseEntity<ReferenceDtos.CountryResponse> createCountry(@Valid @RequestBody ReferenceDtos.CountryCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createCountry(req));
    }

    @PutMapping("/countries/{id}")
    public ReferenceDtos.CountryResponse updateCountry(@PathVariable UUID id, @Valid @RequestBody ReferenceDtos.CountryUpdateRequest req) {
        return service.updateCountry(id, req);
    }

    // States
    @GetMapping("/states")
    public List<ReferenceDtos.NamedResponse> states() {
        return service.listStates();
    }

    @PostMapping("/states")
    public ResponseEntity<ReferenceDtos.NamedResponse> createState(@Valid @RequestBody ReferenceDtos.NamedCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createState(req));
    }

    // Address types
    @GetMapping("/address-types")
    public List<ReferenceDtos.NamedResponse> addressTypes() {
        return service.listAddressTypes();
    }

    @PostMapping("/address-types")
    public ResponseEntity<ReferenceDtos.NamedResponse> createAddressType(@Valid @RequestBody ReferenceDtos.NamedCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createAddressType(req));
    }

    // Organization types
    @GetMapping("/organization-types")
    public List<ReferenceDtos.NamedResponse> organizationTypes() {
        return service.listOrganizationTypes();
    }

    @PostMapping("/organization-types")
    public ResponseEntity<ReferenceDtos.NamedResponse> createOrganizationType(@Valid @RequestBody ReferenceDtos.NamedCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createOrganizationType(req));
    }
}

