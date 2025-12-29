package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.ActivityLog;
import com.example.demo.model.User;
import com.example.demo.service.ActivityLogService;
import com.example.demo.service.AuthenticationService;
import com.example.demo.repository.UserRepository;
import jakarta.servlet.http.HttpSession;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activity-logs")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:4200", "http://localhost:8080", "http://localhost:8081", "http://localhost:5000"})
public class ActivityLogController {

	@Autowired
	private ActivityLogService activityLogService;
	
	@Autowired
	private AuthenticationService authenticationService;
	
	@Autowired
	private UserRepository userRepository;
	
	/**
	 * Get all activity logs with pagination (Admin only)
	 * Requirements: 4.5, 8.4
	 */
	@GetMapping
	public ResponseEntity<Map<String, Object>> getAllActivityLogs(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Page<ActivityLog> activityPage = activityLogService.getAllActivityLogs(currentUser, page, size);
			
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
	 * Requirements: 4.5, 8.4
	 */
	@GetMapping("/all")
	public ResponseEntity<Map<String, Object>> getAllActivityLogsNoPagination(HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			List<ActivityLog> activities = activityLogService.getAllActivityLogs(currentUser);
			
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
	 * Requirements: 4.5, 8.4
	 */
	@GetMapping("/user/{userId}")
	public ResponseEntity<Map<String, Object>> getUserActivityLogs(
			@PathVariable Long userId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			User targetUser = userRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
			
			Page<ActivityLog> activityPage = activityLogService.getUserActivityLogs(targetUser, currentUser, page, size);
			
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
	 * Get activity logs by action type (Admin only)
	 * Requirements: 4.5, 8.4
	 */
	@GetMapping("/action/{action}")
	public ResponseEntity<Map<String, Object>> getActivityLogsByAction(
			@PathVariable String action,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Page<ActivityLog> activityPage = activityLogService.getActivityLogsByAction(action, currentUser, page, size);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("activities", activityPage.getContent());
			response.put("action", action);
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
			return createErrorResponse("Failed to retrieve activity logs by action: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get activity logs within date range (Admin only)
	 * Requirements: 4.5, 8.4
	 */
	@GetMapping("/date-range")
	public ResponseEntity<Map<String, Object>> getActivityLogsByDateRange(
			@RequestParam String startDate,
			@RequestParam String endDate,
			HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			// Parse date strings
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
			LocalDateTime start, end;
			
			try {
				start = LocalDateTime.parse(startDate, formatter);
				end = LocalDateTime.parse(endDate, formatter);
			} catch (DateTimeParseException e) {
				return createErrorResponse("Invalid date format. Use yyyy-MM-ddTHH:mm:ss", HttpStatus.BAD_REQUEST);
			}
			
			List<ActivityLog> activities = activityLogService.getActivityLogsByDateRange(start, end, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("activities", activities);
			response.put("count", activities.size());
			response.put("startDate", startDate);
			response.put("endDate", endDate);
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (IllegalArgumentException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve activity logs by date range: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get recent activity logs (Admin only)
	 * Requirements: 4.5, 8.4
	 */
	@GetMapping("/recent")
	public ResponseEntity<Map<String, Object>> getRecentActivityLogs(
			@RequestParam(defaultValue = "10") int limit,
			HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			List<ActivityLog> activities = activityLogService.getRecentActivityLogs(limit, currentUser);
			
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
	 * Search activity logs by details content (Admin only)
	 * Requirements: 4.5, 8.4
	 */
	@GetMapping("/search")
	public ResponseEntity<Map<String, Object>> searchActivityLogs(
			@RequestParam String query,
			HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			if (query == null || query.trim().isEmpty()) {
				return createErrorResponse("Search query is required", HttpStatus.BAD_REQUEST);
			}
			
			List<ActivityLog> activities = activityLogService.searchActivityLogsByDetails(query.trim(), currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("activities", activities);
			response.put("count", activities.size());
			response.put("query", query.trim());
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (Exception e) {
			return createErrorResponse("Failed to search activity logs: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get today's activity logs (Admin only)
	 * Requirements: 4.5, 8.4
	 */
	@GetMapping("/today")
	public ResponseEntity<Map<String, Object>> getTodaysActivityLogs(HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			List<ActivityLog> activities = activityLogService.getTodaysActivityLogs(currentUser);
			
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
	 * Requirements: 4.5, 8.4
	 */
	@GetMapping("/statistics")
	public ResponseEntity<Map<String, Object>> getActivityStatistics(HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Map<String, Object> statistics = activityLogService.getActivityStatistics(currentUser);
			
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
	 * Get current user's activity logs
	 * Requirements: 8.4
	 */
	@GetMapping("/my-activities")
	public ResponseEntity<Map<String, Object>> getMyActivityLogs(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Page<ActivityLog> activityPage = activityLogService.getMyActivityLogs(currentUser, page, size);
			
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
	 * Get activity count for a specific user (Admin only)
	 * Requirements: 4.5, 8.4
	 */
	@GetMapping("/user/{userId}/count")
	public ResponseEntity<Map<String, Object>> getUserActivityCount(
			@PathVariable Long userId,
			HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			User targetUser = userRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
			
			long count = activityLogService.countActivitiesByUser(targetUser, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("user", targetUser);
			response.put("activityCount", count);
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (RuntimeException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve user activity count: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get activity count by action type (Admin only)
	 * Requirements: 4.5, 8.4
	 */
	@GetMapping("/action/{action}/count")
	public ResponseEntity<Map<String, Object>> getActivityCountByAction(
			@PathVariable String action,
			HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			long count = activityLogService.countActivitiesByAction(action, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("action", action);
			response.put("activityCount", count);
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve activity count by action: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get user activity logs within date range
	 * Requirements: 8.4
	 */
	@GetMapping("/user/{userId}/date-range")
	public ResponseEntity<Map<String, Object>> getUserActivityLogsByDateRange(
			@PathVariable Long userId,
			@RequestParam String startDate,
			@RequestParam String endDate,
			HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			User targetUser = userRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
			
			// Parse date strings
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
			LocalDateTime start, end;
			
			try {
				start = LocalDateTime.parse(startDate, formatter);
				end = LocalDateTime.parse(endDate, formatter);
			} catch (DateTimeParseException e) {
				return createErrorResponse("Invalid date format. Use yyyy-MM-ddTHH:mm:ss", HttpStatus.BAD_REQUEST);
			}
			
			List<ActivityLog> activities = activityLogService.getUserActivityLogsByDateRange(targetUser, start, end, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("activities", activities);
			response.put("count", activities.size());
			response.put("user", targetUser);
			response.put("startDate", startDate);
			response.put("endDate", endDate);
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (IllegalArgumentException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
		} catch (RuntimeException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve user activity logs by date range: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Clean up old activity logs (Admin only)
	 * Requirements: 4.5, 8.4
	 */
	@DeleteMapping("/cleanup")
	public ResponseEntity<Map<String, Object>> cleanupOldActivityLogs(
			@RequestParam(defaultValue = "90") int daysToKeep,
			HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			activityLogService.cleanupOldActivityLogs(daysToKeep, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Activity logs older than " + daysToKeep + " days have been cleaned up");
			response.put("daysKept", daysToKeep);
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (IllegalArgumentException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
		} catch (Exception e) {
			return createErrorResponse("Failed to cleanup activity logs: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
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