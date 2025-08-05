package com.railse.workforcemgmt.service;

import com.railse.workforcemgmt.dto.*;
import com.railse.workforcemgmt.mapper.TaskMapper;
import com.railse.workforcemgmt.model.Task;
import com.railse.workforcemgmt.model.TaskActivity;
import com.railse.workforcemgmt.model.TaskComment;
import com.railse.workforcemgmt.model.enums.ActivityType;
import com.railse.workforcemgmt.model.enums.TaskPriority;
import com.railse.workforcemgmt.model.enums.TaskStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {
    
    private final TaskMapper taskMapper;
    private final StaffService staffService;
    
    private final Map<String, Task> tasks = new ConcurrentHashMap<>();
    
    public TaskDto createTask(CreateTaskRequest request) {
        log.info("Creating new task: {}", request.getTitle());
        
        if (!staffService.staffExists(request.getAssignedStaffId())) {
            throw new IllegalArgumentException("Staff with ID " + request.getAssignedStaffId() + " not found");
        }
        
        String taskId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        
        Task task = Task.builder()
                .id(taskId)
                .title(request.getTitle())
                .description(request.getDescription())
                .status(TaskStatus.ACTIVE)
                .priority(request.getPriority())
                .assignedStaffId(request.getAssignedStaffId())
                .startDate(request.getStartDate())
                .dueDate(request.getDueDate())
                .createdAt(now)
                .updatedAt(now)
                .createdBy(request.getCreatedBy())
                .customerReference(request.getCustomerReference())
                .activities(new ArrayList<>())
                .comments(new ArrayList<>())
                .build();
        
        addActivity(task, ActivityType.CREATED, 
                "Task created and assigned to " + staffService.getStaffName(request.getAssignedStaffId()),
                request.getCreatedBy(), null, TaskStatus.ACTIVE.name());
        
        tasks.put(taskId, task);
        
        log.info("Task created successfully with ID: {}", taskId);
        return taskMapper.toDto(task);
    }
    
    public List<TaskDto> getTasksByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Fetching tasks for date range: {} to {}", startDate, endDate);
        
        return tasks.values().stream()
                .filter(task -> task.getStatus() != TaskStatus.CANCELLED)
                .filter(task -> {
                    boolean startedInRange = !task.getStartDate().isBefore(startDate) && 
                                           !task.getStartDate().isAfter(endDate);
                    
                    boolean startedBeforeButStillActive = task.getStartDate().isBefore(startDate) &&
                                                        task.getStatus() == TaskStatus.ACTIVE;
                    
                    return startedInRange || startedBeforeButStillActive;
                })
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public List<TaskDto> getTasksByStaffId(String staffId) {
        log.info("Fetching tasks for staff ID: {}", staffId);
        
        return tasks.values().stream()
                .filter(task -> task.getStatus() != TaskStatus.CANCELLED)
                .filter(task -> staffId.equals(task.getAssignedStaffId()))
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public List<TaskDto> getTasksByPriority(TaskPriority priority) {
        log.info("Fetching tasks with priority: {}", priority);
        
        return tasks.values().stream()
                .filter(task -> task.getStatus() != TaskStatus.CANCELLED)
                .filter(task -> priority.equals(task.getPriority()))
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public TaskDetailDto getTaskDetails(String taskId) {
        log.info("Fetching task details for ID: {}", taskId);
        
        Task task = getTaskById(taskId);
            
        List<TaskActivity> sortedActivities = task.getActivities().stream()
                .sorted(Comparator.comparing(TaskActivity::getTimestamp))
                .collect(Collectors.toList());
        
        List<TaskComment> sortedComments = task.getComments().stream()
                .sorted(Comparator.comparing(TaskComment::getCreatedAt))
                .collect(Collectors.toList());
        
        return TaskDetailDto.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .assignedStaffId(task.getAssignedStaffId())
                .assignedStaffName(staffService.getStaffName(task.getAssignedStaffId()))
                .startDate(task.getStartDate())
                .dueDate(task.getDueDate())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .createdBy(task.getCreatedBy())
                .customerReference(task.getCustomerReference())
                .activities(sortedActivities)
                .comments(sortedComments)
                .build();
    }
    
    /**
     * Updates task priority with activity logging.
     */
    public TaskDto updateTaskPriority(String taskId, UpdateTaskPriorityRequest request) {
        log.info("Updating priority for task ID: {} to {}", taskId, request.getPriority());
        
        Task task = getTaskById(taskId);
        TaskPriority oldPriority = task.getPriority();
        
        task.setPriority(request.getPriority());
        task.setUpdatedAt(LocalDateTime.now());
        
        // Log priority change activity
        addActivity(task, ActivityType.PRIORITY_CHANGED,
                "Priority changed from " + oldPriority + " to " + request.getPriority(),
                request.getUpdatedBy(), oldPriority.name(), request.getPriority().name());
        
        tasks.put(taskId, task);
        
        log.info("Task priority updated successfully for ID: {}", taskId);
        return taskMapper.toDto(task);
    }
    
    /**
     * Assigns or reassigns a task to a staff member.
     * Handles the bug fix for task reassignment by cancelling old tasks when reassigning by customer reference.
     */
    public TaskDto assignTask(String taskId, AssignTaskRequest request) {
        log.info("Assigning task ID: {} to staff ID: {}", taskId, request.getStaffId());
        
        Task task = getTaskById(taskId);
        
        // Validate staff exists
        if (!staffService.staffExists(request.getStaffId())) {
            throw new IllegalArgumentException("Staff with ID " + request.getStaffId() + " not found");
        }
        
        String oldStaffId = task.getAssignedStaffId();
        String oldStaffName = staffService.getStaffName(oldStaffId);
        String newStaffName = staffService.getStaffName(request.getStaffId());
        
        task.setAssignedStaffId(request.getStaffId());
        task.setUpdatedAt(LocalDateTime.now());
        
        // Log assignment activity
        addActivity(task, ActivityType.REASSIGNED,
                "Task reassigned from " + oldStaffName + " to " + newStaffName,
                request.getAssignedBy(), oldStaffId, request.getStaffId());
        
        tasks.put(taskId, task);
        
        log.info("Task assigned successfully to staff ID: {}", request.getStaffId());
        return taskMapper.toDto(task);
    }
    
    /**
     * Assigns task by customer reference - handles reassignment bug by cancelling old tasks.
     * This is the "assign-by-ref" feature mentioned in the bug report.
     */
    public TaskDto assignTaskByReference(String customerReference, AssignTaskRequest request) {
        log.info("Assigning task by customer reference: {} to staff ID: {}", customerReference, request.getStaffId());
        
        // Validate staff exists
        if (!staffService.staffExists(request.getStaffId())) {
            throw new IllegalArgumentException("Staff with ID " + request.getStaffId() + " not found");
        }
        
        // Find existing active tasks with the same customer reference
        List<Task> existingTasks = tasks.values().stream()
                .filter(task -> customerReference.equals(task.getCustomerReference()))
                .filter(task -> task.getStatus() == TaskStatus.ACTIVE)
                .collect(Collectors.toList());
        
        if (existingTasks.isEmpty()) {
            throw new IllegalArgumentException("No active task found with customer reference: " + customerReference);
        }
        
        // BUG FIX: Cancel all existing tasks except the one being reassigned to the new staff
        Task taskToReassign = existingTasks.get(0); // Take the first one as the main task
        
        // Cancel other tasks with the same customer reference
        for (Task existingTask : existingTasks) {
            if (!existingTask.getId().equals(taskToReassign.getId())) {
                existingTask.setStatus(TaskStatus.CANCELLED);
                existingTask.setUpdatedAt(LocalDateTime.now());
                
                addActivity(existingTask, ActivityType.STATUS_CHANGED,
                        "Task cancelled due to reassignment of customer work",
                        request.getAssignedBy(), TaskStatus.ACTIVE.name(), TaskStatus.CANCELLED.name());
                
                tasks.put(existingTask.getId(), existingTask);
            }
        }
        
        // Reassign the main task
        String oldStaffId = taskToReassign.getAssignedStaffId();
        String oldStaffName = staffService.getStaffName(oldStaffId);
        String newStaffName = staffService.getStaffName(request.getStaffId());
        
        taskToReassign.setAssignedStaffId(request.getStaffId());
        taskToReassign.setUpdatedAt(LocalDateTime.now());
        
        addActivity(taskToReassign, ActivityType.REASSIGNED,
                "Task reassigned from " + oldStaffName + " to " + newStaffName + " (by customer reference)",
                request.getAssignedBy(), oldStaffId, request.getStaffId());
        
        tasks.put(taskToReassign.getId(), taskToReassign);
        
        log.info("Task reassigned successfully by customer reference. Old tasks cancelled, main task assigned to staff ID: {}", request.getStaffId());
        return taskMapper.toDto(taskToReassign);
    }
    
    /**
     * Updates task status with activity logging.
     */
    public TaskDto updateTaskStatus(String taskId, TaskStatus status, String updatedBy) {
        log.info("Updating status for task ID: {} to {}", taskId, status);
        
        Task task = getTaskById(taskId);
        TaskStatus oldStatus = task.getStatus();
        
        task.setStatus(status);
        task.setUpdatedAt(LocalDateTime.now());
        
        // Log status change activity
        addActivity(task, ActivityType.STATUS_CHANGED,
                "Status changed from " + oldStatus + " to " + status,
                updatedBy, oldStatus.name(), status.name());
        
        tasks.put(taskId, task);
        
        log.info("Task status updated successfully for ID: {}", taskId);
        return taskMapper.toDto(task);
    }
    
    /**
     * Adds a comment to a task with activity logging.
     */
    public TaskDetailDto addComment(String taskId, AddCommentRequest request) {
        log.info("Adding comment to task ID: {}", taskId);
        
        Task task = getTaskById(taskId);
        
        String commentId = UUID.randomUUID().toString();
        TaskComment comment = TaskComment.builder()
                .id(commentId)
                .taskId(taskId)
                .comment(request.getComment())
                .authorId(request.getAuthorId())
                .authorName(request.getAuthorName())
                .createdAt(LocalDateTime.now())
                .build();
        
        task.getComments().add(comment);
        task.setUpdatedAt(LocalDateTime.now());
        
        // Log comment activity
        addActivity(task, ActivityType.COMMENT_ADDED,
                "Comment added by " + request.getAuthorName(),
                request.getAuthorId(), null, null);
        
        tasks.put(taskId, task);
        
        log.info("Comment added successfully to task ID: {}", taskId);
        return getTaskDetails(taskId);
    }
    
    /**
     * Retrieves all tasks (for admin purposes).
     */
    public List<TaskDto> getAllTasks() {
        log.info("Fetching all tasks");
        
        return tasks.values().stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Helper method to get task by ID with validation.
     */
    private Task getTaskById(String taskId) {
        Task task = tasks.get(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Task with ID " + taskId + " not found");
        }
        return task;
    }
    
    /**
     * Helper method to add activity to a task.
     */
    private void addActivity(Task task, ActivityType activityType, String description, 
                           String performedBy, String oldValue, String newValue) {
        String activityId = UUID.randomUUID().toString();
        TaskActivity activity = TaskActivity.builder()
                .id(activityId)
                .taskId(task.getId())
                .activityType(activityType)
                .description(description)
                .performedBy(performedBy)
                .timestamp(LocalDateTime.now())
                .oldValue(oldValue)
                .newValue(newValue)
                .build();
        
        task.getActivities().add(activity);
    }
}
