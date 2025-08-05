package com.railse.workforcemgmt.model;

import com.railse.workforcemgmt.model.enums.TaskPriority;
import com.railse.workforcemgmt.model.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    private String id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private String assignedStaffId;
    private LocalDateTime startDate;
    private LocalDateTime dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String customerReference; // For task reassignment tracking
    
    // Activity tracking
    @Builder.Default
    private List<TaskActivity> activities = new ArrayList<>();
    
    @Builder.Default
    private List<TaskComment> comments = new ArrayList<>();
}
