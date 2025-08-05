package com.railse.workforcemgmt.dto;

import com.railse.workforcemgmt.model.enums.TaskPriority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTaskRequest {
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    
    @NotBlank(message = "Assigned staff ID is required")
    private String assignedStaffId;
    
    @NotNull(message = "Start date is required")
    private LocalDateTime startDate;
    
    @NotNull(message = "Due date is required")
    private LocalDateTime dueDate;
    
    @Builder.Default
    private TaskPriority priority = TaskPriority.MEDIUM;
    
    private String customerReference;
    
    @NotBlank(message = "Created by is required")
    private String createdBy;
}
