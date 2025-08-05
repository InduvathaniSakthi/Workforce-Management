package com.railse.workforcemgmt.service;

import com.railse.workforcemgmt.model.Staff;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


@Service
@Slf4j
public class StaffService {
    

    private final Map<String, Staff> staff = new ConcurrentHashMap<>();
    

    public StaffService() {
        initializeSampleStaff();
    }
    

    public Staff createStaff(String name, String email, String department, String role) {
        log.info("Creating new staff member: {}", name);
        
        String staffId = UUID.randomUUID().toString();
        Staff newStaff = Staff.builder()
                .id(staffId)
                .name(name)
                .email(email)
                .department(department)
                .role(role)
                .createdAt(LocalDateTime.now())
                .active(true)
                .build();
        
        staff.put(staffId, newStaff);
        
        log.info("Staff member created successfully with ID: {}", staffId);
        return newStaff;
    }
    

    public List<Staff> getAllActiveStaff() {
        log.info("Fetching all active staff members");
        
        return staff.values().stream()
                .filter(Staff::isActive)
                .collect(Collectors.toList());
    }
    

    public Staff getStaffById(String staffId) {
        Staff foundStaff = staff.get(staffId);
        if (foundStaff == null) {
            throw new IllegalArgumentException("Staff with ID " + staffId + " not found");
        }
        return foundStaff;
    }
    

    public String getStaffName(String staffId) {
        Staff foundStaff = staff.get(staffId);
        return foundStaff != null ? foundStaff.getName() : "Unknown Staff";
    }
    

    public boolean staffExists(String staffId) {
        Staff foundStaff = staff.get(staffId);
        return foundStaff != null && foundStaff.isActive();
    }
    

    public Staff deactivateStaff(String staffId) {
        log.info("Deactivating staff member with ID: {}", staffId);
        
        Staff foundStaff = getStaffById(staffId);
        foundStaff.setActive(false);
        staff.put(staffId, foundStaff);
        
        log.info("Staff member deactivated successfully: {}", staffId);
        return foundStaff;
    }
    

    private void initializeSampleStaff() {
        // Create sample staff members
        createStaff("John Smith", "john.smith@company.com", "Sales", "Sales Representative");
        createStaff("Jane Doe", "jane.doe@company.com", "Operations", "Operations Specialist");
        createStaff("Mike Johnson", "mike.johnson@company.com", "Sales", "Senior Sales Representative");
        createStaff("Sarah Wilson", "sarah.wilson@company.com", "Operations", "Operations Manager");
        createStaff("David Brown", "david.brown@company.com", "Management", "Team Lead");
        
        log.info("Sample staff initialized successfully. Total staff count: {}", staff.size());
    }
}
