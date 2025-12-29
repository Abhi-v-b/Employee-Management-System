import { apiService } from './apiService'

class EmployeeService {
  async getEmployees(params = {}) {
    try {
      const response = await apiService.get('/employees', { params })
      // Handle the backend response format
      if (response.data.success) {
        return response.data.employees || []
      }
      return Array.isArray(response.data) ? response.data : response.data.content || response.data.data || []
    } catch (error) {
      console.error('Error fetching employees:', error)
      throw error
    }
  }

  async getEmployee(id) {
    const response = await apiService.get(`/employees/${id}`)
    if (response.data.success) {
      return response.data.employee
    }
    return response.data
  }

  async createEmployee(employeeData) {
    const response = await apiService.post('/employees', employeeData)
    if (response.data.success) {
      return response.data.employee
    }
    return response.data
  }

  async updateEmployee(id, employeeData) {
    const response = await apiService.put(`/employees/${id}`, employeeData)
    if (response.data.success) {
      return response.data.employee
    }
    return response.data
  }

  async deleteEmployee(id) {
    const response = await apiService.delete(`/employees/${id}`)
    return response.data
  }

  async getManagers() {
    try {
      const response = await apiService.get('/employees/managers')
      // Handle the backend response format
      if (response.data.success) {
        return response.data.managers || []
      }
      return Array.isArray(response.data) ? response.data : response.data.content || response.data.data || []
    } catch (error) {
      console.error('Error fetching managers:', error)
      throw error
    }
  }
}

export const employeeService = new EmployeeService()