package de.beanfactory.mdm.web;

import de.beanfactory.mdm.service.AssignmentService;
import de.beanfactory.mdm.web.dto.AssignmentDtos;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/** M:N assignment management (R-04). */
@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentService service;

    public AssignmentController(AssignmentService service) {
        this.service = service;
    }

    // Person <-> Address
    @PutMapping("/persons/{personId}/addresses/{addressId}")
    public AssignmentDtos.LinkResponse attachPersonAddress(@PathVariable UUID personId, @PathVariable UUID addressId) {
        return service.attachPersonAddress(personId, addressId);
    }

    @DeleteMapping("/persons/{personId}/addresses/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void detachPersonAddress(@PathVariable UUID personId, @PathVariable UUID addressId) {
        service.detachPersonAddress(personId, addressId);
    }

    // Organization <-> Address
    @PutMapping("/organizations/{organizationId}/addresses/{addressId}")
    public AssignmentDtos.LinkResponse attachOrganizationAddress(@PathVariable UUID organizationId, @PathVariable UUID addressId) {
        return service.attachOrganizationAddress(organizationId, addressId);
    }

    @DeleteMapping("/organizations/{organizationId}/addresses/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void detachOrganizationAddress(@PathVariable UUID organizationId, @PathVariable UUID addressId) {
        service.detachOrganizationAddress(organizationId, addressId);
    }

    // Address <-> AddressType
    @PutMapping("/addresses/{addressId}/types/{addressTypeId}")
    public AssignmentDtos.LinkResponse addAddressType(@PathVariable UUID addressId, @PathVariable UUID addressTypeId) {
        return service.addAddressType(addressId, addressTypeId);
    }

    @DeleteMapping("/addresses/{addressId}/types/{addressTypeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAddressType(@PathVariable UUID addressId, @PathVariable UUID addressTypeId) {
        service.removeAddressType(addressId, addressTypeId);
    }
}

