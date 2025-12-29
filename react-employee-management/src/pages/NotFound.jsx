import { Link } from 'react-router-dom'

const NotFound = () => {
  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 py-12 px-4 sm:px-6 lg:px-8">
      <div className="max-w-md w-full space-y-8 text-center">
        <div>
          <h2 className="mt-6 text-6xl font-extrabold text-gray-900">404</h2>
          <p className="mt-2 text-lg text-gray-600">Page not found</p>
          <p className="mt-2 text-sm text-gray-500">
            The page you're looking for doesn't exist.
          </p>
        </div>
        <div>
          <Link
            to="/dashboard"
            className="btn btn-primary"
          >
            Go to Dashboard
          </Link>
        </div>
      </div>
    </div>
  )
}

export default NotFound