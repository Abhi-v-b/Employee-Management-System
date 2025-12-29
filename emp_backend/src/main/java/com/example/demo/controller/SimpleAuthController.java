package com.example.demo.controller;

import com.example.demo.model.SimpleUser;
import com.example.demo.model.Role;
import com.example.demo.service.SimpleAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

/**
 * Simple Authentication Controller
 * 
 * Provides basic authentication endpoints using plain text password comparison
 * and HTTP session management. Designed for development and testing purposes.
 * 
 * Requirements covered:
 * - 1.1: Simple username/password authentication
 * - 1.4: Clear error messages for failed login
 * - 1.5: Redirect users to appropriate dashboard based on role
 * - 4.4: Redirect to login page if not authenticated
 * - 4.5: Clear session data on logout
 */
@RestController
@RequestMapping("/api/simple-auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:4200", "http://localhost:8080", "http://localhost:8081", "http://localhost:5000"})
public class SimpleAuthController {
    
    @Autowired
    private SimpleAuthService simpleAuthService;
    
    /**
     * Simple login endpoint
     * POST /api/simple-auth/login
     * 
     * @param request Login request containing username/employee ID and password
     * @param session HTTP session for storing user information
     * @return JSON response with success status and user role for redirect
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request, HttpSession session) {
        try {
            // Validate input
            if (request.getUsername() == null || request.getUsername().trim().isEmpty() ||
                request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Username/Employee ID and password are required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            // Attempt authentication (supports both username and employee ID)
            SimpleUser user = simpleAuthService.login(request.getUsername().trim(), request.getPassword());
            
            if (user != null) {
                // Store user in session
                simpleAuthService.storeUserInSession(session, user);
                
                // Get complete user profile
                Map<String, Object> userProfile = simpleAuthService.getUserProfile(user);
                
                // Return success response with complete profile information
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Login successful");
                response.putAll(userProfile); // Include all profile information
                
                return ResponseEntity.ok(response);
            } else {
                // Authentication failed
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Invalid username/employee ID or password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
            
        } catch (Exception e) {
            // Handle unexpected errors
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Login failed. Please try again.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Simple logout endpoint
     * POST /api/simple-auth/logout
     * 
     * @param session HTTP session to clear
     * @return JSON response confirming logout
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        try {
            // Clear the session
            simpleAuthService.logout(session);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Logout successful");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            // Even if logout fails, return success to ensure frontend redirects
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Logout completed");
            
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * User registration endpoint
     * POST /api/simple-auth/register
     * 
     * @param request Registration request containing user and employee information
     * @param session HTTP session for storing user information
     * @return JSON response with success status and user profile
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody UserRegistrationRequest request, HttpSession session) {
        try {
            // Validate input
            if (request.getUsername() == null || request.getUsername().trim().isEmpty() ||
                request.getPassword() == null || request.getPassword().trim().isEmpty() ||
                request.getFirstName() == null || request.getFirstName().trim().isEmpty() ||
                request.getLastName() == null || request.getLastName().trim().isEmpty()) {
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Username, password, first name, and last name are required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            // Create new user with employee record
            SimpleUser newUser = simpleAuthService.registerUser(request);
            
            if (newUser != null) {
                // Store user in session (auto-login after registration)
                simpleAuthService.storeUserInSession(session, newUser);
                
                // Get complete user profile
                Map<String, Object> userProfile = simpleAuthService.getUserProfile(newUser);
                
                // Return success response with complete profile information
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "User registered successfully");
                response.putAll(userProfile); // Include all profile information
                
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            } else {
                // Registration failed
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Registration failed. Username may already exist.");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
            }
            
        } catch (Exception e) {
            // Handle unexpected errors
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Registration failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus(HttpSession session) {
        try {
            SimpleUser user = simpleAuthService.getCurrentUser(session);
            
            Map<String, Object> response = new HashMap<>();
            
            if (user != null) {
                // User is authenticated - get complete profile
                Map<String, Object> userProfile = simpleAuthService.getUserProfile(user);
                response.put("authenticated", true);
                response.putAll(userProfile); // Include all profile information
            } else {
                // User is not authenticated
                response.put("authenticated", false);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            // On error, assume not authenticated
            Map<String, Object> response = new HashMap<>();
            response.put("authenticated", false);
            response.put("message", "Unable to verify authentication status");
            
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * Login request DTO
     * Simple data transfer object for login requests
     */
    public static class LoginRequest {
        private String username;
        private String password;
        
        public LoginRequest() {}
        
        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
    }
    
    /**
     * User registration request DTO
     * Data transfer object for user registration requests
     */
    public static class UserRegistrationRequest {
        private String username;
        private String password;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private Long departmentId;
        private Long managerId;
        private Role role = Role.EMPLOYEE; // Default role
        
        public UserRegistrationRequest() {}
        
        // Getters and Setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        
        public Long getDepartmentId() { return departmentId; }
        public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
        
        public Long getManagerId() { return managerId; }
        public void setManagerId(Long managerId) { this.managerId = managerId; }
        
        public Role getRole() { return role; }
        public void setRole(Role role) { this.role = role; }
    }
}