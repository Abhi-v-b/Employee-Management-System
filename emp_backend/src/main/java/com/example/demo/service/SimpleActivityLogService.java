package com.example.demo.service;

import com.example.demo.model.SimpleActivityLog;
import com.example.demo.model.SimpleUser;
import com.example.demo.model.Role;
import com.example.demo.repository.SimpleActivityLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for Simple Activity Log operations
 * 
 * Provides activity logging functionality for the simple authentication system.
 */
@Service
@Transactional
public class SimpleActivityLogService {
    
    @Autowired
    private SimpleActivityLogRepository simpleActivityLogRepository;
    
    /**
     * Log an activity for a user
     */
    public SimpleActivityLog logActivity(SimpleUser user, String action, String details) {
        SimpleActivityLog log = new SimpleActivityLog(user, action, details);
        return simpleActivityLogRepository.save(log);
    }
    
    /**
     * Get all activity logs with pagination (Admin only)
     */
    public Page<SimpleActivityLog> getAllActivityLogs(SimpleUser currentUser, int page, int size) {
        validateAdminAccess(currentUser);
        Pageable pageable = PageRequest.of(page, size);
        return simpleActivityLogRepository.findAllByOrderByTimestampDesc(pageable);
    }
    
    /**
     * Get all activity logs without pagination (Admin only)
     */
    public List<SimpleActivityLog> getAllActivityLogs(SimpleUser currentUser) {
        validateAdminAccess(currentUser);
        return simpleActivityLogRepository.findAllByOrderByTimestampDesc();
    }
    
    /**
     * Get activity logs for a specific user (Admin only)
     */
    public Page<SimpleActivityLog> getUserActivityLogs(SimpleUser targetUser, SimpleUser currentUser, int page, int size) {
        validateAdminAccess(currentUser);
        Pageable pageable = PageRequest.of(page, size);
        return simpleActivityLogRepository.findBySimpleUserOrderByTimestampDesc(targetUser, pageable);
    }
    
    /**
     * Get activity logs by action (Admin only)
     */
    public Page<SimpleActivityLog> getActivityLogsByAction(String action, SimpleUser currentUser, int page, int size) {
        validateAdminAccess(currentUser);
        Pageable pageable = PageRequest.of(page, size);
        return simpleActivityLogRepository.findByActionOrderByTimestampDesc(action, pageable);
    }
    
    /**
     * Get activity logs within date range (Admin only)
     */
    public List<SimpleActivityLog> getActivityLogsByDateRange(LocalDateTime start, LocalDateTime end, SimpleUser currentUser) {
        validateAdminAccess(currentUser);
        
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        
        return simpleActivityLogRepository.findByTimestampBetweenOrderByTimestampDesc(start, end);
    }
    
    /**
     * Get recent activity logs (Admin only)
     */
    public List<SimpleActivityLog> getRecentActivityLogs(int limit, SimpleUser currentUser) {
        validateAdminAccess(currentUser);
        
        if (limit <= 0 || limit > 100) {
            throw new IllegalArgumentException("Limit must be between 1 and 100");
        }
        
        Pageable pageable = PageRequest.of(0, limit);
        return simpleActivityLogRepository.findRecentActivities(pageable);
    }
    
    /**
     * Search activity logs by details (Admin only)
     */
    public List<SimpleActivityLog> searchActivityLogsByDetails(String query, SimpleUser currentUser) {
        validateAdminAccess(currentUser);
        return simpleActivityLogRepository.searchByDetails(query);
    }
    
    /**
     * Get today's activity logs (Admin only)
     */
    public List<SimpleActivityLog> getTodaysActivityLogs(SimpleUser currentUser) {
        validateAdminAccess(currentUser);
        return simpleActivityLogRepository.findTodaysActivities();
    }
    
    /**
     * Get activity statistics (Admin only)
     */
    public Map<String, Object> getActivityStatistics(SimpleUser currentUser) {
        validateAdminAccess(currentUser);
        
        Map<String, Object> stats = new HashMap<>();
        
        // Total activities
        long totalActivities = simpleActivityLogRepository.count();
        stats.put("totalActivities", totalActivities);
        
        // Today's activities
        List<SimpleActivityLog> todaysActivities = simpleActivityLogRepository.findTodaysActivities();
        stats.put("todaysActivities", todaysActivities.size());
        
        // Recent activities (last 10)
        List<SimpleActivityLog> recentActivities = getRecentActivityLogs(10, currentUser);
        stats.put("recentActivities", recentActivities);
        
        return stats;
    }
    
    /**
     * Get current user's activity logs
     */
    public Page<SimpleActivityLog> getMyActivityLogs(SimpleUser currentUser, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return simpleActivityLogRepository.findBySimpleUserOrderByTimestampDesc(currentUser, pageable);
    }
    
    /**
     * Count activities by user (Admin only)
     */
    public long countActivitiesByUser(SimpleUser targetUser, SimpleUser currentUser) {
        validateAdminAccess(currentUser);
        return simpleActivityLogRepository.countBySimpleUser(targetUser);
    }
    
    /**
     * Count activities by action (Admin only)
     */
    public long countActivitiesByAction(String action, SimpleUser currentUser) {
        validateAdminAccess(currentUser);
        return simpleActivityLogRepository.countByAction(action);
    }
    
    /**
     * Get user activity logs within date range
     */
    public List<SimpleActivityLog> getUserActivityLogsByDateRange(SimpleUser targetUser, LocalDateTime start, LocalDateTime end, SimpleUser currentUser) {
        // Allow users to see their own logs, admins can see any user's logs
        if (!currentUser.equals(targetUser) && currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Access denied. You can only view your own activity logs.");
        }
        
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        
        return simpleActivityLogRepository.findBySimpleUserAndTimestampBetweenOrderByTimestampDesc(targetUser, start, end);
    }
    
    /**
     * Clean up old activity logs (Admin only)
     */
    public void cleanupOldActivityLogs(int daysToKeep, SimpleUser currentUser) {
        validateAdminAccess(currentUser);
        
        if (daysToKeep < 1) {
            throw new IllegalArgumentException("Days to keep must be at least 1");
        }
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        simpleActivityLogRepository.deleteByTimestampBefore(cutoffDate);
    }
    
    /**
     * Validate admin access
     */
    private void validateAdminAccess(SimpleUser currentUser) {
        if (currentUser == null || currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Access denied. Administrator privileges required.");
        }
    }
}