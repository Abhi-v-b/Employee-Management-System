import axios from 'axios'
import { authService } from './authService'

class ApiService {
  constructor() {
    this.api = axios.create({
      baseURL: '/api',
      timeout: 10000,
      withCredentials: true, // Important for session-based auth
      headers: {
        'Content-Type': 'application/json'
      }
    })

    // Request interceptor to add auth token (not needed for simple auth)
    this.api.interceptors.request.use(
      (config) => {
        // Simple auth uses sessions, no token needed
        return config
      },
      (error) => Promise.reject(error)
    )

    // Response interceptor to handle auth errors
    this.api.interceptors.response.use(
      (response) => response,
      (error) => {
        if (error.response?.status === 401) {
          authService.logout()
          window.location.href = '/login'
        }
        return Promise.reject(error)
      }
    )
  }

  async get(url, config = {}) {
    return this.api.get(url, config)
  }

  async post(url, data = {}, config = {}) {
    return this.api.post(url, data, config)
  }

  async put(url, data = {}, config = {}) {
    return this.api.put(url, data, config)
  }

  async delete(url, config = {}) {
    return this.api.delete(url, config)
  }
}

export const apiService = new ApiService()