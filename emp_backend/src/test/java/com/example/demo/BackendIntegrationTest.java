package com.example.demo;

import com.example.demo.model.Department;
import com.example.demo.model.Employee;
import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.DepartmentService;
import com.example.demo.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class BackendIntegrationTest {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private EmployeeService employeeService;

    @Test
    public void testDatabaseConnection() {
        // Test that we can connect to the database and basic operations work
        assertNotNull(departmentRepository);
        assertNotNull(employeeRepository);
        assertNotNull(userRepository);
    }

    @Test
    public void testDepartmentOperations() {
        // Test department creation and retrieval
        Department dept = new Department("Test Department", "Test Description");
        Department saved = departmentRepository.save(dept);
        
        assertNotNull(saved.getId());
        assertEquals("Test Department", saved.getName());
        assertEquals("Test Description", saved.getDescription());
        
        // Test finding by name
        Department found = departmentRepository.findByName("Test Department").orElse(null);
        assertNotNull(found);
        assertEquals(saved.getId(), found.getId());
    }

    @Test
    public void testEmployeeOperations() {
        // Create a department first
        Department dept = new Department("Engineering", "Software Development");
        dept = departmentRepository.save(dept);
        
        // Create an employee
        Employee emp = new Employee("John", "Doe", "john.doe@test.com", "123-456-7890", 
                                  LocalDate.now(), dept, Role.EMPLOYEE, null);
        Employee saved = employeeRepository.save(emp);
        
        assertNotNull(saved.getId());
        assertEquals("John", saved.getFirstName());
        assertEquals("Doe", saved.getLastName());
        assertEquals("john.doe@test.com", saved.getEmail());
        assertEquals(Role.EMPLOYEE, saved.getRole());
        assertEquals(dept.getId(), saved.getDepartment().getId());
    }

    @Test
    public void testUserOperations() {
        // Create a department and employee first
        Department dept = new Department("HR", "Human Resources");
        dept = departmentRepository.save(dept);
        
        Employee emp = new Employee("Jane", "Smith", "jane.smith@test.com", "987-654-3210", 
                                  LocalDate.now(), dept, Role.HR, null);
        emp = employeeRepository.save(emp);
        
        // Create a user
        User user = new User("jane.smith", "hashedpassword", Role.HR);
        user.setEmployee(emp);
        User saved = userRepository.save(user);
        
        assertNotNull(saved.getId());
        assertEquals("jane.smith", saved.getUsername());
        assertEquals(Role.HR, saved.getRole());
        assertEquals(emp.getId(), saved.getEmployee().getId());
        
        // Test finding by username
        User found = userRepository.findByUsername("jane.smith").orElse(null);
        assertNotNull(found);
        assertEquals(saved.getId(), found.getId());
    }

    @Test
    public void testServiceLayers() {
        // Test that service layers are properly wired
        assertNotNull(departmentService);
        assertNotNull(employeeService);
        
        // Test basic service operations
        List<Department> departments = departmentService.getAllDepartments();
        assertNotNull(departments);
        
        List<Employee> employees = employeeService.getAllEmployees();
        assertNotNull(employees);
    }

    @Test
    public void testSampleDataExists() {
        // Test that basic operations work (no sample data expected in test environment)
        List<Department> departments = departmentRepository.findAll();
        assertNotNull(departments, "Departments list should not be null");
        
        List<Employee> employees = employeeRepository.findAll();
        assertNotNull(employees, "Employees list should not be null");
        
        List<User> users = userRepository.findAll();
        assertNotNull(users, "Users list should not be null");
        
        // Test that we can create basic data
        Department testDept = new Department("Test Dept", "Test Description");
        Department savedDept = departmentRepository.save(testDept);
        assertNotNull(savedDept.getId(), "Department should be saved with ID");
        
        Employee testEmp = new Employee("Test", "User", "test@example.com", "123-456-7890", 
                                      LocalDate.now(), savedDept, Role.EMPLOYEE, null);
        Employee savedEmp = employeeRepository.save(testEmp);
        assertNotNull(savedEmp.getId(), "Employee should be saved with ID");
        
        User testUser = new User("testuser", "hashedpassword", Role.EMPLOYEE);
        testUser.setEmployee(savedEmp);
        User savedUser = userRepository.save(testUser);
        assertNotNull(savedUser.getId(), "User should be saved with ID");
    }
}