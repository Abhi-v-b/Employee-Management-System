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
import com.example.demo.model.Employee;
import com.example.demo.model.User;
import com.example.demo.model.Role;
import com.example.demo.service.EmployeeService;
import com.example.demo.service.AuthenticationService;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// DISABLED: This controller has been replaced by SimpleEmployeeController
// @RestController
// @RequestMapping("/api/employees")
// @CrossOrigin(origins = {"http://localhost:3000", "http://localhost:4200", "http://localhost:8080", "http://localhost:8081", "http://localhost:5000"})
class EmployeeController_DISABLED {

	@Autowired
	private EmployeeService employeeService;
	
	@Autowired
	private AuthenticationService authenticationService;
	
	/**
	 * Get all employees with role-based access control
	 * Requirements: 4.1, 5.1, 6.1, 7.1
	 */
	@GetMapping
	public ResponseEntity<Map<String, Object>> getAllEmployees(HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			List<Employee> employees = employeeService.getAccessibleEmployees(currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("employees", employees);
			response.put("count", employees.size());
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve employees: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Create new employee (Admin and HR only)
	 * Requirements: 4.1, 5.1
	 */
	@PostMapping
	public ResponseEntity<Map<String, Object>> createEmployee(@RequestBody Employee employee, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			// Check authorization
			if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.HR) {
				return createErrorResponse("Access denied. Only administrators and HR can create employees.", HttpStatus.FORBIDDEN);
			}
			
			Employee savedEmployee = employeeService.createEmployee(employee, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Employee created successfully");
			response.put("employee", savedEmployee);
			
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
			
		} catch (IllegalArgumentException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
		} catch (Exception e) {
			return createErrorResponse("Failed to create employee: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get employee by ID with role-based access control
	 * Requirements: 4.1, 5.1, 6.1, 7.1
	 */
	@GetMapping("/{id}")
	public ResponseEntity<Map<String, Object>> getEmployeeById(@PathVariable Long id, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Employee employee = employeeService.getEmployeeById(id, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("employee", employee);
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve employee: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Update employee with role-based access control
	 * Requirements: 4.1, 5.1, 6.1, 7.1
	 */
	@PutMapping("/{id}")
	public ResponseEntity<Map<String, Object>> updateEmployee(@PathVariable Long id, @RequestBody Employee employeeDetails, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			Employee updatedEmployee = employeeService.updateEmployee(id, employeeDetails, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Employee updated successfully");
			response.put("employee", updatedEmployee);
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (IllegalArgumentException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to update employee: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Delete employee (Admin only)
	 * Requirements: 4.1
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Map<String, Object>> deleteEmployee(@PathVariable Long id, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			employeeService.deleteEmployee(id, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Employee deleted successfully");
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (IllegalStateException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.CONFLICT);
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to delete employee: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get team members for managers
	 * Requirements: 6.1
	 */
	@GetMapping("/team/{managerId}")
	public ResponseEntity<Map<String, Object>> getTeamMembers(@PathVariable Long managerId, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			List<Employee> teamMembers = employeeService.getTeamMembers(managerId, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("teamMembers", teamMembers);
			response.put("count", teamMembers.size());
			response.put("managerId", managerId);
			
			return ResponseEntity.ok(response);
			
		} catch (SecurityException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
		} catch (ResourceNotFoundException e) {
			return createErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve team members: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get all managers (employees with MANAGER role)
	 * Requirements: 4.1, 5.1
	 */
	@GetMapping("/managers")
	public ResponseEntity<Map<String, Object>> getManagers(HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			List<Employee> managers = employeeService.getManagers(currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("managers", managers);
			response.put("count", managers.size());
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve managers: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get employees by department
	 * Requirements: 7.1
	 */
	@GetMapping("/department/{departmentId}")
	public ResponseEntity<Map<String, Object>> getEmployeesByDepartment(@PathVariable Long departmentId, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			List<Employee> employees = employeeService.getEmployeesByDepartment(departmentId, currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("employees", employees);
			response.put("count", employees.size());
			response.put("departmentId", departmentId);
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve employees by department: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Search employees by name
	 * Requirements: 4.1, 5.1
	 */
	@GetMapping("/search")
	public ResponseEntity<Map<String, Object>> searchEmployees(@RequestParam String query, HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			if (query == null || query.trim().isEmpty()) {
				return createErrorResponse("Search query is required", HttpStatus.BAD_REQUEST);
			}
			
			List<Employee> employees = employeeService.searchEmployeesByName(query.trim(), currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("employees", employees);
			response.put("count", employees.size());
			response.put("query", query.trim());
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			return createErrorResponse("Failed to search employees: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	/**
	 * Get current user's profile information
	 * Requirements: 7.1
	 */
	@GetMapping("/me")
	public ResponseEntity<Map<String, Object>> getMyProfile(HttpSession session) {
		try {
			User currentUser = authenticationService.getCurrentUser(session);
			if (currentUser == null) {
				return createErrorResponse("Not authenticated", HttpStatus.UNAUTHORIZED);
			}
			
			if (currentUser.getEmployee() == null) {
				return createErrorResponse("No employee profile found for current user", HttpStatus.NOT_FOUND);
			}
			
			Employee employee = employeeService.getEmployeeById(currentUser.getEmployee().getId(), currentUser);
			
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("employee", employee);
			
			return ResponseEntity.ok(response);
			
		} catch (Exception e) {
			return createErrorResponse("Failed to retrieve profile: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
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