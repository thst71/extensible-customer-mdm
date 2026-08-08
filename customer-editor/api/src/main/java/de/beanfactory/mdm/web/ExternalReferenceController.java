package de.beanfactory.mdm.web;

import de.beanfactory.mdm.service.ExternalReferenceService;
import de.beanfactory.mdm.web.dto.ExternalReferenceDtos;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** Cross-system identity mapping (R-09). */
@RestController
@RequestMapping("/api/external-references")
public class ExternalReferenceController {

    private final ExternalReferenceService service;

    public ExternalReferenceController(ExternalReferenceService service) {
        this.service = service;
    }

    /** Reverse lookup: all external ids for an MDM entity. */
    @GetMapping
    public List<ExternalReferenceDtos.Response> listForEntity(@RequestParam String entityType,
                                                              @RequestParam UUID entityId) {
        return service.listForEntity(entityType, entityId);
    }

    @PostMapping
    public ResponseEntity<ExternalReferenceDtos.Response> create(@Valid @RequestBody ExternalReferenceDtos.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}

