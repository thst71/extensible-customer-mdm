package de.beanfactory.mdm.web;

import de.beanfactory.mdm.service.OrganizationService;
import de.beanfactory.mdm.web.dto.OrganizationDtos;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService service;

    public OrganizationController(OrganizationService service) {
        this.service = service;
    }

    /** List organizations for a customer, or the tree via {@code ?view=tree}. */
    @GetMapping
    public Object list(@RequestParam UUID customerId,
                       @RequestParam(required = false, defaultValue = "flat") String view) {
        if ("tree".equalsIgnoreCase(view)) {
            return service.tree(customerId);
        }
        return service.listByCustomer(customerId);
    }

    @GetMapping("/{id}")
    public OrganizationDtos.Response get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<OrganizationDtos.Response> create(@Valid @RequestBody OrganizationDtos.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    public OrganizationDtos.Response update(@PathVariable UUID id, @Valid @RequestBody OrganizationDtos.UpdateRequest req) {
        return service.update(id, req);
    }

    /** Re-parent within the tree (cycle-free, same-tenant enforced) (R-02). */
    @PostMapping("/{id}/reparent")
    public OrganizationDtos.Response reparent(@PathVariable UUID id, @Valid @RequestBody OrganizationDtos.ReparentRequest req) {
        return service.reparent(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam Long version) {
        service.deactivate(id, version);
    }
}

