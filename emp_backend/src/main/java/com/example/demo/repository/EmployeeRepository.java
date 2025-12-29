package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Employee;
import com.example.demo.model.Department;
import com.example.demo.model.Role;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    // Basic CRUD operations are inherited from JpaRepository
    
    // Find employees by department
    List<Employee> findByDepartment(Department department);
    
    // Use the correct property path for department relationship
    @Query("SELECT e FROM Employee e WHERE e.department.id = :departmentId")
    List<Employee> findByDepartmentId(@Param("departmentId") Long departmentId);
    
    // Find employees by manager
    List<Employee> findByManager(Employee manager);
    
    // Use the correct property path for manager relationship
    @Query("SELECT e FROM Employee e WHERE e.manager.id = :managerId")
    List<Employee> findByManagerId(@Param("managerId") Long managerId);
    
    // Find employees by role
    List<Employee> findByRole(Role role);
    
    // Find employee by email (for uniqueness validation)
    Optional<Employee> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    // Find employees by department and role (useful for filtering)
    List<Employee> findByDepartmentAndRole(Department department, Role role);
    
    // Find all employees with their departments (for efficient loading)
    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.department")
    List<Employee> findAllWithDepartments();
    
    // Find team members for a manager (employees who report to this manager)
    @Query("SELECT e FROM Employee e WHERE e.manager.id = :managerId")
    List<Employee> findTeamMembersByManagerId(@Param("managerId") Long managerId);
    
    // Count employees by department
    long countByDepartment(Department department);
    
    // Find employees without a manager (top-level employees)
    List<Employee> findByManagerIsNull();
    
    // Search employees by name (case-insensitive)
    @Query("SELECT e FROM Employee e WHERE LOWER(CONCAT(e.firstName, ' ', e.lastName)) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Employee> findByNameContainingIgnoreCase(@Param("name") String name);
}
