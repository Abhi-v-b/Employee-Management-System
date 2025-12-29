import { useState, useEffect } from 'react'
import { useParams, Link } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { departmentService } from '../services/departmentService'

const DepartmentDetail = () => {
  const { id } = useParams()
  const { user } = useAuth()
  const [department, setDepartment] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    loadDepartment()
  }, [id])

  const loadDepartment = async () => {
    try {
      setLoading(true)
      const data = await departmentService.getDepartment(id)
      setDepartment(data)
    } catch (err) {
      setError('Failed to load department details')
    } finally {
      setLoading(false)
    }
  }

  const canEditDepartment = () => {
    return ['ADMIN', 'HR'].includes(user?.role)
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

  if (!department) {
    return (
      <div className="text-center py-8">
        <p className="text-gray-600">Department not found</p>
      </div>
    )
  }

  return (
    <div>
      {/* Page Header */}
      <div className="flex justify-between items-center mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">{department.name}</h1>
          <p className="text-gray-600 mt-2">Department Details</p>
        </div>
        <div className="flex space-x-3">
          <button
            onClick={loadDepartment}
            className="btn btn-secondary"
            disabled={loading}
            title="Refresh department data"
          >
            {loading ? '↻ Loading...' : '↻ Refresh'}
          </button>
          <Link to="/departments" className="btn btn-secondary">
            ← Back to List
          </Link>
          {canEditDepartment() && (
            <Link to={`/departments/${id}/edit`} className="btn btn-primary">
              Edit Department
            </Link>
          )}
        </div>
      </div>

      {/* Department Information */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        {/* Basic Information */}
        <div className="card">
          <div className="card-body">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Basic Information</h3>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-600">Department Name</label>
                <p className="text-gray-900">{department.name}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600">Description</label>
                <p className="text-gray-900">{department.description || 'No description provided'}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600">Total Employees</label>
                <p className="text-gray-900">{department.employeeCount || 0}</p>
              </div>
            </div>
          </div>
        </div>

        {/* Additional Information */}
        <div className="card">
          <div className="card-body">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Additional Information</h3>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-600">Department ID</label>
                <p className="text-gray-900">#{department.id}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600">Created Date</label>
                <p className="text-gray-900">
                  {department.createdAt ? new Date(department.createdAt).toLocaleDateString() : 'N/A'}
                </p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-600">Last Updated</label>
                <p className="text-gray-900">
                  {department.updatedAt ? new Date(department.updatedAt).toLocaleDateString() : 'N/A'}
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Employees in Department */}
      {department.employees && department.employees.length > 0 && (
        <div className="mt-8">
          <div className="card">
            <div className="card-body">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Employees in this Department</h3>
              <div className="overflow-x-auto">
                <table className="min-w-full divide-y divide-gray-200">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                        Name
                      </th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                        Email
                      </th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                        Role
                      </th>
                      <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                        Actions
                      </th>
                    </tr>
                  </thead>
                  <tbody className="bg-white divide-y divide-gray-200">
                    {department.employees.map((employee) => (
                      <tr key={employee.id} className="hover:bg-gray-50">
                        <td className="px-6 py-4 whitespace-nowrap">
                          <div className="text-sm font-medium text-gray-900">
                            {employee.firstName} {employee.lastName}
                          </div>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          <div className="text-sm text-gray-900">{employee.email}</div>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          <span className="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-blue-100 text-blue-800">
                            {employee.role}
                          </span>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                          <Link
                            to={`/employees/${employee.id}`}
                            className="text-blue-600 hover:text-blue-900"
                          >
                            View
                          </Link>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default DepartmentDetail