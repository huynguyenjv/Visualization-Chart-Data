# 🌐 Customer Network Mapping Tool

A comprehensive full-stack application for managing customer relationships, tracking cross-sell opportunities, and visualizing business networks across departments.

## 🎯 Features

- **User Authentication**: JWT-based authentication with role-based access control
- **Department Management**: Organize customers by business departments
- **Customer Management**: Complete CRUD operations with advanced search/filter
- **Cross-Sell Tracking**: Identify and manage potential cross-department opportunities
- **CSV Import/Export**: Bulk customer data import with validation
- **Network Visualization**: Interactive diagram showing customer relationships
- **RESTful API**: Complete REST API with comprehensive documentation

## 🏗️ Architecture

### Backend
- **Framework**: Spring Boot 3.2.0
- **Language**: Java 17
- **Database**: PostgreSQL 15+
- **Security**: Spring Security + JWT
- **Migration**: Flyway
- **Build Tool**: Maven

### Frontend (Planned - Phase 2)
- **Framework**: React 18+
- **UI Library**: Tailwind CSS
- **State Management**: React Query
- **Visualization**: D3.js or Cytoscape.js

## 📂 Project Structure

```
.
├── backend/
│   ├── src/main/java/com/customernetwork/
│   │   ├── config/          # Configuration classes (Security, CORS)
│   │   ├── controller/      # REST API controllers (6 controllers)
│   │   ├── dto/             # Data Transfer Objects (14 DTOs)
│   │   ├── exception/       # Custom exceptions & global handler
│   │   ├── model/           # JPA entities (5 models)
│   │   ├── repository/      # Spring Data JPA repositories
│   │   ├── security/        # JWT utilities and filters
│   │   ├── service/         # Business logic layer (6 services)
│   │   └── util/            # Utility classes
│   ├── src/main/resources/
│   │   ├── application.yml  # Application configuration
│   │   └── db/migration/    # Flyway SQL migrations
│   └── pom.xml              # Maven dependencies
├── frontend/                 # (To be created in Phase 2)
├── API_DOCUMENTATION.md      # Complete API reference
├── SETUP_GUIDE.md           # Detailed setup instructions
├── IMPLEMENTATION_PROGRESS.md # Development progress tracker
└── quick-start.sh           # Automated setup script
```

## 🚀 Quick Start

### Option 1: Automated Setup (Recommended)

```bash
# Run the automated setup script
./quick-start.sh
```

This script will:
1. ✅ Check prerequisites (PostgreSQL, Java 17+)
2. ✅ Create database (\`customer_network\`)
3. ✅ Build the backend with Maven
4. ✅ Run Spring Boot application
5. ✅ Test API endpoints
6. ✅ Provide JWT token for testing

### Option 2: Manual Setup

#### 1. Create Database

```bash
psql -U postgres
CREATE DATABASE customer_network;
\q
```

#### 2. Build Backend

```bash
cd backend
./mvnw clean install
```

#### 3. Run Application

```bash
./mvnw spring-boot:run
```

Application will start on: **http://localhost:8080**

## 🔑 Default Credentials

```
Username: admin
Password: admin123
Role: ADMIN (full access)
```

**⚠️ Important**: Change the default password in production!

## 📖 API Documentation

Complete API documentation with all endpoints, request/response examples, and error handling is available in:

**[API_DOCUMENTATION.md](./API_DOCUMENTATION.md)**

### Quick API Examples

#### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

#### Get Departments
```bash
curl -X GET http://localhost:8080/api/departments \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### Search Customers
```bash
curl -X GET "http://localhost:8080/api/customers/search?searchTerm=abc&status=ACTIVE" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 📊 Database Schema

### Tables
- **departments**: Business departments (5 default: Rice, Chemical, Food, Feed, Fertilizer)
- **users**: User accounts with roles (ADMIN, DEPARTMENT_MANAGER, VIEWER)
- **customers**: Customer records with full details
- **potential_needs**: Cross-sell opportunities
- **csv_upload_history**: Audit trail for bulk imports

### Seed Data
- ✅ 5 departments with color codes
- ✅ 1 admin user
- ✅ 4 sample customers
- ✅ Sample cross-sell opportunities

## 🛠️ Technology Stack

### Backend Dependencies
- Spring Boot 3.2.0
- Spring Security 6.x
- Spring Data JPA
- PostgreSQL JDBC Driver
- Flyway Migration
- OpenCSV 5.9
- JWT (io.jsonwebtoken)
- Lombok
- Validation API

## 📝 Implementation Status

### ✅ Completed (Backend - 100%)

- [x] Project structure & configuration
- [x] Database schema & migrations
- [x] 5 JPA entity models
- [x] 5 repository interfaces
- [x] 14 DTOs with validation
- [x] JWT security configuration
- [x] 6 service classes with business logic
- [x] 6 REST controllers (full API)
- [x] Global exception handling
- [x] CSV import/export functionality
- [x] Network diagram data generation

### 🔄 Next Steps

**Phase 1: Backend Verification** (IMMEDIATE)
- [ ] Build and run application
- [ ] Test all API endpoints
- [ ] Verify database migrations
- [ ] Load testing with sample data

**Phase 2: Frontend Development**
- [ ] Initialize React project with Vite
- [ ] Setup authentication & routing
- [ ] Create UI components
- [ ] Implement customer management interface
- [ ] Build department dashboard

**Phase 3: Visualization**
- [ ] Integrate D3.js or Cytoscape.js
- [ ] Implement network diagram
- [ ] Add interactive features
- [ ] Deploy visualization

**Phase 4: Testing & Deployment**
- [ ] Unit & integration tests
- [ ] E2E testing
- [ ] Docker containerization
- [ ] Production deployment

## 🧪 Testing

### Test Authentication
```bash
# Login and get token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  | jq -r '.data.token')

echo $TOKEN
```

### Test with Postman
1. Import the API collection (see API_DOCUMENTATION.md)
2. Set environment variable: \`baseUrl\` = \`http://localhost:8080\`
3. Use login endpoint to get JWT token
4. Set token in Authorization header for other requests

## 🔒 Security Features

- ✅ JWT token-based authentication
- ✅ BCrypt password hashing
- ✅ Role-based access control (RBAC)
- ✅ CORS configuration for frontend
- ✅ Stateless session management
- ✅ Input validation on all endpoints
- ✅ SQL injection prevention (JPA)

## 📈 Performance Considerations

- Database indexing on frequently queried fields
- Pagination for large datasets
- Full-text search with PostgreSQL
- Lazy loading for JPA relationships
- Connection pooling with HikariCP

## 🐛 Troubleshooting

### Port 8080 Already in Use
```bash
# Find and kill process
lsof -i :8080
kill -9 <PID>
```

### Database Connection Failed
```bash
# Check PostgreSQL status
sudo systemctl status postgresql

# Verify database exists
psql -U postgres -l | grep customer_network
```

### Build Failures
```bash
# Clean Maven cache
./mvnw clean

# Force update dependencies
./mvnw clean install -U
```

See **[SETUP_GUIDE.md](./SETUP_GUIDE.md)** for detailed troubleshooting.

## 📚 Documentation

- **[API_DOCUMENTATION.md](./API_DOCUMENTATION.md)** - Complete API reference
- **[SETUP_GUIDE.md](./SETUP_GUIDE.md)** - Detailed setup instructions
- **[IMPLEMENTATION_PROGRESS.md](./IMPLEMENTATION_PROGRESS.md)** - Development tracker

## 🤝 Contributing

This is a demonstration project. For production use:

1. Change default credentials
2. Add comprehensive tests
3. Implement frontend
4. Setup CI/CD pipeline
5. Add monitoring & logging
6. Configure production database

## 📄 License

[MIT License](./LICENSE)

## 👥 Team

Full-stack application developed following enterprise best practices.

---

## 🎯 Current Status

**Backend**: ✅ 100% Complete and ready for testing

**Frontend**: 🔄 Pending (Phase 2)

**Visualization**: 🔄 Pending (Phase 3)

---

**Last Updated**: January 2024

For questions or issues, refer to the comprehensive documentation in this repository.
