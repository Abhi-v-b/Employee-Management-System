import { useState, useEffect } from 'react'
import { useNavigate, useParams, Link } from 'react-router-dom'
import { departmentService } from '../services/departmentService'

const DepartmentForm = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const isEdit = !!id

  const [formData, setFormData] = useState({
    name: '',
    description: ''
  })

  const [errors, setErrors] = useState({})
  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState('')
  const [generalError, setGeneralError] = useState('')

  useEffect(() => {
    if (isEdit) {
      loadDepartment()
    }
  }, [id, isEdit])

  const loadDepartment = async () => {
    try {
      const department = await departmentService.getDepartment(id)
      setFormData({
        name: department.name || '',
        description: department.description || ''
      })
    } catch (error) {
      setGeneralError('Failed to load department data')
    }
  }

  const handleChange = (e) => {
    const { name, value } = e.target
    setFormData(prev => ({
      ...prev,
      [name]: value
    }))
    
    // Clear error when user starts typing
    if (errors[name]) {
      setErrors(prev => ({ ...prev, [name]: '' }))
    }
  }

  const validateForm = () => {
    const newErrors = {}

    if (!formData.name.trim()) {
      newErrors.name = 'Department name is required'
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
      if (isEdit) {
        await departmentService.updateDepartment(id, formData)
        setSuccess('Department updated successfully')
      } else {
        await departmentService.createDepartment(formData)
        setSuccess('Department created successfully')
      }

      setTimeout(() => {
        navigate('/departments')
      }, 1500)
    } catch (error) {
      setGeneralError(error.response?.data?.message || 'Failed to save department')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      {/* Page Header */}
      <div className="flex justify-between items-center mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">
            {isEdit ? 'Edit Department' : 'Add Department'}
          </h1>
          <p className="text-gray-600 mt-2">
            {isEdit ? 'Update department information' : 'Create a new department'}
          </p>
        </div>
        <Link to="/departments" className="btn btn-secondary">
          ← Back to List
        </Link>
      </div>

      {/* Department Form */}
      <div className="max-w-2xl">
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

              {/* Department Name */}
              <div className="form-group">
                <label htmlFor="name">Department Name *</label>
                <input
                  type="text"
                  id="name"
                  name="name"
                  required
                  maxLength="100"
                  className="form-control"
                  value={formData.name}
                  onChange={handleChange}
                />
                {errors.name && (
                  <span className="error-message">{errors.name}</span>
                )}
              </div>
              
              {/* Description */}
              <div className="form-group">
                <label htmlFor="description">Description</label>
                <textarea
                  id="description"
                  name="description"
                  rows="4"
                  maxLength="500"
                  className="form-control"
                  placeholder="Enter department description..."
                  value={formData.description}
                  onChange={handleChange}
                />
                {errors.description && (
                  <span className="error-message">{errors.description}</span>
                )}
              </div>
            </div>

            {/* Form Actions */}
            <div className="card-footer">
              <div className="flex gap-4 justify-end">
                <Link to="/departments" className="btn btn-secondary">
                  Cancel
                </Link>
                <button type="submit" className="btn btn-primary" disabled={loading}>
                  {loading ? (
                    <div className="flex items-center">
                      <div className="loading-spinner mr-2"></div>
                      {isEdit ? 'Updating...' : 'Creating...'}
                    </div>
                  ) : (
                    isEdit ? 'Update Department' : 'Create Department'
                  )}
                </button>
              </div>
            </div>
          </form>
        </div>
      </div>
    </div>
  )
}

export default DepartmentForm