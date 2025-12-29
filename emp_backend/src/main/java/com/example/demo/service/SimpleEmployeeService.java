package com.example.demo.service;

import com.example.demo.model.Employee;
import com.example.demo.model.SimpleUser;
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

/**
 * Simple Employee Service
 * 
 * Provides employee management functionality for the simple authentication system.
 */
@Service
@Transactional
public class SimpleEmployeeService {
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private SimpleActivityLogService simpleActivityLogService;
    
    /**
     * Get all employees (Admin and HR access)
     */
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }
    
    /**
     * Get employee by ID with role-based access control
     */
    public Employee getEmployeeById(Long id, SimpleUser currentUser) {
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
     */
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }
    
    /**
     * Create new employee (Admin and HR only)
     */
    public Employee createEmployee(Employee employee, SimpleUser currentUser) {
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
        simpleActivityLogService.logActivity(currentUser, "EMPLOYEE_CREATED", 
            "Created employee: " + savedEmployee.getFirstName() + " " + savedEmployee.getLastName());
        
        return savedEmployee;
    }
    
    /**
     * Update employee information
     */
    public Employee updateEmployee(Long id, Employee employeeDetails, SimpleUser currentUser) {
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
                
                if (manager.getRole() != Role.MANAGER && manager.getRole() != Role.ADMIN && manager.getRole() != Role.HR) {
                    throw new IllegalArgumentException("Assigned manager must have MANAGER, ADMIN, or HR role");
                }
                existingEmployee.setManager(manager);
            }
        }
        
        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        
        // Log activity
        simpleActivityLogService.logActivity(currentUser, "EMPLOYEE_UPDATED", 
            "Updated employee: " + updatedEmployee.getFirstName() + " " + updatedEmployee.getLastName());
        
        return updatedEmployee;
    }
    
    /**
     * Update employee department assignment
     */
    public Employee updateEmployeeDepartment(Long employeeId, Long departmentId, SimpleUser currentUser) {
        Employee employee = getEmployeeById(employeeId, currentUser);
        
        // Role-based access control
        if (!canModifyEmployee(employee, currentUser)) {
            throw new SecurityException("Access denied to modify employee department");
        }
        
        // Find and validate department
        Department department = null;
        if (departmentId != null) {
            department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + departmentId));
        }
        
        // Update department
        employee.setDepartment(department);
        Employee updatedEmployee = employeeRepository.save(employee);
        
        // Log activity
        String departmentName = department != null ? department.getName() : "None";
        simpleActivityLogService.logActivity(currentUser, "EMPLOYEE_DEPARTMENT_UPDATED", 
            "Updated department for employee: " + employee.getFirstName() + " " + employee.getLastName() + 
            " to " + departmentName);
        
        return updatedEmployee;
    }
    
    /**
     * Delete employee (Admin and HR only)
     */
    public void deleteEmployee(Long id, SimpleUser currentUser) {
        if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.HR) {
            throw new SecurityException("Access denied. Only administrators and HR can delete employees.");
        }
        
        Employee employee = getEmployeeById(id);
        
        // Check if employee is a manager of other employees
        List<Employee> managedEmployees = employeeRepository.findByManagerId(id);
        if (!managedEmployees.isEmpty()) {
            throw new IllegalStateException("Cannot delete employee who is managing other employees. Please reassign managed employees first.");
        }
        
        String employeeName = employee.getFirstName() + " " + employee.getLastName();
        employeeRepository.deleteById(id);
        
        // Log activity
        simpleActivityLogService.logActivity(currentUser, "EMPLOYEE_DELETED", 
            "Deleted employee: " + employeeName);
    }
    
    /**
     * Get employees accessible to current user based on role
     */
    public List<Employee> getAccessibleEmployees(SimpleUser currentUser) {
        List<Employee> allEmployees = employeeRepository.findAll();
        
        return allEmployees.stream()
            .filter(emp -> canAccessEmployee(emp, currentUser))
            .collect(Collectors.toList());
    }
    
    /**
     * Get all managers (employees with MANAGER role or higher)
     */
    public List<Employee> getManagers(SimpleUser currentUser) {
        List<Employee> allEmployees = employeeRepository.findAll();
        
        return allEmployees.stream()
            .filter(emp -> emp.getRole() == Role.MANAGER || emp.getRole() == Role.ADMIN || emp.getRole() == Role.HR)
            .filter(emp -> canAccessEmployee(emp, currentUser))
            .collect(Collectors.toList());
    }
    
    /**
     * Search employees by name
     */
    public List<Employee> searchEmployeesByName(String query, SimpleUser currentUser) {
        List<Employee> allEmployees = employeeRepository.findAll();
        
        return allEmployees.stream()
            .filter(emp -> canAccessEmployee(emp, currentUser))
            .filter(emp -> (emp.getFirstName() + " " + emp.getLastName()).toLowerCase().contains(query.toLowerCase()))
            .collect(Collectors.toList());
    }
    
    /**
     * Check if current user can access employee information
     */
    private boolean canAccessEmployee(Employee employee, SimpleUser currentUser) {
        Role userRole = currentUser.getRole();
        
        switch (userRole) {
            case ADMIN:
            case HR:
                return true; // Full access to all employees
            case MANAGER:
                // Managers can access:
                // 1. All employees (for now - can be refined to department-based later)
                // 2. Their direct reports
                // 3. Employees in their department
                return true; // TODO: Implement department-based filtering
            case EMPLOYEE:
                // Employees can view:
                // 1. All employees (read-only access)
                // 2. Basic information only
                return true; // TODO: Implement department-based filtering for colleagues only
            default:
                return false;
        }
    }
    
    /**
     * Check if current user can modify employee information
     */
    private boolean canModifyEmployee(Employee employee, SimpleUser currentUser) {
        Role userRole = currentUser.getRole();
        
        switch (userRole) {
            case ADMIN:
            case HR:
                return true; // Full modification access
            case MANAGER:
                // Managers can modify:
                // 1. Employees in their department (if they are department manager)
                // 2. Their direct reports
                // For now, allow modification (TODO: implement proper hierarchy)
                return true;
            case EMPLOYEE:
                // Employees cannot modify other employees
                // They can only update their own profile (not implemented yet)
                return false;
            default:
                return false;
        }
    }
    
    /**
     * Validate employee data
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
            employee.setRole(Role.EMPLOYEE); // Default role
        }
    }
}