package de.beanfactory.mdm.service;

import de.beanfactory.mdm.common.AuditContext;
import de.beanfactory.mdm.domain.ExternalReference;
import de.beanfactory.mdm.error.ConflictException;
import de.beanfactory.mdm.error.NotFoundException;
import de.beanfactory.mdm.repository.ExternalReferenceRepository;
import de.beanfactory.mdm.security.Action;
import de.beanfactory.mdm.security.PermissionChecker;
import de.beanfactory.mdm.security.Scope;
import de.beanfactory.mdm.web.dto.AuditDto;
import de.beanfactory.mdm.web.dto.ExternalReferenceDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Cross-system identity mapping (R-09). */
@Service
@Transactional
public class ExternalReferenceService {

    private final ExternalReferenceRepository repo;
    private final PermissionChecker permissions;
    private final AuditContext audit;

    public ExternalReferenceService(ExternalReferenceRepository repo,
                                    PermissionChecker permissions,
                                    AuditContext audit) {
        this.repo = repo;
        this.permissions = permissions;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<ExternalReferenceDtos.Response> listForEntity(String entityType, UUID entityId) {
        // PERMISSION-CHECK: read external mappings for an entity.
        permissions.require(Action.READ, Scope.global());
        return repo.findByEntityTypeAndEntityId(entityType, entityId).stream()
                .map(ExternalReferenceService::toDto).toList();
    }

    public ExternalReferenceDtos.Response create(ExternalReferenceDtos.CreateRequest req) {
        // PERMISSION-CHECK: manage external references.
        permissions.require(Action.MANAGE_EXTERNAL_REFERENCE, Scope.global());
        // Pre-check complements the DB UNIQUE(system_name, entity_type, external_id).
        repo.findBySystemNameAndEntityTypeAndExternalId(req.systemName(), req.entityType(), req.externalId())
                .ifPresent(x -> { throw new ConflictException("External mapping already exists for that system/entity/externalId."); });
        ExternalReference e = new ExternalReference();
        e.setId(UUID.randomUUID());
        e.setEntityType(req.entityType());
        e.setEntityId(req.entityId());
        e.setSystemName(req.systemName());
        e.setExternalId(req.externalId());
        e.setExternalContext(req.externalContext());
        e.getAudit().onCreate(audit.actor());
        return toDto(repo.save(e));
    }

    public void delete(UUID id) {
        permissions.require(Action.MANAGE_EXTERNAL_REFERENCE, Scope.global());
        if (!repo.existsById(id)) {
            throw new NotFoundException("ExternalReference not found: " + id);
        }
        repo.deleteById(id);
    }

    static ExternalReferenceDtos.Response toDto(ExternalReference e) {
        return new ExternalReferenceDtos.Response(
                e.getId(), e.getEntityType(), e.getEntityId(), e.getSystemName(),
                e.getExternalId(), e.getExternalContext(), e.getVersion(), AuditDto.of(e.getAudit()));
    }
}

