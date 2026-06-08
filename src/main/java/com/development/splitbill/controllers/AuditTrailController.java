package com.development.splitbill.controllers;

import com.development.splitbill.models.AuditTrailDto;
import com.development.splitbill.services.AuditTrailService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audittrail")
@RequiredArgsConstructor
@Tag(name = "Audit Trail", description = "Track expense and split bill activity logs.")
public class AuditTrailController {
    private final AuditTrailService auditTrailService;

    @GetMapping()
    public ResponseEntity<List<AuditTrailDto>> getAuditTrail() {
        return ResponseEntity.ok(auditTrailService.getAuditTrail());
    }
}
