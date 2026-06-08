package com.development.splitbill.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditTrailDto {
    private String id;
    private String group;
    private String action;
    private String description;
    private LocalDateTime actionDate;
}
