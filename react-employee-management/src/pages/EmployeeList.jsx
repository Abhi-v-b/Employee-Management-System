import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { employeeService } from '../services/employeeService'
import { departmentService } from '../services/departmentService'

const EmployeeList = () => {
  const { user } = useAuth()
  const [employees, setEmployees] = useState([])
  const [filteredEmployees, setFilteredEmployees] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [searchTerm, setSearchTerm] = useState('')
  const [departmentFilter, setDepartmentFilter] = useState('')
  const [departments, setDepartments] = useState([])

  useEffect(() => {
    loadEmployees()
    loadDepartments()
  }, [])

  useEffect(() => {
    filterEmployees()
  }, [employees, searchTerm, departmentFilter])

  const loadEmployees = async () => {
    try {
      setLoading(true)
      const data = await employeeService.getEmployees()
      setEmployees(data)
    } catch (err) {
      setError('Failed to load employees')
    } finally {
      setLoading(false)
    }
  }

  const loadDepartments = async () => {
    try {
      const data = await departmentService.getDepartments()
      setDepartments(data || [])
    } catch (err) {
      console.error('Failed to load departments for filter:', err)
    }
  }

  const filterEmployees = () => {
    let filtered = employees

    if (searchTerm) {
      filtered = filtered.filter(emp => 
        `${emp.firstName} ${emp.lastName}`.toLowerCase().includes(searchTerm.toLowerCase()) ||
        emp.email.toLowerCase().includes(searchTerm.toLowerCase())
      )
    }

    if (departmentFilter) {
      filtered = filtered.filter(emp => emp.departmentId === parseInt(departmentFilter))
    }

    setFilteredEmployees(filtered)
  }

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this employee?')) {
      try {
        await employeeService.deleteEmployee(id)
        const updatedEmployees = employees.filter(emp => emp.id !== id)
        setEmployees(updatedEmployees)
      } catch (err) {
        setError('Failed to delete employee')
      }
    }
  }

  const canCreateEmployee = () => {
    return ['ADMIN', 'HR', 'MANAGER'].includes(user?.role)
  }

  const canEditEmployee = () => {
    // MANAGER can edit employees (with some restrictions handled by backend)
    return ['ADMIN', 'HR', 'MANAGER'].includes(user?.role)
  }

  const canDeleteEmployee = () => {
    // Only ADMIN and HR can delete employees
    return ['ADMIN', 'HR'].includes(user?.role)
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
          <h1 className="text-2xl font-bold text-gray-900">Employees</h1>
          <p className="text-gray-600 mt-2">Manage employee records</p>
        </div>
        <div className="flex space-x-3">
          <button
            onClick={loadEmployees}
            className="btn btn-secondary"
            disabled={loading}
            title="Refresh employee list"
          >
            {loading ? '↻ Loading...' : '↻ Refresh'}
          </button>
          {canCreateEmployee() && (
            <Link to="/employees/new" className="btn btn-primary">
              Add Employee
            </Link>
          )}
        </div>
      </div>

      {error && (
        <div className="alert alert-error mb-6">
          {error}
        </div>
      )}

      {/* Search and Filter */}
      <div className="card mb-6">
        <div className="card-body">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div>
              <label htmlFor="search" className="block text-sm font-medium text-gray-700 mb-1">
                Search Employees
              </label>
              <input
                type="text"
                id="search"
                placeholder="Search by name or email..."
                className="form-control"
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />
            </div>
            <div>
              <label htmlFor="departmentFilter" className="block text-sm font-medium text-gray-700 mb-1">
                Filter by Department
              </label>
              <select
                id="departmentFilter"
                className="form-control"
                value={departmentFilter}
                onChange={(e) => setDepartmentFilter(e.target.value)}
              >
                <option value="">All Departments</option>
                {departments.map(dept => (
                  <option key={dept.id} value={dept.id}>
                    {dept.name}
                  </option>
                ))}
              </select>
            </div>
            <div className="flex items-end">
              <button
                onClick={() => {
                  setSearchTerm('')
                  setDepartmentFilter('')
                }}
                className="btn btn-secondary"
              >
                Clear Filters
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* Employee Table */}
      <div className="card">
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
                  Department
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Role
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Join Date
                </th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Actions
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {filteredEmployees.map((employee) => (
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
                    <div className="text-sm text-gray-900">{employee.departmentName || 'No Department'}</div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-blue-100 text-blue-800">
                      {employee.role}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                    {employee.joinDate ? new Date(employee.joinDate).toLocaleDateString() : 'N/A'}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                    <div className="flex justify-end space-x-2">
                      <Link
                        to={`/employees/${employee.id}`}
                        className="text-blue-600 hover:text-blue-900"
                      >
                        View
                      </Link>
                      {canEditEmployee() && (
                        <Link
                          to={`/employees/${employee.id}/edit`}
                          className="text-indigo-600 hover:text-indigo-900"
                        >
                          Edit
                        </Link>
                      )}
                      {canDeleteEmployee() && (
                        <button
                          onClick={() => handleDelete(employee.id)}
                          className="text-red-600 hover:text-red-900"
                        >
                          Delete
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        
        {filteredEmployees.length === 0 && employees.length > 0 && !loading && (
          <div className="text-center py-8">
            <p className="text-gray-600">No employees match your search criteria</p>
            <button
              onClick={() => {
                setSearchTerm('')
                setDepartmentFilter('')
              }}
              className="text-blue-600 hover:text-blue-800 mt-2"
            >
              Clear filters to see all employees
            </button>
          </div>
        )}

        {employees.length === 0 && !loading && (
          <div className="text-center py-8">
            <p className="text-gray-600">No employees found</p>
            {canCreateEmployee() && (
              <Link to="/employees/new" className="text-blue-600 hover:text-blue-800 mt-2 inline-block">
                Create your first employee
              </Link>
            )}
          </div>
        )}
      </div>
    </div>
  )
}

export default EmployeeList