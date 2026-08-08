package de.beanfactory.mdm.web;

import de.beanfactory.mdm.service.CustomerService;
import de.beanfactory.mdm.web.dto.CustomerDtos;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    public List<CustomerDtos.Response> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public CustomerDtos.Response get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<CustomerDtos.Response> create(@Valid @RequestBody CustomerDtos.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    public CustomerDtos.Response update(@PathVariable UUID id, @Valid @RequestBody CustomerDtos.UpdateRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam Long version) {
        service.deactivate(id, version);
    }
}

