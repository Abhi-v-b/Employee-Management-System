import { createContext, useContext, useState, useEffect } from 'react'
import { authService } from '../services/authService'

const AuthContext = createContext()

export const useAuth = () => {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const initAuth = async () => {
      try {
        const currentUser = authService.getCurrentUser()
        if (currentUser) {
          // Refresh user profile to get latest information from server
          const refreshedUser = await authService.refreshUserProfile()
          setUser(refreshedUser)
        }
      } catch (error) {
        console.error('Auth initialization error:', error)
        // If refresh fails, try to use stored user data
        const storedUser = authService.getCurrentUser()
        setUser(storedUser)
      } finally {
        setLoading(false)
      }
    }

    initAuth()
  }, [])

  const login = async (credentials) => {
    try {
      console.log('AuthContext: Starting login...')
      const userData = await authService.login(credentials)
      console.log('AuthContext: Login successful, setting user:', userData)
      setUser(userData)
      console.log('AuthContext: User state updated')
      return userData
    } catch (error) {
      console.error('AuthContext: Login failed:', error)
      throw error
    }
  }

  const logout = () => {
    authService.logout()
    setUser(null)
  }

  const value = {
    user,
    login,
    logout,
    loading,
    isAuthenticated: !!user
  }

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}