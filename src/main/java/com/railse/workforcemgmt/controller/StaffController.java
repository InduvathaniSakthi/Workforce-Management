package com.railse.workforcemgmt.controller;

import com.railse.workforcemgmt.model.Staff;
import com.railse.workforcemgmt.service.StaffService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@Slf4j
public class StaffController {
    
    private final StaffService staffService;
    

    @GetMapping
    public ResponseEntity<List<Staff>> getAllActiveStaff() {
        log.info("REST: Fetching all active staff members");
        
        List<Staff> staff = staffService.getAllActiveStaff();
        return ResponseEntity.ok(staff);
    }
    
    
    @GetMapping("/{staffId}")
    public ResponseEntity<Staff> getStaffById(@PathVariable String staffId) {
        log.info("REST: Fetching staff details for ID: {}", staffId);
        
        try {
            Staff staff = staffService.getStaffById(staffId);
            return ResponseEntity.ok(staff);
        } catch (IllegalArgumentException e) {
            log.error("Error fetching staff details: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    
    @PostMapping
    public ResponseEntity<Staff> createStaff(@RequestParam String name,
                                            @RequestParam String email,
                                            @RequestParam String department,
                                            @RequestParam String role) {
        log.info("REST: Creating new staff member: {}", name);
        
        Staff newStaff = staffService.createStaff(name, email, department, role);
        return ResponseEntity.ok(newStaff);
    }
    
   
    @DeleteMapping("/{staffId}")
    public ResponseEntity<Staff> deactivateStaff(@PathVariable String staffId) {
        log.info("REST: Deactivating staff member with ID: {}", staffId);
        
        try {
            Staff deactivatedStaff = staffService.deactivateStaff(staffId);
            return ResponseEntity.ok(deactivatedStaff);
        } catch (IllegalArgumentException e) {
            log.error("Error deactivating staff: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}
