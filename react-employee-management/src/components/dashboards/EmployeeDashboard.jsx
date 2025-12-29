import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { attendanceService } from '../../services/attendanceService'
import { leaveRequestService } from '../../services/leaveRequestService'

const EmployeeDashboard = ({ user }) => {
  const [stats, setStats] = useState({
    myAttendanceThisMonth: 0,
    myLeaveRequests: 0,
    recentAttendance: [],
    recentLeaveRequests: []
  })
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    loadDashboardData()
  }, [])

  const loadDashboardData = async () => {
    try {
      setLoading(true)
      
      // For employees, we would typically filter by their user ID
      // For now, we'll show sample data
      let myAttendanceThisMonth = 0
      let myLeaveRequests = 0
      let recentAttendance = []
      let recentLeaveRequests = []

      try {
        // In a real app, you'd filter by employee ID
        const today = new Date().toISOString().split('T')[0]
        const attendanceData = await attendanceService.getAttendanceByDate(today)
        myAttendanceThisMonth = attendanceData.length
        recentAttendance = attendanceData.slice(0, 5)
      } catch (error) {
        console.error('Failed to load attendance data:', error)
      }

      try {
        // In a real app, you'd filter by employee ID
        const leaveData = await leaveRequestService.getPendingLeaveRequests()
        myLeaveRequests = leaveData.length
        recentLeaveRequests = leaveData.slice(0, 3)
      } catch (error) {
        console.error('Failed to load leave requests:', error)
      }

      setStats({
        myAttendanceThisMonth,
        myLeaveRequests,
        recentAttendance,
        recentLeaveRequests
      })
    } catch (error) {
      console.error('Failed to load dashboard data:', error)
    } finally {
      setLoading(false)
    }
  }

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="loading-spinner h-8 w-8"></div>
      </div>
    )
  }

  return (
    <div>
      {/* Employee Header */}
      <div className="mb-8">
        <h1 className="text-2xl font-bold text-gray-900">Employee Dashboard</h1>
        <p className="text-gray-600 mt-2">
          Welcome back, {user?.firstName}! 
          {user?.departmentName && ` You're part of the ${user.departmentName} team.`}
        </p>
        {user?.email && (
          <p className="text-sm text-gray-500 mt-1">
            {user.email} • Joined {user.joinDate ? new Date(user.joinDate).toLocaleDateString() : 'N/A'}
          </p>
        )}
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
        <div className="card">
          <div className="card-body">
            <div className="flex items-center">
              <div className="flex-1">
                <p className="text-sm font-medium text-gray-600">My Attendance This Month</p>
                <p className="text-2xl font-bold text-gray-900">{stats.myAttendanceThisMonth}</p>
              </div>
              <div className="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center">
                <svg className="w-6 h-6 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
            </div>
          </div>
        </div>

        <div className="card">
          <div className="card-body">
            <div className="flex items-center">
              <div className="flex-1">
                <p className="text-sm font-medium text-gray-600">My Leave Requests</p>
                <p className="text-2xl font-bold text-gray-900">{stats.myLeaveRequests}</p>
              </div>
              <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
                <svg className="w-6 h-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3a1 1 0 011-1h6a1 1 0 011 1v4h3a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2V9a2 2 0 012-2h3z" />
                </svg>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Employee Quick Actions */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <div className="card">
          <div className="card-body">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">My Actions</h3>
            <div className="space-y-3">
              <Link
                to="/attendance/mark"
                className="flex items-center p-3 rounded-lg hover:bg-gray-50 transition-colors"
              >
                <div className="w-10 h-10 bg-green-100 rounded-lg flex items-center justify-center mr-3">
                  <svg className="w-5 h-5 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                </div>
                <div>
                  <p className="font-medium text-gray-900">Mark Attendance</p>
                  <p className="text-sm text-gray-600">Check in/out for today</p>
                </div>
              </Link>

              <Link
                to="/attendance"
                className="flex items-center p-3 rounded-lg hover:bg-gray-50 transition-colors"
              >
                <div className="w-10 h-10 bg-blue-100 rounded-lg flex items-center justify-center mr-3">
                  <svg className="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
                  </svg>
                </div>
                <div>
                  <p className="font-medium text-gray-900">My Attendance History</p>
                  <p className="text-sm text-gray-600">View my attendance records</p>
                </div>
              </Link>

              <Link
                to="/leave-requests/new"
                className="flex items-center p-3 rounded-lg hover:bg-gray-50 transition-colors"
              >
                <div className="w-10 h-10 bg-orange-100 rounded-lg flex items-center justify-center mr-3">
                  <svg className="w-5 h-5 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                  </svg>
                </div>
                <div>
                  <p className="font-medium text-gray-900">Request Leave</p>
                  <p className="text-sm text-gray-600">Submit a new leave request</p>
                </div>
              </Link>

              <Link
                to="/leave-requests"
                className="flex items-center p-3 rounded-lg hover:bg-gray-50 transition-colors"
              >
                <div className="w-10 h-10 bg-purple-100 rounded-lg flex items-center justify-center mr-3">
                  <svg className="w-5 h-5 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3a1 1 0 011-1h6a1 1 0 011 1v4h3a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2V9a2 2 0 012-2h3z" />
                  </svg>
                </div>
                <div>
                  <p className="font-medium text-gray-900">My Leave Requests</p>
                  <p className="text-sm text-gray-600">View my leave request history</p>
                </div>
              </Link>
            </div>
          </div>
        </div>

        {/* Recent Leave Requests */}
        <div className="card">
          <div className="card-body">
            <div className="flex justify-between items-center mb-4">
              <h3 className="text-lg font-semibold text-gray-900">My Recent Leave Requests</h3>
              <Link to="/leave-requests" className="text-blue-600 hover:text-blue-800 text-sm">
                View all
              </Link>
            </div>
            <div className="space-y-3">
              {stats.recentLeaveRequests.length > 0 ? (
                stats.recentLeaveRequests.map((request) => (
                  <div key={request.id} className="p-3 bg-gray-50 rounded-lg">
                    <div className="flex justify-between items-start mb-2">
                      <p className="font-medium text-gray-900">{request.leaveType}</p>
                      <span className={`px-2 py-1 text-xs font-medium rounded-full ${
                        request.status === 'APPROVED' ? 'bg-green-100 text-green-800' :
                        request.status === 'REJECTED' ? 'bg-red-100 text-red-800' :
                        'bg-yellow-100 text-yellow-800'
                      }`}>
                        {request.status}
                      </span>
                    </div>
                    <p className="text-sm text-gray-600">
                      {new Date(request.startDate).toLocaleDateString()} - {new Date(request.endDate).toLocaleDateString()}
                    </p>
                    <p className="text-sm text-gray-600">{request.totalDays} day(s)</p>
                    {request.reason && (
                      <p className="text-xs text-gray-500 mt-1">{request.reason}</p>
                    )}
                  </div>
                ))
              ) : (
                <div className="text-center py-8">
                  <svg className="w-12 h-12 text-gray-400 mx-auto mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3a1 1 0 011-1h6a1 1 0 011 1v4h3a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2V9a2 2 0 012-2h3z" />
                  </svg>
                  <p className="text-gray-500 text-sm">No leave requests yet</p>
                  <Link 
                    to="/leave-requests/new" 
                    className="text-blue-600 hover:text-blue-800 text-sm mt-2 inline-block"
                  >
                    Submit your first request
                  </Link>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default EmployeeDashboard