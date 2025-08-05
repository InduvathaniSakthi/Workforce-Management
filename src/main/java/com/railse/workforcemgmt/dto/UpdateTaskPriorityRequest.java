package com.railse.workforcemgmt.dto;

import com.railse.workforcemgmt.model.enums.TaskPriority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTaskPriorityRequest {
    @NotNull(message = "Priority is required")
    private TaskPriority priority;
    
    @NotNull(message = "Updated by is required")
    private String updatedBy;
}
