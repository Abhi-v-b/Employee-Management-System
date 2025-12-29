import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { attendanceService } from '../services/attendanceService'
import { employeeService } from '../services/employeeService'

const AttendanceList = () => {
  const { user } = useAuth()
  const [attendanceRecords, setAttendanceRecords] = useState([])
  const [employees, setEmployees] = useState([])
  const [loading, setLoading] = useState(true)
  const [filters, setFilters] = useState({
    startDate: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0], // Last 30 days
    endDate: new Date().toISOString().split('T')[0],
    employeeId: ''
  })

  useEffect(() => {
    loadData()
  }, [])

  useEffect(() => {
    loadAttendanceRecords()
  }, [filters])

  useEffect(() => {
    loadData()
  }, [])

  useEffect(() => {
    loadAttendanceRecords()
  }, [filters])

  const loadData = async () => {
    try {
      setLoading(true)
      const [attendanceData, employeesData] = await Promise.all([
        attendanceService.getAttendanceRecords(filters),
        employeeService.getEmployees()
      ])
      
      setAttendanceRecords(attendanceData)
      setEmployees(employeesData || [])
      
      // If user is an employee, set filter to show only their records
      if (user?.role === 'EMPLOYEE') {
        const currentEmployeeId = user.id || '1' // Fallback for demo
        setFilters(prev => ({
          ...prev,
          employeeId: currentEmployeeId.toString()
        }))
      }
    } catch (error) {
      console.error('Failed to load data:', error)
      setAttendanceRecords([])
      setEmployees([])
    } finally {
      setLoading(false)
    }
  }

  const loadAttendanceRecords = async () => {
    try {
      const data = await attendanceService.getAttendanceRecords(filters)
      setAttendanceRecords(data)
    } catch (error) {
      console.error('Failed to load attendance records:', error)
      setAttendanceRecords([])
    }
  }

  const handleFilterChange = (e) => {
    const { name, value } = e.target
    setFilters(prev => ({
      ...prev,
      [name]: value
    }))
  }

  const getEmployeeName = (employeeId) => {
    const employee = employees.find(emp => emp.id === employeeId)
    return employee ? `${employee.firstName} ${employee.lastName}` : 'Unknown'
  }

  const canMarkAttendance = () => {
    return user?.role === 'ADMIN' || user?.role === 'HR' || user?.role === 'MANAGER'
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
        <h1 className="text-2xl font-bold text-gray-900">Attendance Records</h1>
        {canMarkAttendance() && (
          <Link
            to="/attendance/mark"
            className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 transition-colors"
          >
            Mark Attendance
          </Link>
        )}
      </div>

      {/* Filters */}
      <div className="bg-white p-4 rounded-lg shadow-sm border">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Start Date
            </label>
            <input
              type="date"
              name="startDate"
              value={filters.startDate}
              onChange={handleFilterChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              End Date
            </label>
            <input
              type="date"
              name="endDate"
              value={filters.endDate}
              onChange={handleFilterChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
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
                <option value={filters.employeeId}>Your Attendance</option>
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
          <div className="flex items-end">
            <button
              onClick={loadAttendanceRecords}
              className="w-full bg-gray-600 text-white px-4 py-2 rounded-md hover:bg-gray-700 transition-colors"
            >
              Apply Filters
            </button>
          </div>
        </div>
      </div>

      {/* Attendance Records */}
      <div className="bg-white shadow-sm rounded-lg overflow-hidden">
        {attendanceRecords.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-gray-500 text-lg">No attendance records found</p>
            <p className="text-gray-400 mt-2">Try adjusting your filters or date range</p>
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
                    Date
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Status
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Check In
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Check Out
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Notes
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {attendanceRecords.map((record) => (
                  <tr key={record.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm font-medium text-gray-900">
                        {record.employee ? 
                          `${record.employee.firstName} ${record.employee.lastName}` : 
                          getEmployeeName(record.employeeId)
                        }
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                      {new Date(record.date).toLocaleDateString()}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={`inline-flex px-2 py-1 text-xs font-semibold rounded-full ${attendanceService.getStatusColor(record.status)}`}>
                        {attendanceService.formatStatus(record.status)}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                      {record.checkInTime || '-'}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                      {record.checkOutTime || '-'}
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-900 max-w-xs truncate">
                      {record.notes || '-'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Summary */}
      {attendanceRecords.length > 0 && (
        <div className="bg-white p-4 rounded-lg shadow-sm border">
          <h3 className="text-lg font-medium text-gray-900 mb-2">Summary</h3>
          <div className="grid grid-cols-2 md:grid-cols-5 gap-4 text-center">
            {attendanceService.getAttendanceStatuses().map(status => {
              const count = attendanceRecords.filter(record => record.status === status.value).length
              return (
                <div key={status.value} className="bg-gray-50 p-3 rounded-lg">
                  <div className="text-2xl font-bold text-gray-900">{count}</div>
                  <div className="text-sm text-gray-600">{status.label}</div>
                </div>
              )
            })}
          </div>
        </div>
      )}
    </div>
  )
}

export default AttendanceList