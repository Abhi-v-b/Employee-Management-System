package com.example.demo.controller;

import com.example.demo.model.SimpleActivityLog;
import com.example.demo.model.SimpleUser;
import com.example.demo.service.SimpleActivityLogService;
import com.example.demo.service.SimpleAuthService;
import com.example.demo.repository.SimpleUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple Activity Log Controller
 * 
 * Provides activity log endpoints for the simple authentication system.
 */
@RestController
@RequestMapping("/api/simple-activity-logs")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:4200", "http://localhost:8080", "http://localhost:8081", "http://localhost:5000"})
public class SimpleActivityLogController {

    @Autowired
    private SimpleActivityLogService simpleActivityLogService;
    
    @Autowired
    private SimpleAuthService simpleAuthService;
    
    @Autowired
    private SimpleUserRepository simpleUserRepository;
    
    /**
     * Get all activity logs with pagination (Admin only)
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllActivityLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            Page<SimpleActivityLog> activityPage = simpleActivityLogService.getAllActivityLogs(currentUser, page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("activities", activityPage.getContent());
            response.put("currentPage", activityPage.getNumber());
            response.put("totalPages", activityPage.getTotalPages());
            response.put("totalElements", activityPage.getTotalElements());
            response.put("size", activityPage.getSize());
            response.put("hasNext", activityPage.hasNext());
            response.put("hasPrevious", activityPage.hasPrevious());
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve activity logs: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get all activity logs without pagination (Admin only)
     */
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllActivityLogsNoPagination(HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            List<SimpleActivityLog> activities = simpleActivityLogService.getAllActivityLogs(currentUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("activities", activities);
            response.put("count", activities.size());
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve activity logs: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get activity logs for a specific user (Admin only)
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserActivityLogs(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            SimpleUser targetUser = simpleUserRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
            
            Page<SimpleActivityLog> activityPage = simpleActivityLogService.getUserActivityLogs(targetUser, currentUser, page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("activities", activityPage.getContent());
            response.put("user", targetUser);
            response.put("currentPage", activityPage.getNumber());
            response.put("totalPages", activityPage.getTotalPages());
            response.put("totalElements", activityPage.getTotalElements());
            response.put("size", activityPage.getSize());
            response.put("hasNext", activityPage.hasNext());
            response.put("hasPrevious", activityPage.hasPrevious());
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (RuntimeException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve user activity logs: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get recent activity logs (Admin only)
     */
    @GetMapping("/recent")
    public ResponseEntity<Map<String, Object>> getRecentActivityLogs(
            @RequestParam(defaultValue = "10") int limit,
            HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            List<SimpleActivityLog> activities = simpleActivityLogService.getRecentActivityLogs(limit, currentUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("activities", activities);
            response.put("count", activities.size());
            response.put("limit", limit);
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve recent activity logs: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get current user's activity logs
     */
    @GetMapping("/my-activities")
    public ResponseEntity<Map<String, Object>> getMyActivityLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            Page<SimpleActivityLog> activityPage = simpleActivityLogService.getMyActivityLogs(currentUser, page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("activities", activityPage.getContent());
            response.put("currentPage", activityPage.getNumber());
            response.put("totalPages", activityPage.getTotalPages());
            response.put("totalElements", activityPage.getTotalElements());
            response.put("size", activityPage.getSize());
            response.put("hasNext", activityPage.hasNext());
            response.put("hasPrevious", activityPage.hasPrevious());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve my activity logs: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get today's activity logs (Admin only)
     */
    @GetMapping("/today")
    public ResponseEntity<Map<String, Object>> getTodaysActivityLogs(HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            List<SimpleActivityLog> activities = simpleActivityLogService.getTodaysActivityLogs(currentUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("activities", activities);
            response.put("count", activities.size());
            response.put("date", LocalDateTime.now().toLocalDate().toString());
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve today's activity logs: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get activity statistics (Admin only)
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getActivityStatistics(HttpSession session) {
        try {
            SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
            if (currentUser == null) {
                return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
            }
            
            Map<String, Object> statistics = simpleActivityLogService.getActivityStatistics(currentUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("statistics", statistics);
            
            return ResponseEntity.ok(response);
            
        } catch (SecurityException e) {
            return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return createErrorResponse("Failed to retrieve activity statistics: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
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
}