package com.railse.workforcemgmt.mapper;

import com.railse.workforcemgmt.dto.TaskDto;
import com.railse.workforcemgmt.model.Task;
import com.railse.workforcemgmt.service.StaffService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;


@Mapper(componentModel = "spring")
public abstract class TaskMapper {
    
    @Autowired
    protected StaffService staffService;
    

    @Mapping(target = "assignedStaffName", expression = "java(staffService.getStaffName(task.getAssignedStaffId()))")
    public abstract TaskDto toDto(Task task);
    

    public abstract Task toEntity(TaskDto taskDto);
}
