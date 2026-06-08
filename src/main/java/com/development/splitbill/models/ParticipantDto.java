package com.development.splitbill.models;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ParticipantDto {
    private String id;
    private String name;
}
