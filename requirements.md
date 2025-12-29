# Employee Management System - Requirements

## System Requirements

### Backend (Java Spring Boot)
- **Java Version**: 17 or higher
- **Maven**: 3.6+ (or use included Maven wrapper)
- **Database**: MySQL 8.0+ (for production) / H2 (for testing)
- **Spring Boot Version**: 3.2.1

### Frontend (React)
- **Node.js**: 18.0+ or 20.0+
- **npm**: 9.0+ (comes with Node.js)
- **Modern Browser**: Chrome 90+, Firefox 88+, Safari 14+

## Backend Dependencies (Maven)

### Core Dependencies
- `spring-boot-starter-web` - REST API framework
- `spring-boot-starter-data-jpa` - Database ORM
- `spring-boot-starter-security` - Authentication & Authorization
- `mysql-connector-j` - MySQL database driver
- `spring-boot-devtools` - Development tools (hot reload)

### Test Dependencies
- `spring-boot-starter-test` - Testing framework
- `h2` - In-memory database for testing

## Frontend Dependencies (npm)

### Production Dependencies
- `react@^18.2.0` - Core React library
- `react-dom@^18.2.0` - React DOM rendering
- `react-router-dom@^6.8.0` - Client-side routing
- `axios@^1.3.0` - HTTP client for API calls
- `@heroicons/react@^2.0.16` - Icon library

### Development Dependencies
- `vite@^7.3.0` - Build tool and dev server
- `@vitejs/plugin-react@^5.1.2` - Vite React plugin
- `tailwindcss@^3.2.7` - CSS framework
- `autoprefixer@^10.4.14` - CSS post-processor
- `postcss@^8.4.21` - CSS transformation tool
- `eslint@^8.34.0` - JavaScript linter
- `eslint-plugin-react@^7.32.2` - React ESLint rules
- `eslint-plugin-react-hooks@^4.6.0` - React Hooks ESLint rules

## Installation Instructions

### Backend Setup
```bash
cd emp_backend
./mvnw clean install
./mvnw spring-boot:run
```

### Frontend Setup
```bash
cd react-employee-management
npm install
npm run dev
```

## Environment Configuration

### Backend Environment Variables
- `MYSQL_HOST` - Database host (default: localhost)
- `MYSQL_PORT` - Database port (default: 3306)
- `MYSQL_DATABASE` - Database name
- `MYSQL_USERNAME` - Database username
- `MYSQL_PASSWORD` - Database password

### Frontend Environment Variables
- `VITE_API_BASE_URL` - Backend API URL (default: http://localhost:8080)

## Development Ports
- **Backend**: http://localhost:8080
- **Frontend**: http://localhost:5173 (Vite default)
- **Database**: localhost:3306 (MySQL)

## Browser Support
- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

## Minimum Hardware Requirements
- **RAM**: 4GB (8GB recommended)
- **Storage**: 2GB free space
- **CPU**: Dual-core processor (Quad-core recommended)