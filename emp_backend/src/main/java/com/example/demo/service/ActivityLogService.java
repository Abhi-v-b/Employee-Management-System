package com.example.demo.service;

import com.example.demo.model.ActivityLog;
import com.example.demo.model.User;
import com.example.demo.model.Role;
import com.example.demo.repository.ActivityLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
@Transactional
public class ActivityLogService {
    
    @Autowired
    private ActivityLogRepository activityLogRepository;
    
    /**
     * Log basic activity
     * Requirements: 8.4
     */
    public ActivityLog logActivity(User user, String action, String details) {
        if (user == null || action == null || action.trim().isEmpty()) {
            throw new IllegalArgumentException("User and action are required for logging");
        }
        
        ActivityLog log = new ActivityLog(user, action.trim(), details);
        return activityLogRepository.save(log);
    }
    
    /**
     * Log activity with automatic timestamp
     * Requirements: 8.4
     */
    public ActivityLog logActivity(User user, String action) {
        return logActivity(user, action, null);
    }
    
    /**
     * Get all activity logs (Admin only)
     * Requirements: 8.4
     */
    public List<ActivityLog> getAllActivityLogs(User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can view all activity logs");
        }
        return activityLogRepository.findAll().stream()
            .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
            .collect(Collectors.toList());
    }
    
    /**
     * Get activity logs with pagination (Admin only)
     * Requirements: 8.4
     */
    public Page<ActivityLog> getAllActivityLogs(User currentUser, int page, int size) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can view all activity logs");
        }
        
        Pageable pageable = PageRequest.of(page, size);
        return activityLogRepository.findAllByOrderByTimestampDesc(pageable);
    }
    
    /**
     * Get activity logs for a specific user
     * Requirements: 8.4
     */
    public List<ActivityLog> getUserActivityLogs(User targetUser, User currentUser) {
        // Users can view their own logs, Admin can view any user's logs
        if (!currentUser.getId().equals(targetUser.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Access denied to user activity logs");
        }
        
        return activityLogRepository.findByUserOrderByTimestampDesc(targetUser);
    }
    
    /**
     * Get activity logs for a specific user with pagination
     * Requirements: 8.4
     */
    public Page<ActivityLog> getUserActivityLogs(User targetUser, User currentUser, int page, int size) {
        // Users can view their own logs, Admin can view any user's logs
        if (!currentUser.getId().equals(targetUser.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Access denied to user activity logs");
        }
        
        Pageable pageable = PageRequest.of(page, size);
        return activityLogRepository.findByUserOrderByTimestampDesc(targetUser, pageable);
    }
    
    /**
     * Get activity logs by action type
     * Requirements: 8.4
     */
    public List<ActivityLog> getActivityLogsByAction(String action, User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can filter logs by action");
        }
        
        return activityLogRepository.findByActionOrderByTimestampDesc(action);
    }
    
    /**
     * Get activity logs by action type with pagination
     * Requirements: 8.4
     */
    public Page<ActivityLog> getActivityLogsByAction(String action, User currentUser, int page, int size) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can filter logs by action");
        }
        
        Pageable pageable = PageRequest.of(page, size);
        return activityLogRepository.findByActionOrderByTimestampDesc(action, pageable);
    }
    
    /**
     * Get activity logs within date range
     * Requirements: 8.4
     */
    public List<ActivityLog> getActivityLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate, User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can filter logs by date range");
        }
        
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        
        return activityLogRepository.findByTimestampBetween(startDate, endDate);
    }
    
    /**
     * Get recent activity logs (last N records)
     * Requirements: 8.4
     */
    public List<ActivityLog> getRecentActivityLogs(int limit, User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can view recent activity logs");
        }
        
        if (limit <= 0 || limit > 100) {
            throw new IllegalArgumentException("Limit must be between 1 and 100");
        }
        
        if (limit <= 10) {
            return activityLogRepository.findTop10ByOrderByTimestampDesc();
        } else if (limit <= 50) {
            return activityLogRepository.findTop50ByOrderByTimestampDesc();
        } else {
            Pageable pageable = PageRequest.of(0, limit);
            return activityLogRepository.findAllByOrderByTimestampDesc(pageable).getContent();
        }
    }
    
    /**
     * Search activity logs by details content
     * Requirements: 8.4
     */
    public List<ActivityLog> searchActivityLogsByDetails(String searchTerm, User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can search activity logs");
        }
        
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllActivityLogs(currentUser);
        }
        
        return activityLogRepository.findByDetailsContainingIgnoreCase(searchTerm.trim());
    }
    
    /**
     * Get activity logs for today
     * Requirements: 8.4
     */
    public List<ActivityLog> getTodaysActivityLogs(User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can view today's activity logs");
        }
        
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        return activityLogRepository.findTodaysActivities(startOfDay, endOfDay);
    }
    
    /**
     * Get activity statistics
     * Requirements: 8.4
     */
    public Map<String, Object> getActivityStatistics(User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can view activity statistics");
        }
        
        Map<String, Object> statistics = new HashMap<>();
        
        // Total activity count
        long totalActivities = activityLogRepository.count();
        statistics.put("totalActivities", totalActivities);
        
        // Today's activities
        List<ActivityLog> todaysActivities = getTodaysActivityLogs(currentUser);
        statistics.put("todaysActivities", todaysActivities.size());
        
        // Activity count by action type
        List<ActivityLog> allLogs = activityLogRepository.findTop50ByOrderByTimestampDesc();
        Map<String, Long> actionCounts = allLogs.stream()
            .collect(Collectors.groupingBy(ActivityLog::getAction, Collectors.counting()));
        statistics.put("actionCounts", actionCounts);
        
        // Most active users (based on recent activities)
        Map<String, Long> userActivityCounts = allLogs.stream()
            .filter(log -> log.getUser() != null)
            .collect(Collectors.groupingBy(
                log -> log.getUser().getUsername(), 
                Collectors.counting()
            ));
        statistics.put("userActivityCounts", userActivityCounts);
        
        return statistics;
    }
    
    /**
     * Get user's own activity logs (for profile view)
     * Requirements: 8.4
     */
    public List<ActivityLog> getMyActivityLogs(User currentUser) {
        return activityLogRepository.findByUserOrderByTimestampDesc(currentUser);
    }
    
    /**
     * Get user's own activity logs with pagination
     * Requirements: 8.4
     */
    public Page<ActivityLog> getMyActivityLogs(User currentUser, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return activityLogRepository.findByUserOrderByTimestampDesc(currentUser, pageable);
    }
    
    /**
     * Count activities by user
     * Requirements: 8.4
     */
    public long countActivitiesByUser(User user, User currentUser) {
        // Users can view their own count, Admin can view any user's count
        if (!currentUser.getId().equals(user.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Access denied to user activity count");
        }
        
        return activityLogRepository.countByUser(user);
    }
    
    /**
     * Count activities by action
     * Requirements: 8.4
     */
    public long countActivitiesByAction(String action, User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can count activities by action");
        }
        
        return activityLogRepository.countByAction(action);
    }
    
    /**
     * Get activity logs for specific user within date range
     * Requirements: 8.4
     */
    public List<ActivityLog> getUserActivityLogsByDateRange(User targetUser, LocalDateTime startDate, 
                                                          LocalDateTime endDate, User currentUser) {
        // Users can view their own logs, Admin can view any user's logs
        if (!currentUser.getId().equals(targetUser.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Access denied to user activity logs");
        }
        
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        
        return activityLogRepository.findByUserAndTimestampBetween(targetUser, startDate, endDate);
    }
    
    /**
     * Clean up old activity logs (Admin only)
     * Requirements: 8.4
     */
    @Transactional
    public void cleanupOldActivityLogs(int daysToKeep, User currentUser) {
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Only administrators can cleanup activity logs");
        }
        
        if (daysToKeep < 1) {
            throw new IllegalArgumentException("Days to keep must be at least 1");
        }
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        activityLogRepository.deleteActivitiesOlderThan(cutoffDate);
        
        // Log the cleanup activity
        logActivity(currentUser, "ACTIVITY_LOG_CLEANUP", 
            "Cleaned up activity logs older than " + daysToKeep + " days");
    }
}