package com.example.demo.service;

import com.example.demo.model.Employee;
import com.example.demo.model.User;
import com.example.demo.model.Role;
import com.example.demo.model.Department;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmployeeService {
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private ActivityLogService activityLogService;
    
    /**
     * Get all employees (Admin and HR access)
     * Requirements: 1.1, 1.2
     */
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }
    
    /**
     * Get employee by ID with role-based access control
     * Requirements: 1.1, 6.1, 7.1
     */
    public Employee getEmployeeById(Long id, User currentUser) {
        Optional<Employee> employee = employeeRepository.findById(id);
        if (employee.isEmpty()) {
            throw new ResourceNotFoundException("Employee not found with id: " + id);
        }
        
        Employee emp = employee.get();
        
        // Role-based access control
        if (!canAccessEmployee(emp, currentUser)) {
            throw new SecurityException("Access denied to employee information");
        }
        
        return emp;
    }
    
    /**
     * Get employee by ID (internal use, no access control)
     * Requirements: 1.1
     */
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }
    
    /**
     * Create new employee (Admin and HR only)
     * Requirements: 1.1, 1.2
     */
    public Employee createEmployee(Employee employee, User currentUser) {
        // Validate required fields
        validateEmployee(employee);
        
        // Check if email already exists
        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new IllegalArgumentException("Employee with email " + employee.getEmail() + " already exists");
        }
        
        // Validate department exists
        if (employee.getDepartment() != null && employee.getDepartment().getId() != null) {
            Department department = departmentRepository.findById(employee.getDepartment().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            employee.setDepartment(department);
        }
        
        // Validate manager exists and is actually a manager
        if (employee.getManager() != null && employee.getManager().getId() != null) {
            Employee manager = employeeRepository.findById(employee.getManager().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));
            
            if (manager.getRole() != Role.MANAGER && manager.getRole() != Role.ADMIN && manager.getRole() != Role.HR) {
                throw new IllegalArgumentException("Assigned manager must have MANAGER, ADMIN, or HR role");
            }
            employee.setManager(manager);
        }
        
        Employee savedEmployee = employeeRepository.save(employee);
        
        // Log activity
        activityLogService.logActivity(currentUser, "EMPLOYEE_CREATED", 
            "Created employee: " + savedEmployee.getFirstName() + " " + savedEmployee.getLastName());
        
        return savedEmployee;
    }
    
    /**
     * Update employee information
     * Requirements: 1.1, 1.2, 6.1, 7.1
     */
    public Employee updateEmployee(Long id, Employee employeeDetails, User currentUser) {
        Employee existingEmployee = getEmployeeById(id);
        
        // Role-based access control for updates
        if (!canModifyEmployee(existingEmployee, currentUser)) {
            throw new SecurityException("Access denied to modify employee information");
        }
        
        // Validate updated data
        validateEmployee(employeeDetails);
        
        // Check email uniqueness (excluding current employee)
        if (!existingEmployee.getEmail().equals(employeeDetails.getEmail()) && 
            employeeRepository.existsByEmail(employeeDetails.getEmail())) {
            throw new IllegalArgumentException("Employee with email " + employeeDetails.getEmail() + " already exists");
        }
        
        // Update fields
        existingEmployee.setFirstName(employeeDetails.getFirstName());
        existingEmployee.setLastName(employeeDetails.getLastName());
        existingEmployee.setEmail(employeeDetails.getEmail());
        existingEmployee.setPhone(employeeDetails.getPhone());
        existingEmployee.setJoinDate(employeeDetails.getJoinDate());
        
        // Update department if provided
        if (employeeDetails.getDepartment() != null && employeeDetails.getDepartment().getId() != null) {
            Department department = departmentRepository.findById(employeeDetails.getDepartment().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            existingEmployee.setDepartment(department);
        }
        
        // Update role (Admin and HR only)
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            existingEmployee.setRole(employeeDetails.getRole());
        }
        
        // Update manager (Admin and HR only)
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            if (employeeDetails.getManager() != null && employeeDetails.getManager().getId() != null) {
                Employee manager = employeeRepository.findById(employeeDetails.getManager().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));
                existingEmployee.setManager(manager);
            } else {
                existingEmployee.setManager(null);
            }
        }
        
        Employee savedEmployee = employeeRepository.save(existingEmployee);
        
        // Log activity
        activityLogService.logActivity(currentUser, "EMPLOYEE_UPDATED", 
            "Updated employee: " + savedEmployee.getFirstName() + " " + savedEmployee.getLastName());
        
        return savedEmployee;
    }
    
    /**
     * Delete employee (Admin only)
     * Requirements: 1.1
     */
    public void deleteEmployee(Long id, User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can delete employees");
        }
        
        Employee employee = getEmployeeById(id);
        
        // Check if employee is a manager of others
        List<Employee> managedEmployees = employeeRepository.findByManagerId(id);
        if (!managedEmployees.isEmpty()) {
            throw new IllegalStateException("Cannot delete employee who is managing other employees. " +
                "Please reassign their team members first.");
        }
        
        employeeRepository.delete(employee);
        
        // Log activity
        activityLogService.logActivity(currentUser, "EMPLOYEE_DELETED", 
            "Deleted employee: " + employee.getFirstName() + " " + employee.getLastName());
    }
    
    /**
     * Get team members for a manager
     * Requirements: 6.1
     */
    public List<Employee> getTeamMembers(Long managerId, User currentUser) {
        Employee manager = getEmployeeById(managerId);
        
        // Verify access rights
        if (currentUser.getRole() == Role.MANAGER && 
            !currentUser.getEmployee().getId().equals(managerId)) {
            throw new SecurityException("Managers can only view their own team members");
        }
        
        return employeeRepository.findByManagerId(managerId);
    }
    
    /**
     * Get employees by department
     * Requirements: 1.1, 7.1
     */
    public List<Employee> getEmployeesByDepartment(Long departmentId, User currentUser) {
        List<Employee> employees = employeeRepository.findByDepartmentId(departmentId);
        
        // Filter based on role-based access
        return employees.stream()
            .filter(emp -> canAccessEmployee(emp, currentUser))
            .collect(Collectors.toList());
    }
    
    /**
     * Search employees by name
     * Requirements: 1.1
     */
    public List<Employee> searchEmployeesByName(String searchTerm, User currentUser) {
        List<Employee> employees = employeeRepository.findByNameContainingIgnoreCase(searchTerm);
        
        // Filter based on role-based access
        return employees.stream()
            .filter(emp -> canAccessEmployee(emp, currentUser))
            .collect(Collectors.toList());
    }
    
    /**
     * Get employees accessible to current user based on role
     * Requirements: 6.1, 7.1
     */
    public List<Employee> getAccessibleEmployees(User currentUser) {
        List<Employee> allEmployees = employeeRepository.findAll();
        
        return allEmployees.stream()
            .filter(emp -> canAccessEmployee(emp, currentUser))
            .collect(Collectors.toList());
    }
    
    /**
     * Get all managers (employees with MANAGER role or higher)
     * Requirements: 4.1, 5.1
     */
    public List<Employee> getManagers(User currentUser) {
        List<Employee> allEmployees = employeeRepository.findAll();
        
        return allEmployees.stream()
            .filter(emp -> emp.getRole() == Role.MANAGER || emp.getRole() == Role.ADMIN || emp.getRole() == Role.HR)
            .filter(emp -> canAccessEmployee(emp, currentUser))
            .collect(Collectors.toList());
    }
    
    /**
     * Check if current user can access employee information
     * Requirements: 6.1, 7.1
     */
    private boolean canAccessEmployee(Employee employee, User currentUser) {
        Role userRole = currentUser.getRole();
        
        switch (userRole) {
            case ADMIN:
            case HR:
                return true; // Full access
            case MANAGER:
                // Can access own info, team members, and department colleagues
                if (currentUser.getEmployee().getId().equals(employee.getId())) {
                    return true; // Own info
                }
                if (employee.getManager() != null && 
                    employee.getManager().getId().equals(currentUser.getEmployee().getId())) {
                    return true; // Team member
                }
                if (employee.getDepartment() != null && 
                    currentUser.getEmployee().getDepartment() != null &&
                    employee.getDepartment().getId().equals(currentUser.getEmployee().getDepartment().getId())) {
                    return true; // Same department
                }
                return false;
            case EMPLOYEE:
                // Can access own info and department colleagues
                if (currentUser.getEmployee().getId().equals(employee.getId())) {
                    return true; // Own info
                }
                if (employee.getDepartment() != null && 
                    currentUser.getEmployee().getDepartment() != null &&
                    employee.getDepartment().getId().equals(currentUser.getEmployee().getDepartment().getId())) {
                    return true; // Same department
                }
                return false;
            default:
                return false;
        }
    }
    
    /**
     * Check if current user can modify employee information
     * Requirements: 6.1, 7.1
     */
    private boolean canModifyEmployee(Employee employee, User currentUser) {
        Role userRole = currentUser.getRole();
        
        switch (userRole) {
            case ADMIN:
            case HR:
                return true; // Full modification access
            case MANAGER:
                // Can modify team members' basic info
                if (employee.getManager() != null && 
                    employee.getManager().getId().equals(currentUser.getEmployee().getId())) {
                    return true;
                }
                return false;
            case EMPLOYEE:
                // Can only modify own contact information
                return currentUser.getEmployee().getId().equals(employee.getId());
            default:
                return false;
        }
    }
    
    /**
     * Validate employee data
     * Requirements: 1.2
     */
    private void validateEmployee(Employee employee) {
        if (employee.getFirstName() == null || employee.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (employee.getLastName() == null || employee.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (employee.getEmail() == null || employee.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (employee.getJoinDate() == null) {
            throw new IllegalArgumentException("Join date is required");
        }
        if (employee.getRole() == null) {
            throw new IllegalArgumentException("Role is required");
        }
        
        // Basic email format validation
        if (!employee.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }
}