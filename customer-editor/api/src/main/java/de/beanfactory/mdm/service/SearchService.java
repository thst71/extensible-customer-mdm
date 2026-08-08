package de.beanfactory.mdm.service;

import de.beanfactory.mdm.domain.Person;
import de.beanfactory.mdm.repository.AddressRepository;
import de.beanfactory.mdm.repository.OrganizationRepository;
import de.beanfactory.mdm.repository.PersonRepository;
import de.beanfactory.mdm.security.Action;
import de.beanfactory.mdm.security.PermissionChecker;
import de.beanfactory.mdm.security.Scope;
import de.beanfactory.mdm.web.dto.AddressDtos;
import de.beanfactory.mdm.web.dto.AssignmentDtos;
import de.beanfactory.mdm.web.dto.PersonDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Search and duplicate detection (R-07). The duplicate finder here is a simple normalized
 * equality matcher; a fuzzy matcher (e.g. trigram / Levenshtein) is a documented TODO.
 */
@Service
@Transactional(readOnly = true)
public class SearchService {

    private final PersonRepository persons;
    private final AddressRepository addresses;
    private final OrganizationRepository organizations;
    private final PermissionChecker permissions;

    public SearchService(PersonRepository persons,
                         AddressRepository addresses,
                         OrganizationRepository organizations,
                         PermissionChecker permissions) {
        this.persons = persons;
        this.addresses = addresses;
        this.organizations = organizations;
        this.permissions = permissions;
    }

    public List<PersonDtos.Response> searchPersons(String q) {
        permissions.require(Action.READ, Scope.global());
        String term = q == null ? "" : q;
        return persons.findByNameContainingIgnoreCaseOrLastnameContainingIgnoreCase(term, term).stream()
                .map(PersonService::toDto).toList();
    }

    public List<AddressDtos.Response> searchAddresses(String city) {
        permissions.require(Action.READ, Scope.global());
        return addresses.findByCityContainingIgnoreCase(city == null ? "" : city).stream()
                .map(AddressService::toDto).toList();
    }

    /** Group persons by normalized (name|lastname) to surface duplicate candidates (R-07, G-2). */
    public List<AssignmentDtos.DuplicateGroup> findDuplicatePersons() {
        permissions.require(Action.READ, Scope.global());
        Map<String, List<Person>> byKey = new LinkedHashMap<>();
        for (Person p : persons.findAll()) {
            String key = normalize(p.getName()) + "|" + normalize(p.getLastname());
            byKey.computeIfAbsent(key, k -> new ArrayList<>()).add(p);
        }
        List<AssignmentDtos.DuplicateGroup> groups = new ArrayList<>();
        byKey.forEach((key, members) -> {
            if (members.size() > 1) {
                groups.add(new AssignmentDtos.DuplicateGroup(key, members.stream().map(Person::getId).toList()));
            }
        });
        return groups;
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}

