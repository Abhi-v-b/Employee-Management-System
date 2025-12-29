import { useState, useEffect } from 'react'
import { useNavigate, useParams, Link } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { employeeService } from '../services/employeeService'
import { departmentService } from '../services/departmentService'

const EmployeeForm = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user } = useAuth()
  const isEdit = !!id

  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    departmentId: '',
    role: '',
    managerId: '',
    joinDate: '',
    username: '',
    password: '',
    createUserAccount: true
  })

  const [departments, setDepartments] = useState([])
  const [managers, setManagers] = useState([])
  const [errors, setErrors] = useState({})
  const [loading, setLoading] = useState(false)
  const [departmentsLoading, setDepartmentsLoading] = useState(false)
  const [managersLoading, setManagersLoading] = useState(false)
  const [success, setSuccess] = useState('')
  const [generalError, setGeneralError] = useState('')

  useEffect(() => {
    loadDepartments()
    loadManagers()
    
    if (isEdit) {
      loadEmployee()
    }
  }, [id, isEdit])

  const loadDepartments = async () => {
    try {
      setDepartmentsLoading(true)
      const data = await departmentService.getDepartments()
      setDepartments(data || [])
    } catch (error) {
      console.error('Failed to load departments:', error)
      setDepartments([])
      // Show a brief error message
      setGeneralError('Failed to load departments. Please try refreshing.')
      setTimeout(() => setGeneralError(''), 3000)
    } finally {
      setDepartmentsLoading(false)
    }
  }

  const loadManagers = async () => {
    try {
      setManagersLoading(true)
      const data = await employeeService.getManagers()
      setManagers(data || [])
    } catch (error) {
      console.error('Failed to load managers:', error)
      setManagers([])
    } finally {
      setManagersLoading(false)
    }
  }

  const loadEmployee = async () => {
    try {
      const employee = await employeeService.getEmployee(id)
      setFormData({
        firstName: employee.firstName || '',
        lastName: employee.lastName || '',
        email: employee.email || '',
        phone: employee.phone || '',
        departmentId: employee.departmentId || '',
        role: employee.role || '',
        managerId: employee.managerId || '',
        joinDate: employee.joinDate ? employee.joinDate.split('T')[0] : '',
        username: employee.username || '',
        password: '',
        createUserAccount: !!employee.username
      })
    } catch (error) {
      setGeneralError('Failed to load employee data')
    }
  }

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value
    }))
    
    // Clear error when user starts typing
    if (errors[name]) {
      setErrors(prev => ({ ...prev, [name]: '' }))
    }
  }

  const validateForm = () => {
    const newErrors = {}

    if (!formData.firstName.trim()) {
      newErrors.firstName = 'First name is required'
    }

    if (!formData.lastName.trim()) {
      newErrors.lastName = 'Last name is required'
    }

    if (!formData.email.trim()) {
      newErrors.email = 'Email is required'
    } else if (!/\S+@\S+\.\S+/.test(formData.email)) {
      newErrors.email = 'Email is invalid'
    }

    if (!formData.departmentId) {
      newErrors.departmentId = 'Department is required'
    }

    if (!formData.role) {
      newErrors.role = 'Role is required'
    }

    if (!formData.joinDate) {
      newErrors.joinDate = 'Join date is required'
    }

    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setGeneralError('')
    setSuccess('')

    if (!validateForm()) {
      return
    }

    setLoading(true)

    try {
      const submitData = { ...formData }
      
      // Remove password field if empty in edit mode
      if (isEdit && !submitData.password) {
        delete submitData.password
      }

      if (isEdit) {
        await employeeService.updateEmployee(id, submitData)
        setSuccess('Employee updated successfully')
      } else {
        await employeeService.createEmployee(submitData)
        setSuccess('Employee created successfully')
      }

      setTimeout(() => {
        navigate('/employees')
      }, 1500)
    } catch (error) {
      setGeneralError(error.response?.data?.message || 'Failed to save employee')
    } finally {
      setLoading(false)
    }
  }

  const canManageUserAccounts = () => {
    return ['ADMIN', 'HR'].includes(user?.role)
  }

  return (
    <div>
      {/* Page Header */}
      <div className="flex justify-between items-center mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">
            {isEdit ? 'Edit Employee' : 'Add Employee'}
          </h1>
          <p className="text-gray-600 mt-2">
            {isEdit ? 'Update employee information' : 'Create a new employee record'}
          </p>
        </div>
        <Link to="/employees" className="btn btn-secondary">
          ← Back to List
        </Link>
      </div>

      {/* Employee Form */}
      <div className="card">
        <form onSubmit={handleSubmit}>
          <div className="card-body">
            {/* General Error Message */}
            {generalError && (
              <div className="alert alert-error mb-6">
                {generalError}
              </div>
            )}
            
            {/* Success Message */}
            {success && (
              <div className="alert alert-success mb-6">
                {success}
              </div>
            )}

            {/* Personal Information Section */}
            <div className="mb-8">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Personal Information</h3>
              
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {/* First Name */}
                <div className="form-group">
                  <label htmlFor="firstName">First Name *</label>
                  <input
                    type="text"
                    id="firstName"
                    name="firstName"
                    required
                    maxLength="50"
                    className="form-control"
                    value={formData.firstName}
                    onChange={handleChange}
                  />
                  {errors.firstName && (
                    <span className="error-message">{errors.firstName}</span>
                  )}
                </div>
                
                {/* Last Name */}
                <div className="form-group">
                  <label htmlFor="lastName">Last Name *</label>
                  <input
                    type="text"
                    id="lastName"
                    name="lastName"
                    required
                    maxLength="50"
                    className="form-control"
                    value={formData.lastName}
                    onChange={handleChange}
                  />
                  {errors.lastName && (
                    <span className="error-message">{errors.lastName}</span>
                  )}
                </div>
                
                {/* Email */}
                <div className="form-group">
                  <label htmlFor="email">Email Address *</label>
                  <input
                    type="email"
                    id="email"
                    name="email"
                    required
                    maxLength="100"
                    className="form-control"
                    value={formData.email}
                    onChange={handleChange}
                  />
                  {errors.email && (
                    <span className="error-message">{errors.email}</span>
                  )}
                </div>
                
                {/* Phone */}
                <div className="form-group">
                  <label htmlFor="phone">Phone Number</label>
                  <input
                    type="tel"
                    id="phone"
                    name="phone"
                    maxLength="20"
                    className="form-control"
                    placeholder="e.g., +1-555-123-4567"
                    value={formData.phone}
                    onChange={handleChange}
                  />
                  {errors.phone && (
                    <span className="error-message">{errors.phone}</span>
                  )}
                </div>
              </div>
            </div>

            {/* Employment Information Section */}
            <div className="mb-8">
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Employment Information</h3>
              
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {/* Department */}
                <div className="form-group">
                  <div className="flex justify-between items-center mb-1">
                    <label htmlFor="departmentId">Department *</label>
                    <button
                      type="button"
                      onClick={loadDepartments}
                      disabled={departmentsLoading}
                      className="text-sm text-blue-600 hover:text-blue-800 disabled:opacity-50"
                      title="Refresh departments list"
                    >
                      {departmentsLoading ? '↻ Loading...' : '↻ Refresh'}
                    </button>
                  </div>
                  <select
                    id="departmentId"
                    name="departmentId"
                    required
                    className="form-control"
                    value={formData.departmentId}
                    onChange={handleChange}
                    disabled={departmentsLoading}
                  >
                    <option value="">
                      {departmentsLoading ? 'Loading departments...' : 'Select Department'}
                    </option>
                    {departments.length > 0 ? (
                      departments.map(dept => (
                        <option key={dept.id} value={dept.id}>
                          {dept.name}
                        </option>
                      ))
                    ) : !departmentsLoading ? (
                      <option value="" disabled>No departments available</option>
                    ) : null}
                  </select>
                  {errors.departmentId && (
                    <span className="error-message">{errors.departmentId}</span>
                  )}
                  {departments.length === 0 && !departmentsLoading && (
                    <div className="text-sm text-gray-500 mt-1">
                      No departments found. 
                      {canManageUserAccounts() && (
                        <>
                          {' '}
                          <Link 
                            to="/departments/new" 
                            className="text-blue-600 hover:text-blue-800"
                            target="_blank"
                          >
                            Create a department first
                          </Link>
                          {' '}or click refresh.
                        </>
                      )}
                      {!canManageUserAccounts() && ' Please contact HR to create departments.'}
                    </div>
                  )}
                </div>
                
                {/* Role */}
                <div className="form-group">
                  <label htmlFor="role">Role *</label>
                  <select
                    id="role"
                    name="role"
                    required
                    className="form-control"
                    value={formData.role}
                    onChange={handleChange}
                  >
                    <option value="">Select Role</option>
                    <option value="EMPLOYEE">Employee</option>
                    <option value="MANAGER">Manager</option>
                    <option value="HR">HR</option>
                    <option value="ADMIN">Admin</option>
                  </select>
                  {errors.role && (
                    <span className="error-message">{errors.role}</span>
                  )}
                </div>
                
                {/* Manager */}
                <div className="form-group">
                  <div className="flex justify-between items-center mb-1">
                    <label htmlFor="managerId">Manager</label>
                    <button
                      type="button"
                      onClick={loadManagers}
                      disabled={managersLoading}
                      className="text-sm text-blue-600 hover:text-blue-800 disabled:opacity-50"
                      title="Refresh managers list"
                    >
                      {managersLoading ? '↻ Loading...' : '↻ Refresh'}
                    </button>
                  </div>
                  <select
                    id="managerId"
                    name="managerId"
                    className="form-control"
                    value={formData.managerId}
                    onChange={handleChange}
                    disabled={managersLoading}
                  >
                    <option value="">
                      {managersLoading ? 'Loading managers...' : 'No Manager'}
                    </option>
                    {managers.map(manager => (
                      <option key={manager.id} value={manager.id}>
                        {manager.firstName} {manager.lastName}
                      </option>
                    ))}
                  </select>
                  {errors.managerId && (
                    <span className="error-message">{errors.managerId}</span>
                  )}
                </div>
                
                {/* Join Date */}
                <div className="form-group">
                  <label htmlFor="joinDate">Join Date *</label>
                  <input
                    type="date"
                    id="joinDate"
                    name="joinDate"
                    required
                    className="form-control"
                    value={formData.joinDate}
                    onChange={handleChange}
                  />
                  {errors.joinDate && (
                    <span className="error-message">{errors.joinDate}</span>
                  )}
                </div>
              </div>
            </div>

            {/* User Account Section (Admin/HR only) */}
            {canManageUserAccounts() && (
              <div className="mb-8">
                <h3 className="text-lg font-semibold text-gray-900 mb-4">User Account</h3>
                
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  {/* Username */}
                  <div className="form-group">
                    <label htmlFor="username">Username</label>
                    <input
                      type="text"
                      id="username"
                      name="username"
                      maxLength="50"
                      className="form-control"
                      placeholder="Leave empty to auto-generate"
                      value={formData.username}
                      onChange={handleChange}
                    />
                    {errors.username && (
                      <span className="error-message">{errors.username}</span>
                    )}
                    <small className="text-gray-500">
                      If left empty, username will be generated from email
                    </small>
                  </div>
                  
                  {/* Password */}
                  <div className="form-group">
                    <label htmlFor="password">Password</label>
                    <input
                      type="password"
                      id="password"
                      name="password"
                      minLength="8"
                      className="form-control"
                      placeholder={isEdit ? "Leave empty to keep current" : "Leave empty for default password"}
                      value={formData.password}
                      onChange={handleChange}
                    />
                    {errors.password && (
                      <span className="error-message">{errors.password}</span>
                    )}
                    <small className="text-gray-500">
                      {isEdit ? "If left empty, current password will be kept" : "If left empty, default password will be set"}
                    </small>
                  </div>
                </div>
                
                {/* Create User Account Checkbox */}
                <div className="form-group">
                  <label className="flex items-center">
                    <input
                      type="checkbox"
                      id="createUserAccount"
                      name="createUserAccount"
                      checked={formData.createUserAccount}
                      onChange={handleChange}
                      className="mr-2"
                    />
                    Create user account for this employee
                  </label>
                </div>
              </div>
            )}
          </div>

          {/* Form Actions */}
          <div className="card-footer">
            <div className="flex gap-4 justify-end">
              <Link to="/employees" className="btn btn-secondary">
                Cancel
              </Link>
              <button type="submit" className="btn btn-primary" disabled={loading}>
                {loading ? (
                  <div className="flex items-center">
                    <div className="loading-spinner mr-2"></div>
                    {isEdit ? 'Updating...' : 'Creating...'}
                  </div>
                ) : (
                  isEdit ? 'Update Employee' : 'Create Employee'
                )}
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  )
}

export default EmployeeForm