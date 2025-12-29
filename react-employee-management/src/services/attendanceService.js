import { apiService } from './apiService'

class AttendanceService {
  
  async markAttendance(attendanceData) {
    try {
      // Force type for employeeId to integer if present
      if (attendanceData.employeeId) {
        attendanceData.employeeId = parseInt(attendanceData.employeeId)
      }
      const response = await apiService.post('/attendance', attendanceData)
      return response.data
    } catch (error) {
      console.error('AttendanceService: Mark attendance error:', error)
      throw new Error(error.response?.data?.message || 'Failed to mark attendance')
    }
  }

  async getAttendanceRecords(filters = {}) {
    try {
      const params = new URLSearchParams()
      
      if (filters.startDate) params.append('startDate', filters.startDate)
      if (filters.endDate) params.append('endDate', filters.endDate)
      if (filters.employeeId) params.append('employeeId', filters.employeeId)
      
      const response = await apiService.get(`/attendance?${params.toString()}`)
      return response.data.attendanceRecords || []
    } catch (error) {
      console.error('AttendanceService: Get attendance records error:', error)
      throw new Error(error.response?.data?.message || 'Failed to fetch attendance records')
    }
  }

  async getAttendanceByDate(date) {
    try {
      const response = await apiService.get(`/attendance/date/${date}`)
      return response.data.attendanceRecords || []
    } catch (error) {
      console.error('AttendanceService: Get attendance by date error:', error)
      throw new Error(error.response?.data?.message || 'Failed to fetch attendance for date')
    }
  }

  async updateAttendance(id, attendanceData) {
    try {
      const response = await apiService.put(`/attendance/${id}`, attendanceData)
      return response.data
    } catch (error) {
      console.error('AttendanceService: Update attendance error:', error)
      throw new Error(error.response?.data?.message || 'Failed to update attendance')
    }
  }

  // Helper method to format attendance status for display
  formatStatus(status) {
    const statusMap = {
      'PRESENT': 'Present',
      'ABSENT': 'Absent',
      'LATE': 'Late',
      'HALF_DAY': 'Half Day',
      'WORK_FROM_HOME': 'Work From Home'
    }
    return statusMap[status] || status
  }

  // Helper method to get status color for UI
  getStatusColor(status) {
    const colorMap = {
      'PRESENT': 'text-green-600',
      'ABSENT': 'text-red-600',
      'LATE': 'text-yellow-600',
      'HALF_DAY': 'text-blue-600',
      'WORK_FROM_HOME': 'text-purple-600'
    }
    return colorMap[status] || 'text-gray-600'
  }

  // Get available attendance statuses
  getAttendanceStatuses() {
    return [
      { value: 'PRESENT', label: 'Present' },
      { value: 'ABSENT', label: 'Absent' },
      { value: 'LATE', label: 'Late' },
      { value: 'HALF_DAY', label: 'Half Day' },
      { value: 'WORK_FROM_HOME', label: 'Work From Home' }
    ]
  }
}

export const attendanceService = new AttendanceService()