package com.railse.workforcemgmt.mapper;

import com.railse.workforcemgmt.dto.TaskDto;
import com.railse.workforcemgmt.model.Task;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-05T21:41:53+0530",
    comments = "version: 1.5.3.Final, compiler: IncrementalProcessingEnvironment from gradle-language-java-7.6.1.jar, environment: Java 19.0.1 (Oracle Corporation)"
)
@Component
public class TaskMapperImpl extends TaskMapper {

    @Override
    public TaskDto toDto(Task task) {
        if ( task == null ) {
            return null;
        }

        TaskDto.TaskDtoBuilder taskDto = TaskDto.builder();

        taskDto.id( task.getId() );
        taskDto.title( task.getTitle() );
        taskDto.description( task.getDescription() );
        taskDto.status( task.getStatus() );
        taskDto.priority( task.getPriority() );
        taskDto.assignedStaffId( task.getAssignedStaffId() );
        taskDto.startDate( task.getStartDate() );
        taskDto.dueDate( task.getDueDate() );
        taskDto.createdAt( task.getCreatedAt() );
        taskDto.updatedAt( task.getUpdatedAt() );
        taskDto.createdBy( task.getCreatedBy() );
        taskDto.customerReference( task.getCustomerReference() );

        taskDto.assignedStaffName( staffService.getStaffName(task.getAssignedStaffId()) );

        return taskDto.build();
    }

    @Override
    public Task toEntity(TaskDto taskDto) {
        if ( taskDto == null ) {
            return null;
        }

        Task.TaskBuilder task = Task.builder();

        task.id( taskDto.getId() );
        task.title( taskDto.getTitle() );
        task.description( taskDto.getDescription() );
        task.status( taskDto.getStatus() );
        task.priority( taskDto.getPriority() );
        task.assignedStaffId( taskDto.getAssignedStaffId() );
        task.startDate( taskDto.getStartDate() );
        task.dueDate( taskDto.getDueDate() );
        task.createdAt( taskDto.getCreatedAt() );
        task.updatedAt( taskDto.getUpdatedAt() );
        task.createdBy( taskDto.getCreatedBy() );
        task.customerReference( taskDto.getCustomerReference() );

        return task.build();
    }
}
