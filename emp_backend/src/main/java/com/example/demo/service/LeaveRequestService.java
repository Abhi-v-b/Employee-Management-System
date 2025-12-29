package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.LeaveRequestRepository;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class LeaveRequestService {
    
    @Autowired
    private LeaveRequestRepository leaveRequestRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private SimpleActivityLogService simpleActivityLogService;
    
    /**
     * Submit a leave request
     */
    public LeaveRequest submitLeaveRequest(Long employeeId, LeaveType leaveType, LocalDate startDate, 
                                         LocalDate endDate, String reason, SimpleUser currentUser) {
        
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        // Check if user can submit leave request for this employee
        if (!canSubmitLeaveRequest(employee, currentUser)) {
            throw new SecurityException("Access denied to submit leave request for this employee");
        }
        
        // Validate dates
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot submit leave request for past dates");
        }
        
        // Calculate total days
        int totalDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
        
        // Check for overlapping approved leave requests
        List<LeaveRequest> overlappingRequests = leaveRequestRepository
            .findOverlappingLeaveRequests(employee, startDate, endDate);
        
        if (!overlappingRequests.isEmpty()) {
            throw new IllegalArgumentException("Leave request overlaps with existing approved leave");
        }
        
        // Create leave request
        LeaveRequest leaveRequest = new LeaveRequest(employee, leaveType, startDate, endDate, reason, totalDays);
        LeaveRequest savedRequest = leaveRequestRepository.save(leaveRequest);
        
        // Log activity
        simpleActivityLogService.logActivity(currentUser, "Submitted leave request", 
            String.format("Employee: %s %s, Type: %s, Dates: %s to %s, Days: %d", 
                employee.getFirstName(), employee.getLastName(), leaveType, startDate, endDate, totalDays));
        
        return savedRequest;
    }
    
    /**
     * Approve or reject a leave request
     */
    public LeaveRequest processLeaveRequest(Long requestId, LeaveStatus status, String comments, 
                                          SimpleUser currentUser) {
        
        LeaveRequest leaveRequest = leaveRequestRepository.findById(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + requestId));
        
        // Check if user can approve/reject this leave request
        if (!canProcessLeaveRequest(leaveRequest, currentUser)) {
            throw new SecurityException("Access denied to process this leave request");
        }
        
        // Validate status
        if (status != LeaveStatus.APPROVED && status != LeaveStatus.REJECTED) {
            throw new IllegalArgumentException("Invalid status. Only APPROVED or REJECTED allowed");
        }
        
        // Update leave request
        leaveRequest.setStatus(status);
        leaveRequest.setApproverId(currentUser.getId());
        leaveRequest.setApproverComments(comments);
        leaveRequest.setApprovedAt(LocalDateTime.now());
        
        LeaveRequest savedRequest = leaveRequestRepository.save(leaveRequest);
        
        // Log activity
        simpleActivityLogService.logActivity(currentUser, 
            status == LeaveStatus.APPROVED ? "Approved leave request" : "Rejected leave request", 
            String.format("Employee: %s %s, Type: %s, Dates: %s to %s", 
                leaveRequest.getEmployee().getFirstName(), leaveRequest.getEmployee().getLastName(), 
                leaveRequest.getLeaveType(), leaveRequest.getStartDate(), leaveRequest.getEndDate()));
        
        return savedRequest;
    }
    
    /**
     * Get leave requests with role-based access control
     */
    public List<LeaveRequest> getLeaveRequests(Long employeeId, LeaveStatus status, SimpleUser currentUser) {
        
        if (employeeId != null) {
            Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
            
            if (!canViewLeaveRequests(employee, currentUser)) {
                throw new SecurityException("Access denied to view leave requests for this employee");
            }
            
            return leaveRequestRepository.findByEmployeeOrderByCreatedAtDesc(employee);
        }
        
        // Return requests based on user role
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            // Admin and HR can see all leave requests
            if (status != null) {
                return leaveRequestRepository.findByStatusOrderByCreatedAtDesc(status);
            } else {
                return leaveRequestRepository.findAll();
            }
        } else if (currentUser.getRole() == Role.MANAGER) {
            // Managers can see their team's leave requests
            Employee managerEmployee = getEmployeeByUserId(currentUser.getId());
            if (managerEmployee != null) {
                if (status != null) {
                    return leaveRequestRepository.findByManagerIdAndStatus(managerEmployee.getId(), status);
                } else {
                    return leaveRequestRepository.findByManagerId(managerEmployee.getId());
                }
            }
        } else if (currentUser.getRole() == Role.EMPLOYEE) {
            // Employees can only see their own leave requests
            Employee employee = getEmployeeByUserId(currentUser.getId());
            if (employee != null) {
                List<LeaveRequest> requests = leaveRequestRepository.findByEmployeeOrderByCreatedAtDesc(employee);
                if (status != null) {
                    return requests.stream()
                        .filter(request -> request.getStatus() == status)
                        .collect(java.util.stream.Collectors.toList());
                }
                return requests;
            }
        }
        
        return List.of();
    }
    
    /**
     * Get pending leave requests for approval
     */
    public List<LeaveRequest> getPendingLeaveRequests(SimpleUser currentUser) {
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            return leaveRequestRepository.findByStatusOrderByCreatedAtDesc(LeaveStatus.PENDING);
        } else if (currentUser.getRole() == Role.MANAGER) {
            Employee managerEmployee = getEmployeeByUserId(currentUser.getId());
            if (managerEmployee != null) {
                return leaveRequestRepository.findByManagerIdAndStatus(managerEmployee.getId(), LeaveStatus.PENDING);
            }
        }
        
        return List.of();
    }
    
    /**
     * Cancel a leave request
     */
    public LeaveRequest cancelLeaveRequest(Long requestId, SimpleUser currentUser) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + requestId));
        
        // Check if user can cancel this leave request
        if (!canCancelLeaveRequest(leaveRequest, currentUser)) {
            throw new SecurityException("Access denied to cancel this leave request");
        }
        
        // Can only cancel pending or approved requests
        if (leaveRequest.getStatus() != LeaveStatus.PENDING && leaveRequest.getStatus() != LeaveStatus.APPROVED) {
            throw new IllegalArgumentException("Can only cancel pending or approved leave requests");
        }
        
        leaveRequest.setStatus(LeaveStatus.CANCELLED);
        LeaveRequest savedRequest = leaveRequestRepository.save(leaveRequest);
        
        // Log activity
        simpleActivityLogService.logActivity(currentUser, "Cancelled leave request", 
            String.format("Employee: %s %s, Type: %s, Dates: %s to %s", 
                leaveRequest.getEmployee().getFirstName(), leaveRequest.getEmployee().getLastName(), 
                leaveRequest.getLeaveType(), leaveRequest.getStartDate(), leaveRequest.getEndDate()));
        
        return savedRequest;
    }
    
    /**
     * Check if user can submit leave request for an employee
     */
    private boolean canSubmitLeaveRequest(Employee employee, SimpleUser currentUser) {
        // Admin and HR can submit for anyone
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            return true;
        }
        
        // Employees can submit for themselves
        if (currentUser.getRole() == Role.EMPLOYEE) {
            Employee userEmployee = getEmployeeByUserId(currentUser.getId());
            return userEmployee != null && userEmployee.getId().equals(employee.getId());
        }
        
        // Managers can submit for their team members (optional feature)
        if (currentUser.getRole() == Role.MANAGER) {
            Employee managerEmployee = getEmployeeByUserId(currentUser.getId());
            return managerEmployee != null && 
                   employee.getManager() != null &&
                   employee.getManager().getId().equals(managerEmployee.getId());
        }
        
        return false;
    }
    
    /**
     * Check if user can process (approve/reject) a leave request
     */
    private boolean canProcessLeaveRequest(LeaveRequest leaveRequest, SimpleUser currentUser) {
        // Admin and HR can process any request
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            return true;
        }
        
        // Managers can process requests from their team members
        if (currentUser.getRole() == Role.MANAGER) {
            Employee managerEmployee = getEmployeeByUserId(currentUser.getId());
            return managerEmployee != null && 
                   leaveRequest.getEmployee().getManager() != null &&
                   leaveRequest.getEmployee().getManager().getId().equals(managerEmployee.getId());
        }
        
        return false;
    }
    
    /**
     * Check if user can view leave requests for an employee
     */
    private boolean canViewLeaveRequests(Employee employee, SimpleUser currentUser) {
        // Admin and HR can view anyone's requests
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            return true;
        }
        
        // Managers can view their team's requests
        if (currentUser.getRole() == Role.MANAGER) {
            Employee managerEmployee = getEmployeeByUserId(currentUser.getId());
            return managerEmployee != null && 
                   employee.getManager() != null &&
                   employee.getManager().getId().equals(managerEmployee.getId());
        }
        
        // Employees can only view their own requests
        Employee userEmployee = getEmployeeByUserId(currentUser.getId());
        return userEmployee != null && userEmployee.getId().equals(employee.getId());
    }
    
    /**
     * Check if user can cancel a leave request
     */
    private boolean canCancelLeaveRequest(LeaveRequest leaveRequest, SimpleUser currentUser) {
        // Admin and HR can cancel any request
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.HR) {
            return true;
        }
        
        // Employees can cancel their own requests
        Employee userEmployee = getEmployeeByUserId(currentUser.getId());
        return userEmployee != null && 
               userEmployee.getId().equals(leaveRequest.getEmployee().getId());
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
}