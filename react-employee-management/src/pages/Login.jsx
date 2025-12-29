import { useState, useEffect } from 'react'
import { Navigate, useNavigate, Link } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'

const Login = () => {
  const { login, isAuthenticated, user } = useAuth()
  const navigate = useNavigate()
  const [credentials, setCredentials] = useState({ username: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [loginSuccess, setLoginSuccess] = useState(false)

  // Redirect if already authenticated
  useEffect(() => {
    if (isAuthenticated && user) {
      navigate('/dashboard', { replace: true })
    }
  }, [isAuthenticated, user, navigate])

  if (isAuthenticated && !loginSuccess) {
    return <Navigate to="/dashboard" replace />
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    setLoginSuccess(false)

    try {
      const userData = await login(credentials)
      console.log('Login successful:', userData)
      setLoginSuccess(true)
      
      // Multiple redirect attempts
      setTimeout(() => {
        navigate('/dashboard', { replace: true })
      }, 100)
      
      // Fallback redirect
      setTimeout(() => {
        if (window.location.pathname === '/login') {
          window.location.href = '/dashboard'
        }
      }, 1000)
    } catch (err) {
      console.error('Login error:', err)
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const handleChange = (e) => {
    setCredentials({
      ...credentials,
      [e.target.name]: e.target.value
    })
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 py-12 px-4 sm:px-6 lg:px-8">
      <div className="max-w-md w-full space-y-8">
        <div>
          <h2 className="mt-6 text-center text-3xl font-extrabold text-gray-900">
            Employee Management System
          </h2>
          <p className="mt-2 text-center text-sm text-gray-600">
            Please sign in to continue
          </p>
        </div>
        
        <form className="mt-8 space-y-6" onSubmit={handleSubmit}>
          <div className="rounded-md shadow-sm -space-y-px">
            <div className="form-group">
              <label htmlFor="username" className="sr-only">
                Username or Employee ID
              </label>
              <input
                id="username"
                name="username"
                type="text"
                required
                className="form-control rounded-t-md"
                placeholder="Username or Employee ID"
                value={credentials.username}
                onChange={handleChange}
              />
            </div>
            <div className="form-group">
              <label htmlFor="password" className="sr-only">
                Password
              </label>
              <input
                id="password"
                name="password"
                type="password"
                required
                className="form-control rounded-b-md"
                placeholder="Password"
                value={credentials.password}
                onChange={handleChange}
              />
            </div>
          </div>

          {error && (
            <div className="alert alert-error">
              {error}
            </div>
          )}

          {loginSuccess && (
            <div className="alert alert-success">
              Login successful! 
              <button 
                onClick={() => navigate('/dashboard')}
                className="ml-2 text-green-800 underline hover:text-green-900"
              >
                Continue to Dashboard →
              </button>
            </div>
          )}

          <div>
            <button
              type="submit"
              disabled={loading}
              className="group relative w-full flex justify-center py-2 px-4 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50"
            >
              {loading ? (
                <div className="loading-spinner h-4 w-4"></div>
              ) : (
                'Sign in'
              )}
            </button>
          </div>

          <div className="text-center">
            <Link to="/register" className="text-blue-600 hover:text-blue-500">
              Don't have an account? Create one
            </Link>
          </div>

          <div className="mt-6 p-4 bg-gray-100 rounded-md">
            <h3 className="text-sm font-medium text-gray-900 mb-2">Login Options:</h3>
            <div className="space-y-2 text-xs text-gray-600">
              <div><strong>Option 1 - Username:</strong></div>
              <div>• Admin: admin / admin123</div>
              <div>• HR Manager: sarah.johnson / password123</div>
              <div>• Engineering Manager: john.doe / password123</div>
              <div>• Employee: jane.smith / password123</div>
              
              <div className="mt-3"><strong>Option 2 - Employee ID:</strong></div>
              <div>• Admin: 1 / admin123</div>
              <div>• John Doe (Manager): 2 / password123</div>
              <div>• Jane Smith (Employee): 3 / password123</div>
              <div>• Sarah Johnson (HR): 6 / password123</div>
              <div>• Any Employee ID (2-19) / password123</div>
            </div>
          </div>
        </form>
      </div>
    </div>
  )
}

export default Login