import { Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './contexts/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'
import Layout from './components/Layout'
import Login from './pages/Login'
import Register from './pages/Register'
import Dashboard from './pages/Dashboard'
import EmployeeList from './pages/EmployeeList'
import EmployeeForm from './pages/EmployeeForm'
import EmployeeDetail from './pages/EmployeeDetail'
import DepartmentList from './pages/DepartmentList'
import DepartmentManagement from './pages/DepartmentManagement'
import DepartmentForm from './pages/DepartmentForm'
import DepartmentDetail from './pages/DepartmentDetail'
import ActivityLogs from './pages/ActivityLogs'
import AttendanceList from './pages/AttendanceList'
import AttendanceForm from './pages/AttendanceForm'
import LeaveRequestList from './pages/LeaveRequestList'
import LeaveRequestForm from './pages/LeaveRequestForm'
import UserProfile from './components/UserProfile'
import NotFound from './pages/NotFound'

function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/" element={<Navigate to="/dashboard" replace />} />
        
        <Route element={<ProtectedRoute />}>
          <Route element={<Layout />}>
            <Route path="/dashboard" element={<Dashboard />} />
            <Route path="/profile" element={<UserProfile />} />
            <Route path="/employees" element={<EmployeeList />} />
            <Route path="/employees/new" element={<EmployeeForm />} />
            <Route path="/employees/:id/edit" element={<EmployeeForm />} />
            <Route path="/employees/:id" element={<EmployeeDetail />} />
            <Route path="/departments" element={<DepartmentList />} />
            <Route path="/departments/manage" element={<DepartmentManagement />} />
            <Route path="/departments/new" element={<DepartmentForm />} />
            <Route path="/departments/:id/edit" element={<DepartmentForm />} />
            <Route path="/departments/:id" element={<DepartmentDetail />} />
            <Route path="/attendance" element={<AttendanceList />} />
            <Route path="/attendance/mark" element={<AttendanceForm />} />
            <Route path="/leave-requests" element={<LeaveRequestList />} />
            <Route path="/leave-requests/new" element={<LeaveRequestForm />} />
            <Route path="/activity-logs" element={<ActivityLogs />} />
          </Route>
        </Route>
        
        <Route path="*" element={<NotFound />} />
      </Routes>
    </AuthProvider>
  )
}

export default App