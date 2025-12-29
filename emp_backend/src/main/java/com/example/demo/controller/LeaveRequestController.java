package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.service.LeaveRequestService;
import com.example.demo.service.SimpleAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leave-requests")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:4200", "http://localhost:8080", "http://localhost:8081", "http://localhost:5000"})
public class LeaveRequestController {
    
    @Autowired
    private LeaveRequestService leaveRequestService;
    
    @Autowired
    private SimpleAuthService simpleAuthService;
    
    /**
     * Submit a leave request
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> submitLeaveRequest(@RequestBody LeaveRequestSubmission request, 
                                                                 HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            LeaveRequest leaveRequest = leaveRequestService.submitLeaveRequest(
                request.getEmployeeId(),
                request.getLeaveType(),
                request.getStartDate(),
                request.getEndDate(),
                request.getReason(),
                currentUser
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Leave request submitted successfully");
            response.put("leaveRequest", leaveRequest);
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return createErrorResponse("Failed to submit leave request: " + e.getMessage(), 
                                     HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get leave requests with optional filters
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getLeaveRequests(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) LeaveStatus status,
            HttpSession session) {
        
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            List<LeaveRequest> leaveRequests = leaveRequestService.getLeaveRequests(
                employeeId, status, currentUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("leaveRequests", leaveRequests);
            response.put("count", leaveRequests.size());
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve leave requests: " + e.getMessage(), 
                                     HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get pending leave requests for approval
     */
    @GetMapping("/pending")
    public ResponseEntity<Map<String, Object>> getPendingLeaveRequests(HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            List<LeaveRequest> pendingRequests = leaveRequestService.getPendingLeaveRequests(currentUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("pendingRequests", pendingRequests);
            response.put("count", pendingRequests.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve pending leave requests: " + e.getMessage(), 
                                     HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Approve or reject a leave request
     */
    @PutMapping("/{id}/process")
    public ResponseEntity<Map<String, Object>> processLeaveRequest(@PathVariable Long id,
                                                                  @RequestBody LeaveProcessRequest request,
                                                                  HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            LeaveRequest leaveRequest = leaveRequestService.processLeaveRequest(
                id, request.getStatus(), request.getComments(), currentUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Leave request processed successfully");
            response.put("leaveRequest", leaveRequest);
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return createErrorResponse("Failed to process leave request: " + e.getMessage(), 
                                     HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Cancel a leave request
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelLeaveRequest(@PathVariable Long id,
                                                                 HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            LeaveRequest leaveRequest = leaveRequestService.cancelLeaveRequest(id, currentUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Leave request cancelled successfully");
            response.put("leaveRequest", leaveRequest);
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return createErrorResponse("Failed to cancel leave request: " + e.getMessage(), 
                                     HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get a specific leave request by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getLeaveRequest(@PathVariable Long id,
                                                              HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            // This would need to be implemented in the service
            // For now, we'll return a simple response
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Feature not yet implemented");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve leave request: " + e.getMessage(), 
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
     * Request DTO for leave request submission
     */
    public static class LeaveRequestSubmission {
        private Long employeeId;
        private LeaveType leaveType;
        private LocalDate startDate;
        private LocalDate endDate;
        private String reason;
        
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
        
        public LeaveType getLeaveType() { return leaveType; }
        public void setLeaveType(LeaveType leaveType) { this.leaveType = leaveType; }
        
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
    
    /**
     * Request DTO for leave request processing
     */
    public static class LeaveProcessRequest {
        private LeaveStatus status;
        private String comments;
        
        // Getters and setters
        public LeaveStatus getStatus() { return status; }
        public void setStatus(LeaveStatus status) { this.status = status; }
        
        public String getComments() { return comments; }
        public void setComments(String comments) { this.comments = comments; }
    }
}