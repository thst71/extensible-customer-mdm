package de.beanfactory.mdm.web;

import de.beanfactory.mdm.service.PersonService;
import de.beanfactory.mdm.web.dto.PersonDtos;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

    private final PersonService service;

    public PersonController(PersonService service) {
        this.service = service;
    }

    @GetMapping
    public List<PersonDtos.Response> listByCustomer(@RequestParam UUID customerId) {
        return service.listByCustomer(customerId);
    }

    @GetMapping("/{id}")
    public PersonDtos.Response get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<PersonDtos.Response> create(@Valid @RequestBody PersonDtos.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    public PersonDtos.Response update(@PathVariable UUID id, @Valid @RequestBody PersonDtos.UpdateRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam Long version) {
        service.deactivate(id, version);
    }
}

