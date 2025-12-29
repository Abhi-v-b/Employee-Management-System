import { useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { ChevronDownIcon } from '@heroicons/react/24/outline'

const Navbar = () => {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [dropdownOpen, setDropdownOpen] = useState(false)

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const getDashboardLink = () => {
    switch (user?.role) {
      case 'ADMIN':
        return '/dashboard'
      case 'HR':
        return '/dashboard'
      case 'MANAGER':
        return '/dashboard'
      default:
        return '/dashboard'
    }
  }

  const canAccessDepartments = () => {
    // All roles can view departments, but only ADMIN/HR can manage them
    return ['ADMIN', 'HR', 'MANAGER', 'EMPLOYEE'].includes(user?.role)
  }

  const canAccessActivityLogs = () => {
    return ['ADMIN', 'HR'].includes(user?.role)
  }

  const isActive = (path) => {
    return location.pathname === path || location.pathname.startsWith(path + '/')
  }

  return (
    <nav className="bg-white shadow-lg">
      <div className="container mx-auto px-4">
        <div className="flex justify-between items-center h-16">
          <Link to={getDashboardLink()} className="text-xl font-bold text-gray-800">
            Employee Management
          </Link>

          <div className="flex items-center space-x-6">
            <Link
              to={getDashboardLink()}
              className={`px-3 py-2 rounded-md text-sm font-medium ${
                isActive('/dashboard')
                  ? 'text-blue-600 bg-blue-50'
                  : 'text-gray-700 hover:text-blue-600'
              }`}
            >
              Dashboard
            </Link>

            <Link
              to="/employees"
              className={`px-3 py-2 rounded-md text-sm font-medium ${
                isActive('/employees')
                  ? 'text-blue-600 bg-blue-50'
                  : 'text-gray-700 hover:text-blue-600'
              }`}
            >
              Employees
            </Link>

            {canAccessDepartments() && (
              <Link
                to="/departments"
                className={`px-3 py-2 rounded-md text-sm font-medium ${
                  isActive('/departments')
                    ? 'text-blue-600 bg-blue-50'
                    : 'text-gray-700 hover:text-blue-600'
                }`}
              >
                Departments
              </Link>
            )}

            <Link
              to="/attendance"
              className={`px-3 py-2 rounded-md text-sm font-medium ${
                isActive('/attendance')
                  ? 'text-blue-600 bg-blue-50'
                  : 'text-gray-700 hover:text-blue-600'
              }`}
            >
              Attendance
            </Link>

            <Link
              to="/leave-requests"
              className={`px-3 py-2 rounded-md text-sm font-medium ${
                isActive('/leave-requests')
                  ? 'text-blue-600 bg-blue-50'
                  : 'text-gray-700 hover:text-blue-600'
              }`}
            >
              Leave Requests
            </Link>

            {canAccessActivityLogs() && (
              <Link
                to="/activity-logs"
                className={`px-3 py-2 rounded-md text-sm font-medium ${
                  isActive('/activity-logs')
                    ? 'text-blue-600 bg-blue-50'
                    : 'text-gray-700 hover:text-blue-600'
                }`}
              >
                Activity Logs
              </Link>
            )}

            <div className="relative">
              <button
                onClick={() => setDropdownOpen(!dropdownOpen)}
                className="flex items-center space-x-2 text-gray-700 hover:text-blue-600 px-3 py-2 rounded-md text-sm font-medium"
              >
                <div className="flex items-center space-x-2">
                  <div className="w-8 h-8 bg-blue-100 rounded-full flex items-center justify-center">
                    <span className="text-sm font-medium text-blue-600">
                      {user?.firstName?.[0]}{user?.lastName?.[0]}
                    </span>
                  </div>
                  <div className="text-left">
                    <div className="text-sm font-medium">{user?.firstName} {user?.lastName}</div>
                    <div className="text-xs text-gray-500">{user?.role}</div>
                  </div>
                </div>
                <ChevronDownIcon className="h-4 w-4" />
              </button>

              {dropdownOpen && (
                <div className="absolute right-0 mt-2 w-64 bg-white rounded-md shadow-lg py-1 z-50">
                  <div className="px-4 py-3 border-b border-gray-100">
                    <p className="text-sm font-medium text-gray-900">{user?.firstName} {user?.lastName}</p>
                    <p className="text-xs text-gray-500">{user?.role} • {user?.username}</p>
                    {user?.email && (
                      <p className="text-xs text-gray-500 mt-1">{user.email}</p>
                    )}
                    {user?.departmentName && (
                      <p className="text-xs text-gray-500">{user.departmentName}</p>
                    )}
                  </div>
                  <Link
                    to="/profile"
                    className="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-100"
                    onClick={() => setDropdownOpen(false)}
                  >
                    View Profile
                  </Link>
                  <button
                    onClick={handleLogout}
                    className="block w-full text-left px-4 py-2 text-sm text-gray-700 hover:bg-gray-100"
                  >
                    Logout
                  </button>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </nav>
  )
}

export default Navbar