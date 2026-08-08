package de.beanfactory.mdm.service;

import de.beanfactory.mdm.common.AuditContext;
import de.beanfactory.mdm.domain.Organization;
import de.beanfactory.mdm.error.InvariantViolationException;
import de.beanfactory.mdm.error.NotFoundException;
import de.beanfactory.mdm.repository.OrganizationRepository;
import de.beanfactory.mdm.security.Action;
import de.beanfactory.mdm.security.PermissionChecker;
import de.beanfactory.mdm.security.Scope;
import de.beanfactory.mdm.web.dto.AuditDto;
import de.beanfactory.mdm.web.dto.OrganizationDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class OrganizationService {

    private final OrganizationRepository organizations;
    private final PermissionChecker permissions;
    private final AuditContext audit;

    public OrganizationService(OrganizationRepository organizations,
                               PermissionChecker permissions,
                               AuditContext audit) {
        this.organizations = organizations;
        this.permissions = permissions;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<OrganizationDtos.Response> listByCustomer(UUID customerId) {
        // PERMISSION-CHECK: read organizations of this customer.
        permissions.require(Action.READ, Scope.customer(customerId));
        return organizations.findByCustomerId(customerId).stream().map(OrganizationService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public OrganizationDtos.Response get(UUID id) {
        Organization o = load(id);
        permissions.require(Action.READ, Scope.organization(o.getCustomerId(), id));
        return toDto(o);
    }

    /** Build the org tree for a customer (R-02). */
    @Transactional(readOnly = true)
    public List<OrganizationDtos.TreeNode> tree(UUID customerId) {
        permissions.require(Action.READ, Scope.customer(customerId));
        List<Organization> all = organizations.findByCustomerId(customerId);
        Map<UUID, List<Organization>> byParent = new HashMap<>();
        List<Organization> roots = new ArrayList<>();
        for (Organization o : all) {
            if (o.getSuperOrganizationId() == null) {
                roots.add(o);
            } else {
                byParent.computeIfAbsent(o.getSuperOrganizationId(), k -> new ArrayList<>()).add(o);
            }
        }
        List<OrganizationDtos.TreeNode> result = new ArrayList<>();
        for (Organization root : roots) {
            result.add(buildNode(root, byParent));
        }
        return result;
    }

    private OrganizationDtos.TreeNode buildNode(Organization o, Map<UUID, List<Organization>> byParent) {
        List<OrganizationDtos.TreeNode> children = new ArrayList<>();
        for (Organization child : byParent.getOrDefault(o.getId(), List.of())) {
            children.add(buildNode(child, byParent));
        }
        return new OrganizationDtos.TreeNode(o.getId(), o.getOrganizationTypeId(), children);
    }

    public OrganizationDtos.Response create(OrganizationDtos.CreateRequest req) {
        // PERMISSION-CHECK: create org within a customer scope.
        permissions.require(Action.CREATE, Scope.customer(req.customerId()));

        if (req.superOrganizationId() != null) {
            Organization parent = load(req.superOrganizationId());
            // Invariant (R-02): parent/child must share the tenant.
            if (!parent.getCustomerId().equals(req.customerId())) {
                throw new InvariantViolationException("superOrganizationId",
                        "Parent organization belongs to a different customer.");
            }
        }
        Organization o = new Organization();
        o.setId(UUID.randomUUID());
        o.setCustomerId(req.customerId());
        o.setOrganizationTypeId(req.organizationTypeId());
        o.setSuperOrganizationId(req.superOrganizationId());
        o.setActive(true);
        o.getAudit().onCreate(audit.actor());
        return toDto(organizations.save(o));
    }

    public OrganizationDtos.Response update(UUID id, OrganizationDtos.UpdateRequest req) {
        Organization o = load(id);
        permissions.require(Action.UPDATE, Scope.organization(o.getCustomerId(), id));
        CustomerService.requireVersion(o.getVersion(), req.version());
        o.setOrganizationTypeId(req.organizationTypeId());
        o.getAudit().onUpdate(audit.actor());
        return toDto(organizations.save(o));
    }

    /** Re-parent a node with cycle-freedom + same-tenant checks (R-02). */
    public OrganizationDtos.Response reparent(UUID id, OrganizationDtos.ReparentRequest req) {
        Organization o = load(id);
        permissions.require(Action.UPDATE, Scope.organization(o.getCustomerId(), id));
        CustomerService.requireVersion(o.getVersion(), req.version());

        UUID newParentId = req.newSuperOrganizationId();
        if (newParentId != null) {
            if (newParentId.equals(id)) {
                throw new InvariantViolationException("newSuperOrganizationId",
                        "An organization cannot be its own parent.");
            }
            Organization newParent = load(newParentId);
            if (!newParent.getCustomerId().equals(o.getCustomerId())) {
                throw new InvariantViolationException("newSuperOrganizationId",
                        "New parent belongs to a different customer.");
            }
            if (wouldCreateCycle(id, newParentId)) {
                throw new InvariantViolationException("newSuperOrganizationId",
                        "Re-parenting would create a cycle in the organization tree.");
            }
        }
        o.setSuperOrganizationId(newParentId);
        o.getAudit().onUpdate(audit.actor());
        return toDto(organizations.save(o));
    }

    public void deactivate(UUID id, Long version) {
        Organization o = load(id);
        permissions.require(Action.DEACTIVATE, Scope.organization(o.getCustomerId(), id));
        CustomerService.requireVersion(o.getVersion(), version);
        o.setActive(false);
        o.getAudit().onUpdate(audit.actor());
        organizations.save(o);
    }

    /** Walk ancestors of {@code candidateParent}; a cycle exists if we reach {@code nodeId}. */
    private boolean wouldCreateCycle(UUID nodeId, UUID candidateParent) {
        Set<UUID> visited = new HashSet<>();
        UUID cursor = candidateParent;
        while (cursor != null) {
            if (cursor.equals(nodeId)) return true;
            if (!visited.add(cursor)) break; // pre-existing cycle guard
            cursor = organizations.findById(cursor)
                    .map(Organization::getSuperOrganizationId)
                    .orElse(null);
        }
        return false;
    }

    private Organization load(UUID id) {
        return organizations.findById(id)
                .orElseThrow(() -> new NotFoundException("Organization not found: " + id));
    }

    static OrganizationDtos.Response toDto(Organization o) {
        return new OrganizationDtos.Response(
                o.getId(), o.getCustomerId(), o.getOrganizationTypeId(), o.getSuperOrganizationId(),
                o.isActive(), o.getVersion(), AuditDto.of(o.getAudit()));
    }
}

