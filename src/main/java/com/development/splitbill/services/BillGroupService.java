package com.development.splitbill.services;

import com.development.splitbill.entities.BillGroup;
import com.development.splitbill.entities.Participant;
import com.development.splitbill.models.BillGroupDto;
import com.development.splitbill.models.BillGroupRequest;
import com.development.splitbill.models.ParticipantDto;
import com.development.splitbill.repositories.BillGroupRepository;
import com.development.splitbill.repositories.ParticipantRepository;
import com.development.splitbill.utils.enums.AuditAction;
import com.development.splitbill.utils.exceptions.definitions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BillGroupService {

    private final BillGroupRepository billGroupRepository;
    private final ParticipantRepository participantRepository;
    private final AuditTrailService auditTrailService;

    @Transactional
    public BillGroupDto createGroup(BillGroupRequest request) {
        BillGroup group = BillGroup.builder()
                .name(request.getName())
                .build();
        group = billGroupRepository.save(group);

        List<Participant> participants = new ArrayList<>();

        if (request.getParticipants() == null || request.getParticipants().isEmpty()) {
            throw new IllegalArgumentException("Participants list cannot be empty");
        }
        for (String name : request.getParticipants()) {
            Participant p = Participant.builder()
                    .billGroup(group)
                    .name(name.trim())
                    .build();
            participants.add(p);
        }
        participantRepository.saveAll(participants);

        group.setParticipants(participants);
        auditTrailService.log("BILL_GROUP", group.getId(), AuditAction.CREATE, "Created group '" + group.getName() + "' with " + participants.size() + " participants.");
        return mapToResponse(group);
    }

    public BillGroupDto getGroup(String groupId) {
        BillGroup billGroup = billGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found with id: " + groupId));

        return mapToResponse(billGroup);
    }

    private BillGroupDto mapToResponse(BillGroup group) {
        List<ParticipantDto> dtos = group.getParticipants().stream()
                .map(p -> ParticipantDto.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .build())
                .toList();

        return BillGroupDto.builder()
                .id(group.getId())
                .name(group.getName())
                .participants(dtos)
                .createdAt(group.getCreatedAt())
                .build();
    }
}
