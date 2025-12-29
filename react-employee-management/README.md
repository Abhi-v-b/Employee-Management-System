# React Employee Management System

A modern React-based employee management system with role-based access control.

## Features

- **Authentication & Authorization**: Role-based access (Admin, HR, Manager, Employee)
- **Employee Management**: Create, read, update, delete employee records
- **Department Management**: Manage departments and organizational structure
- **Activity Logs**: Track system activities and changes
- **Responsive Design**: Mobile-friendly interface using Tailwind CSS
- **Modern Stack**: React 18, React Router, Vite, Tailwind CSS

## Getting Started

### Prerequisites

- Node.js 16+ and npm 8+
- Backend API server running on port 8080

### Installation

1. Install dependencies:
```bash
npm install
```

2. Start the development server:
```bash
npm run dev
```

3. Open [http://localhost:3000](http://localhost:3000) in your browser

### Build for Production

```bash
npm run build
```

## Project Structure

```
src/
├── components/          # Reusable UI components
│   ├── Layout.jsx      # Main layout wrapper
│   ├── Navbar.jsx      # Navigation component
│   └── ProtectedRoute.jsx # Route protection
├── contexts/           # React contexts
│   └── AuthContext.jsx # Authentication context
├── pages/              # Page components
│   ├── Login.jsx       # Login page
│   ├── Dashboard.jsx   # Dashboard page
│   ├── EmployeeList.jsx # Employee listing
│   ├── EmployeeForm.jsx # Employee create/edit
│   ├── EmployeeDetail.jsx # Employee details
│   ├── DepartmentList.jsx # Department listing
│   ├── DepartmentForm.jsx # Department create/edit
│   ├── DepartmentDetail.jsx # Department details
│   ├── ActivityLogs.jsx # Activity logs
│   └── NotFound.jsx    # 404 page
├── services/           # API services
│   ├── apiService.js   # Base API client
│   ├── authService.js  # Authentication service
│   ├── employeeService.js # Employee API calls
│   └── departmentService.js # Department API calls
├── App.jsx             # Main app component
├── main.jsx           # App entry point
└── index.css          # Global styles
```

## API Integration

The application expects a REST API running on `http://localhost:8080/api` with the following endpoints:

### Authentication
- `POST /auth/login` - User login

### Employees
- `GET /employees` - List employees
- `GET /employees/:id` - Get employee details
- `POST /employees` - Create employee
- `PUT /employees/:id` - Update employee
- `DELETE /employees/:id` - Delete employee
- `GET /employees/managers` - Get managers list

### Departments
- `GET /departments` - List departments
- `GET /departments/:id` - Get department details
- `POST /departments` - Create department
- `PUT /departments/:id` - Update department
- `DELETE /departments/:id` - Delete department

### Activity Logs
- `GET /activity-logs` - List activity logs

## User Roles & Permissions

### Admin
- Full access to all features
- Manage employees, departments, and user accounts
- View activity logs

### HR
- Manage employees and departments
- Create user accounts
- View activity logs

### Manager
- View and create employees
- Limited department access

### Employee
- View-only access to employee list
- Access to personal dashboard

## Test Credentials

- **Admin**: admin / admin
- **HR**: hr / hr
- **Manager**: manager / manager
- **Employee**: employee / employee

## Development

### Available Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm run preview` - Preview production build
- `npm run lint` - Run ESLint

### Code Style

The project uses ESLint for code linting with React-specific rules. Run `npm run lint` to check for issues.

## Technologies Used

- **React 18** - UI library
- **React Router 6** - Client-side routing
- **Vite** - Build tool and dev server
- **Tailwind CSS** - Utility-first CSS framework
- **Axios** - HTTP client
- **Heroicons** - Icon library
- **ESLint** - Code linting

