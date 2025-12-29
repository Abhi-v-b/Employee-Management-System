package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Department;
import com.example.demo.model.Employee;
import com.example.demo.model.SimpleUser;
import com.example.demo.service.SimpleDepartmentService;
import com.example.demo.service.SimpleAuthService;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple Department Controller
 * 
 * Provides department management endpoints for the simple authentication system.
 */
@RestController
@RequestMapping("/api/departments")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:4200", "http://localhost:8080", "http://localhost:8081", "http://localhost:5000"})
public class SimpleDepartmentController {

	@Autowired
	private SimpleDepartmentService simpleDepartmentService;
	
	@Autowired
	private SimpleAuthService simpleAuthService;
	
	/**
	 * Get all departments
	 */
	@GetMapping
	public ResponseEntity<Map<String, Object>> getAllDepartments(HttpSession session) {
		try {
			SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			List<Department> departments = simpleDepartmentService.getAccessibleDepartments(currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("departments", departments);
			response.put("count", departments.size());
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve departments: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get department by ID
	 */
	@GetMapping("/{id}")
	public ResponseEntity<Map<String, Object>> getDepartmentById(@PathVariable Long id, HttpSession session) {
		try {
			SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Department department = simpleDepartmentService.getDepartmentById(id);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("department", department);
			
			return ResponseEntity.ok(response);
			
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve department: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Create new department (Admin and HR only)
	 */
	@PostMapping
	public ResponseEntity<Map<String, Object>> createDepartment(@RequestBody Department department, HttpSession session) {
		try {
			SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Department savedDepartment = simpleDepartmentService.createDepartment(department, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Department created successfully");
			response.put("department", savedDepartment);
			
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (IllegalArgumentException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
		} catch (Exception e) {
			return createErrorResponse("Failed to create department: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Update department (Admin and HR only)
	 */
	@PutMapping("/{id}")
	public ResponseEntity<Map<String, Object>> updateDepartment(@PathVariable Long id, @RequestBody Department departmentDetails, HttpSession session) {
		try {
			SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Department updatedDepartment = simpleDepartmentService.updateDepartment(id, departmentDetails, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Department updated successfully");
			response.put("department", updatedDepartment);
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (IllegalArgumentException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to update department: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Delete department (Admin only)
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Map<String, Object>> deleteDepartment(@PathVariable Long id, HttpSession session) {
		try {
			SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			simpleDepartmentService.deleteDepartment(id, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Department deleted successfully");
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (IllegalStateException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.CONFLICT);
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to delete department: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get employees in a department
	 */
	@GetMapping("/{id}/employees")
	public ResponseEntity<Map<String, Object>> getEmployeesInDepartment(@PathVariable Long id, HttpSession session) {
		try {
			SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			// Verify department exists
			Department department = simpleDepartmentService.getDepartmentById(id);
			List<Employee> employees = simpleDepartmentService.getEmployeesInDepartment(id);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("department", department);
			response.put("employees", employees);
			response.put("count", employees.size());
			
			return ResponseEntity.ok(response);
			
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve employees in department: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Search departments by name
	 */
	@GetMapping("/search")
	public ResponseEntity<Map<String, Object>> searchDepartments(@RequestParam String query, HttpSession session) {
		try {
			SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			if (query == null || query.trim().isEmpty()) {
				return createErrorResponse("Search query is required", HttpStatus.BAD_REQUEST);
			}
			
			List<Department> departments = simpleDepartmentService.searchDepartmentsByName(query.trim());
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("departments", departments);
			response.put("count", departments.size());
			response.put("query", query.trim());
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			return createErrorResponse("Failed to search departments: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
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