package com.railse.workforcemgmt.controller;

import com.railse.workforcemgmt.dto.*;
import com.railse.workforcemgmt.model.enums.TaskPriority;
import com.railse.workforcemgmt.model.enums.TaskStatus;
import com.railse.workforcemgmt.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Validated
@Slf4j
public class TaskController {
    
    private final TaskService taskService;
    
    
    @PostMapping
    public ResponseEntity<TaskDto> createTask(@Valid @RequestBody CreateTaskRequest request) {
        log.info("REST: Creating new task: {}", request.getTitle());
        
        try {
            TaskDto createdTask = taskService.createTask(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
        } catch (IllegalArgumentException e) {
            log.error("Error creating task: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    
    @GetMapping
    public ResponseEntity<List<TaskDto>> getAllTasks() {
        log.info("REST: Fetching all tasks");
        
        List<TaskDto> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }
    
    
    @GetMapping("/date-range")
    public ResponseEntity<List<TaskDto>> getTasksByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        log.info("REST: Fetching tasks for date range: {} to {}", startDate, endDate);
        
        List<TaskDto> tasks = taskService.getTasksByDateRange(startDate, endDate);
        return ResponseEntity.ok(tasks);
    }
    
    
    @GetMapping("/staff/{staffId}")
    public ResponseEntity<List<TaskDto>> getTasksByStaffId(@PathVariable String staffId) {
        log.info("REST: Fetching tasks for staff ID: {}", staffId);
        
        List<TaskDto> tasks = taskService.getTasksByStaffId(staffId);
        return ResponseEntity.ok(tasks);
    }
    
    
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<TaskDto>> getTasksByPriority(@PathVariable TaskPriority priority) {
        log.info("REST: Fetching tasks with priority: {}", priority);
        
        List<TaskDto> tasks = taskService.getTasksByPriority(priority);
        return ResponseEntity.ok(tasks);
    }
    
    
    @GetMapping("/{taskId}")
    public ResponseEntity<TaskDetailDto> getTaskDetails(@PathVariable String taskId) {
        log.info("REST: Fetching task details for ID: {}", taskId);
        
        try {
            TaskDetailDto taskDetails = taskService.getTaskDetails(taskId);
            return ResponseEntity.ok(taskDetails);
        } catch (IllegalArgumentException e) {
            log.error("Error fetching task details: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    
    @PutMapping("/{taskId}/priority")
    public ResponseEntity<TaskDto> updateTaskPriority(@PathVariable String taskId,
                                                     @Valid @RequestBody UpdateTaskPriorityRequest request) {
        log.info("REST: Updating priority for task ID: {} to {}", taskId, request.getPriority());
        
        try {
            TaskDto updatedTask = taskService.updateTaskPriority(taskId, request);
            return ResponseEntity.ok(updatedTask);
        } catch (IllegalArgumentException e) {
            log.error("Error updating task priority: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    
    @PutMapping("/{taskId}/assign")
    public ResponseEntity<TaskDto> assignTask(@PathVariable String taskId,
                                             @Valid @RequestBody AssignTaskRequest request) {
        log.info("REST: Assigning task ID: {} to staff ID: {}", taskId, request.getStaffId());
        
        try {
            TaskDto assignedTask = taskService.assignTask(taskId, request);
            return ResponseEntity.ok(assignedTask);
        } catch (IllegalArgumentException e) {
            log.error("Error assigning task: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    
    @PutMapping("/assign-by-ref/{customerReference}")
    public ResponseEntity<TaskDto> assignTaskByReference(@PathVariable String customerReference,
                                                        @Valid @RequestBody AssignTaskRequest request) {
        log.info("REST: Assigning task by customer reference: {} to staff ID: {}", customerReference, request.getStaffId());
        
        try {
            TaskDto assignedTask = taskService.assignTaskByReference(customerReference, request);
            return ResponseEntity.ok(assignedTask);
        } catch (IllegalArgumentException e) {
            log.error("Error assigning task by reference: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    
    @PutMapping("/{taskId}/status")
    public ResponseEntity<TaskDto> updateTaskStatus(@PathVariable String taskId,
                                                   @RequestParam TaskStatus status,
                                                   @RequestParam String updatedBy) {
        log.info("REST: Updating status for task ID: {} to {}", taskId, status);
        
        try {
            TaskDto updatedTask = taskService.updateTaskStatus(taskId, status, updatedBy);
            return ResponseEntity.ok(updatedTask);
        } catch (IllegalArgumentException e) {
            log.error("Error updating task status: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    
    @PostMapping("/{taskId}/comments")
    public ResponseEntity<TaskDetailDto> addComment(@PathVariable String taskId,
                                                   @Valid @RequestBody AddCommentRequest request) {
        log.info("REST: Adding comment to task ID: {}", taskId);
        
        try {
            TaskDetailDto taskWithComment = taskService.addComment(taskId, request);
            return ResponseEntity.ok(taskWithComment);
        } catch (IllegalArgumentException e) {
            log.error("Error adding comment: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}
