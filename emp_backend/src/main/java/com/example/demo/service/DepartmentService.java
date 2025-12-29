package com.example.demo.service;

import com.example.demo.model.Department;
import com.example.demo.model.Employee;
import com.example.demo.model.User;
import com.example.demo.model.Role;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class DepartmentService {
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private ActivityLogService activityLogService;
    
    /**
     * Get all departments
     * Requirements: 2.1
     */
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }
    
    /**
     * Get department by ID
     * Requirements: 2.1
     */
    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }
    
    /**
     * Create new department with validation
     * Requirements: 2.1, 2.2
     */
    public Department createDepartment(Department department, User currentUser) {
        // Only Admin and HR can create departments
        if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.HR) {
            throw new SecurityException("Only administrators and HR can create departments");
        }
        
        // Validate department data
        validateDepartment(department);
        
        // Check if department name already exists
        if (departmentRepository.existsByName(department.getName())) {
            throw new IllegalArgumentException("Department with name '" + department.getName() + "' already exists");
        }
        
        Department savedDepartment = departmentRepository.save(department);
        
        // Log activity
        activityLogService.logActivity(currentUser, "DEPARTMENT_CREATED", 
            "Created department: " + savedDepartment.getName());
        
        return savedDepartment;
    }
    
    /**
     * Update department information with validation
     * Requirements: 2.1, 2.2
     */
    public Department updateDepartment(Long id, Department departmentDetails, User currentUser) {
        // Only Admin and HR can update departments
        if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.HR) {
            throw new SecurityException("Only administrators and HR can update departments");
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
        
        Department savedDepartment = departmentRepository.save(existingDepartment);
        
        // Log activity
        activityLogService.logActivity(currentUser, "DEPARTMENT_UPDATED", 
            "Updated department: " + savedDepartment.getName());
        
        return savedDepartment;
    }
    
    /**
     * Delete department with validation
     * Requirements: 2.1, 2.4
     */
    public void deleteDepartment(Long id, User currentUser) {
        // Only Admin can delete departments
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can delete departments");
        }
        
        Department department = getDepartmentById(id);
        
        // Check if department has assigned employees
        long employeeCount = departmentRepository.countEmployeesByDepartmentId(id);
        if (employeeCount > 0) {
            throw new IllegalStateException("Cannot delete department with assigned employees. " +
                "Please reassign employees to other departments first. Current employee count: " + employeeCount);
        }
        
        departmentRepository.delete(department);
        
        // Log activity
        activityLogService.logActivity(currentUser, "DEPARTMENT_DELETED", 
            "Deleted department: " + department.getName());
    }
    
    /**
     * Get departments with employee counts
     * Requirements: 2.4
     */
    public Map<Department, Long> getDepartmentsWithEmployeeCounts() {
        List<Object[]> results = departmentRepository.findDepartmentsWithEmployeeCounts();
        Map<Department, Long> departmentCounts = new HashMap<>();
        
        for (Object[] result : results) {
            Department department = (Department) result[0];
            Long count = (Long) result[1];
            departmentCounts.put(department, count);
        }
        
        return departmentCounts;
    }
    
    /**
     * Get employee count for a specific department
     * Requirements: 2.4
     */
    public long getEmployeeCountByDepartment(Long departmentId) {
        return departmentRepository.countEmployeesByDepartmentId(departmentId);
    }
    
    /**
     * Assign employee to department
     * Requirements: 2.2
     */
    public void assignEmployeeToDepartment(Long employeeId, Long departmentId, User currentUser) {
        // Only Admin and HR can assign employees to departments
        if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.HR) {
            throw new SecurityException("Only administrators and HR can assign employees to departments");
        }
        
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        Department department = getDepartmentById(departmentId);
        
        String previousDepartment = employee.getDepartment() != null ? employee.getDepartment().getName() : "None";
        
        employee.setDepartment(department);
        employeeRepository.save(employee);
        
        // Log activity
        activityLogService.logActivity(currentUser, "EMPLOYEE_DEPARTMENT_ASSIGNED", 
            "Assigned employee " + employee.getFirstName() + " " + employee.getLastName() + 
            " from department '" + previousDepartment + "' to department '" + department.getName() + "'");
    }
    
    /**
     * Remove employee from department
     * Requirements: 2.2
     */
    public void removeEmployeeFromDepartment(Long employeeId, User currentUser) {
        // Only Admin and HR can remove employees from departments
        if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.HR) {
            throw new SecurityException("Only administrators and HR can remove employees from departments");
        }
        
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        String previousDepartment = employee.getDepartment() != null ? employee.getDepartment().getName() : "None";
        
        employee.setDepartment(null);
        employeeRepository.save(employee);
        
        // Log activity
        activityLogService.logActivity(currentUser, "EMPLOYEE_DEPARTMENT_REMOVED", 
            "Removed employee " + employee.getFirstName() + " " + employee.getLastName() + 
            " from department '" + previousDepartment + "'");
    }
    
    /**
     * Get employees in a department
     * Requirements: 2.4
     */
    public List<Employee> getEmployeesInDepartment(Long departmentId) {
        return employeeRepository.findByDepartmentId(departmentId);
    }
    
    /**
     * Get departments that have employees
     * Requirements: 2.4
     */
    public List<Department> getDepartmentsWithEmployees() {
        return departmentRepository.findDepartmentsWithEmployees();
    }
    
    /**
     * Get empty departments (no employees)
     * Requirements: 2.4
     */
    public List<Department> getEmptyDepartments() {
        return departmentRepository.findEmptyDepartments();
    }
    
    /**
     * Search departments by name
     * Requirements: 2.1
     */
    public List<Department> searchDepartmentsByName(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllDepartments();
        }
        return departmentRepository.findByNameContainingIgnoreCase(searchTerm.trim());
    }
    
    /**
     * Get department statistics
     * Requirements: 2.4
     */
    public Map<String, Object> getDepartmentStatistics(Long departmentId) {
        Department department = getDepartmentById(departmentId);
        List<Employee> employees = getEmployeesInDepartment(departmentId);
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("department", department);
        statistics.put("totalEmployees", employees.size());
        
        // Count by role
        Map<Role, Long> roleCount = new HashMap<>();
        for (Role role : Role.values()) {
            long count = employees.stream()
                .filter(emp -> emp.getRole() == role)
                .count();
            roleCount.put(role, count);
        }
        statistics.put("employeesByRole", roleCount);
        
        // Count managers in department
        long managerCount = employees.stream()
            .filter(emp -> emp.getRole() == Role.MANAGER)
            .count();
        statistics.put("managerCount", managerCount);
        
        return statistics;
    }
    
    /**
     * Check if department can be safely deleted
     * Requirements: 2.4
     */
    public boolean canDepartmentBeDeleted(Long departmentId) {
        return departmentRepository.canBeDeleted(departmentId);
    }
    
    /**
     * Validate department data
     * Requirements: 2.1, 2.2
     */
    private void validateDepartment(Department department) {
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Department name is required");
        }
        
        // Trim and validate name length
        String trimmedName = department.getName().trim();
        if (trimmedName.length() < 2) {
            throw new IllegalArgumentException("Department name must be at least 2 characters long");
        }
        if (trimmedName.length() > 100) {
            throw new IllegalArgumentException("Department name must not exceed 100 characters");
        }
        
        department.setName(trimmedName);
        
        // Validate description if provided
        if (department.getDescription() != null) {
            String trimmedDescription = department.getDescription().trim();
            if (trimmedDescription.length() > 500) {
                throw new IllegalArgumentException("Department description must not exceed 500 characters");
            }
            department.setDescription(trimmedDescription.isEmpty() ? null : trimmedDescription);
        }
    }
}