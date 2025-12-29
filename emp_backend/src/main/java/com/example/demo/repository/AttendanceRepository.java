package com.example.demo.repository;

import com.example.demo.model.Attendance;
import com.example.demo.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    
    // Find attendance by employee and date
    Optional<Attendance> findByEmployeeAndDate(Employee employee, LocalDate date);
    
    // Find all attendance records for an employee
    List<Attendance> findByEmployeeOrderByDateDesc(Employee employee);
    
    // Find attendance records for an employee within date range
    @Query("SELECT a FROM Attendance a WHERE a.employee = :employee AND a.date BETWEEN :startDate AND :endDate ORDER BY a.date DESC")
    List<Attendance> findByEmployeeAndDateBetween(@Param("employee") Employee employee, 
                                                  @Param("startDate") LocalDate startDate, 
                                                  @Param("endDate") LocalDate endDate);
    
    // Find all attendance records for a specific date
    List<Attendance> findByDateOrderByEmployeeFirstNameAsc(LocalDate date);
    
    // Find attendance records within date range
    @Query("SELECT a FROM Attendance a WHERE a.date BETWEEN :startDate AND :endDate ORDER BY a.date DESC, a.employee.firstName ASC")
    List<Attendance> findByDateBetween(@Param("startDate") LocalDate startDate, 
                                       @Param("endDate") LocalDate endDate);
    
    // Find attendance records for employees in a specific department
    @Query("SELECT a FROM Attendance a WHERE a.employee.department.id = :departmentId AND a.date BETWEEN :startDate AND :endDate ORDER BY a.date DESC")
    List<Attendance> findByDepartmentAndDateBetween(@Param("departmentId") Long departmentId,
                                                    @Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate);
    
    // Find attendance records for employees under a specific manager
    @Query("SELECT a FROM Attendance a WHERE a.employee.manager.id = :managerId AND a.date BETWEEN :startDate AND :endDate ORDER BY a.date DESC")
    List<Attendance> findByManagerAndDateBetween(@Param("managerId") Long managerId,
                                                 @Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate);
}