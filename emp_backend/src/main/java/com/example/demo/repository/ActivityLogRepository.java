package com.example.demo.repository;

import com.example.demo.model.ActivityLog;
import com.example.demo.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    
    // Basic CRUD operations are inherited from JpaRepository
    
    // Basic logging query methods
    List<ActivityLog> findByUserOrderByTimestampDesc(User user);
    
    List<ActivityLog> findByActionOrderByTimestampDesc(String action);
    
    // Filtering by user and action
    @Query("SELECT al FROM ActivityLog al WHERE al.user = :user AND al.action = :action ORDER BY al.timestamp DESC")
    List<ActivityLog> findByUserAndAction(@Param("user") User user, @Param("action") String action);
    
    // Time-based filtering
    @Query("SELECT al FROM ActivityLog al WHERE al.timestamp BETWEEN :startDate AND :endDate ORDER BY al.timestamp DESC")
    List<ActivityLog> findByTimestampBetween(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);
    
    // Find recent activities (last N records)
    List<ActivityLog> findTop10ByOrderByTimestampDesc();
    
    List<ActivityLog> findTop50ByOrderByTimestampDesc();
    
    // Find activities by user with pagination
    Page<ActivityLog> findByUserOrderByTimestampDesc(User user, Pageable pageable);
    
    // Find activities by action with pagination
    Page<ActivityLog> findByActionOrderByTimestampDesc(String action, Pageable pageable);
    
    // Find all activities with pagination (for admin view)
    Page<ActivityLog> findAllByOrderByTimestampDesc(Pageable pageable);
    
    // Search activities by details content
    @Query("SELECT al FROM ActivityLog al WHERE LOWER(al.details) LIKE LOWER(CONCAT('%', :searchTerm, '%')) ORDER BY al.timestamp DESC")
    List<ActivityLog> findByDetailsContainingIgnoreCase(@Param("searchTerm") String searchTerm);
    
    // Find activities by multiple actions
    @Query("SELECT al FROM ActivityLog al WHERE al.action IN :actions ORDER BY al.timestamp DESC")
    List<ActivityLog> findByActionIn(@Param("actions") List<String> actions);
    
    // Count activities by user
    long countByUser(User user);
    
    // Count activities by action
    long countByAction(String action);
    
    // Find activities within date range for specific user
    @Query("SELECT al FROM ActivityLog al WHERE al.user = :user AND al.timestamp BETWEEN :startDate AND :endDate ORDER BY al.timestamp DESC")
    List<ActivityLog> findByUserAndTimestampBetween(@Param("user") User user, 
                                                   @Param("startDate") LocalDateTime startDate, 
                                                   @Param("endDate") LocalDateTime endDate);
    
    // Find activities for today
    @Query("SELECT al FROM ActivityLog al WHERE al.timestamp >= :startOfDay AND al.timestamp < :endOfDay ORDER BY al.timestamp DESC")
    List<ActivityLog> findTodaysActivities(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
    
    // Delete old activities (for cleanup)
    @Modifying
    @Query("DELETE FROM ActivityLog al WHERE al.timestamp < :cutoffDate")
    void deleteActivitiesOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);
}