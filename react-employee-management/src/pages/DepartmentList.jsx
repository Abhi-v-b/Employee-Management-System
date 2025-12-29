import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { departmentService } from '../services/departmentService'

const DepartmentList = () => {
  const { user } = useAuth()
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    loadDepartments()
  }, [])

  const loadDepartments = async () => {
    try {
      setLoading(true)
      const data = await departmentService.getDepartments()
      setDepartments(data)
    } catch (err) {
      setError('Failed to load departments')
    } finally {
      setLoading(false)
    }
  }

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this department?')) {
      try {
        await departmentService.deleteDepartment(id)
        setDepartments(departments.filter(dept => dept.id !== id))
      } catch (err) {
        setError('Failed to delete department')
      }
    }
  }

  const canManageDepartments = () => {
    return ['ADMIN', 'HR'].includes(user?.role)
  }

  const canViewDepartments = () => {
    return ['ADMIN', 'HR', 'MANAGER', 'EMPLOYEE'].includes(user?.role)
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
      {/* Page Header */}
      <div className="flex justify-between items-center mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Departments</h1>
          <p className="text-gray-600 mt-2">Manage department information</p>
        </div>
        <div className="flex space-x-3">
          <button
            onClick={loadDepartments}
            className="btn btn-secondary"
            disabled={loading}
            title="Refresh departments list"
          >
            {loading ? '↻ Loading...' : '↻ Refresh'}
          </button>
          {canManageDepartments() && (
            <Link to="/departments/new" className="btn btn-primary">
              Add Department
            </Link>
          )}
        </div>
      </div>

      {error && (
        <div className="alert alert-error mb-6">
          {error}
        </div>
      )}

      {/* Department Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {departments.map((department) => (
          <div key={department.id} className="card">
            <div className="card-body">
              <h3 className="text-lg font-semibold text-gray-900 mb-2">
                {department.name}
              </h3>
              <p className="text-gray-600 mb-4">
                {department.description || 'No description available'}
              </p>
              <div className="flex items-center justify-between">
                <span className="text-sm text-gray-500">
                  {department.employeeCount || 0} employees
                </span>
                <div className="flex space-x-2">
                  <Link
                    to={`/departments/${department.id}`}
                    className="text-blue-600 hover:text-blue-900 text-sm"
                  >
                    View
                  </Link>
                  {canManageDepartments() && (
                    <>
                      <Link
                        to={`/departments/${department.id}/edit`}
                        className="text-indigo-600 hover:text-indigo-900 text-sm"
                      >
                        Edit
                      </Link>
                      <button
                        onClick={() => handleDelete(department.id)}
                        className="text-red-600 hover:text-red-900 text-sm"
                      >
                        Delete
                      </button>
                    </>
                  )}
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>

      {departments.length === 0 && !loading && (
        <div className="text-center py-8">
          <p className="text-gray-600">No departments found</p>
          {canManageDepartments() && (
            <Link to="/departments/new" className="text-blue-600 hover:text-blue-800 mt-2 inline-block">
              Create your first department
            </Link>
          )}
        </div>
      )}
    </div>
  )
}

export default DepartmentList