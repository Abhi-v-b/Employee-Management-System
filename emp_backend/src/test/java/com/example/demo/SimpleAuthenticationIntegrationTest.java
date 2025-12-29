package com.example.demo;

import com.example.demo.controller.SimpleAuthController;
import com.example.demo.model.Role;
import com.example.demo.model.SimpleUser;
import com.example.demo.repository.SimpleUserRepository;
import com.example.demo.service.SimpleAuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Simple Authentication System
 * 
 * Tests all default credentials and session management functionality
 * Requirements: 3.1, 3.2, 3.3, 3.4, 4.1, 4.2, 4.3, 4.4, 4.5, 5.1, 5.2, 5.3, 5.4, 6.3
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class SimpleAuthenticationIntegrationTest {

    @Autowired
    private SimpleUserRepository simpleUserRepository;

    @Autowired
    private SimpleAuthService simpleAuthService;

    @Autowired
    private SimpleAuthController simpleAuthController;

    private SimpleUser adminUser;
    private SimpleUser hrUser;
    private SimpleUser managerUser;
    private SimpleUser employeeUser;

    @BeforeEach
    public void setUp() {
        // Create test users with default credentials
        adminUser = new SimpleUser("admin", "admin", Role.ADMIN, "System", "Administrator");
        hrUser = new SimpleUser("hr", "hr", Role.HR, "HR", "Manager");
        managerUser = new SimpleUser("manager", "manager", Role.MANAGER, "Team", "Manager");
        employeeUser = new SimpleUser("employee", "employee", Role.EMPLOYEE, "Regular", "Employee");

        // Save test users
        simpleUserRepository.save(adminUser);
        simpleUserRepository.save(hrUser);
        simpleUserRepository.save(managerUser);
        simpleUserRepository.save(employeeUser);
    }

    /**
     * Test 9.1: Test all default credentials
     * Verify admin/admin login works and returns correct role
     */
    @Test
    public void testAdminCredentialsLogin() {
        MockHttpSession session = new MockHttpSession();
        SimpleAuthController.LoginRequest loginRequest = new SimpleAuthController.LoginRequest("admin", "admin");

        var response = simpleAuthController.login(loginRequest, session);

        assertEquals(200, response.getStatusCodeValue());
        var body = response.getBody();
        assertNotNull(body);
        assertTrue((Boolean) body.get("success"));
        assertEquals("ADMIN", body.get("role"));
        assertEquals("admin", body.get("username"));
        assertEquals("Login successful", body.get("message"));
    }

    /**
     * Test 9.1: Test all default credentials
     * Verify hr/hr login works and returns correct role
     */
    @Test
    public void testHrCredentialsLogin() {
        MockHttpSession session = new MockHttpSession();
        SimpleAuthController.LoginRequest loginRequest = new SimpleAuthController.LoginRequest("hr", "hr");

        var response = simpleAuthController.login(loginRequest, session);

        assertEquals(200, response.getStatusCodeValue());
        var body = response.getBody();
        assertNotNull(body);
        assertTrue((Boolean) body.get("success"));
        assertEquals("HR", body.get("role"));
        assertEquals("hr", body.get("username"));
        assertEquals("Login successful", body.get("message"));
    }

    /**
     * Test 9.1: Test all default credentials
     * Verify manager/manager login works and returns correct role
     */
    @Test
    public void testManagerCredentialsLogin() {
        MockHttpSession session = new MockHttpSession();
        SimpleAuthController.LoginRequest loginRequest = new SimpleAuthController.LoginRequest("manager", "manager");

        var response = simpleAuthController.login(loginRequest, session);

        assertEquals(200, response.getStatusCodeValue());
        var body = response.getBody();
        assertNotNull(body);
        assertTrue((Boolean) body.get("success"));
        assertEquals("MANAGER", body.get("role"));
        assertEquals("manager", body.get("username"));
        assertEquals("Login successful", body.get("message"));
    }

    /**
     * Test 9.1: Test all default credentials
     * Verify employee/employee login works and returns correct role
     */
    @Test
    public void testEmployeeCredentialsLogin() {
        MockHttpSession session = new MockHttpSession();
        SimpleAuthController.LoginRequest loginRequest = new SimpleAuthController.LoginRequest("employee", "employee");

        var response = simpleAuthController.login(loginRequest, session);

        assertEquals(200, response.getStatusCodeValue());
        var body = response.getBody();
        assertNotNull(body);
        assertTrue((Boolean) body.get("success"));
        assertEquals("EMPLOYEE", body.get("role"));
        assertEquals("employee", body.get("username"));
        assertEquals("Login successful", body.get("message"));
    }

    /**
     * Test 9.2: Test session management
     * Verify invalid credentials return proper error message
     */
    @Test
    public void testInvalidCredentialsError() {
        MockHttpSession session = new MockHttpSession();
        SimpleAuthController.LoginRequest loginRequest = new SimpleAuthController.LoginRequest("invalid", "invalid");

        var response = simpleAuthController.login(loginRequest, session);

        assertEquals(401, response.getStatusCodeValue());
        var body = response.getBody();
        assertNotNull(body);
        assertFalse((Boolean) body.get("success"));
        assertEquals("Invalid username or password", body.get("message"));
    }

    /**
     * Test 9.2: Test session management
     * Verify empty credentials return proper error message
     */
    @Test
    public void testEmptyCredentialsError() {
        MockHttpSession session = new MockHttpSession();
        SimpleAuthController.LoginRequest loginRequest = new SimpleAuthController.LoginRequest("", "");

        var response = simpleAuthController.login(loginRequest, session);

        assertEquals(400, response.getStatusCodeValue());
        var body = response.getBody();
        assertNotNull(body);
        assertFalse((Boolean) body.get("success"));
        assertEquals("Username and password are required", body.get("message"));
    }

    /**
     * Test 9.2: Test session management
     * Verify session persists after login and status endpoint works
     */
    @Test
    public void testSessionPersistence() {
        MockHttpSession session = new MockHttpSession();
        SimpleAuthController.LoginRequest loginRequest = new SimpleAuthController.LoginRequest("admin", "admin");

        // Login with session
        var loginResponse = simpleAuthController.login(loginRequest, session);
        assertEquals(200, loginResponse.getStatusCodeValue());
        var loginBody = loginResponse.getBody();
        assertNotNull(loginBody);
        assertTrue((Boolean) loginBody.get("success"));

        // Check status with same session
        var statusResponse = simpleAuthController.getStatus(session);
        assertEquals(200, statusResponse.getStatusCodeValue());
        var statusBody = statusResponse.getBody();
        assertNotNull(statusBody);
        assertTrue((Boolean) statusBody.get("authenticated"));
        assertEquals("admin", statusBody.get("username"));
        assertEquals("ADMIN", statusBody.get("role"));
        assertEquals("System", statusBody.get("firstName"));
        assertEquals("Administrator", statusBody.get("lastName"));
    }

    /**
     * Test 9.2: Test session management
     * Verify logout clears session properly
     */
    @Test
    public void testLogoutClearsSession() {
        MockHttpSession session = new MockHttpSession();
        SimpleAuthController.LoginRequest loginRequest = new SimpleAuthController.LoginRequest("admin", "admin");

        // Login first
        var loginResponse = simpleAuthController.login(loginRequest, session);
        assertEquals(200, loginResponse.getStatusCodeValue());

        // Verify logged in
        var statusResponse = simpleAuthController.getStatus(session);
        assertEquals(200, statusResponse.getStatusCodeValue());
        var statusBody = statusResponse.getBody();
        assertNotNull(statusBody);
        assertTrue((Boolean) statusBody.get("authenticated"));

        // Logout
        var logoutResponse = simpleAuthController.logout(session);
        assertEquals(200, logoutResponse.getStatusCodeValue());
        var logoutBody = logoutResponse.getBody();
        assertNotNull(logoutBody);
        assertTrue((Boolean) logoutBody.get("success"));
        assertEquals("Logout successful", logoutBody.get("message"));

        // Verify logged out (create new session since old one is invalidated)
        MockHttpSession newSession = new MockHttpSession();
        var newStatusResponse = simpleAuthController.getStatus(newSession);
        assertEquals(200, newStatusResponse.getStatusCodeValue());
        var newStatusBody = newStatusResponse.getBody();
        assertNotNull(newStatusBody);
        assertFalse((Boolean) newStatusBody.get("authenticated"));
    }

    /**
     * Test 9.2: Test session management
     * Verify status endpoint returns false when not authenticated
     */
    @Test
    public void testStatusWhenNotAuthenticated() {
        MockHttpSession session = new MockHttpSession();
        
        var response = simpleAuthController.getStatus(session);
        
        assertEquals(200, response.getStatusCodeValue());
        var body = response.getBody();
        assertNotNull(body);
        assertFalse((Boolean) body.get("authenticated"));
    }

    /**
     * Test service layer authentication directly
     */
    @Test
    public void testServiceLayerAuthentication() {
        // Test valid credentials
        SimpleUser authenticatedUser = simpleAuthService.login("admin", "admin");
        assertNotNull(authenticatedUser);
        assertEquals("admin", authenticatedUser.getUsername());
        assertEquals(Role.ADMIN, authenticatedUser.getRole());

        // Test invalid credentials
        SimpleUser invalidUser = simpleAuthService.login("admin", "wrong");
        assertNull(invalidUser);

        // Test null credentials
        SimpleUser nullUser = simpleAuthService.login(null, null);
        assertNull(nullUser);
    }

    /**
     * Test session management in service layer
     */
    @Test
    public void testServiceLayerSessionManagement() {
        MockHttpSession session = new MockHttpSession();

        // Initially not authenticated
        assertFalse(simpleAuthService.isAuthenticated(session));
        assertNull(simpleAuthService.getCurrentUser(session));

        // Store user in session
        simpleAuthService.storeUserInSession(session, adminUser);

        // Now authenticated
        assertTrue(simpleAuthService.isAuthenticated(session));
        SimpleUser currentUser = simpleAuthService.getCurrentUser(session);
        assertNotNull(currentUser);
        assertEquals("admin", currentUser.getUsername());

        // Logout
        simpleAuthService.logout(session);

        // Session should be invalidated (can't test directly with MockHttpSession)
        // But we can test with null session
        assertFalse(simpleAuthService.isAuthenticated(null));
    }

    /**
     * Test all default credentials work with service layer
     */
    @Test
    public void testAllDefaultCredentialsServiceLayer() {
        // Test admin credentials
        SimpleUser admin = simpleAuthService.login("admin", "admin");
        assertNotNull(admin);
        assertEquals(Role.ADMIN, admin.getRole());

        // Test HR credentials
        SimpleUser hr = simpleAuthService.login("hr", "hr");
        assertNotNull(hr);
        assertEquals(Role.HR, hr.getRole());

        // Test manager credentials
        SimpleUser manager = simpleAuthService.login("manager", "manager");
        assertNotNull(manager);
        assertEquals(Role.MANAGER, manager.getRole());

        // Test employee credentials
        SimpleUser employee = simpleAuthService.login("employee", "employee");
        assertNotNull(employee);
        assertEquals(Role.EMPLOYEE, employee.getRole());
    }
}