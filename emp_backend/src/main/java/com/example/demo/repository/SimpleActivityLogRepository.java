package com.example.demo.repository;

import com.example.demo.model.SimpleActivityLog;
import com.example.demo.model.SimpleUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Simple Activity Log operations
 */
@Repository
public interface SimpleActivityLogRepository extends JpaRepository<SimpleActivityLog, Long> {
    
    // Find by user
    Page<SimpleActivityLog> findBySimpleUserOrderByTimestampDesc(SimpleUser simpleUser, Pageable pageable);
    List<SimpleActivityLog> findBySimpleUserOrderByTimestampDesc(SimpleUser simpleUser);
    
    // Find by action
    Page<SimpleActivityLog> findByActionOrderByTimestampDesc(String action, Pageable pageable);
    List<SimpleActivityLog> findByActionOrderByTimestampDesc(String action);
    
    // Find by date range
    List<SimpleActivityLog> findByTimestampBetweenOrderByTimestampDesc(LocalDateTime start, LocalDateTime end);
    
    // Find by user and date range
    List<SimpleActivityLog> findBySimpleUserAndTimestampBetweenOrderByTimestampDesc(
        SimpleUser simpleUser, LocalDateTime start, LocalDateTime end);
    
    // Find recent activities
    @Query("SELECT sal FROM SimpleActivityLog sal ORDER BY sal.timestamp DESC")
    List<SimpleActivityLog> findRecentActivities(Pageable pageable);
    
    // Find today's activities
    @Query("SELECT sal FROM SimpleActivityLog sal WHERE DATE(sal.timestamp) = CURRENT_DATE ORDER BY sal.timestamp DESC")
    List<SimpleActivityLog> findTodaysActivities();
    
    // Search by details
    @Query("SELECT sal FROM SimpleActivityLog sal WHERE sal.details LIKE %:query% ORDER BY sal.timestamp DESC")
    List<SimpleActivityLog> searchByDetails(@Param("query") String query);
    
    // Count by user
    long countBySimpleUser(SimpleUser simpleUser);
    
    // Count by action
    long countByAction(String action);
    
    // Delete old activities
    void deleteByTimestampBefore(LocalDateTime cutoffDate);
    
    // Get all ordered by timestamp
    Page<SimpleActivityLog> findAllByOrderByTimestampDesc(Pageable pageable);
    List<SimpleActivityLog> findAllByOrderByTimestampDesc();
}