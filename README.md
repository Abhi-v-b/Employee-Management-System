# Employee Management System

A comprehensive full-stack web application for employee management with advanced role-based authentication, department management, and user registration capabilities.

## 🌟 **Key Features**

### 🔐 **Advanced Authentication System**
- **Dual Login Methods**: Username OR Employee ID authentication
- **User Registration**: Complete web-based and API registration system
- **Role-Based Access**: ADMIN, HR, MANAGER, EMPLOYEE with specific permissions
- **Session Management**: Secure session-based authentication with auto-refresh
- **Complete User Profiles**: Full employee data integration with authentication

### 🏢 **Department Management**
- **Dynamic Department Creation**: Create new departments via web interface or API
- **Department Assignment**: Assign users to departments during registration or update existing users
- **Real-time Department Loading**: Registration form dynamically loads all available departments
- **Department Analytics**: View employees per department, search departments

### 👥 **User Management**
- **Complete User Registration**: Web form with all employee details
- **Employee Profile Management**: Full CRUD operations for employee records
- **Department Assignment**: Assign new or existing users to any department
- **Role-Based Dashboards**: Personalized dashboards based on user role

### 📊 **Management Features**
- **Attendance Tracking**: Mark attendance, view history, team monitoring
- **Leave Management**: Submit, approve, and track leave requests
- **Activity Logging**: Comprehensive audit trail of all user actions
- **Employee Analytics**: Department-wise employee distribution and statistics

## 🚀 **Quick Start Guide**

### **Prerequisites**
- Java 17+ (with JAVA_HOME set)
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+
- Modern web browser

### **1. Database Setup**
```bash
# Create database and load data
mysql -u root -p
CREATE DATABASE employee_management;
USE employee_management;
source employee_management_dummy_data.sql;
```

### **2. Backend Setup**
```bash
cd emp_backend
# Set JAVA_HOME (Windows)
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
# Start Spring Boot application
./mvnw spring-boot:run

--or 
set JAVA_HOME=C:\Program Files\Java\jdk-25
mvnw.cmd spring-boot:run
```
Backend runs on: http://localhost:8080



### **3. Frontend Setup**
```bash
cd react-employee-management
npm install
npm run dev
```
Frontend runs on: http://localhost:3000

### **4. Access the Application**
Open http://localhost:3000 in your browser

## 🔑 **Authentication Options**

### **Login Methods**
Users can login using either:
- **Username**: `john.doe` / `password123`
- **Employee ID**: `2` / `password123`

### **Test Credentials**

| Role | Username | Employee ID | Password | Department |
|------|----------|-------------|----------|------------|
| **ADMIN** | admin | 1 | admin123 | System |
| **HR Manager** | sarah.johnson | 6 | password123 | Human Resources |
| **Engineering Manager** | john.doe | 2 | password123 | Engineering |
| **Marketing Manager** | michael.brown | 8 | password123 | Marketing |
| **Finance Manager** | david.wilson | 11 | password123 | Finance |
| **Sales Manager** | jennifer.anderson | 14 | password123 | Sales |
| **Operations Manager** | brian.jackson | 17 | password123 | Operations |
| **Employee** | jane.smith | 3 | password123 | Engineering |

### **Create New Users**
- **Web Registration**: http://localhost:3000/register
- **API Registration**: POST `/api/simple-auth/register`

## 🏗️ **System Architecture**

### **Backend (Spring Boot)**
```
emp_backend/
├── src/main/java/com/example/demo/
│   ├── controller/           # REST API endpoints
│   │   ├── SimpleAuthController.java      # Authentication & Registration
│   │   ├── SimpleEmployeeController.java  # Employee management
│   │   └── SimpleDepartmentController.java # Department management
│   ├── service/             # Business logic layer
│   ├── model/               # JPA entities
│   ├── repository/          # Data access layer
│   └── config/              # Configuration classes
└── src/main/resources/
    └── application.properties # Database configuration
```

### **Frontend (React)**
```
react-employee-management/
├── src/
│   ├── components/          # Reusable components
│   │   ├── dashboards/      # Role-specific dashboards
│   │   ├── Layout.jsx       # Main layout wrapper
│   │   └── Navbar.jsx       # Navigation component
│   ├── contexts/            # React contexts
│   │   └── AuthContext.jsx  # Authentication state
│   ├── pages/               # Page components
│   │   ├── Login.jsx        # Login page
│   │   ├── Register.jsx     # Registration page
│   │   ├── Dashboard.jsx    # Main dashboard router
│   │   └── DepartmentManagement.jsx # Department management
│   └── services/            # API service layer
└── public/                  # Static assets
```

## � **APiI Endpoints**

### **Authentication**
- `POST /api/simple-auth/login` - User login (username or employee ID)
- `POST /api/simple-auth/register` - User registration
- `POST /api/simple-auth/logout` - User logout
- `GET /api/simple-auth/status` - Authentication status

### **Employee Management**
- `GET /api/employees` - Get all employees (role-based access)
- `POST /api/employees` - Create new employee (Admin/HR only)
- `GET /api/employees/{id}` - Get employee by ID
- `PUT /api/employees/{id}` - Update employee
- `PUT /api/employees/{id}/department` - Update employee department
- `DELETE /api/employees/{id}` - Delete employee (Admin only)

### **Department Management**
- `GET /api/departments` - Get all departments
- `POST /api/departments` - Create new department (Admin/HR only)
- `GET /api/departments/{id}` - Get department by ID
- `PUT /api/departments/{id}` - Update department
- `DELETE /api/departments/{id}` - Delete department (Admin only)
- `GET /api/departments/{id}/employees` - Get employees in department

## 🎯 **Role-Based Features**

### **ADMIN Dashboard**
- Full system access and management
- Employee and department CRUD operations
- System activity logs and analytics
- User role management

### **HR Dashboard**
- Employee records management
- Department management
- Leave request approvals
- HR analytics and reporting

### **MANAGER Dashboard**
- Team member management
- Team attendance tracking
- Leave request approvals for team
- Department overview

### **EMPLOYEE Dashboard**
- Personal attendance tracking
- Leave request submission
- Personal profile management
- View team and department info



## 🛠️ **Technology Stack**

### **Backend**
- **Framework**: Spring Boot 3.2.1
- **Database**: MySQL 8.0+ with JPA/Hibernate
- **Security**: Session-based authentication
- **Build Tool**: Maven 3.9.5
- **Java Version**: 17+

### **Frontend**
- **Framework**: React 18 with Vite
- **Styling**: Tailwind CSS
- **Routing**: React Router v6
- **State Management**: React Context API
- **HTTP Client**: Fetch API

### **Database**
- **Primary Database**: MySQL 8.0+
- **ORM**: Hibernate/JPA
- **Connection Pool**: HikariCP
- **Schema Management**: JPA Auto-DDL

## 📋 **Development Setup**

### **Environment Variables**
```bash
# Backend (application.properties)
spring.datasource.url=jdbc:mysql://localhost:3306/employee_management
spring.datasource.username=root
spring.datasource.password=root

# Frontend (Vite proxy)
# Automatically proxies /api requests to localhost:8080
```

### **Development Commands**
```bash
# Backend
cd emp_backend
./mvnw spring-boot:run

# Frontend
cd react-employee-management
npm run dev

# Database
mysql -u root -p < employee_management_dummy_data.sql
```

## 🧪 **Testing the System**

### **1. Basic Authentication Test**
```bash
# Test login with username
curl -X POST http://localhost:8080/api/simple-auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john.doe","password":"password123"}'

# Test login with employee ID
curl -X POST http://localhost:8080/api/simple-auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"2","password":"password123"}'
```

### **2. User Registration Test**
```bash
curl -X POST http://localhost:8080/api/simple-auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username":"newuser",
    "password":"password123",
    "firstName":"New",
    "lastName":"User",
    "email":"new@company.com",
    "departmentId":1,
    "role":"EMPLOYEE"
  }'
```

### **3. Department Creation Test**
```bash
curl -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "name":"Customer Support",
    "description":"Customer service and support team"
  }'
```

## 🔒 **Security Features**

- **Session-Based Authentication**: Secure HTTP sessions with automatic timeout
- **Role-Based Access Control**: Endpoint-level authorization based on user roles
- **CORS Configuration**: Properly configured cross-origin resource sharing
- **Input Validation**: Server-side validation for all user inputs
- **SQL Injection Prevention**: JPA/Hibernate parameterized queries
- **XSS Protection**: React's built-in XSS protection

## 📊 **Database Schema**

### **Key Tables**
- `simple_users` - Authentication and basic user info
- `employees` - Complete employee profiles and relationships
- `departments` - Department information and structure
- `attendance` - Employee attendance records
- `leave_requests` - Leave request management
- `simple_activity_logs` - System activity audit trail

### **Relationships**
- SimpleUser ↔ Employee (1:1) - Authentication linked to employee profile
- Employee → Department (N:1) - Employee belongs to department
- Employee → Employee (N:1) - Manager relationship
- Employee → Attendance (1:N) - Employee attendance records
- Employee → LeaveRequest (1:N) - Employee leave requests

## 🚀 **Deployment**

### **Production Considerations**
1. **Security**: Implement password hashing (currently plain text for development)
2. **Database**: Use production MySQL instance with proper credentials
3. **Environment**: Set production environment variables
4. **Build**: Create production builds for both frontend and backend
5. **SSL**: Enable HTTPS for production deployment

### **Build Commands**
```bash
# Backend JAR
cd emp_backend
./mvnw clean package

# Frontend Build
cd react-employee-management
npm run build
```

## 📚 **Additional Documentation**

- [Authentication Guide](AUTHENTICATION_GUIDE.md) - Detailed authentication system documentation
- [User Creation Guide](USER_CREATION_GUIDE.md) - Complete user registration documentation
- [Department Management Guide](DEPARTMENT_MANAGEMENT_GUIDE.md) - Department management features

## 🤝 **Contributing**

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request



---

## 🎉 **Quick Demo**

1. **Start the system** (backend + frontend)
2. **Visit**: http://localhost:3000
3. **Register new user** or login with test credentials
4. **Explore role-based dashboards**
5. **Create new departments** (Admin/HR)
6. **Assign users to departments**
7. **Test dual authentication** (username and employee ID)

**The system is fully functional with complete user lifecycle management!**
