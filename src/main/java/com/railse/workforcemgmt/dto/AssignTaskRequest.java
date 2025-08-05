package com.railse.workforcemgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignTaskRequest {
    @NotBlank(message = "Staff ID is required")
    private String staffId;
    
    @NotBlank(message = "Assigned by is required")
    private String assignedBy;
    
    private String customerReference;
}
