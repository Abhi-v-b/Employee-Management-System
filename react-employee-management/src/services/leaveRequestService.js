import { apiService } from './apiService'

class LeaveRequestService {
  
  async submitLeaveRequest(leaveRequestData) {
    try {
      // Force type for employeeId to integer if present
      if (leaveRequestData.employeeId) {
        leaveRequestData.employeeId = parseInt(leaveRequestData.employeeId)
      }
      const response = await apiService.post('/leave-requests', leaveRequestData)
      return response.data
    } catch (error) {
      console.error('LeaveRequestService: Submit leave request error:', error)
      throw new Error(error.response?.data?.message || 'Failed to submit leave request')
    }
  }

  async getLeaveRequests(filters = {}) {
    try {
      const params = new URLSearchParams()
      
      if (filters.employeeId) params.append('employeeId', filters.employeeId)
      if (filters.status) params.append('status', filters.status)
      
      const response = await apiService.get(`/leave-requests?${params.toString()}`)
      return response.data.leaveRequests || []
    } catch (error) {
      console.error('LeaveRequestService: Get leave requests error:', error)
      throw new Error(error.response?.data?.message || 'Failed to fetch leave requests')
    }
  }

  async getPendingLeaveRequests() {
    try {
      const response = await apiService.get('/leave-requests/pending')
      return response.data.pendingRequests || []
    } catch (error) {
      console.error('LeaveRequestService: Get pending leave requests error:', error)
      throw new Error(error.response?.data?.message || 'Failed to fetch pending leave requests')
    }
  }

  async processLeaveRequest(id, status, comments = '') {
    try {
      const response = await apiService.put(`/leave-requests/${id}/process`, {
        status,
        comments
      })
      return response.data
    } catch (error) {
      console.error('LeaveRequestService: Process leave request error:', error)
      throw new Error(error.response?.data?.message || 'Failed to process leave request')
    }
  }

  async cancelLeaveRequest(id) {
    try {
      const response = await apiService.put(`/leave-requests/${id}/cancel`)
      return response.data
    } catch (error) {
      console.error('LeaveRequestService: Cancel leave request error:', error)
      throw new Error(error.response?.data?.message || 'Failed to cancel leave request')
    }
  }

  async getLeaveRequest(id) {
    try {
      const response = await apiService.get(`/leave-requests/${id}`)
      return response.data.leaveRequest
    } catch (error) {
      console.error('LeaveRequestService: Get leave request error:', error)
      throw new Error(error.response?.data?.message || 'Failed to fetch leave request')
    }
  }

  // Helper method to format leave status for display
  formatStatus(status) {
    const statusMap = {
      'PENDING': 'Pending',
      'APPROVED': 'Approved',
      'REJECTED': 'Rejected',
      'CANCELLED': 'Cancelled'
    }
    return statusMap[status] || status
  }

  // Helper method to get status color for UI
  getStatusColor(status) {
    const colorMap = {
      'PENDING': 'text-yellow-600 bg-yellow-100',
      'APPROVED': 'text-green-600 bg-green-100',
      'REJECTED': 'text-red-600 bg-red-100',
      'CANCELLED': 'text-gray-600 bg-gray-100'
    }
    return colorMap[status] || 'text-gray-600 bg-gray-100'
  }

  // Helper method to format leave type for display
  formatLeaveType(type) {
    const typeMap = {
      'ANNUAL': 'Annual Leave',
      'SICK': 'Sick Leave',
      'PERSONAL': 'Personal Leave',
      'MATERNITY': 'Maternity Leave',
      'PATERNITY': 'Paternity Leave',
      'EMERGENCY': 'Emergency Leave',
      'UNPAID': 'Unpaid Leave'
    }
    return typeMap[type] || type
  }

  // Get available leave types
  getLeaveTypes() {
    return [
      { value: 'ANNUAL', label: 'Annual Leave' },
      { value: 'SICK', label: 'Sick Leave' },
      { value: 'PERSONAL', label: 'Personal Leave' },
      { value: 'MATERNITY', label: 'Maternity Leave' },
      { value: 'PATERNITY', label: 'Paternity Leave' },
      { value: 'EMERGENCY', label: 'Emergency Leave' },
      { value: 'UNPAID', label: 'Unpaid Leave' }
    ]
  }

  // Calculate total days between two dates
  calculateTotalDays(startDate, endDate) {
    if (!startDate || !endDate) return 0
    
    const start = new Date(startDate)
    const end = new Date(endDate)
    const timeDiff = end.getTime() - start.getTime()
    const dayDiff = Math.ceil(timeDiff / (1000 * 3600 * 24))
    
    return dayDiff + 1 // Include both start and end dates
  }

  // Format date for display
  formatDate(dateString) {
    if (!dateString) return ''
    
    const date = new Date(dateString)
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    })
  }
}

export const leaveRequestService = new LeaveRequestService()