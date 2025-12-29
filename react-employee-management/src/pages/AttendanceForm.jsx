import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { attendanceService } from '../services/attendanceService'
import { employeeService } from '../services/employeeService'

const AttendanceForm = () => {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [employees, setEmployees] = useState([])
  const [loading, setLoading] = useState(false)
  const [formData, setFormData] = useState({
    employeeId: '',
    date: new Date().toISOString().split('T')[0],
    status: 'PRESENT',
    checkInTime: '',
    checkOutTime: '',
    notes: ''
  })
  const [errors, setErrors] = useState({})

  useEffect(() => {
    loadEmployees()
  }, [])

  useEffect(() => {
    loadEmployees()
  }, [])

  const loadEmployees = async () => {
    try {
      const data = await employeeService.getEmployees()
      setEmployees(data || [])
      
      // If user is an employee, pre-select themselves and disable the dropdown
      if (user?.role === 'EMPLOYEE' && data?.length > 0) {
        // For simplicity, we'll assume the employee ID matches the user ID
        const currentEmployeeId = user.id || '1' // Fallback for demo
        setFormData(prev => ({
          ...prev,
          employeeId: currentEmployeeId.toString()
        }))
      }
    } catch (error) {
      console.error('Failed to load employees:', error)
      setEmployees([])
    }
  }

  const handleChange = (e) => {
    const { name, value } = e.target
    setFormData(prev => ({
      ...prev,
      [name]: value
    }))
    
    // Clear error when user starts typing
    if (errors[name]) {
      setErrors(prev => ({
        ...prev,
        [name]: ''
      }))
    }
  }

  const validateForm = () => {
    const newErrors = {}

    if (!formData.employeeId) {
      newErrors.employeeId = 'Employee is required'
    }

    if (!formData.date) {
      newErrors.date = 'Date is required'
    }

    if (!formData.status) {
      newErrors.status = 'Status is required'
    }

    // Validate check-in time for present/late status
    if ((formData.status === 'PRESENT' || formData.status === 'LATE' || formData.status === 'WORK_FROM_HOME') && !formData.checkInTime) {
      newErrors.checkInTime = 'Check-in time is required for this status'
    }

    // Validate check-out time if check-in is provided
    if (formData.checkInTime && formData.checkOutTime) {
      if (formData.checkOutTime <= formData.checkInTime) {
        newErrors.checkOutTime = 'Check-out time must be after check-in time'
      }
    }

    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    
    if (!validateForm()) {
      return
    }

    setLoading(true)
    try {
      await attendanceService.markAttendance({
        ...formData,
        employeeId: parseInt(formData.employeeId)
      })
      
      navigate('/attendance', { 
        state: { message: 'Attendance marked successfully!' }
      })
    } catch (error) {
      console.error('Failed to mark attendance:', error)
      setErrors({ submit: error.message })
    } finally {
      setLoading(false)
    }
  }

  const canMarkForEmployee = (employeeId) => {
    if (user?.role === 'ADMIN' || user?.role === 'HR') {
      return true
    }
    
    if (user?.role === 'MANAGER') {
      // In a real app, you'd check if the employee reports to this manager
      return true
    }
    
    // Employees can only mark their own attendance
    // This would need proper user-employee mapping
    return true
  }

  return (
    <div className="max-w-2xl mx-auto">
      <div className="bg-white shadow-sm rounded-lg">
        <div className="px-6 py-4 border-b border-gray-200">
          <h1 className="text-xl font-semibold text-gray-900">Mark Attendance</h1>
        </div>
        
        <form onSubmit={handleSubmit} className="p-6 space-y-6">
          {errors.submit && (
            <div className="bg-red-50 border border-red-200 rounded-md p-4">
              <p className="text-red-600 text-sm">{errors.submit}</p>
            </div>
          )}

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Employee *
            </label>
            <select
              name="employeeId"
              value={formData.employeeId}
              onChange={handleChange}
              disabled={user?.role === 'EMPLOYEE'}
              className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                errors.employeeId ? 'border-red-300' : 'border-gray-300'
              } ${user?.role === 'EMPLOYEE' ? 'bg-gray-100 cursor-not-allowed' : ''}`}
            >
              <option value="">Select Employee</option>
              {employees.map(employee => (
                <option key={employee.id} value={employee.id}>
                  {employee.firstName} {employee.lastName} - {employee.department?.name || 'No Department'}
                </option>
              ))}
            </select>
            {user?.role === 'EMPLOYEE' && (
              <p className="mt-1 text-sm text-gray-500">You can only mark attendance for yourself</p>
            )}
            {errors.employeeId && (
              <p className="mt-1 text-sm text-red-600">{errors.employeeId}</p>
            )}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Date *
            </label>
            <input
              type="date"
              name="date"
              value={formData.date}
              onChange={handleChange}
              max={new Date().toISOString().split('T')[0]}
              className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                errors.date ? 'border-red-300' : 'border-gray-300'
              }`}
            />
            {errors.date && (
              <p className="mt-1 text-sm text-red-600">{errors.date}</p>
            )}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Status *
            </label>
            <select
              name="status"
              value={formData.status}
              onChange={handleChange}
              className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                errors.status ? 'border-red-300' : 'border-gray-300'
              }`}
            >
              {attendanceService.getAttendanceStatuses().map(status => (
                <option key={status.value} value={status.value}>
                  {status.label}
                </option>
              ))}
            </select>
            {errors.status && (
              <p className="mt-1 text-sm text-red-600">{errors.status}</p>
            )}
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Check-in Time
              </label>
              <input
                type="time"
                name="checkInTime"
                value={formData.checkInTime}
                onChange={handleChange}
                className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                  errors.checkInTime ? 'border-red-300' : 'border-gray-300'
                }`}
              />
              {errors.checkInTime && (
                <p className="mt-1 text-sm text-red-600">{errors.checkInTime}</p>
              )}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Check-out Time
              </label>
              <input
                type="time"
                name="checkOutTime"
                value={formData.checkOutTime}
                onChange={handleChange}
                className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                  errors.checkOutTime ? 'border-red-300' : 'border-gray-300'
                }`}
              />
              {errors.checkOutTime && (
                <p className="mt-1 text-sm text-red-600">{errors.checkOutTime}</p>
              )}
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Notes
            </label>
            <textarea
              name="notes"
              value={formData.notes}
              onChange={handleChange}
              rows={3}
              placeholder="Optional notes about attendance..."
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>

          <div className="flex justify-end space-x-3 pt-6 border-t border-gray-200">
            <button
              type="button"
              onClick={() => navigate('/attendance')}
              className="px-4 py-2 text-gray-700 bg-gray-100 rounded-md hover:bg-gray-200 transition-colors"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading}
              className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
              {loading ? 'Marking...' : 'Mark Attendance'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default AttendanceForm