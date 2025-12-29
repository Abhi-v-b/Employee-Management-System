import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { employeeService } from '../../services/employeeService'
import { attendanceService } from '../../services/attendanceService'
import { leaveRequestService } from '../../services/leaveRequestService'

const ManagerDashboard = ({ user }) => {
  const [stats, setStats] = useState({
    teamMembers: 0,
    todayAttendance: 0,
    pendingLeaveRequests: 0,
    teamAttendance: []
  })
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    loadDashboardData()
  }, [])

  const loadDashboardData = async () => {
    try {
      setLoading(true)
      
      // For managers, we would typically filter by their team
      // For now, we'll show all data but in a real app you'd filter by manager_id
      const employees = await employeeService.getEmployees()
      
      let todayAttendance = 0
      let pendingLeaveRequests = 0
      let teamAttendance = []

      try {
        const today = new Date().toISOString().split('T')[0]
        const attendanceData = await attendanceService.getAttendanceByDate(today)
        todayAttendance = attendanceData.length
        teamAttendance = attendanceData.slice(0, 5)
      } catch (error) {
        console.error('Failed to load attendance data:', error)
      }

      try {
        const leaveData = await leaveRequestService.getPendingLeaveRequests()
        pendingLeaveRequests = leaveData.length
      } catch (error) {
        console.error('Failed to load leave requests:', error)
      }

      setStats({
        teamMembers: (employees || []).length,
        todayAttendance,
        pendingLeaveRequests,
        teamAttendance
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
      {/* Manager Header */}
      <div className="mb-8">
        <h1 className="text-2xl font-bold text-gray-900">Manager Dashboard</h1>
        <p className="text-gray-600 mt-2">
          Welcome back, {user?.firstName}! 
          {user?.departmentName && ` Leading the ${user.departmentName} team.`}
        </p>
        {user?.email && (
          <p className="text-sm text-gray-500 mt-1">
            {user.email} • Manager since {user.joinDate ? new Date(user.joinDate).toLocaleDateString() : 'N/A'}
          </p>
        )}
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div className="card">
          <div className="card-body">
            <div className="flex items-center">
              <div className="flex-1">
                <p className="text-sm font-medium text-gray-600">Team Members</p>
                <p className="text-2xl font-bold text-gray-900">{stats.teamMembers}</p>
              </div>
              <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
                <svg className="w-6 h-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
                </svg>
              </div>
            </div>
          </div>
        </div>

        <div className="card">
          <div className="card-body">
            <div className="flex items-center">
              <div className="flex-1">
                <p className="text-sm font-medium text-gray-600">Today's Attendance</p>
                <p className="text-2xl font-bold text-gray-900">{stats.todayAttendance}</p>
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
                <p className="text-sm font-medium text-gray-600">Pending Leave Requests</p>
                <p className="text-2xl font-bold text-gray-900">{stats.pendingLeaveRequests}</p>
              </div>
              <div className="w-12 h-12 bg-yellow-100 rounded-lg flex items-center justify-center">
                <svg className="w-6 h-6 text-yellow-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Manager Quick Actions */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <div className="card">
          <div className="card-body">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Team Management</h3>
            <div className="space-y-3">
              <Link
                to="/employees"
                className="flex items-center p-3 rounded-lg hover:bg-gray-50 transition-colors"
              >
                <div className="w-10 h-10 bg-blue-100 rounded-lg flex items-center justify-center mr-3">
                  <svg className="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
                  </svg>
                </div>
                <div>
                  <p className="font-medium text-gray-900">My Team</p>
                  <p className="text-sm text-gray-600">View and manage team members</p>
                </div>
              </Link>

              <Link
                to="/attendance"
                className="flex items-center p-3 rounded-lg hover:bg-gray-50 transition-colors"
              >
                <div className="w-10 h-10 bg-green-100 rounded-lg flex items-center justify-center mr-3">
                  <svg className="w-5 h-5 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                </div>
                <div>
                  <p className="font-medium text-gray-900">Team Attendance</p>
                  <p className="text-sm text-gray-600">Monitor team attendance</p>
                </div>
              </Link>

              <Link
                to="/leave-requests"
                className="flex items-center p-3 rounded-lg hover:bg-gray-50 transition-colors"
              >
                <div className="w-10 h-10 bg-orange-100 rounded-lg flex items-center justify-center mr-3">
                  <svg className="w-5 h-5 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3a1 1 0 011-1h6a1 1 0 011 1v4h3a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2V9a2 2 0 012-2h3z" />
                  </svg>
                </div>
                <div>
                  <p className="font-medium text-gray-900">Leave Requests</p>
                  <p className="text-sm text-gray-600">Approve team leave requests</p>
                </div>
              </Link>

              <Link
                to="/departments"
                className="flex items-center p-3 rounded-lg hover:bg-gray-50 transition-colors"
              >
                <div className="w-10 h-10 bg-purple-100 rounded-lg flex items-center justify-center mr-3">
                  <svg className="w-5 h-5 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
                  </svg>
                </div>
                <div>
                  <p className="font-medium text-gray-900">Department Overview</p>
                  <p className="text-sm text-gray-600">View department information</p>
                </div>
              </Link>
            </div>
          </div>
        </div>

        {/* Team Attendance Today */}
        <div className="card">
          <div className="card-body">
            <div className="flex justify-between items-center mb-4">
              <h3 className="text-lg font-semibold text-gray-900">Today's Team Attendance</h3>
              <Link to="/attendance" className="text-blue-600 hover:text-blue-800 text-sm">
                View all
              </Link>
            </div>
            <div className="space-y-3">
              {stats.teamAttendance.length > 0 ? (
                stats.teamAttendance.map((attendance) => (
                  <div key={attendance.id} className="flex items-center justify-between">
                    <div className="flex items-center">
                      <div className="w-8 h-8 bg-gray-200 rounded-full flex items-center justify-center mr-3">
                        <span className="text-xs font-medium text-gray-600">
                          {attendance.employeeName?.[0] || 'E'}
                        </span>
                      </div>
                      <div>
                        <p className="font-medium text-gray-900">
                          {attendance.employeeName || 'Unknown Employee'}
                        </p>
                        <p className="text-sm text-gray-600">
                          {attendance.checkInTime} - {attendance.checkOutTime || 'Not checked out'}
                        </p>
                      </div>
                    </div>
                    <span className={`px-2 py-1 text-xs font-medium rounded-full ${
                      attendance.status === 'PRESENT' ? 'bg-green-100 text-green-800' :
                      attendance.status === 'LATE' ? 'bg-yellow-100 text-yellow-800' :
                      attendance.status === 'ABSENT' ? 'bg-red-100 text-red-800' :
                      'bg-blue-100 text-blue-800'
                    }`}>
                      {attendance.status}
                    </span>
                  </div>
                ))
              ) : (
                <p className="text-gray-500 text-sm">No attendance records for today</p>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default ManagerDashboard