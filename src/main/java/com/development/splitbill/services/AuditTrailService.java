package com.development.splitbill.services;

import com.development.splitbill.entities.AuditTrail;
import com.development.splitbill.models.AuditTrailDto;
import com.development.splitbill.repositories.AuditTrailRepository;
import com.development.splitbill.utils.enums.AuditAction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditTrailService {
    private final AuditTrailRepository auditTrailRepository;

    public void log(String entityType, String entityId, AuditAction action, String description) {
        AuditTrail entity = AuditTrail.builder()
                .entityType(entityType)
                .entityId(entityId)
                .action(action)
                .description(description)
                .build();
        auditTrailRepository.save(entity);
    }

    public List<AuditTrailDto> getAuditTrail() {
        return auditTrailRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private AuditTrailDto mapToDto(AuditTrail auditTrail) {
        AuditTrailDto dto = new AuditTrailDto();
        dto.setId(auditTrail.getId());
        dto.setGroup(auditTrail.getEntityType());
        dto.setAction(auditTrail.getAction().name());
        dto.setDescription(auditTrail.getDescription());
        dto.setActionDate(auditTrail.getCreatedAt());
        return dto;
    }
}
