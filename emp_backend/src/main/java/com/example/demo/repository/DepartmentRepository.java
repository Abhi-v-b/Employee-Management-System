package com.example.demo.repository;

import com.example.demo.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    
    // Basic CRUD operations are inherited from JpaRepository
    
    // Find department by name
    Optional<Department> findByName(String name);
    
    // Check if department exists by name (for uniqueness validation)
    boolean existsByName(String name);
    
    // Find all departments with their employees (for efficient loading)
    @Query("SELECT d FROM Department d LEFT JOIN FETCH d.employees")
    List<Department> findAllWithEmployees();
    
    // Count employees by department
    @Query("SELECT COUNT(e) FROM Employee e WHERE e.department = :department")
    long countEmployeesByDepartment(@Param("department") Department department);
    
    // Count employees by department ID
    @Query("SELECT COUNT(e) FROM Employee e WHERE e.department.id = :departmentId")
    long countEmployeesByDepartmentId(@Param("departmentId") Long departmentId);
    
    // Find departments with employee counts (returns department info with count)
    @Query("SELECT d, COUNT(e) FROM Department d LEFT JOIN d.employees e GROUP BY d")
    List<Object[]> findDepartmentsWithEmployeeCounts();
    
    // Find departments that have employees
    @Query("SELECT DISTINCT d FROM Department d WHERE EXISTS (SELECT e FROM Employee e WHERE e.department = d)")
    List<Department> findDepartmentsWithEmployees();
    
    // Find departments that have no employees
    @Query("SELECT d FROM Department d WHERE NOT EXISTS (SELECT e FROM Employee e WHERE e.department = d)")
    List<Department> findEmptyDepartments();
    
    // Search departments by name (case-insensitive)
    @Query("SELECT d FROM Department d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Department> findByNameContainingIgnoreCase(@Param("name") String name);
    
    // Check if department can be deleted (has no employees)
    @Query("SELECT CASE WHEN COUNT(e) = 0 THEN true ELSE false END FROM Employee e WHERE e.department.id = :departmentId")
    boolean canBeDeleted(@Param("departmentId") Long departmentId);
}