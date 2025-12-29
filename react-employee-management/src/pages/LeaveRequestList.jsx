import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { leaveRequestService } from '../services/leaveRequestService'
import { employeeService } from '../services/employeeService'

const LeaveRequestList = () => {
  const { user } = useAuth()
  const [leaveRequests, setLeaveRequests] = useState([])
  const [employees, setEmployees] = useState([])
  const [loading, setLoading] = useState(true)
  const [filters, setFilters] = useState({
    employeeId: '',
    status: ''
  })
  const [processingId, setProcessingId] = useState(null)

  useEffect(() => {
    loadData()
  }, [])

  useEffect(() => {
    loadLeaveRequests()
  }, [filters])

  useEffect(() => {
    loadData()
  }, [])

  useEffect(() => {
    loadLeaveRequests()
  }, [filters])

  const loadData = async () => {
    try {
      setLoading(true)
      const [leaveRequestsData, employeesData] = await Promise.all([
        leaveRequestService.getLeaveRequests(filters),
        employeeService.getEmployees()
      ])
      
      setLeaveRequests(leaveRequestsData)
      setEmployees(employeesData || [])
      
      // If user is an employee, set filter to show only their requests
      if (user?.role === 'EMPLOYEE') {
        const currentEmployeeId = user.id || '1' // Fallback for demo
        setFilters(prev => ({
          ...prev,
          employeeId: currentEmployeeId.toString()
        }))
      }
    } catch (error) {
      console.error('Failed to load data:', error)
      setLeaveRequests([])
      setEmployees([])
    } finally {
      setLoading(false)
    }
  }

  const loadLeaveRequests = async () => {
    try {
      const data = await leaveRequestService.getLeaveRequests(filters)
      setLeaveRequests(data)
    } catch (error) {
      console.error('Failed to load leave requests:', error)
      setLeaveRequests([])
    }
  }

  const handleFilterChange = (e) => {
    const { name, value } = e.target
    setFilters(prev => ({
      ...prev,
      [name]: value
    }))
  }

  const handleProcessRequest = async (id, status, comments = '') => {
    try {
      setProcessingId(id)
      await leaveRequestService.processLeaveRequest(id, status, comments)
      await loadLeaveRequests()
    } catch (error) {
      console.error('Failed to process leave request:', error)
      alert('Failed to process leave request: ' + error.message)
    } finally {
      setProcessingId(null)
    }
  }

  const handleCancelRequest = async (id) => {
    if (!confirm('Are you sure you want to cancel this leave request?')) {
      return
    }

    try {
      setProcessingId(id)
      await leaveRequestService.cancelLeaveRequest(id)
      await loadLeaveRequests()
    } catch (error) {
      console.error('Failed to cancel leave request:', error)
      alert('Failed to cancel leave request: ' + error.message)
    } finally {
      setProcessingId(null)
    }
  }

  const canProcessRequest = (request) => {
    if (user?.role === 'ADMIN' || user?.role === 'HR') {
      return true
    }
    
    if (user?.role === 'MANAGER') {
      // In a real app, you'd check if the employee reports to this manager
      return true
    }
    
    return false
  }

  const canCancelRequest = (request) => {
    // Admin/HR can cancel any request
    if (user?.role === 'ADMIN' || user?.role === 'HR') {
      return true
    }
    
    // Employees can cancel their own pending or approved requests
    if (user?.role === 'EMPLOYEE') {
      // For demo purposes, assume user ID matches employee ID
      const currentEmployeeId = user.id || '1'
      return (request.employee?.id?.toString() === currentEmployeeId.toString() || 
              request.employeeId?.toString() === currentEmployeeId.toString()) &&
             (request.status === 'PENDING' || request.status === 'APPROVED')
    }
    
    // Managers can cancel requests from their team
    if (user?.role === 'MANAGER') {
      return request.status === 'PENDING' || request.status === 'APPROVED'
    }
    
    return false
  }

  const getEmployeeName = (employeeId) => {
    const employee = employees.find(emp => emp.id === employeeId)
    return employee ? `${employee.firstName} ${employee.lastName}` : 'Unknown'
  }

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold text-gray-900">Leave Requests</h1>
        <Link
          to="/leave-requests/new"
          className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 transition-colors"
        >
          Submit Leave Request
        </Link>
      </div>

      {/* Filters */}
      <div className="bg-white p-4 rounded-lg shadow-sm border">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Employee
            </label>
            <select
              name="employeeId"
              value={filters.employeeId}
              onChange={handleFilterChange}
              disabled={user?.role === 'EMPLOYEE'}
              className={`w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                user?.role === 'EMPLOYEE' ? 'bg-gray-100 cursor-not-allowed' : ''
              }`}
            >
              {user?.role === 'EMPLOYEE' ? (
                <option value={filters.employeeId}>Your Leave Requests</option>
              ) : (
                <>
                  <option value="">All Employees</option>
                  {employees.map(employee => (
                    <option key={employee.id} value={employee.id}>
                      {employee.firstName} {employee.lastName}
                    </option>
                  ))}
                </>
              )}
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Status
            </label>
            <select
              name="status"
              value={filters.status}
              onChange={handleFilterChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="">All Statuses</option>
              <option value="PENDING">Pending</option>
              <option value="APPROVED">Approved</option>
              <option value="REJECTED">Rejected</option>
              <option value="CANCELLED">Cancelled</option>
            </select>
          </div>
          <div className="flex items-end">
            <button
              onClick={loadLeaveRequests}
              className="w-full bg-gray-600 text-white px-4 py-2 rounded-md hover:bg-gray-700 transition-colors"
            >
              Apply Filters
            </button>
          </div>
        </div>
      </div>

      {/* Leave Requests */}
      <div className="bg-white shadow-sm rounded-lg overflow-hidden">
        {leaveRequests.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-gray-500 text-lg">No leave requests found</p>
            <p className="text-gray-400 mt-2">Try adjusting your filters</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Employee
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Leave Type
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Dates
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Days
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Status
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Reason
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {leaveRequests.map((request) => (
                  <tr key={request.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm font-medium text-gray-900">
                        {request.employee ? 
                          `${request.employee.firstName} ${request.employee.lastName}` : 
                          getEmployeeName(request.employeeId)
                        }
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                      {leaveRequestService.formatLeaveType(request.leaveType)}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                      <div>
                        {leaveRequestService.formatDate(request.startDate)} - 
                        {leaveRequestService.formatDate(request.endDate)}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                      {request.totalDays}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={`inline-flex px-2 py-1 text-xs font-semibold rounded-full ${leaveRequestService.getStatusColor(request.status)}`}>
                        {leaveRequestService.formatStatus(request.status)}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-900 max-w-xs truncate">
                      {request.reason || '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium space-x-2">
                      {request.status === 'PENDING' && canProcessRequest(request) && (
                        <>
                          <button
                            onClick={() => handleProcessRequest(request.id, 'APPROVED')}
                            disabled={processingId === request.id}
                            className="text-green-600 hover:text-green-900 disabled:opacity-50"
                          >
                            Approve
                          </button>
                          <button
                            onClick={() => handleProcessRequest(request.id, 'REJECTED')}
                            disabled={processingId === request.id}
                            className="text-red-600 hover:text-red-900 disabled:opacity-50"
                          >
                            Reject
                          </button>
                        </>
                      )}
                      {canCancelRequest(request) && (request.status === 'PENDING' || request.status === 'APPROVED') && (
                        <button
                          onClick={() => handleCancelRequest(request.id)}
                          disabled={processingId === request.id}
                          className="text-gray-600 hover:text-gray-900 disabled:opacity-50"
                        >
                          Cancel
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Summary */}
      {leaveRequests.length > 0 && (
        <div className="bg-white p-4 rounded-lg shadow-sm border">
          <h3 className="text-lg font-medium text-gray-900 mb-2">Summary</h3>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-center">
            {['PENDING', 'APPROVED', 'REJECTED', 'CANCELLED'].map(status => {
              const count = leaveRequests.filter(request => request.status === status).length
              return (
                <div key={status} className="bg-gray-50 p-3 rounded-lg">
                  <div className="text-2xl font-bold text-gray-900">{count}</div>
                  <div className="text-sm text-gray-600">{leaveRequestService.formatStatus(status)}</div>
                </div>
              )
            })}
          </div>
        </div>
      )}
    </div>
  )
}

export default LeaveRequestList