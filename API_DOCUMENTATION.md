# 📖 Customer Network Mapping Tool - API Documentation

## Base URL
```
http://localhost:8080
```

## Authentication

All endpoints except `/api/auth/login` require JWT authentication.

**Authorization Header**:
```
Authorization: Bearer <your-jwt-token>
```

---

## 🔐 Authentication Endpoints

### POST /api/auth/login
**Description**: Authenticate user and receive JWT token

**Request Body**:
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "username": "admin",
      "fullName": "System Administrator",
      "email": "admin@example.com",
      "role": "ADMIN",
      "departmentId": null,
      "active": true
    }
  }
}
```

**Error Response** (401 Unauthorized):
```json
{
  "success": false,
  "message": "Invalid username or password",
  "data": null
}
```

---

### GET /api/auth/me
**Description**: Get current authenticated user information

**Headers**:
```
Authorization: Bearer <token>
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "User retrieved successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "username": "admin",
    "fullName": "System Administrator",
    "email": "admin@example.com",
    "role": "ADMIN",
    "departmentId": null,
    "active": true
  }
}
```

---

### POST /api/auth/register
**Description**: Register a new user (Admin only)

**Headers**:
```
Authorization: Bearer <admin-token>
```

**Request Body**:
```json
{
  "username": "manager1",
  "password": "SecurePass123!",
  "fullName": "Department Manager",
  "email": "manager@example.com",
  "phoneNumber": "0901234567",
  "role": "DEPARTMENT_MANAGER",
  "departmentId": "dept-uuid-here"
}
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "id": "new-user-uuid",
    "username": "manager1",
    "fullName": "Department Manager",
    "email": "manager@example.com",
    "role": "DEPARTMENT_MANAGER",
    "departmentId": "dept-uuid-here",
    "active": true
  }
}
```

---

## 🏢 Department Endpoints

### GET /api/departments
**Description**: Get all departments

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Departments retrieved successfully",
  "data": [
    {
      "id": "dept-uuid-1",
      "name": "Rice Department",
      "code": "RICE",
      "description": "Rice products and trading",
      "color": "#4CAF50",
      "customerCount": 45,
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    },
    // ... more departments
  ]
}
```

---

### GET /api/departments/{id}
**Description**: Get department by ID

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Department retrieved successfully",
  "data": {
    "id": "dept-uuid-1",
    "name": "Rice Department",
    "code": "RICE",
    "description": "Rice products and trading",
    "color": "#4CAF50",
    "customerCount": 45,
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
}
```

---

### POST /api/departments
**Description**: Create new department (Admin only)

**Request Body**:
```json
{
  "name": "New Department",
  "code": "NEW",
  "description": "New department description",
  "color": "#FF5722"
}
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "Department created successfully",
  "data": {
    "id": "new-dept-uuid",
    "name": "New Department",
    "code": "NEW",
    "description": "New department description",
    "color": "#FF5722",
    "customerCount": 0,
    "createdAt": "2024-01-15T14:30:00",
    "updatedAt": "2024-01-15T14:30:00"
  }
}
```

---

### PUT /api/departments/{id}
**Description**: Update department (Admin only)

**Request Body**:
```json
{
  "name": "Updated Department Name",
  "description": "Updated description",
  "color": "#2196F3"
}
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Department updated successfully",
  "data": {
    // Updated department object
  }
}
```

---

### DELETE /api/departments/{id}
**Description**: Delete department (Admin only)

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Department deleted successfully",
  "data": null
}
```

**Note**: Cannot delete department with existing customers

---

### GET /api/departments/statistics
**Description**: Get statistics for all departments

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Department statistics retrieved successfully",
  "data": [
    {
      "departmentId": "dept-uuid-1",
      "departmentName": "Rice Department",
      "customerCount": 45,
      "activeCustomerCount": 42,
      "totalRevenue": 50000000000,
      "crossSellOpportunities": 12
    },
    // ... more departments
  ]
}
```

---

### GET /api/departments/{id}/customers
**Description**: Get all customers in a department

**Query Parameters**:
- `page` (optional, default: 0)
- `size` (optional, default: 20)

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Department customers retrieved successfully",
  "data": {
    "content": [
      {
        "id": "customer-uuid-1",
        "name": "ABC Corporation",
        // ... customer fields
      }
    ],
    "totalElements": 45,
    "totalPages": 3,
    "currentPage": 0,
    "pageSize": 20
  }
}
```

---

## 👥 Customer Endpoints

### GET /api/customers
**Description**: Get all customers (paginated)

**Query Parameters**:
- `page` (default: 0)
- `size` (default: 20)
- `sort` (optional, e.g., "name,asc")

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Customers retrieved successfully",
  "data": {
    "content": [
      {
        "id": "customer-uuid",
        "name": "ABC Corporation",
        "taxCode": "0123456789",
        "address": "123 Street, District, City",
        "contactPerson": "John Doe",
        "phoneNumber": "0901234567",
        "email": "contact@abc.com",
        "businessSector": "Manufacturing",
        "annualRevenue": 5000000000,
        "employeeCount": 50,
        "department": {
          "id": "dept-uuid",
          "name": "Rice Department",
          "code": "RICE",
          "color": "#4CAF50"
        },
        "status": "ACTIVE",
        "notes": "Important customer",
        "createdAt": "2024-01-01T10:00:00",
        "updatedAt": "2024-01-10T15:30:00"
      }
    ],
    "totalElements": 150,
    "totalPages": 8,
    "currentPage": 0,
    "pageSize": 20
  }
}
```

---

### GET /api/customers/search
**Description**: Search and filter customers

**Query Parameters**:
- `searchTerm` (optional): Search in name, tax code, contact person
- `departmentId` (optional): Filter by department UUID
- `status` (optional): ACTIVE, INACTIVE, POTENTIAL
- `minRevenue` (optional): Minimum annual revenue
- `maxRevenue` (optional): Maximum annual revenue
- `page` (default: 0)
- `size` (default: 20)
- `sort` (optional)

**Example**:
```
GET /api/customers/search?searchTerm=abc&status=ACTIVE&minRevenue=1000000000&page=0&size=20
```

**Response**: Same structure as GET /api/customers

---

### GET /api/customers/{id}
**Description**: Get customer details by ID

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Customer retrieved successfully",
  "data": {
    "id": "customer-uuid",
    "name": "ABC Corporation",
    "taxCode": "0123456789",
    "address": "123 Street, District, City",
    "contactPerson": "John Doe",
    "phoneNumber": "0901234567",
    "email": "contact@abc.com",
    "businessSector": "Manufacturing",
    "annualRevenue": 5000000000,
    "employeeCount": 50,
    "department": {
      "id": "dept-uuid",
      "name": "Rice Department",
      "code": "RICE",
      "color": "#4CAF50"
    },
    "status": "ACTIVE",
    "notes": "Important customer",
    "potentialNeeds": [
      {
        "id": "need-uuid",
        "targetDepartment": {
          "id": "other-dept-uuid",
          "name": "Chemical Department",
          "code": "CHEM"
        },
        "productService": "Industrial chemicals",
        "estimatedValue": 500000000,
        "priority": "HIGH",
        "status": "PENDING",
        "notes": "Interested in bulk chemicals",
        "createdAt": "2024-01-15T10:00:00"
      }
    ],
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-10T15:30:00"
  }
}
```

---

### POST /api/customers
**Description**: Create new customer

**Request Body**:
```json
{
  "name": "New Customer Ltd",
  "taxCode": "9876543210",
  "address": "456 Avenue, City",
  "contactPerson": "Jane Smith",
  "phoneNumber": "0909876543",
  "email": "info@newcustomer.com",
  "businessSector": "Retail",
  "annualRevenue": 3000000000,
  "employeeCount": 30,
  "departmentId": "dept-uuid-here",
  "status": "ACTIVE",
  "notes": "New potential client"
}
```

**Response** (201 Created):
```json
{
  "success": true,
  "message": "Customer created successfully",
  "data": {
    // Created customer object
  }
}
```

---

### PUT /api/customers/{id}
**Description**: Update customer

**Request Body**: Same as POST (all fields optional)

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Customer updated successfully",
  "data": {
    // Updated customer object
  }
}
```

---

### DELETE /api/customers/{id}
**Description**: Delete customer

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Customer deleted successfully",
  "data": null
}
```

---

### GET /api/customers/{id}/potential-needs
**Description**: Get cross-sell opportunities for a customer

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Potential needs retrieved successfully",
  "data": [
    {
      "id": "need-uuid",
      "customer": {
        "id": "customer-uuid",
        "name": "ABC Corporation"
      },
      "targetDepartment": {
        "id": "dept-uuid",
        "name": "Chemical Department",
        "code": "CHEM"
      },
      "productService": "Industrial chemicals",
      "estimatedValue": 500000000,
      "priority": "HIGH",
      "status": "PENDING",
      "notes": "Follow up next week",
      "createdAt": "2024-01-15T10:00:00",
      "updatedAt": "2024-01-15T10:00:00"
    }
  ]
}
```

---

## 🎯 Potential Need (Cross-Sell) Endpoints

### GET /api/potential-needs
**Description**: Get all cross-sell opportunities (paginated)

**Query Parameters**:
- `page` (default: 0)
- `size` (default: 20)
- `sort` (optional)

**Response**: List of PotentialNeedDTO objects

---

### GET /api/potential-needs/{id}
**Description**: Get cross-sell opportunity by ID

**Response** (200 OK): Single PotentialNeedDTO object

---

### POST /api/potential-needs
**Description**: Create new cross-sell opportunity

**Request Body**:
```json
{
  "customerId": "customer-uuid",
  "targetDepartmentId": "dept-uuid",
  "productService": "New product line",
  "estimatedValue": 1000000000,
  "priority": "MEDIUM",
  "status": "PENDING",
  "notes": "Customer expressed interest"
}
```

**Response** (201 Created): Created PotentialNeedDTO object

---

### PUT /api/potential-needs/{id}
**Description**: Update cross-sell opportunity

**Request Body**: Same as POST (all fields optional)

**Response** (200 OK): Updated PotentialNeedDTO object

---

### DELETE /api/potential-needs/{id}
**Description**: Delete cross-sell opportunity

**Response** (200 OK): Success message

---

## 📂 CSV Import/Export Endpoints

### GET /api/csv/template
**Description**: Download CSV template for customer import

**Response**: CSV file download

**CSV Format**:
```csv
name,taxCode,address,contactPerson,phoneNumber,email,businessSector,annualRevenue,employeeCount,departmentCode,status,notes
"ABC Corp","0123456789","123 Street","John","0901234567","john@abc.com","Manufacturing",5000000000,50,"RICE","ACTIVE","Important customer"
```

---

### POST /api/csv/upload
**Description**: Upload CSV file to import customers

**Content-Type**: `multipart/form-data`

**Request**:
```
POST /api/csv/upload
Content-Type: multipart/form-data

file: customer_data.csv
```

**Response** (200 OK):
```json
{
  "success": true,
  "message": "CSV processed successfully",
  "data": {
    "fileName": "customer_data.csv",
    "totalRows": 100,
    "successCount": 95,
    "errorCount": 5,
    "errors": [
      {
        "row": 10,
        "field": "taxCode",
        "message": "Tax code already exists"
      },
      {
        "row": 25,
        "field": "departmentCode",
        "message": "Department not found: INVALID"
      }
    ],
    "uploadedAt": "2024-01-15T14:30:00",
    "uploadedBy": "admin"
  }
}
```

---

### GET /api/csv/upload-history
**Description**: Get CSV upload history

**Query Parameters**:
- `page` (default: 0)
- `size` (default: 20)

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Upload history retrieved successfully",
  "data": {
    "content": [
      {
        "id": "upload-uuid",
        "fileName": "customer_data.csv",
        "totalRows": 100,
        "successCount": 95,
        "errorCount": 5,
        "uploadedAt": "2024-01-15T14:30:00",
        "uploadedBy": "admin"
      }
    ],
    "totalElements": 15,
    "totalPages": 1,
    "currentPage": 0,
    "pageSize": 20
  }
}
```

---

## 🌐 Network Visualization Endpoints

### GET /api/network/diagram-data
**Description**: Get network diagram data for visualization

**Query Parameters**:
- `departmentId` (optional): Filter by specific department

**Response** (200 OK):
```json
{
  "success": true,
  "message": "Network diagram data retrieved successfully",
  "data": {
    "departments": [
      {
        "id": "dept-uuid-1",
        "name": "Rice Department",
        "code": "RICE",
        "color": "#4CAF50",
        "customerCount": 45,
        "x": 400.0,
        "y": 300.0
      },
      // ... more departments positioned in circular layout
    ],
    "customers": [
      {
        "id": "customer-uuid-1",
        "name": "ABC Corporation",
        "departmentId": "dept-uuid-1",
        "status": "ACTIVE",
        "annualRevenue": 5000000000,
        "x": 450.0,
        "y": 320.0
      },
      // ... more customers
    ],
    "connections": [
      {
        "id": "conn-uuid-1",
        "sourceId": "customer-uuid-1",
        "targetId": "dept-uuid-1",
        "type": "BELONGS_TO",
        "label": null
      },
      {
        "id": "conn-uuid-2",
        "sourceId": "customer-uuid-1",
        "targetId": "dept-uuid-2",
        "type": "CROSS_SELL",
        "label": "Industrial chemicals - $500M"
      }
    ]
  }
}
```

**Connection Types**:
- `BELONGS_TO`: Customer belongs to department (solid line)
- `CROSS_SELL`: Cross-sell opportunity (dashed line)

---

## 📊 Error Response Format

All errors follow this structure:

```json
{
  "timestamp": "2024-01-15T14:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Customer not found with id: invalid-uuid",
  "path": "/api/customers/invalid-uuid",
  "validationErrors": null
}
```

**Validation Errors** (400 Bad Request):
```json
{
  "timestamp": "2024-01-15T14:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/customers",
  "validationErrors": {
    "name": "Customer name is required",
    "taxCode": "Tax code must be 10 or 13 digits",
    "email": "Invalid email format"
  }
}
```

---

## 🔒 Authorization Rules

### User Roles:
- **ADMIN**: Full access to all endpoints
- **DEPARTMENT_MANAGER**: Can manage customers in their department
- **VIEWER**: Read-only access

### Endpoint Permissions:

| Endpoint | Admin | Dept Manager | Viewer |
|----------|-------|--------------|--------|
| POST /api/auth/register | ✅ | ❌ | ❌ |
| POST /api/departments | ✅ | ❌ | ❌ |
| PUT /api/departments/* | ✅ | ❌ | ❌ |
| DELETE /api/departments/* | ✅ | ❌ | ❌ |
| POST /api/customers | ✅ | ✅* | ❌ |
| PUT /api/customers/* | ✅ | ✅* | ❌ |
| DELETE /api/customers/* | ✅ | ✅* | ❌ |
| GET /api/customers | ✅ | ✅ | ✅ |
| POST /api/csv/upload | ✅ | ✅* | ❌ |

*Department managers can only manage customers in their own department

---

## 📝 Notes

- All timestamps are in ISO 8601 format: `YYYY-MM-DDTHH:mm:ss`
- All monetary values are in VND (Vietnamese Dong)
- UUIDs are in standard format: `550e8400-e29b-41d4-a716-446655440000`
- Page numbers start from 0
- Default page size is 20 items
- Maximum page size is 100 items

---

## 🧪 Testing Tools

**Recommended tools for API testing**:
- Postman
- Insomnia
- curl
- HTTPie

**Example Postman Collection available**: Contact admin for import file
