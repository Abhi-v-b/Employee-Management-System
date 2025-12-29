import { apiService } from './apiService'

class DepartmentService {
  async getDepartments(params = {}) {
    try {
      const response = await apiService.get('/departments', { params })
      // Handle the backend response format
      if (response.data.success) {
        return response.data.departments || []
      }
      return Array.isArray(response.data) ? response.data : response.data.content || response.data.data || []
    } catch (error) {
      console.error('Error fetching departments:', error)
      throw error
    }
  }

  async getDepartment(id) {
    const response = await apiService.get(`/departments/${id}`)
    if (response.data.success) {
      return response.data.department
    }
    return response.data
  }

  async createDepartment(departmentData) {
    const response = await apiService.post('/departments', departmentData)
    if (response.data.success) {
      return response.data.department
    }
    return response.data
  }

  async updateDepartment(id, departmentData) {
    const response = await apiService.put(`/departments/${id}`, departmentData)
    if (response.data.success) {
      return response.data.department
    }
    return response.data
  }

  async deleteDepartment(id) {
    const response = await apiService.delete(`/departments/${id}`)
    return response.data
  }
}

export const departmentService = new DepartmentService()