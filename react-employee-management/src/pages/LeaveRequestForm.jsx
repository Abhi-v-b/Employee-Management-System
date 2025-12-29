import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { leaveRequestService } from '../services/leaveRequestService'
import { employeeService } from '../services/employeeService'

const LeaveRequestForm = () => {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [employees, setEmployees] = useState([])
  const [loading, setLoading] = useState(false)
  const [formData, setFormData] = useState({
    employeeId: '',
    leaveType: 'ANNUAL',
    startDate: '',
    endDate: '',
    reason: ''
  })
  const [errors, setErrors] = useState({})
  const [totalDays, setTotalDays] = useState(0)

  useEffect(() => {
    loadEmployees()
  }, [])

  useEffect(() => {
    calculateTotalDays()
  }, [formData.startDate, formData.endDate])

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
        // In a real system, you'd have proper user-employee mapping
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

  const calculateTotalDays = () => {
    if (formData.startDate && formData.endDate) {
      const days = leaveRequestService.calculateTotalDays(formData.startDate, formData.endDate)
      setTotalDays(days)
    } else {
      setTotalDays(0)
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

    if (!formData.leaveType) {
      newErrors.leaveType = 'Leave type is required'
    }

    if (!formData.startDate) {
      newErrors.startDate = 'Start date is required'
    }

    if (!formData.endDate) {
      newErrors.endDate = 'End date is required'
    }

    if (formData.startDate && formData.endDate) {
      if (new Date(formData.startDate) > new Date(formData.endDate)) {
        newErrors.endDate = 'End date must be after start date'
      }

      if (new Date(formData.startDate) < new Date()) {
        newErrors.startDate = 'Start date cannot be in the past'
      }
    }

    if (!formData.reason || formData.reason.trim().length < 10) {
      newErrors.reason = 'Reason is required (minimum 10 characters)'
    }

    if (totalDays <= 0) {
      newErrors.dates = 'Invalid date range'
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
      await leaveRequestService.submitLeaveRequest({
        ...formData,
        employeeId: parseInt(formData.employeeId)
      })
      
      navigate('/leave-requests', { 
        state: { message: 'Leave request submitted successfully!' }
      })
    } catch (error) {
      console.error('Failed to submit leave request:', error)
      setErrors({ submit: error.message })
    } finally {
      setLoading(false)
    }
  }

  const canSubmitForEmployee = (employeeId) => {
    if (user?.role === 'ADMIN' || user?.role === 'HR') {
      return true
    }
    
    // Employees can only submit for themselves
    // This would need proper user-employee mapping
    return true
  }

  const getMinDate = () => {
    const tomorrow = new Date()
    tomorrow.setDate(tomorrow.getDate() + 1)
    return tomorrow.toISOString().split('T')[0]
  }

  return (
    <div className="max-w-2xl mx-auto">
      <div className="bg-white shadow-sm rounded-lg">
        <div className="px-6 py-4 border-b border-gray-200">
          <h1 className="text-xl font-semibold text-gray-900">Submit Leave Request</h1>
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
              <p className="mt-1 text-sm text-gray-500">You can only submit leave requests for yourself</p>
            )}
            {errors.employeeId && (
              <p className="mt-1 text-sm text-red-600">{errors.employeeId}</p>
            )}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Leave Type *
            </label>
            <select
              name="leaveType"
              value={formData.leaveType}
              onChange={handleChange}
              className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                errors.leaveType ? 'border-red-300' : 'border-gray-300'
              }`}
            >
              {leaveRequestService.getLeaveTypes().map(type => (
                <option key={type.value} value={type.value}>
                  {type.label}
                </option>
              ))}
            </select>
            {errors.leaveType && (
              <p className="mt-1 text-sm text-red-600">{errors.leaveType}</p>
            )}
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Start Date *
              </label>
              <input
                type="date"
                name="startDate"
                value={formData.startDate}
                onChange={handleChange}
                min={getMinDate()}
                className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                  errors.startDate ? 'border-red-300' : 'border-gray-300'
                }`}
              />
              {errors.startDate && (
                <p className="mt-1 text-sm text-red-600">{errors.startDate}</p>
              )}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                End Date *
              </label>
              <input
                type="date"
                name="endDate"
                value={formData.endDate}
                onChange={handleChange}
                min={formData.startDate || getMinDate()}
                className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                  errors.endDate ? 'border-red-300' : 'border-gray-300'
                }`}
              />
              {errors.endDate && (
                <p className="mt-1 text-sm text-red-600">{errors.endDate}</p>
              )}
            </div>
          </div>

          {errors.dates && (
            <p className="text-sm text-red-600">{errors.dates}</p>
          )}

          {totalDays > 0 && (
            <div className="bg-blue-50 border border-blue-200 rounded-md p-4">
              <p className="text-blue-800 text-sm">
                <strong>Total Days:</strong> {totalDays} day{totalDays !== 1 ? 's' : ''}
              </p>
            </div>
          )}

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Reason *
            </label>
            <textarea
              name="reason"
              value={formData.reason}
              onChange={handleChange}
              rows={4}
              placeholder="Please provide a detailed reason for your leave request..."
              className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                errors.reason ? 'border-red-300' : 'border-gray-300'
              }`}
            />
            {errors.reason && (
              <p className="mt-1 text-sm text-red-600">{errors.reason}</p>
            )}
            <p className="mt-1 text-sm text-gray-500">
              {formData.reason.length}/500 characters (minimum 10 required)
            </p>
          </div>

          <div className="bg-yellow-50 border border-yellow-200 rounded-md p-4">
            <h4 className="text-sm font-medium text-yellow-800 mb-2">Important Notes:</h4>
            <ul className="text-sm text-yellow-700 space-y-1">
              <li>• Leave requests must be submitted at least 1 day in advance</li>
              <li>• Your manager or HR will review and approve/reject your request</li>
              <li>• You will be notified once your request is processed</li>
              <li>• Emergency leave requests should be discussed with your manager directly</li>
            </ul>
          </div>

          <div className="flex justify-end space-x-3 pt-6 border-t border-gray-200">
            <button
              type="button"
              onClick={() => navigate('/leave-requests')}
              className="px-4 py-2 text-gray-700 bg-gray-100 rounded-md hover:bg-gray-200 transition-colors"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading || totalDays <= 0}
              className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
              {loading ? 'Submitting...' : 'Submit Request'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default LeaveRequestForm