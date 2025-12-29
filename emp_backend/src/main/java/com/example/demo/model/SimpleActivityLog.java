package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Simple Activity Log Model
 * 
 * Tracks user activities using SimpleUser instead of the complex User model.
 * This model is designed for the simple authentication system.
 */
@Entity
@Table(name = "simple_activity_logs")
public class SimpleActivityLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "simple_user_id")
    private SimpleUser simpleUser;
    
    @Column(name = "action", nullable = false, length = 100)
    private String action;
    
    @Column(name = "details", columnDefinition = "TEXT")
    private String details;
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    // Constructors
    public SimpleActivityLog() {}
    
    public SimpleActivityLog(SimpleUser simpleUser, String action, String details) {
        this.simpleUser = simpleUser;
        this.action = action;
        this.details = details;
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public SimpleUser getSimpleUser() {
        return simpleUser;
    }
    
    public void setSimpleUser(SimpleUser simpleUser) {
        this.simpleUser = simpleUser;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public String getDetails() {
        return details;
    }
    
    public void setDetails(String details) {
        this.details = details;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}