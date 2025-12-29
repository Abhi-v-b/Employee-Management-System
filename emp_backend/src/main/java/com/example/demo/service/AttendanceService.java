package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.AttendanceRepository;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AttendanceService {
    
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private SimpleActivityLogService simpleActivityLogService;
    
    /**
     * Mark attendance for an employee
     */
    public Attendance markAttendance(Long employeeId, LocalDate date, AttendanceStatus status, 
                                   LocalTime checkInTime, LocalTime checkOutTime, String notes, 
                                   SimpleUser currentUser) {
        
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        // Check if user has permission to mark attendance for this employee
        if (!canMarkAttendance(employee, currentUser)) {
            throw new SecurityException("Access denied to mark attendance for this employee");
        }
        
        // Check if attendance already exists for this date
        Optional<Attendance> existingAttendance = attendanceRepository.findByEmployeeAndDate(employee, date);
        
        Attendance attendance;
        if (existingAttendance.isPresent()) {
            // Update existing attendance
            attendance = existingAttendance.get();
            attendance.setStatus(status);
            attendance.setCheckInTime(checkInTime);
            attendance.setCheckOutTime(checkOutTime);
            attendance.setNotes(notes);
            attendance.setMarkedById(getCurrentUserId(currentUser));
        } else {
            // Create new attendance record
            attendance = new Attendance(employee, date, status);
            attendance.setCheckInTime(checkInTime);
            attendance.setCheckOutTime(checkOutTime);
            attendance.setNotes(notes);
            attendance.setMarkedById(getCurrentUserId(currentUser));
        }
        
        Attendance savedAttendance = attendanceRepository.save(attendance);
        
        // Log activity
        String action = existingAttendance.isPresent() ? "Updated attendance" : "Marked attendance";
        simpleActivityLogService.logActivity(currentUser, action, 
            String.format("Employee: %s %s, Date: %s, Status: %s", 
                employee.getFirstName(), employee.getLastName(), date, status));
        
        return savedAttendance;
    }
    
    /**
     * Get attendance records with role-based access control
     */
    public List<Attendance> getAttendanceRecords(LocalDate startDate, LocalDate endDate, 
                                                Long employeeId, SimpleUser currentUser) {
        
        if (employeeId != null) {
            Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
            
            if (!canViewAttendance(employee, currentUser)) {
                throw new SecurityException("Access denied to view attendance for this employee");
            }
            
            if (startDate != null && endDate != null) {
                return attendanceRepository.findByEmployeeAndDateBetween(employee, startDate, endDate);
            } else {
                return attendanceRepository.findByEmployeeOrderByDateDesc(employee);
            }
        }
        
        // Return records based on user role
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            // Admin and HR can see all attendance records
            if (startDate != null && endDate != null) {
                return attendanceRepository.findByDateBetween(startDate, endDate);
            } else {
                return attendanceRepository.findAll();
            }
        } else if (currentUser.getRole() == Role.MANAGER) {
            // Managers can see their team's attendance
            Employee managerEmployee = getEmployeeByUserId(currentUser.getId());
            if (managerEmployee != null) {
                return attendanceRepository.findByManagerAndDateBetween(managerEmployee.getId(), 
                    startDate != null ? startDate : LocalDate.now().minusMonths(1), 
                    endDate != null ? endDate : LocalDate.now());
            }
        } else if (currentUser.getRole() == Role.EMPLOYEE) {
            // Employees can only see their own attendance
            Employee employee = getEmployeeByUserId(currentUser.getId());
            if (employee != null) {
                if (startDate != null && endDate != null) {
                    return attendanceRepository.findByEmployeeAndDateBetween(employee, startDate, endDate);
                } else {
                    return attendanceRepository.findByEmployeeOrderByDateDesc(employee);
                }
            }
        }
        
        return List.of();
    }
    
    /**
     * Get attendance for a specific date
     */
    public List<Attendance> getAttendanceByDate(LocalDate date, SimpleUser currentUser) {
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            return attendanceRepository.findByDateOrderByEmployeeFirstNameAsc(date);
        } else if (currentUser.getRole() == Role.MANAGER) {
            Employee managerEmployee = getEmployeeByUserId(currentUser.getId());
            if (managerEmployee != null) {
                return attendanceRepository.findByManagerAndDateBetween(managerEmployee.getId(), date, date);
            }
        } else {
            Employee employee = getEmployeeByUserId(currentUser.getId());
            if (employee != null) {
                Optional<Attendance> attendance = attendanceRepository.findByEmployeeAndDate(employee, date);
                return attendance.map(List::of).orElse(List.of());
            }
        }
        
        return List.of();
    }
    
    /**
     * Check if user can mark attendance for an employee
     */
    private boolean canMarkAttendance(Employee employee, SimpleUser currentUser) {
        // Admin and HR can mark attendance for anyone
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            return true;
        }
        
        // Managers can mark attendance for their team members
        if (currentUser.getRole() == Role.MANAGER) {
            Employee managerEmployee = getEmployeeByUserId(currentUser.getId());
            return managerEmployee != null && 
                   (employee.getManager() != null && employee.getManager().getId().equals(managerEmployee.getId()));
        }
        
        // Employees can only mark their own attendance
        Employee userEmployee = getEmployeeByUserId(currentUser.getId());
        return userEmployee != null && userEmployee.getId().equals(employee.getId());
    }
    
    /**
     * Check if user can view attendance for an employee
     */
    private boolean canViewAttendance(Employee employee, SimpleUser currentUser) {
        // Admin and HR can view anyone's attendance
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            return true;
        }
        
        // Managers can view their team's attendance
        if (currentUser.getRole() == Role.MANAGER) {
            Employee managerEmployee = getEmployeeByUserId(currentUser.getId());
            return managerEmployee != null && 
                   (employee.getManager() != null && employee.getManager().getId().equals(managerEmployee.getId()));
        }
        
        // Employees can only view their own attendance
        Employee userEmployee = getEmployeeByUserId(currentUser.getId());
        return userEmployee != null && userEmployee.getId().equals(employee.getId());
    }
    
    /**
     * Get employee record for a user (helper method)
     */
    private Employee getEmployeeByUserId(Long userId) {
        // For this implementation, we'll use a simple mapping based on user ID
        // In a real system, you'd have a proper user-employee relationship table
        try {
            return employeeRepository.findById(userId).orElse(null);
        } catch (Exception e) {
            // If direct ID mapping doesn't work, return null
            return null;
        }
    }
    
    /**
     * Get current user ID (helper method)
     */
    private Long getCurrentUserId(SimpleUser currentUser) {
        return currentUser != null ? currentUser.getId() : null;
    }
}