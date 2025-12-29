package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.service.AttendanceService;
import com.example.demo.service.SimpleAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:4200", "http://localhost:8080", "http://localhost:8081", "http://localhost:5000"})
public class AttendanceController {
    
    @Autowired
    private AttendanceService attendanceService;
    
    @Autowired
    private SimpleAuthService simpleAuthService;
    
    /**
     * Mark attendance for an employee
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> markAttendance(@RequestBody AttendanceRequest request, 
                                                             HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            Attendance attendance = attendanceService.markAttendance(
                request.getEmployeeId(),
                request.getDate(),
                request.getStatus(),
                request.getCheckInTime(),
                request.getCheckOutTime(),
                request.getNotes(),
                currentUser
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Attendance marked successfully");
            response.put("attendance", attendance);
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return createErrorResponse("Failed to mark attendance: " + e.getMessage(), 
                                     HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get attendance records with optional filters
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAttendanceRecords(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long employeeId,
            HttpSession session) {
        
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            List<Attendance> attendanceRecords = attendanceService.getAttendanceRecords(
                startDate, endDate, employeeId, currentUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("attendanceRecords", attendanceRecords);
            response.put("count", attendanceRecords.size());
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve attendance records: " + e.getMessage(), 
                                     HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get attendance for a specific date
     */
    @GetMapping("/date/{date}")
    public ResponseEntity<Map<String, Object>> getAttendanceByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpSession session) {
        
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            List<Attendance> attendanceRecords = attendanceService.getAttendanceByDate(date, currentUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("date", date);
            response.put("attendanceRecords", attendanceRecords);
            response.put("count", attendanceRecords.size());
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve attendance for date: " + e.getMessage(), 
                                     HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Update attendance record
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateAttendance(@PathVariable Long id,
                                                               @RequestBody AttendanceRequest request,
                                                               HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            // For update, we use the same markAttendance method which handles existing records
            Attendance attendance = attendanceService.markAttendance(
                request.getEmployeeId(),
                request.getDate(),
                request.getStatus(),
                request.getCheckInTime(),
                request.getCheckOutTime(),
                request.getNotes(),
                currentUser
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Attendance updated successfully");
            response.put("attendance", attendance);
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return createErrorResponse("Failed to update attendance: " + e.getMessage(), 
                                     HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Helper method to create error responses
     */
    private ResponseEntity<Map<String, Object>> createErrorResponse(String message, HttpStatus status) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("message", message);
        return ResponseEntity.status(status).body(errorResponse);
    }
    
    /**
     * Request DTO for attendance operations
     */
    public static class AttendanceRequest {
        private Long employeeId;
        private LocalDate date;
        private AttendanceStatus status;
        private LocalTime checkInTime;
        private LocalTime checkOutTime;
        private String notes;
        
        // Getters and setters
        public Long getEmployeeId() { return employeeId; }
        public void setEmployeeId(Object employeeId) {
            if (employeeId instanceof Number) {
                this.employeeId = ((Number) employeeId).longValue();
            } else if (employeeId instanceof String) {
                try {
                    this.employeeId = Long.parseLong((String) employeeId);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid employeeId value: " + employeeId);
                }
            } else {
                throw new IllegalArgumentException("Unsupported type for employeeId: " + employeeId);
            }
        }
        
        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }
        
        public AttendanceStatus getStatus() { return status; }
        public void setStatus(AttendanceStatus status) { this.status = status; }
        
        public LocalTime getCheckInTime() { return checkInTime; }
        public void setCheckInTime(LocalTime checkInTime) { this.checkInTime = checkInTime; }
        
        public LocalTime getCheckOutTime() { return checkOutTime; }
        public void setCheckOutTime(LocalTime checkOutTime) { this.checkOutTime = checkOutTime; }
        
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}