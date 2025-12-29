import { useState, useEffect } from 'react'
import { useParams, Link } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { employeeService } from '../services/employeeService'

const EmployeeDetail = () => {
  const { id } = useParams()
  const { user } = useAuth()
  const [employee, setEmployee] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    loadEmployee()
  }, [id])

  const loadEmployee = async () => {
    try {
      setLoading(true)
      const data = await employeeService.getEmployee(id)
      setEmployee(data)
    } catch (err) {
      setError('Failed to load employee details')
    } finally {
      setLoading(false)
    }
  }

  const canEditEmployee = () => {
    // MANAGER can edit employees (with backend restrictions)
    return ['ADMIN', 'HR', 'MANAGER'].includes(user?.role)
  }

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="loading-spinner h-8 w-8"></div>
      </div>
    )
  }

  if (error) {
    return (
      <div className="alert alert-error">
        {error}
      </div>
    )
  }

  if (!employee) {
    return (
      <div className="text-center py-8">
        <p className="text-gray-600">Employee not found</p>
      </div>
    )
  }

  return (
    <div>
      {/* Page Header */}
      <div className="flex justify-between items-center mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">
            {employee.firstName} {employee.lastName}
          </h1>
          <p className="text-gray-600 mt-2">Employee Details</p>
        </div>
        <div className="flex space-x-3">
          <button
            onClick={loadEmployee}
            className="btn btn-secondary"
            disabled={loading}
            title="Refresh employee data"
          >
            {loading ? '↻ Loading...' : '↻ Refresh'}
          </button>
          <Link to="/employees" className="btn btn-secondary">
            ← Back to List
          </Link>
          {canEditEmployee() && (
            <Link to={`/employees/${id}/edit`} className="btn btn-primary">
              Edit Employee
            </Link>
          )}
        </div>
      </div>

      {/* Employee Details */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        {/* Personal Information */}
        <div className="card">
          <div className="card-body">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Personal Information</h3>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-600">Full Name</label>
                <p className="text-gray-900">{employee.firstName} {employee.lastName}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600">Email</label>
                <p className="text-gray-900">{employee.email}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600">Phone</label>
                <p className="text-gray-900">{employee.phone || 'Not provided'}</p>
              </div>
            </div>
          </div>
        </div>

        {/* Employment Information */}
        <div className="card">
          <div className="card-body">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Employment Information</h3>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-600">Department</label>
                <p className="text-gray-900">{employee.departmentName || 'No Department'}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600">Role</label>
                <span className="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-blue-100 text-blue-800">
                  {employee.role}
                </span>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600">Manager</label>
                <p className="text-gray-900">
                  {employee.managerName || 'No manager assigned'}
                </p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600">Join Date</label>
                <p className="text-gray-900">
                  {employee.joinDate ? new Date(employee.joinDate).toLocaleDateString() : 'N/A'}
                </p>
              </div>
            </div>
          </div>
        </div>

        {/* Account Information */}
        {employee.username && (
          <div className="card">
            <div className="card-body">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Account Information</h3>
              <div className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-gray-600">Username</label>
                  <p className="text-gray-900">{employee.username}</p>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-600">Account Status</label>
                  <span className="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">
                    Active
                  </span>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Additional Information */}
        <div className="card">
          <div className="card-body">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Additional Information</h3>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-600">Employee ID</label>
                <p className="text-gray-900">#{employee.id}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600">Created Date</label>
                <p className="text-gray-900">
                  {employee.createdAt ? new Date(employee.createdAt).toLocaleDateString() : 'N/A'}
                </p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600">Last Updated</label>
                <p className="text-gray-900">
                  {employee.updatedAt ? new Date(employee.updatedAt).toLocaleDateString() : 'N/A'}
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default EmployeeDetail