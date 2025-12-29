package com.example.demo.service;

import com.example.demo.model.Department;
import com.example.demo.model.Employee;
import com.example.demo.model.SimpleUser;
import com.example.demo.model.Role;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Simple Department Service
 * 
 * Provides department management functionality for the simple authentication system.
 */
@Service
@Transactional
public class SimpleDepartmentService {
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private SimpleActivityLogService simpleActivityLogService;
    
    /**
     * Get all departments
     */
    public List<Department> getAllDepartments() {
        List<Department> departments = departmentRepository.findAll();
        // Load employees for each department to enable employee count calculation
        for (Department dept : departments) {
            List<Employee> employees = employeeRepository.findByDepartmentId(dept.getId());
            dept.setEmployees(employees);
        }
        return departments;
    }
    
    /**
     * Get departments accessible to current user based on role
     */
    public List<Department> getAccessibleDepartments(SimpleUser currentUser) {
        List<Department> allDepartments = getAllDepartments();
        
        Role userRole = currentUser.getRole();
        
        switch (userRole) {
            case ADMIN:
            case HR:
                return allDepartments; // Full access to all departments
            case MANAGER:
                // Managers can view all departments (read-only for most)
                // TODO: Could be refined to show only their department with full details
                return allDepartments;
            case EMPLOYEE:
                // Employees can view all departments (read-only)
                return allDepartments;
            default:
                return List.of(); // No access
        }
    }
    
    /**
     * Get department by ID
     */
    public Department getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
        // Load employees for employee count calculation
        List<Employee> employees = employeeRepository.findByDepartmentId(id);
        department.setEmployees(employees);
        return department;
    }
    
    /**
     * Create new department (Admin and HR only)
     */
    public Department createDepartment(Department department, SimpleUser currentUser) {
        // Check authorization
        if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.HR) {
            throw new SecurityException("Access denied. Only administrators and HR can create departments.");
        }
        
        // Validate department data
        validateDepartment(department);
        
        // Check if department name already exists
        if (departmentRepository.existsByName(department.getName())) {
            throw new IllegalArgumentException("Department with name '" + department.getName() + "' already exists");
        }
        
        Department savedDepartment = departmentRepository.save(department);
        
        // Log activity
        simpleActivityLogService.logActivity(currentUser, "DEPARTMENT_CREATED", 
            "Created department: " + savedDepartment.getName());
        
        return savedDepartment;
    }
    
    /**
     * Update department (Admin and HR only)
     */
    public Department updateDepartment(Long id, Department departmentDetails, SimpleUser currentUser) {
        // Check authorization
        if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.HR) {
            throw new SecurityException("Access denied. Only administrators and HR can update departments.");
        }
        
        Department existingDepartment = getDepartmentById(id);
        
        // Validate updated data
        validateDepartment(departmentDetails);
        
        // Check name uniqueness (excluding current department)
        if (!existingDepartment.getName().equals(departmentDetails.getName()) && 
            departmentRepository.existsByName(departmentDetails.getName())) {
            throw new IllegalArgumentException("Department with name '" + departmentDetails.getName() + "' already exists");
        }
        
        // Update fields
        existingDepartment.setName(departmentDetails.getName());
        existingDepartment.setDescription(departmentDetails.getDescription());
        
        Department updatedDepartment = departmentRepository.save(existingDepartment);
        
        // Log activity
        simpleActivityLogService.logActivity(currentUser, "DEPARTMENT_UPDATED", 
            "Updated department: " + updatedDepartment.getName());
        
        return updatedDepartment;
    }
    
    /**
     * Delete department (Admin only)
     */
    public void deleteDepartment(Long id, SimpleUser currentUser) {
        // Check authorization
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Access denied. Only administrators can delete departments.");
        }
        
        Department department = getDepartmentById(id);
        
        // Check if department has employees
        List<Employee> employees = employeeRepository.findByDepartmentId(id);
        if (!employees.isEmpty()) {
            throw new IllegalStateException("Cannot delete department with assigned employees. Please reassign employees first.");
        }
        
        String departmentName = department.getName();
        departmentRepository.deleteById(id);
        
        // Log activity
        simpleActivityLogService.logActivity(currentUser, "DEPARTMENT_DELETED", 
            "Deleted department: " + departmentName);
    }
    
    /**
     * Get employees in a department
     */
    public List<Employee> getEmployeesInDepartment(Long departmentId) {
        return employeeRepository.findByDepartmentId(departmentId);
    }
    
    /**
     * Search departments by name
     */
    public List<Department> searchDepartmentsByName(String query) {
        List<Department> allDepartments = departmentRepository.findAll();
        
        return allDepartments.stream()
            .filter(dept -> dept.getName().toLowerCase().contains(query.toLowerCase()))
            .collect(Collectors.toList());
    }
    
    /**
     * Get departments with employee counts
     */
    public List<Department> getDepartmentsWithEmployees() {
        return departmentRepository.findAll().stream()
            .filter(dept -> !employeeRepository.findByDepartmentId(dept.getId()).isEmpty())
            .collect(Collectors.toList());
    }
    
    /**
     * Get empty departments (no employees)
     */
    public List<Department> getEmptyDepartments() {
        return departmentRepository.findAll().stream()
            .filter(dept -> employeeRepository.findByDepartmentId(dept.getId()).isEmpty())
            .collect(Collectors.toList());
    }
    
    /**
     * Check if department can be deleted
     */
    public boolean canDepartmentBeDeleted(Long departmentId) {
        List<Employee> employees = employeeRepository.findByDepartmentId(departmentId);
        return employees.isEmpty();
    }
    
    /**
     * Get employee count by department
     */
    public long getEmployeeCountByDepartment(Long departmentId) {
        return employeeRepository.findByDepartmentId(departmentId).size();
    }
    
    /**
     * Validate department data
     */
    private void validateDepartment(Department department) {
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Department name is required");
        }
        
        if (department.getName().length() > 100) {
            throw new IllegalArgumentException("Department name cannot exceed 100 characters");
        }
        
        if (department.getDescription() != null && department.getDescription().length() > 500) {
            throw new IllegalArgumentException("Department description cannot exceed 500 characters");
        }
    }
}