package de.beanfactory.mdm.web;

import de.beanfactory.mdm.service.MergeService;
import de.beanfactory.mdm.service.SearchService;
import de.beanfactory.mdm.web.dto.AddressDtos;
import de.beanfactory.mdm.web.dto.AssignmentDtos;
import de.beanfactory.mdm.web.dto.PersonDtos;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Search, duplicate detection and merge (R-07). */
@RestController
@RequestMapping("/api")
public class SearchMergeController {

    private final SearchService searchService;
    private final MergeService mergeService;

    public SearchMergeController(SearchService searchService, MergeService mergeService) {
        this.searchService = searchService;
        this.mergeService = mergeService;
    }

    @GetMapping("/search/persons")
    public List<PersonDtos.Response> searchPersons(@RequestParam(required = false) String q) {
        return searchService.searchPersons(q);
    }

    @GetMapping("/search/addresses")
    public List<AddressDtos.Response> searchAddresses(@RequestParam(required = false) String city) {
        return searchService.searchAddresses(city);
    }

    @GetMapping("/duplicates/persons")
    public List<AssignmentDtos.DuplicateGroup> duplicatePersons() {
        return searchService.findDuplicatePersons();
    }

    @PostMapping("/merge/persons")
    public PersonDtos.Response mergePersons(@Valid @RequestBody AssignmentDtos.MergePersonsRequest req) {
        return mergeService.mergePersons(req.survivorId(), req.duplicateId());
    }
}

