package com.example.demo.repository;

import com.example.demo.model.User;
import com.example.demo.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Basic CRUD operations are inherited from JpaRepository
    
    // Authentication-related query methods
    Optional<User> findByUsername(String username);
    
    boolean existsByUsername(String username);
    
    // Role-based user retrieval
    List<User> findByRole(Role role);
    
    // Find user by employee relationship
    Optional<User> findByEmployeeId(Long employeeId);
    
    boolean existsByEmployeeId(Long employeeId);
    
    // Find users with their employee information (for efficient loading)
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.employee")
    List<User> findAllWithEmployees();
    
    // Find users by role with their employee information
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.employee WHERE u.role = :role")
    List<User> findByRoleWithEmployees(@Param("role") Role role);
    
    // Count users by role
    long countByRole(Role role);
    
    // Find users without associated employee (system users)
    List<User> findByEmployeeIsNull();
    
    // Find users with associated employee
    List<User> findByEmployeeIsNotNull();
    
    // Search users by username (case-insensitive)
    @Query("SELECT u FROM User u WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :username, '%'))")
    List<User> findByUsernameContainingIgnoreCase(@Param("username") String username);
    
    // Find active users (users with associated employees)
    @Query("SELECT u FROM User u WHERE u.employee IS NOT NULL")
    List<User> findActiveUsers();
    
    // Check if username is available
    @Query("SELECT CASE WHEN COUNT(u) = 0 THEN true ELSE false END FROM User u WHERE LOWER(u.username) = LOWER(:username)")
    boolean isUsernameAvailable(@Param("username") String username);
}