package com.example.demo.repository;

import com.example.demo.model.LeaveRequest;
import com.example.demo.model.Employee;
import com.example.demo.model.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    
    // Find all leave requests for an employee
    List<LeaveRequest> findByEmployeeOrderByCreatedAtDesc(Employee employee);
    
    // Find leave requests by status
    List<LeaveRequest> findByStatusOrderByCreatedAtDesc(LeaveStatus status);
    
    // Find leave requests for employees under a specific manager
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee.manager.id = :managerId ORDER BY lr.createdAt DESC")
    List<LeaveRequest> findByManagerId(@Param("managerId") Long managerId);
    
    // Find pending leave requests for employees under a specific manager
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee.manager.id = :managerId AND lr.status = :status ORDER BY lr.createdAt DESC")
    List<LeaveRequest> findByManagerIdAndStatus(@Param("managerId") Long managerId, @Param("status") LeaveStatus status);
    
    // Find leave requests for employees in a specific department
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee.department.id = :departmentId ORDER BY lr.createdAt DESC")
    List<LeaveRequest> findByDepartmentId(@Param("departmentId") Long departmentId);
    
    // Find overlapping leave requests for an employee (to prevent conflicts)
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee = :employee AND lr.status = 'APPROVED' AND " +
           "((lr.startDate <= :endDate AND lr.endDate >= :startDate))")
    List<LeaveRequest> findOverlappingLeaveRequests(@Param("employee") Employee employee,
                                                   @Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);
    
    // Find leave requests within date range
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.startDate <= :endDate AND lr.endDate >= :startDate ORDER BY lr.startDate ASC")
    List<LeaveRequest> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    // Count approved leave days for an employee in a year
    @Query("SELECT COALESCE(SUM(lr.totalDays), 0) FROM LeaveRequest lr WHERE lr.employee = :employee AND " +
           "lr.status = 'APPROVED' AND YEAR(lr.startDate) = :year")
    Integer countApprovedLeaveDaysInYear(@Param("employee") Employee employee, @Param("year") int year);
}