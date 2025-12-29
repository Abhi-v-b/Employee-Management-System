import { apiService } from './apiService'

class AuthService {
  constructor() {
    this.tokenKey = 'auth_token'
    this.userKey = 'user_data'
  }

  async login(credentials) {
    try {
      console.log('AuthService: Sending login request...')
      const response = await apiService.post('/simple-auth/login', credentials)
      const data = response.data
      console.log('AuthService: Login response:', data)
      
      if (data.success) {
        // Create comprehensive user object from login response
        const user = {
          id: data.id,
          username: data.username,
          role: data.role,
          firstName: data.firstName,
          lastName: data.lastName,
          // Employee information (if available)
          hasEmployeeRecord: data.hasEmployeeRecord || false,
          employeeId: data.employeeId,
          email: data.email,
          phone: data.phone,
          joinDate: data.joinDate,
          employeeRole: data.employeeRole,
          departmentId: data.departmentId,
          departmentName: data.departmentName,
          managerId: data.managerId,
          managerName: data.managerName
        }
        
        console.log('AuthService: Storing complete user profile:', user)
        localStorage.setItem(this.userKey, JSON.stringify(user))
        
        return user
      } else {
        throw new Error(data.message || 'Login failed')
      }
    } catch (error) {
      console.error('AuthService: Login error:', error)
      throw new Error(error.response?.data?.message || 'Login failed')
    }
  }

  logout() {
    // Call backend logout to clear session
    try {
      apiService.post('/simple-auth/logout')
    } catch (error) {
      // Continue with local logout even if backend call fails
      console.warn('Backend logout failed:', error)
    }
    
    localStorage.removeItem(this.tokenKey)
    localStorage.removeItem(this.userKey)
  }

  getCurrentUser() {
    const userData = localStorage.getItem(this.userKey)
    return userData ? JSON.parse(userData) : null
  }

  async refreshUserProfile() {
    try {
      const response = await apiService.get('/simple-auth/status')
      const data = response.data
      
      if (data.authenticated) {
        // Create comprehensive user object
        const user = {
          id: data.id,
          username: data.username,
          role: data.role,
          firstName: data.firstName,
          lastName: data.lastName,
          // Employee information (if available)
          hasEmployeeRecord: data.hasEmployeeRecord || false,
          employeeId: data.employeeId,
          email: data.email,
          phone: data.phone,
          joinDate: data.joinDate,
          employeeRole: data.employeeRole,
          departmentId: data.departmentId,
          departmentName: data.departmentName,
          managerId: data.managerId,
          managerName: data.managerName
        }
        
        localStorage.setItem(this.userKey, JSON.stringify(user))
        return user
      } else {
        this.logout()
        return null
      }
    } catch (error) {
      console.error('Failed to refresh user profile:', error)
      this.logout()
      return null
    }
  }

  getToken() {
    // For simple auth, we don't use tokens, just check if user exists
    return this.getCurrentUser() ? 'simple-auth-session' : null
  }

  isAuthenticated() {
    return !!this.getCurrentUser()
  }

  hasRole(role) {
    const user = this.getCurrentUser()
    return user?.role === role
  }

  hasAnyRole(roles) {
    const user = this.getCurrentUser()
    return roles.includes(user?.role)
  }
}

export const authService = new AuthService()