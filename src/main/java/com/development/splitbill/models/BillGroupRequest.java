package com.development.splitbill.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class BillGroupRequest {
    private String name;

    @Size(min = 2, message = "A group must have at least 2 participants")
    private List<String> participants;
}
