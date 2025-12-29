import { useAuth } from '../contexts/AuthContext'
import AdminDashboard from '../components/dashboards/AdminDashboard'
import HRDashboard from '../components/dashboards/HRDashboard'
import ManagerDashboard from '../components/dashboards/ManagerDashboard'
import EmployeeDashboard from '../components/dashboards/EmployeeDashboard'

const Dashboard = () => {
  const { user } = useAuth()

  if (!user) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="loading-spinner h-8 w-8"></div>
      </div>
    )
  }

  // Route to appropriate dashboard based on user role
  switch (user.role) {
    case 'ADMIN':
      return <AdminDashboard user={user} />
    case 'HR':
      return <HRDashboard user={user} />
    case 'MANAGER':
      return <ManagerDashboard user={user} />
    case 'EMPLOYEE':
    default:
      return <EmployeeDashboard user={user} />
  }
}

export default Dashboard