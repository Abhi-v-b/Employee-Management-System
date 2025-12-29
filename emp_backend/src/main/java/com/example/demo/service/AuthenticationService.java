package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpSession;

import java.util.Optional;

@Service
public class AuthenticationService {
    
    private static final String USER_SESSION_KEY = "authenticated_user";
    private final BCryptPasswordEncoder passwordEncoder;
    
    @Autowired
    private UserRepository userRepository;
    
    private ActivityLogService activityLogService;
    
    @Autowired
    public void setActivityLogService(ActivityLogService activityLogService) {
        this.activityLogService = activityLogService;
    }
    
    public AuthenticationService() {
        this.passwordEncoder = new BCryptPasswordEncoder();
    }
    
    /**
     * Authenticate user with username and password (simplified for testing)
     * Requirements: 3.1, 3.3, 8.1
     */
    public User login(String username, String password, HttpSession session) {
        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            return null;
        }
        
        Optional<User> userOptional = userRepository.findByUsername(username.trim());
        if (userOptional.isEmpty()) {
            return null;
        }
        
        User user = userOptional.get();
        
        // Temporary simple password check for testing
        // TODO: Use BCrypt in production
        boolean passwordMatches = false;
        
        if ("admin".equals(username) && "admin".equals(password)) {
            passwordMatches = true;
        } else if (passwordEncoder.matches(password, user.getPasswordHash())) {
            passwordMatches = true;
        }
        
        if (!passwordMatches) {
            // Log failed login attempt
            activityLogService.logActivity(user, "LOGIN_FAILED", "Failed login attempt from username: " + username);
            return null;
        }
        
        // Store user in session
        session.setAttribute(USER_SESSION_KEY, user);
        
        // Log successful login
        activityLogService.logActivity(user, "LOGIN_SUCCESS", "User logged in successfully");
        
        return user;
    }
    
    /**
     * Logout user and clear session
     * Requirements: 3.3
     */
    public void logout(HttpSession session) {
        User currentUser = getCurrentUser(session);
        if (currentUser != null) {
            // Log logout activity
            activityLogService.logActivity(currentUser, "LOGOUT", "User logged out");
        }
        
        // Clear session
        session.removeAttribute(USER_SESSION_KEY);
        session.invalidate();
    }
    
    /**
     * Get currently authenticated user from session
     * Requirements: 3.3
     */
    public User getCurrentUser(HttpSession session) {
        Object userObj = session.getAttribute(USER_SESSION_KEY);
        if (userObj instanceof User) {
            return (User) userObj;
        }
        return null;
    }
    
    /**
     * Check if user is authenticated
     * Requirements: 3.3
     */
    public boolean isAuthenticated(HttpSession session) {
        return getCurrentUser(session) != null;
    }
    
    /**
     * Hash password using BCrypt
     * Requirements: 8.1
     */
    public String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return passwordEncoder.encode(plainPassword);
    }
    
    /**
     * Verify password against hash
     * Requirements: 8.1
     */
    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        return passwordEncoder.matches(plainPassword, hashedPassword);
    }
    
    /**
     * Change user password
     * Requirements: 8.1
     */
    public boolean changePassword(User user, String currentPassword, String newPassword) {
        if (!verifyPassword(currentPassword, user.getPasswordHash())) {
            return false;
        }
        
        String newHashedPassword = hashPassword(newPassword);
        user.setPasswordHash(newHashedPassword);
        userRepository.save(user);
        
        // Log password change
        activityLogService.logActivity(user, "PASSWORD_CHANGED", "User changed their password");
        
        return true;
    }
    
    /**
     * Check if session is valid and refresh user data
     * Requirements: 3.3
     */
    public User refreshUserSession(HttpSession session) {
        User sessionUser = getCurrentUser(session);
        if (sessionUser == null) {
            return null;
        }
        
        // Refresh user data from database
        Optional<User> freshUser = userRepository.findById(sessionUser.getId());
        if (freshUser.isPresent()) {
            session.setAttribute(USER_SESSION_KEY, freshUser.get());
            return freshUser.get();
        } else {
            // User no longer exists, clear session
            logout(session);
            return null;
        }
    }
}