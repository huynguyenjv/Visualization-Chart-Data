# 🚀 Customer Network Mapping Tool - Setup Guide

## Prerequisites

Before starting, ensure you have the following installed:

- **Java 17** or higher
- **Maven 3.8+** (or use included Maven wrapper)
- **PostgreSQL 15+** 
- **Node.js 18+** (for frontend - Phase 2)
- **Git**

## 📦 Backend Setup

### Step 1: Database Setup

1. **Start PostgreSQL** (if not running):
   ```bash
   # Linux/Mac
   sudo systemctl start postgresql
   # or
   brew services start postgresql
   
   # Windows
   # Start PostgreSQL service from Services panel
   ```

2. **Create Database**:
   ```bash
   # Connect to PostgreSQL
   psql -U postgres
   
   # Create database
   CREATE DATABASE customer_network;
   
   # Verify database created
   \l
   
   # Exit psql
   \q
   ```

3. **Configure Database Connection** (if needed):
   - Edit `backend/src/main/resources/application.yml`
   - Update username/password/port if your PostgreSQL uses different credentials

### Step 2: Build Backend

```bash
cd backend

# Clean and build project
./mvnw clean install

# This will:
# - Download dependencies
# - Compile code
# - Run tests (if any)
# - Package into JAR file
```

### Step 3: Run Backend

```bash
# Run Spring Boot application
./mvnw spring-boot:run

# Or run the compiled JAR directly:
# java -jar target/customer-network-backend-0.0.1-SNAPSHOT.jar
```

**Expected Output**:
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.0)

[INFO] Starting CustomerNetworkBackendApplication...
[INFO] Flyway migration completed successfully
[INFO] Started CustomerNetworkBackendApplication in X.XXX seconds
```

**Application will be available at**: `http://localhost:8080`

### Step 4: Verify Database Migrations

```bash
# Connect to database
psql -U postgres -d customer_network

# Check migrations applied
SELECT version, description, success FROM flyway_schema_history;

# Should show:
# version |        description         | success
# --------+----------------------------+---------
#       1 | Create initial schema      | t
#       2 | Insert seed data           | t

# Check seed data
SELECT id, name, code FROM departments;
# Should show 5 departments: Rice, Chemical, Food, Feed, Fertilizer

SELECT username, role FROM users;
# Should show admin user

SELECT name, department_id FROM customers;
# Should show 4 sample customers

\q
```

## 🧪 Testing the API

### 1. Login with Admin User

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**Expected Response**:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": "uuid-here",
      "username": "admin",
      "fullName": "System Administrator",
      "email": "admin@example.com",
      "role": "ADMIN"
    }
  }
}
```

**Save the token** - you'll need it for authenticated requests!

### 2. Get Current User Info

```bash
# Replace YOUR_JWT_TOKEN with the token from login response
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 3. Get All Departments

```bash
curl -X GET http://localhost:8080/api/departments \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 4. Get Customers (with pagination)

```bash
curl -X GET "http://localhost:8080/api/customers?page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 5. Search Customers

```bash
# Search by name
curl -X GET "http://localhost:8080/api/customers/search?searchTerm=nguyen&page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Filter by department
curl -X GET "http://localhost:8080/api/customers/search?departmentId=DEPT_UUID&page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Filter by status
curl -X GET "http://localhost:8080/api/customers/search?status=ACTIVE&page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 6. Create New Customer

```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "New Customer Ltd",
    "taxCode": "0123456789",
    "address": "123 Street, City",
    "contactPerson": "John Doe",
    "phoneNumber": "0901234567",
    "email": "customer@example.com",
    "businessSector": "Manufacturing",
    "annualRevenue": 5000000000,
    "employeeCount": 50,
    "departmentId": "DEPARTMENT_UUID_HERE",
    "status": "ACTIVE"
  }'
```

### 7. Download CSV Template

```bash
curl -X GET http://localhost:8080/api/csv/template \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -o customer_template.csv
```

### 8. Upload CSV File

```bash
curl -X POST http://localhost:8080/api/csv/upload \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "file=@customer_template.csv"
```

### 9. Get Network Diagram Data

```bash
# All departments
curl -X GET http://localhost:8080/api/network/diagram-data \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Specific department only
curl -X GET "http://localhost:8080/api/network/diagram-data?departmentId=DEPT_UUID" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 📊 Testing with Postman

1. **Import Collection**:
   - Create a new collection in Postman
   - Set base URL: `http://localhost:8080`

2. **Setup Environment Variables**:
   - Create variable: `baseUrl` = `http://localhost:8080`
   - Create variable: `token` (will be set after login)

3. **Login Request**:
   - Method: POST
   - URL: `{{baseUrl}}/api/auth/login`
   - Body (JSON):
     ```json
     {
       "username": "admin",
       "password": "admin123"
     }
     ```
   - Test script (to save token):
     ```javascript
     var jsonData = pm.response.json();
     pm.environment.set("token", jsonData.data.token);
     ```

4. **For All Other Requests**:
   - Add Authorization header:
   - Type: Bearer Token
   - Token: `{{token}}`

## 🔍 Troubleshooting

### Issue: Port 8080 already in use

**Solution**:
```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>

# Or change Spring Boot port in application.yml:
server:
  port: 8081
```

### Issue: Database connection failed

**Check**:
1. PostgreSQL is running: `sudo systemctl status postgresql`
2. Database exists: `psql -U postgres -l | grep customer_network`
3. Credentials match in `application.yml`
4. Port 5432 is accessible: `nc -zv localhost 5432`

### Issue: Flyway migration failed

**Solution**:
```bash
# Connect to database
psql -U postgres -d customer_network

# Check failed migrations
SELECT * FROM flyway_schema_history WHERE success = false;

# If needed, repair Flyway
# Then in Spring Boot application:
./mvnw flyway:repair
./mvnw flyway:migrate
```

### Issue: JWT token expired

**Solution**:
- Login again to get a new token
- Token expires in 24 hours (configurable in `application.yml`)

### Issue: Maven build fails

**Solution**:
```bash
# Clean Maven cache
./mvnw clean

# Update dependencies
./mvnw dependency:resolve

# Rebuild
./mvnw clean install -U
```

## 🎯 Next Steps

After successfully running the backend:

1. **✅ Backend Verified** - You can now proceed to frontend development

2. **Frontend Setup** (Phase 2):
   ```bash
   # Create React app
   npm create vite@latest frontend -- --template react
   cd frontend
   npm install
   npm install axios react-router-dom @tanstack/react-query
   npm install -D tailwindcss postcss autoprefixer
   ```

3. **Development Workflow**:
   - Backend runs on `http://localhost:8080`
   - Frontend will run on `http://localhost:5173` (Vite) or `http://localhost:3000` (CRA)
   - CORS is configured to allow both origins

4. **Production Deployment**:
   - Build backend: `./mvnw clean package`
   - Deploy JAR file with PostgreSQL
   - Configure environment variables
   - Setup reverse proxy (Nginx)

## 📚 Additional Resources

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **Spring Security JWT**: https://jwt.io/
- **PostgreSQL Docs**: https://www.postgresql.org/docs/
- **Flyway Migrations**: https://flywaydb.org/

## 🆘 Need Help?

- Check application logs: `backend/logs/application.log`
- Check Spring Boot console output
- Verify database state with `psql`
- Review `application.yml` configuration

---

**Default Credentials**:
- Username: `admin`
- Password: `admin123`
- Role: `ADMIN` (full access)

**Important**: Change default admin password after first login in production!
