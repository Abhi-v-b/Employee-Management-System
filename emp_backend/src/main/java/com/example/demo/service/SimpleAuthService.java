package com.example.demo.service;

import com.example.demo.controller.SimpleAuthController;
import com.example.demo.model.SimpleUser;
import com.example.demo.model.Employee;
import com.example.demo.model.Role;
import com.example.demo.repository.SimpleUserRepository;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

/**
 * Simple Authentication Service
 * 
 * Provides basic authentication functionality using plain text password comparison
 * and HTTP session management. Designed for development and testing purposes.
 * 
 * Requirements covered:
 * - 1.1: Simple username/password authentication
 * - 1.2: Plain text password comparison
 * - 1.3: Simple session creation
 * - 4.1: Store user info in HTTP session
 * - 4.2: Keep sessions active until logout
 * - 4.3: Check session on page load
 */
@Service
public class SimpleAuthService {
    
    private static final String SESSION_USER_KEY = "user";
    private static final String SESSION_EMPLOYEE_KEY = "employee";
    
    @Autowired
    private SimpleUserRepository simpleUserRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private SimpleActivityLogService simpleActivityLogService;
    
    /**
     * Authenticate user with plain text password comparison
     * Supports both username and employee ID-based authentication
     * 
     * @param usernameOrId the username or employee ID to authenticate
     * @param password the plain text password to check
     * @return SimpleUser if authentication succeeds, null if it fails
     */
    public SimpleUser login(String usernameOrId, String password) {
        if (usernameOrId == null || password == null) {
            return null;
        }
        
        SimpleUser user = null;
        
        // First, try to authenticate using username
        Optional<SimpleUser> userOptional = simpleUserRepository.findByUsernameAndPassword(usernameOrId.trim(), password);
        
        if (userOptional.isPresent()) {
            user = userOptional.get();
        } else {
            // If username authentication fails, try employee ID authentication
            try {
                Long employeeId = Long.parseLong(usernameOrId.trim());
                Optional<SimpleUser> userByIdOptional = simpleUserRepository.findByIdAndPassword(employeeId, password);
                if (userByIdOptional.isPresent()) {
                    user = userByIdOptional.get();
                }
            } catch (NumberFormatException e) {
                // usernameOrId is not a valid number, so it's not an employee ID
                // Authentication has already failed with username, so return null
            }
        }
        
        if (user != null) {
            // Log successful login
            simpleActivityLogService.logActivity(user, "LOGIN", 
                "User logged in successfully using " + (usernameOrId.matches("\\d+") ? "Employee ID" : "Username"));
            return user;
        }
        
        return null;
    }
    
    /**
     * Get complete user profile including employee information
     * 
     * @param user the authenticated SimpleUser
     * @return Map containing complete user profile information
     */
    public Map<String, Object> getUserProfile(SimpleUser user) {
        Map<String, Object> profile = new HashMap<>();
        
        // Basic user information
        profile.put("id", user.getId());
        profile.put("username", user.getUsername());
        profile.put("role", user.getRole().toString());
        profile.put("firstName", user.getFirstName());
        profile.put("lastName", user.getLastName());
        
        // Try to fetch corresponding employee information
        // Based on the SQL data, SimpleUser ID matches Employee ID
        Optional<Employee> employeeOptional = employeeRepository.findById(user.getId());
        
        if (employeeOptional.isPresent()) {
            Employee employee = employeeOptional.get();
            profile.put("hasEmployeeRecord", true);
            profile.put("employeeId", employee.getId());
            profile.put("email", employee.getEmail());
            profile.put("phone", employee.getPhone());
            profile.put("joinDate", employee.getJoinDate());
            profile.put("employeeRole", employee.getRole().toString());
            
            // Department information
            if (employee.getDepartment() != null) {
                profile.put("departmentId", employee.getDepartment().getId());
                profile.put("departmentName", employee.getDepartment().getName());
            }
            
            // Manager information
            if (employee.getManager() != null) {
                profile.put("managerId", employee.getManager().getId());
                profile.put("managerName", employee.getManager().getFirstName() + " " + employee.getManager().getLastName());
            }
        } else {
            profile.put("hasEmployeeRecord", false);
        }
        
        return profile;
    }
    
    /**
     * Clear user session and log out
     * 
     * @param session the HTTP session to clear
     */
    public void logout(HttpSession session) {
        if (session != null) {
            SimpleUser currentUser = getCurrentUser(session);
            if (currentUser != null) {
                // Log logout before clearing session
                simpleActivityLogService.logActivity(currentUser, "LOGOUT", "User logged out");
            }
            session.invalidate();
        }
    }
    
    /**
     * Get the currently logged-in user from session
     * 
     * @param session the HTTP session to check
     * @return SimpleUser if logged in, null if not authenticated
     */
    public SimpleUser getCurrentUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        
        return (SimpleUser) session.getAttribute(SESSION_USER_KEY);
    }
    
    /**
     * Get the employee record for the current user from session
     * 
     * @param session the HTTP session to check
     * @return Employee if found, null otherwise
     */
    public Employee getCurrentEmployee(HttpSession session) {
        if (session == null) {
            return null;
        }
        
        Employee employee = (Employee) session.getAttribute(SESSION_EMPLOYEE_KEY);
        if (employee != null) {
            return employee;
        }
        
        // If not in session, try to fetch from database
        SimpleUser user = getCurrentUser(session);
        if (user != null) {
            Optional<Employee> employeeOptional = employeeRepository.findById(user.getId());
            if (employeeOptional.isPresent()) {
                employee = employeeOptional.get();
                session.setAttribute(SESSION_EMPLOYEE_KEY, employee);
                return employee;
            }
        }
        
        return null;
    }
    
    /**
     * Check if user is currently authenticated
     * 
     * @param session the HTTP session to check
     * @return true if user is authenticated, false otherwise
     */
    public boolean isAuthenticated(HttpSession session) {
        return getCurrentUser(session) != null;
    }
    
    /**
     * Register a new user with employee record
     * 
     * @param request the registration request containing user and employee information
     * @return SimpleUser if registration succeeds, null if it fails
     */
    public SimpleUser registerUser(SimpleAuthController.UserRegistrationRequest request) {
        try {
            // Check if username already exists
            Optional<SimpleUser> existingUser = simpleUserRepository.findByUsername(request.getUsername());
            if (existingUser.isPresent()) {
                return null; // Username already exists
            }
            
            // Create SimpleUser record
            SimpleUser newUser = new SimpleUser();
            newUser.setUsername(request.getUsername().trim());
            newUser.setPassword(request.getPassword()); // Plain text for development
            newUser.setRole(request.getRole());
            newUser.setFirstName(request.getFirstName().trim());
            newUser.setLastName(request.getLastName().trim());
            
            // Save SimpleUser first to get the ID
            SimpleUser savedUser = simpleUserRepository.save(newUser);
            
            // Create Employee record if additional information is provided
            if (request.getEmail() != null || request.getPhone() != null || request.getDepartmentId() != null) {
                Employee newEmployee = new Employee();
                newEmployee.setId(savedUser.getId()); // Use same ID as SimpleUser
                newEmployee.setFirstName(savedUser.getFirstName());
                newEmployee.setLastName(savedUser.getLastName());
                newEmployee.setEmail(request.getEmail());
                newEmployee.setPhone(request.getPhone());
                newEmployee.setJoinDate(java.time.LocalDate.now());
                
                // Set employee role based on SimpleUser role
                switch (savedUser.getRole()) {
                    case ADMIN:
                        newEmployee.setRole(Role.ADMIN);
                        break;
                    case HR:
                        newEmployee.setRole(Role.HR);
                        break;
                    case MANAGER:
                        newEmployee.setRole(Role.MANAGER);
                        break;
                    default:
                        newEmployee.setRole(Role.EMPLOYEE);
                        break;
                }
                
                // Set department if provided
                if (request.getDepartmentId() != null) {
                    com.example.demo.model.Department department = new com.example.demo.model.Department();
                    department.setId(request.getDepartmentId());
                    newEmployee.setDepartment(department);
                }
                
                // Set manager if provided
                if (request.getManagerId() != null) {
                    Optional<Employee> managerOptional = employeeRepository.findById(request.getManagerId());
                    if (managerOptional.isPresent()) {
                        newEmployee.setManager(managerOptional.get());
                    }
                }
                
                // Save Employee record
                employeeRepository.save(newEmployee);
            }
            
            // Log successful registration
            simpleActivityLogService.logActivity(savedUser, "REGISTER", "New user registered successfully");
            
            return savedUser;
            
        } catch (Exception e) {
            // Log error and return null
            System.err.println("Registration failed: " + e.getMessage());
            return null;
        }
    }
    public void storeUserInSession(HttpSession session, SimpleUser user) {
        if (session != null && user != null) {
            session.setAttribute(SESSION_USER_KEY, user);
            
            // Also store employee information if available
            Optional<Employee> employeeOptional = employeeRepository.findById(user.getId());
            if (employeeOptional.isPresent()) {
                session.setAttribute(SESSION_EMPLOYEE_KEY, employeeOptional.get());
            }
        }
    }
}