package de.beanfactory.mdm.web;

import de.beanfactory.mdm.service.AddressService;
import de.beanfactory.mdm.web.dto.AddressDtos;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService service;

    public AddressController(AddressService service) {
        this.service = service;
    }

    @GetMapping
    public List<AddressDtos.Response> listByCustomer(@RequestParam UUID customerId) {
        return service.listByCustomer(customerId);
    }

    @GetMapping("/{id}")
    public AddressDtos.Response get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<AddressDtos.Response> create(@Valid @RequestBody AddressDtos.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    public AddressDtos.Response update(@PathVariable UUID id, @Valid @RequestBody AddressDtos.UpdateRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam Long version) {
        service.deactivate(id, version);
    }
}

