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
import com.example.demo.model.User;
import com.example.demo.service.DepartmentService;
import com.example.demo.service.AuthenticationService;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// DISABLED: This controller has been replaced by SimpleDepartmentController
// @RestController
// @RequestMapping("/api/departments")
// @CrossOrigin(origins = {"http://localhost:3000", "http://localhost:4200", "http://localhost:8080", "http://localhost:8081", "http://localhost:5000"})
class DepartmentController_DISABLED {

	@Autowired
	private DepartmentService departmentService;
	
	@Autowired
	private AuthenticationService authenticationService;
	
	/**
	 * Get all departments
	 * Requirements: 2.1, 4.2, 5.2
	 */
	@GetMapping
	public ResponseEntity<Map<String, Object>> getAllDepartments(HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			List<Department> departments = departmentService.getAllDepartments();
			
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
	 * Get departments with employee counts
	 * Requirements: 2.1, 4.2, 5.2
	 */
	@GetMapping("/with-counts")
	public ResponseEntity<Map<String, Object>> getDepartmentsWithCounts(HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Map<Department, Long> departmentCounts = departmentService.getDepartmentsWithEmployeeCounts();
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("departmentCounts", departmentCounts);
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve departments with counts: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get department by ID
	 * Requirements: 2.1, 4.2, 5.2
	 */
	@GetMapping("/{id}")
	public ResponseEntity<Map<String, Object>> getDepartmentById(@PathVariable Long id, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Department department = departmentService.getDepartmentById(id);
			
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
	 * Requirements: 2.1, 2.2, 4.2, 5.2
	 */
	@PostMapping
	public ResponseEntity<Map<String, Object>> createDepartment(@RequestBody Department department, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Department savedDepartment = departmentService.createDepartment(department, currentUser);
			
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
	 * Requirements: 2.1, 2.2, 4.2, 5.2
	 */
	@PutMapping("/{id}")
	public ResponseEntity<Map<String, Object>> updateDepartment(@PathVariable Long id, @RequestBody Department departmentDetails, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Department updatedDepartment = departmentService.updateDepartment(id, departmentDetails, currentUser);
			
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
	 * Requirements: 2.1, 4.2
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Map<String, Object>> deleteDepartment(@PathVariable Long id, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			departmentService.deleteDepartment(id, currentUser);
			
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
	 * Requirements: 2.1, 4.2, 5.2
	 */
	@GetMapping("/{id}/employees")
	public ResponseEntity<Map<String, Object>> getEmployeesInDepartment(@PathVariable Long id, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			// Verify department exists
			Department department = departmentService.getDepartmentById(id);
			List<Employee> employees = departmentService.getEmployeesInDepartment(id);
			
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
	 * Assign employee to department (Admin and HR only)
	 * Requirements: 2.2, 4.2, 5.2
	 */
	@PostMapping("/{departmentId}/employees/{employeeId}")
	public ResponseEntity<Map<String, Object>> assignEmployeeToDepartment(@PathVariable Long departmentId, @PathVariable Long employeeId, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			departmentService.assignEmployeeToDepartment(employeeId, departmentId, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Employee assigned to department successfully");
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to assign employee to department: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Remove employee from department (Admin and HR only)
	 * Requirements: 2.2, 4.2, 5.2
	 */
	@DeleteMapping("/employees/{employeeId}")
	public ResponseEntity<Map<String, Object>> removeEmployeeFromDepartment(@PathVariable Long employeeId, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			departmentService.removeEmployeeFromDepartment(employeeId, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Employee removed from department successfully");
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to remove employee from department: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Search departments by name
	 * Requirements: 2.1, 4.2, 5.2
	 */
	@GetMapping("/search")
	public ResponseEntity<Map<String, Object>> searchDepartments(@RequestParam String query, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			if (query == null || query.trim().isEmpty()) {
				return createErrorResponse("Search query is required", HttpStatus.BAD_REQUEST);
			}
			
			List<Department> departments = departmentService.searchDepartmentsByName(query.trim());
			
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
	 * Get department statistics
	 * Requirements: 2.1, 4.2, 5.2
	 */
	@GetMapping("/{id}/statistics")
	public ResponseEntity<Map<String, Object>> getDepartmentStatistics(@PathVariable Long id, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Map<String, Object> statistics = departmentService.getDepartmentStatistics(id);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("statistics", statistics);
			
			return ResponseEntity.ok(response);
			
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve department statistics: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get departments with employees
	 * Requirements: 2.1, 4.2, 5.2
	 */
	@GetMapping("/with-employees")
	public ResponseEntity<Map<String, Object>> getDepartmentsWithEmployees(HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			List<Department> departments = departmentService.getDepartmentsWithEmployees();
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("departments", departments);
			response.put("count", departments.size());
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve departments with employees: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get empty departments (no employees)
	 * Requirements: 2.1, 4.2, 5.2
	 */
	@GetMapping("/empty")
	public ResponseEntity<Map<String, Object>> getEmptyDepartments(HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			List<Department> departments = departmentService.getEmptyDepartments();
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("departments", departments);
			response.put("count", departments.size());
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve empty departments: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Check if department can be deleted
	 * Requirements: 2.1, 4.2
	 */
	@GetMapping("/{id}/can-delete")
	public ResponseEntity<Map<String, Object>> canDepartmentBeDeleted(@PathVariable Long id, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			// Verify department exists
			departmentService.getDepartmentById(id);
			boolean canDelete = departmentService.canDepartmentBeDeleted(id);
			long employeeCount = departmentService.getEmployeeCountByDepartment(id);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("canDelete", canDelete);
			response.put("employeeCount", employeeCount);
			response.put("reason", canDelete ? "Department can be safely deleted" : "Department has assigned employees");
			
			return ResponseEntity.ok(response);
			
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to check if department can be deleted: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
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