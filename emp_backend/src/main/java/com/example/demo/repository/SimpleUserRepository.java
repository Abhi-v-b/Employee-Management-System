package com.example.demo.repository;

import com.example.demo.model.SimpleUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SimpleUserRepository extends JpaRepository<SimpleUser, Long> {
    
    /**
     * Find user by username
     * Used for checking if username exists and retrieving user details
     * 
     * @param username the username to search for
     * @return Optional containing the user if found, empty otherwise
     */
    Optional<SimpleUser> findByUsername(String username);
    
    /**
     * Find user by username and password (plain text comparison)
     * Used for simple authentication without password hashing
     * 
     * @param username the username to authenticate
     * @param password the plain text password to match
     * @return Optional containing the user if credentials match, empty otherwise
     */
    Optional<SimpleUser> findByUsernameAndPassword(String username, String password);
    
    /**
     * Find user by ID and password (for employee ID-based login)
     * Used for authentication using employee ID instead of username
     * 
     * @param id the employee/user ID to authenticate
     * @param password the plain text password to match
     * @return Optional containing the user if credentials match, empty otherwise
     */
    Optional<SimpleUser> findByIdAndPassword(Long id, String password);
}