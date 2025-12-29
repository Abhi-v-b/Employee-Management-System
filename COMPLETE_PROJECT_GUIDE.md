# Complete Employee Management System Guide

## 📋 **Table of Contents**
1. [Project Overview](#project-overview)
2. [System Architecture](#system-architecture)
3. [Installation & Setup](#installation--setup)
4. [Authentication System](#authentication-system)
5. [User Management](#user-management)
6. [Department Management](#department-management)
7. [Role-Based Features](#role-based-features)
8. [API Documentation](#api-documentation)
9. [Database Schema](#database-schema)
10. [Frontend Components](#frontend-components)
11. [Testing Guide](#testing-guide)
12. [Troubleshooting](#troubleshooting)
13. [Development Guide](#development-guide)
14. [Deployment](#deployment)

---

## 🎯 **Project Overview**

### **What is this system?**
A comprehensive full-stack employee management system built with Spring Boot (backend) and React (frontend). The system provides complete user lifecycle management, department organization, and role-based access control.

### **Key Capabilities**
- ✅ **Dual Authentication**: Login with username OR employee ID
- ✅ **User Registration**: Complete web-based and API registration
- ✅ **Department Management**: Create departments and assign users
- ✅ **Role-Based Dashboards**: Personalized interfaces for each role
- ✅ **Employee Management**: Full CRUD operations for employee records
- ✅ **Attendance & Leave**: Track attendance and manage leave requests
- ✅ **Activity Logging**: Comprehensive audit trail

### **Target Users**
- **System Administrators**: Full system management
- **HR Personnel**: Employee and department management
- **Managers**: Team management and oversight
- **Employees**: Personal dashboard and self-service

---

## 🏗️ **System Architecture**

### **Technology Stack**
```
Frontend (React)     Backend (Spring Boot)     Database (MySQL)
┌─────────────────┐  ┌──────────────────────┐  ┌─────────────────┐
│ React 18        │  │ Spring Boot 3.2      │  │ MySQL 8.0+      │
│ Vite            │  │ Spring Security      │  │ JPA/Hibernate   │
│ Tailwind CSS    │  │ Spring Data JPA      │  │ HikariCP        │
│ React Router    │  │ Maven 3.9            │  │ ACID Compliance │
│ Context API     │  │ Java 17+             │  │ Relational      │
└─────────────────┘  └──────────────────────┘  └─────────────────┘
        │                        │                        │
        └────────── HTTP/REST ───┴────── JDBC/SQL ────────┘
```

### **Application Flow**
```
User Request → React Router → API Service → Spring Controller → 
Service Layer → Repository → Database → Response Chain
```

### **Security Model**
- **Session-Based Authentication**: HTTP sessions with server-side storage
- **Role-Based Access Control**: Endpoint-level authorization
- **CORS Configuration**: Secure cross-origin requests
- **Input Validation**: Server-side validation and sanitization

---

## 🚀 **Installation & Setup**

### **Prerequisites Checklist**
- [ ] Java 17+ installed and JAVA_HOME set
- [ ] Maven 3.6+ installed
- [ ] MySQL 8.0+ running
- [ ] Node.js 16+ installed
- [ ] Git for version control

### **Step 1: Clone Repository**
```bash
git clone <repository-url>
cd employee-management-system
```

### **Step 2: Database Setup**
```bash
# Connect to MySQL
mysql -u root -p

# Create database
CREATE DATABASE employee_management;
USE employee_management;

# Import data
source employee_management_dummy_data.sql;

# Verify setup
SHOW TABLES;
SELECT COUNT(*) FROM simple_users;
SELECT COUNT(*) FROM employees;
```

### **Step 3: Backend Setup**
```bash
cd emp_backend

# Set JAVA_HOME (Windows)
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"

# Set JAVA_HOME (Linux/Mac)
export JAVA_HOME=/path/to/java

# Start application
./mvnw spring-boot:run

# Verify backend
curl http://localhost:8080/api/simple-auth/status
```

### **Step 4: Frontend Setup**
```bash
cd react-employee-management

# Install dependencies
npm install

# Start development server
npm run dev

# Verify frontend
# Open http://localhost:3000
```

### **Step 5: Verification**
- [ ] Backend running on port 8080
- [ ] Frontend running on port 3000
- [ ] Database contains sample data
- [ ] Login page accessible
- [ ] Test login works

---

## 🔐 **Authentication System**

### **Authentication Methods**

#### **Method 1: Username Login**
```javascript
// Frontend
const credentials = {
  username: "john.doe",
  password: "password123"
}

// API Call
POST /api/simple-auth/login
{
  "username": "john.doe",
  "password": "password123"
}
```

#### **Method 2: Employee ID Login**
```javascript
// Frontend
const credentials = {
  username: "2",  // Employee ID as string
  password: "password123"
}

// API Call
POST /api/simple-auth/login
{
  "username": "2",
  "password": "password123"
}
```

### **Authentication Flow**
```
1. User submits credentials
2. Backend validates against simple_users table
3. If valid, creates HTTP session
4. Fetches complete employee profile
5. Returns user data with role and profile
6. Frontend stores in AuthContext
7. Redirects to role-based dashboard
```

### **Session Management**
- **Session Timeout**: 30 minutes of inactivity
- **Session Storage**: Server-side HTTP sessions
- **Auto-Refresh**: Profile data refreshed on app load
- **Logout**: Clears session and redirects to login

### **Test Credentials**
```
Role: ADMIN
- Username: admin | Employee ID: 1 | Password: admin123

Role: HR
- Username: sarah.johnson | Employee ID: 6 | Password: password123

Role: MANAGER
- Username: john.doe | Employee ID: 2 | Password: password123

Role: EMPLOYEE
- Username: jane.smith | Employee ID: 3 | Password: password123
```

---

## 👥 **User Management**

### **User Registration**

#### **Web Registration**
1. Navigate to http://localhost:3000/register
2. Fill registration form:
   - Username (required)
   - Password (required)
   - First Name (required)
   - Last Name (required)
   - Email (optional)
   - Phone (optional)
   - Department (optional - dynamically loaded)
   - Role (default: EMPLOYEE)
3. Submit form
4. Auto-login and redirect to dashboard

#### **API Registration**
```bash
curl -X POST http://localhost:8080/api/simple-auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "password": "password123",
    "firstName": "New",
    "lastName": "User",
    "email": "new@company.com",
    "phone": "+1-555-1234",
    "departmentId": 1,
    "role": "EMPLOYEE"
  }'
```

#### **Registration Response**
```json
{
  "success": true,
  "message": "User registered successfully",
  "id": 22,
  "username": "newuser",
  "role": "EMPLOYEE",
  "firstName": "New",
  "lastName": "User",
  "hasEmployeeRecord": true,
  "employeeId": 22,
  "email": "new@company.com",
  "phone": "+1-555-1234",
  "departmentId": 1,
  "departmentName": "Engineering",
  "joinDate": "2025-12-29"
}
```

### **User Profile Management**
- **View Profile**: Complete employee information display
- **Update Profile**: Edit personal and professional details
- **Department Assignment**: Change user's department
- **Role Management**: Admin/HR can update user roles

---

## 🏢 **Department Management**

### **Available Departments**
| ID | Name | Description |
|----|------|-------------|
| 1 | Engineering | Software development and technical operations |
| 2 | Human Resources | Employee relations and organizational development |
| 3 | Marketing | Brand promotion and customer engagement |
| 4 | Finance | Financial planning and accounting |
| 5 | Sales | Customer acquisition and revenue generation |
| 6 | Operations | Business operations and process management |

### **Create New Department**

#### **Web Interface**
1. Login as Admin or HR
2. Navigate to http://localhost:3000/departments/manage
3. Click "Create New Department"
4. Fill form:
   - Department Name (required)
   - Description (optional)
5. Submit form

#### **API Method**
```bash
curl -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Customer Support",
    "description": "Customer service and support team"
  }'
```

### **Department Assignment**

#### **New Users**
- Select department during registration
- Dropdown dynamically loads all departments
- User automatically assigned to selected department

#### **Existing Users**
```bash
# Update employee department
curl -X PUT http://localhost:8080/api/employees/{employeeId}/department \
  -H "Content-Type: application/json" \
  -d '{"departmentId": 7}'
```

### **Department Operations**
- **View Departments**: List all departments with employee counts
- **Search Departments**: Find departments by name
- **View Department Employees**: List all employees in a department
- **Update Department**: Modify department details
- **Delete Department**: Remove department (Admin only)

---

## 🎭 **Role-Based Features**

### **ADMIN Role**
**Dashboard Features:**
- System overview with total employees, departments
- Recent employee additions
- Today's attendance summary
- Pending leave requests

**Permissions:**
- ✅ Full system access
- ✅ Create/edit/delete employees
- ✅ Create/edit/delete departments
- ✅ Manage user roles
- ✅ View activity logs
- ✅ System administration

**Navigation:**
- Dashboard, Employees, Departments, Attendance, Leave Requests, Activity Logs

### **HR Role**
**Dashboard Features:**
- Employee management overview
- Department statistics
- Pending leave requests for approval
- Recent employee activities

**Permissions:**
- ✅ Employee management (create/edit)
- ✅ Department management
- ✅ Leave request approvals
- ✅ HR analytics and reporting
- ❌ System administration

**Navigation:**
- Dashboard, Employees, Departments, Attendance, Leave Requests

### **MANAGER Role**
**Dashboard Features:**
- Team member overview
- Team attendance tracking
- Pending leave requests from team
- Department performance metrics

**Permissions:**
- ✅ View team members
- ✅ Track team attendance
- ✅ Approve team leave requests
- ✅ View department information
- ❌ Create/delete employees
- ❌ System administration

**Navigation:**
- Dashboard, Employees (team only), Departments (view), Attendance, Leave Requests

### **EMPLOYEE Role**
**Dashboard Features:**
- Personal attendance summary
- Personal leave request status
- Department information
- Personal profile overview

**Permissions:**
- ✅ View personal information
- ✅ Mark personal attendance
- ✅ Submit leave requests
- ✅ View team and department info
- ❌ Manage other employees
- ❌ Administrative functions

**Navigation:**
- Dashboard, Employees (view only), Departments (view), Attendance (personal), Leave Requests (personal)

---

## 📡 **API Documentation**

### **Authentication Endpoints**

#### **Login**
```
POST /api/simple-auth/login
Content-Type: application/json

Request:
{
  "username": "john.doe",  // or employee ID "2"
  "password": "password123"
}

Response:
{
  "success": true,
  "message": "Login successful",
  "id": 2,
  "username": "john.doe",
  "role": "MANAGER",
  "firstName": "John",
  "lastName": "Doe",
  "hasEmployeeRecord": true,
  "employeeId": 2,
  "email": "john.doe@company.com",
  "phone": "+1-555-0101",
  "departmentId": 1,
  "departmentName": "Engineering",
  "managerId": null,
  "managerName": null,
  "joinDate": "2022-01-15",
  "employeeRole": "MANAGER"
}
```

#### **Register**
```
POST /api/simple-auth/register
Content-Type: application/json

Request:
{
  "username": "newuser",
  "password": "password123",
  "firstName": "New",
  "lastName": "User",
  "email": "new@company.com",
  "phone": "+1-555-1234",
  "departmentId": 1,
  "role": "EMPLOYEE"
}

Response: Same as login response
```

#### **Logout**
```
POST /api/simple-auth/logout

Response:
{
  "success": true,
  "message": "Logout successful"
}
```

#### **Status**
```
GET /api/simple-auth/status

Response:
{
  "authenticated": true,
  // ... user profile data if authenticated
}
```

### **Employee Endpoints**

#### **Get All Employees**
```
GET /api/employees
Authorization: Required (role-based access)

Response:
{
  "success": true,
  "employees": [...],
  "count": 18
}
```

#### **Create Employee**
```
POST /api/employees
Authorization: Admin/HR only
Content-Type: application/json

Request:
{
  "firstName": "New",
  "lastName": "Employee",
  "email": "new.employee@company.com",
  "phone": "+1-555-9999",
  "joinDate": "2025-12-29",
  "department": {"id": 1},
  "role": "EMPLOYEE",
  "manager": {"id": 2}
}
```

#### **Update Employee Department**
```
PUT /api/employees/{id}/department
Authorization: Admin/HR/Manager
Content-Type: application/json

Request:
{
  "departmentId": 3
}

Response:
{
  "success": true,
  "message": "Employee department updated successfully",
  "employee": {...}
}
```

### **Department Endpoints**

#### **Get All Departments**
```
GET /api/departments
Authorization: Required

Response:
{
  "success": true,
  "departments": [
    {
      "id": 1,
      "name": "Engineering",
      "description": "Software development and technical operations"
    },
    ...
  ],
  "count": 6
}
```

#### **Create Department**
```
POST /api/departments
Authorization: Admin/HR only
Content-Type: application/json

Request:
{
  "name": "Customer Support",
  "description": "Customer service and support team"
}

Response:
{
  "success": true,
  "message": "Department created successfully",
  "department": {
    "id": 7,
    "name": "Customer Support",
    "description": "Customer service and support team"
  }
}
```

#### **Get Department Employees**
```
GET /api/departments/{id}/employees
Authorization: Required

Response:
{
  "success": true,
  "department": {...},
  "employees": [...],
  "count": 5
}
```

---

## 🗄️ **Database Schema**

### **Core Tables**

#### **simple_users** (Authentication)
```sql
CREATE TABLE simple_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'HR', 'MANAGER', 'EMPLOYEE') NOT NULL,
    first_name VARCHAR(255),
    last_name VARCHAR(255)
);
```

#### **employees** (Profile Data)
```sql
CREATE TABLE employees (
    id BIGINT PRIMARY KEY,  -- Matches simple_users.id
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    join_date DATE NOT NULL,
    department_id BIGINT,
    role ENUM('ADMIN', 'HR', 'MANAGER', 'EMPLOYEE') NOT NULL,
    manager_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (manager_id) REFERENCES employees(id)
);
```

#### **departments**
```sql
CREATE TABLE departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

#### **attendance**
```sql
CREATE TABLE attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    date DATE NOT NULL,
    status ENUM('PRESENT', 'ABSENT', 'LATE', 'HALF_DAY', 'WORK_FROM_HOME') NOT NULL,
    check_in_time TIME,
    check_out_time TIME,
    notes VARCHAR(500),
    marked_by_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id),
    UNIQUE KEY unique_employee_date (employee_id, date)
);
```

#### **leave_requests**
```sql
CREATE TABLE leave_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    leave_type ENUM('ANNUAL', 'SICK', 'PERSONAL', 'MATERNITY', 'PATERNITY', 'EMERGENCY', 'UNPAID') NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason TEXT,
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED') DEFAULT 'PENDING',
    approver_id BIGINT,
    approver_comments VARCHAR(500),
    approved_at TIMESTAMP NULL,
    total_days INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);
```

### **Relationships**
- **SimpleUser ↔ Employee**: 1:1 relationship via matching IDs
- **Employee → Department**: Many-to-One (employees belong to departments)
- **Employee → Manager**: Self-referencing Many-to-One (employees report to managers)
- **Employee → Attendance**: One-to-Many (employees have multiple attendance records)
- **Employee → LeaveRequest**: One-to-Many (employees have multiple leave requests)

### **Data Integrity**
- **Primary Keys**: Auto-incrementing for most tables
- **Foreign Keys**: Enforce referential integrity
- **Unique Constraints**: Prevent duplicate usernames, emails
- **Enum Constraints**: Limit values for roles, statuses
- **Timestamps**: Automatic creation and update tracking

---

## 🎨 **Frontend Components**

### **Component Architecture**
```
src/
├── components/
│   ├── dashboards/           # Role-specific dashboard components
│   │   ├── AdminDashboard.jsx
│   │   ├── HRDashboard.jsx
│   │   ├── ManagerDashboard.jsx
│   │   └── EmployeeDashboard.jsx
│   ├── Layout.jsx            # Main layout wrapper
│   ├── Navbar.jsx            # Navigation component
│   ├── ProtectedRoute.jsx    # Route protection
│   └── UserProfile.jsx       # User profile component
├── contexts/
│   └── AuthContext.jsx       # Authentication state management
├── pages/
│   ├── Login.jsx             # Login page
│   ├── Register.jsx          # Registration page
│   ├── Dashboard.jsx         # Dashboard router
│   ├── DepartmentManagement.jsx # Department management
│   ├── EmployeeList.jsx      # Employee listing
│   └── ...                   # Other pages
├── services/
│   ├── apiService.js         # HTTP client configuration
│   ├── authService.js        # Authentication API calls
│   └── ...                   # Other service modules
└── App.jsx                   # Main application component
```

### **Key Components**

#### **AuthContext**
```javascript
// Provides authentication state throughout the app
const AuthContext = createContext()

export const useAuth = () => {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}

// Features:
// - User state management
// - Login/logout functions
// - Authentication status
// - Profile refresh
```

#### **ProtectedRoute**
```javascript
// Protects routes that require authentication
const ProtectedRoute = () => {
  const { isAuthenticated, loading } = useAuth()

  if (loading) {
    return <LoadingSpinner />
  }

  return isAuthenticated ? <Outlet /> : <Navigate to="/login" replace />
}
```

#### **Dashboard Router**
```javascript
// Routes to appropriate dashboard based on user role
const Dashboard = () => {
  const { user } = useAuth()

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
```

### **Styling & UI**
- **Tailwind CSS**: Utility-first CSS framework
- **Responsive Design**: Mobile-first approach
- **Component Library**: Custom components with consistent styling
- **Color Scheme**: Professional blue and gray palette
- **Typography**: Clean, readable fonts with proper hierarchy

---

## 🧪 **Testing Guide**

### **Manual Testing Checklist**

#### **Authentication Testing**
- [ ] Login with username works
- [ ] Login with employee ID works
- [ ] Invalid credentials show error
- [ ] Session persists on page refresh
- [ ] Logout clears session
- [ ] Protected routes redirect to login

#### **Registration Testing**
- [ ] Registration form validates required fields
- [ ] Departments load dynamically in dropdown
- [ ] Successful registration auto-logs in user
- [ ] Duplicate username shows error
- [ ] User profile created with complete data

#### **Department Management Testing**
- [ ] Admin/HR can create departments
- [ ] Department list shows all departments
- [ ] New departments appear in registration dropdown
- [ ] Department assignment works for new users
- [ ] Department assignment works for existing users
- [ ] Non-admin users cannot create departments

#### **Role-Based Access Testing**
- [ ] Admin sees all features and navigation
- [ ] HR sees appropriate features
- [ ] Manager sees team-related features
- [ ] Employee sees personal features only
- [ ] API endpoints respect role permissions

### **API Testing with curl**

#### **Test Authentication**
```bash
# Test login
curl -X POST http://localhost:8080/api/simple-auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  -c cookies.txt

# Test protected endpoint
curl -X GET http://localhost:8080/api/employees \
  -b cookies.txt

# Test logout
curl -X POST http://localhost:8080/api/simple-auth/logout \
  -b cookies.txt
```

#### **Test Registration**
```bash
curl -X POST http://localhost:8080/api/simple-auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username":"testuser123",
    "password":"test123",
    "firstName":"Test",
    "lastName":"User",
    "email":"test123@company.com",
    "departmentId":1,
    "role":"EMPLOYEE"
  }'
```

#### **Test Department Creation**
```bash
# Login as admin first
curl -X POST http://localhost:8080/api/simple-auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  -c admin_cookies.txt

# Create department
curl -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "name":"Test Department",
    "description":"Testing department creation"
  }' \
  -b admin_cookies.txt
```

### **Database Testing**
```sql
-- Verify user creation
SELECT u.id, u.username, u.role, e.email, d.name as department
FROM simple_users u
LEFT JOIN employees e ON u.id = e.id
LEFT JOIN departments d ON e.department_id = d.id
WHERE u.username = 'testuser123';

-- Verify department creation
SELECT * FROM departments WHERE name = 'Test Department';

-- Check user-employee relationship
SELECT COUNT(*) as users_with_employee_records
FROM simple_users u
JOIN employees e ON u.id = e.id;
```

---

## 🔧 **Troubleshooting**

### **Common Issues & Solutions**

#### **Backend Won't Start**
**Problem**: `JAVA_HOME not found` error
**Solution**:
```bash
# Windows
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"

# Linux/Mac
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
```

**Problem**: Port 8080 already in use
**Solution**:
```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (Windows)
taskkill /PID <process_id> /F

# Kill the process (Linux/Mac)
kill -9 <process_id>
```

#### **Database Connection Issues**
**Problem**: `Access denied for user 'root'@'localhost'`
**Solution**:
1. Check MySQL is running
2. Verify credentials in `application.properties`
3. Reset MySQL root password if needed

**Problem**: Database not found
**Solution**:
```sql
CREATE DATABASE employee_management;
USE employee_management;
source employee_management_dummy_data.sql;
```

#### **Frontend Issues**
**Problem**: API calls failing with CORS errors
**Solution**: Verify backend CORS configuration includes frontend URL

**Problem**: Registration form not loading departments
**Solution**: Check backend is running and `/api/departments` endpoint is accessible

#### **Authentication Issues**
**Problem**: Login successful but dashboard not loading
**Solution**: 
1. Check browser console for JavaScript errors
2. Verify user has employee record in database
3. Check AuthContext is properly providing user data

**Problem**: Session not persisting
**Solution**: Verify cookies are enabled and session configuration is correct

### **Debug Mode**
Enable debug logging in `application.properties`:
```properties
logging.level.com.example.demo=DEBUG
logging.level.org.springframework.security=DEBUG
spring.jpa.show-sql=true
```

### **Health Checks**
```bash
# Backend health
curl http://localhost:8080/api/simple-auth/status

# Database connection
mysql -u root -p -e "SELECT 1"

# Frontend build
cd react-employee-management && npm run build
```

---

## 💻 **Development Guide**

### **Adding New Features**

#### **Backend Development**
1. **Create Entity**: Add new JPA entity in `model` package
2. **Create Repository**: Extend JpaRepository for data access
3. **Create Service**: Implement business logic
4. **Create Controller**: Add REST endpoints
5. **Update Security**: Configure access control if needed

**Example: Adding a new entity**
```java
// 1. Entity
@Entity
@Table(name = "projects")
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    // ... getters and setters
}

// 2. Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByNameContaining(String name);
}

// 3. Service
@Service
public class ProjectService {
    @Autowired
    private ProjectRepository projectRepository;
    
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }
}

// 4. Controller
@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    @Autowired
    private ProjectService projectService;
    
    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }
}
```

#### **Frontend Development**
1. **Create Component**: Add new React component
2. **Add Route**: Configure routing in App.jsx
3. **Create Service**: Add API service methods
4. **Update Navigation**: Add menu items if needed
5. **Style Component**: Apply Tailwind CSS classes

**Example: Adding a new page**
```javascript
// 1. Component
const ProjectList = () => {
  const [projects, setProjects] = useState([])
  
  useEffect(() => {
    loadProjects()
  }, [])
  
  const loadProjects = async () => {
    const response = await fetch('/api/projects')
    const data = await response.json()
    setProjects(data)
  }
  
  return (
    <div className="container mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold mb-6">Projects</h1>
      {/* Project list UI */}
    </div>
  )
}

// 2. Route (in App.jsx)
<Route path="/projects" element={<ProjectList />} />

// 3. Navigation (in Navbar.jsx)
<Link to="/projects" className="nav-link">Projects</Link>
```

### **Code Style Guidelines**

#### **Backend (Java)**
- Use Spring Boot conventions
- Follow REST API best practices
- Implement proper error handling
- Add comprehensive logging
- Write meaningful comments

#### **Frontend (React)**
- Use functional components with hooks
- Follow React best practices
- Use descriptive component names
- Implement proper error boundaries
- Use consistent styling with Tailwind

### **Git Workflow**
```bash
# Create feature branch
git checkout -b feature/new-feature

# Make changes and commit
git add .
git commit -m "Add new feature: description"

# Push and create pull request
git push origin feature/new-feature
```

---

## 🚀 **Deployment**

### **Production Build**

#### **Backend**
```bash
cd emp_backend
./mvnw clean package
# Creates target/emp_backend-0.0.1-SNAPSHOT.jar
```

#### **Frontend**
```bash
cd react-employee-management
npm run build
# Creates dist/ folder with production build
```

### **Environment Configuration**

#### **Production application.properties**
```properties
# Database
spring.datasource.url=jdbc:mysql://prod-db-host:3306/employee_management
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# Security
server.servlet.session.cookie.secure=true
server.servlet.session.cookie.http-only=true

# Logging
logging.level.root=INFO
logging.file.name=logs/application.log
```

#### **Environment Variables**
```bash
export DB_USERNAME=prod_user
export DB_PASSWORD=secure_password
export JAVA_OPTS="-Xmx512m -Xms256m"
```

### **Docker Deployment**

#### **Backend Dockerfile**
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/emp_backend-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

#### **Frontend Dockerfile**
```dockerfile
FROM nginx:alpine
COPY dist/ /usr/share/nginx/html/
COPY nginx.conf /etc/nginx/nginx.conf
EXPOSE 80
```

#### **Docker Compose**
```yaml
version: '3.8'
services:
  database:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: employee_management
    volumes:
      - mysql_data:/var/lib/mysql
      - ./employee_management_dummy_data.sql:/docker-entrypoint-initdb.d/init.sql

  backend:
    build: ./emp_backend
    ports:
      - "8080:8080"
    depends_on:
      - database
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://database:3306/employee_management
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: rootpassword

  frontend:
    build: ./react-employee-management
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  mysql_data:
```

### **Security Considerations**
- [ ] Enable HTTPS in production
- [ ] Implement password hashing (currently plain text)
- [ ] Set secure session cookies
- [ ] Configure proper CORS origins
- [ ] Enable SQL injection protection
- [ ] Implement rate limiting
- [ ] Add input validation and sanitization
- [ ] Set up proper logging and monitoring

---

## 📚 **Additional Resources**

### **Documentation Files**
- [README.md](README.md) - Main project documentation
- [AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md) - Authentication system details
- [USER_CREATION_GUIDE.md](USER_CREATION_GUIDE.md) - User registration documentation
- [DEPARTMENT_MANAGEMENT_GUIDE.md](DEPARTMENT_MANAGEMENT_GUIDE.md) - Department management features

### **Technology Documentation**
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [React Documentation](https://react.dev/)
- [Tailwind CSS Documentation](https://tailwindcss.com/docs)
- [MySQL Documentation](https://dev.mysql.com/doc/)

### **Best Practices**
- [REST API Design](https://restfulapi.net/)
- [React Best Practices](https://react.dev/learn/thinking-in-react)
- [Spring Security](https://spring.io/projects/spring-security)
- [Database Design](https://www.mysqltutorial.org/mysql-database-design/)

---

## 🎉 **Conclusion**

This Employee Management System provides a complete solution for managing employees, departments, and user authentication. The system is built with modern technologies and follows best practices for security, scalability, and maintainability.

### **Key Achievements**
- ✅ Complete user lifecycle management
- ✅ Role-based access control
- ✅ Dynamic department management
- ✅ Dual authentication methods
- ✅ Responsive web interface
- ✅ RESTful API design
- ✅ Comprehensive documentation

### **Next Steps**
1. Implement password hashing for production
2. Add comprehensive testing suite
3. Implement advanced features (reporting, analytics)
4. Add mobile application support
5. Implement real-time notifications
6. Add data export/import capabilities

The system is ready for development, testing, and deployment with all core features fully functional!