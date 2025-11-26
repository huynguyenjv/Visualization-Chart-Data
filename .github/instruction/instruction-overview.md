# GitHub Copilot Instructions - Customer Network Mapping Tool

## 📋 PROJECT OVERVIEW

### Project Name

Customer Network Mapping Tool - Cross-Department Customer Relationship Visualizer

### Purpose

Build a web application that helps companies visualize and manage customer relationships across multiple departments (Rice, Food, Feed, Chemical, etc.). The system enables departments to:

* View all customers across the organization
* Identify cross-selling opportunities between departments
* Manage their own customer data with appropriate access controls
* Upload/download customer data via CSV templates

### Tech Stack

* **Frontend**: ReactJS 18+ with modern hooks, Tailwind CSS for styling
* **Backend**: Java Spring Boot 3.x, Spring Security, Spring Data JPA
* **Database**: PostgreSQL 15+
* **File Processing**: Apache POI or OpenCSV for CSV handling
* **Visualization**: D3.js or Cytoscape.js for network diagram

### Key Features

1. CSV template download and upload functionality
2. Interactive network diagram showing departments and customers
3. Real-time search and filtering
4. Customer detail view with cross-sell opportunity highlighting
5. Role-based access control (view all, edit own department only)
6. Department statistics and analytics dashboard

***

## 🗄️ DATABASE SCHEMA INSTRUCTIONS

### Create PostgreSQL schema with following requirements:

#### Table: `departments`

* Primary key: `id` (UUID, auto-generated)
* `name` (VARCHAR 100, unique, not null) - Department name (e.g., "Rice", "Chemical")
* `code` (VARCHAR 50, unique, not null) - Department code (e.g., "RICE", "CHEM")
* `color` (VARCHAR 7) - Hex color for visualization (e.g., "#10b981")
* `description` (TEXT) - Optional department description
* `created_at`, `updated_at` (TIMESTAMP)
* Add index on `code` for fast lookup

#### Table: `customers`

* Primary key: `id` (UUID, auto-generated)
* `department_id` (UUID, foreign key to departments, not null)
* `name` (VARCHAR 200, not null) - Customer company name
* `contact_person` (VARCHAR 200) - Contact person name
* `phone` (VARCHAR 20)
* `email` (VARCHAR 100)
* `address` (TEXT)
* `products_used` (TEXT) - Products/services they currently use
* `status` (VARCHAR 50, default 'ACTIVE') - ACTIVE, INACTIVE, PROSPECT
* `revenue` (VARCHAR 50) - Revenue value (stored as string for flexibility)
* `notes` (TEXT) - Additional notes
* `created_at`, `updated_at`, `created_by`, `updated_by` (TIMESTAMP, VARCHAR)
* Add indexes on: `department_id`, `name`, `status`
* Add full-text search index on `name` and `contact_person`

#### Table: `potential_needs`

* Primary key: `id` (UUID, auto-generated)
* `customer_id` (UUID, foreign key to customers, not null, on delete cascade)
* `target_department_id` (UUID, foreign key to departments, not null)
* `priority` (VARCHAR 20) - HIGH, MEDIUM, LOW
* `notes` (TEXT) - Why this is a potential cross-sell opportunity
* `status` (VARCHAR 50) - IDENTIFIED, CONTACTED, CONVERTED, REJECTED
* `created_at`, `updated_at`
* Add composite index on `(customer_id, target_department_id)` for fast queries
* Add unique constraint on `(customer_id, target_department_id)` to prevent duplicates

#### Table: `users`

* Primary key: `id` (UUID, auto-generated)
* `username` (VARCHAR 50, unique, not null)
* `email` (VARCHAR 100, unique, not null)
* `password` (VARCHAR 255, not null) - BCrypt hashed
* `full_name` (VARCHAR 200)
* `department_id` (UUID, foreign key to departments, nullable for admins)
* `role` (VARCHAR 50, not null) - ADMIN, DEPARTMENT\_MANAGER, VIEWER
* `is_active` (BOOLEAN, default true)
* `created_at`, `updated_at`
* Add indexes on: `username`, `email`, `department_id`

#### Table: `csv_upload_history`

* Primary key: `id` (UUID, auto-generated)
* `uploaded_by` (UUID, foreign key to users, not null)
* `file_name` (VARCHAR 255)
* `records_count` (INTEGER) - Number of records processed
* `success_count` (INTEGER) - Successfully imported
* `error_count` (INTEGER) - Failed imports
* `error_details` (TEXT) - JSON array of errors
* `uploaded_at` (TIMESTAMP, default now)
* Add index on `uploaded_by` and `uploaded_at`

### Initial Data Seeds

* Create 4-5 default departments (Rice, Chemical, Food, Feed, etc.) with distinct colors
* Create 1 admin user with credentials for testing
* Create sample customers for each department with cross-sell opportunities

***

## 🔧 BACKEND INSTRUCTIONS (Java Spring Boot)

### Project Structure

```
src/main/java/com/company/customernetwork/
├── config/          # Security, CORS, File Upload configs
├── controller/      # REST API endpoints
├── service/         # Business logic
├── repository/      # JPA repositories
├── model/          # Entity classes
├── dto/            # Data Transfer Objects
├── exception/      # Custom exceptions & handlers
├── security/       # Security filters, JWT utils
└── util/           # Helper utilities (CSV parser, etc.)
```

### Core Requirements

#### 1. Security Configuration

* Implement JWT-based authentication

* Configure CORS to allow frontend origin (http://localhost:3000)

* Set up Spring Security with role-based authorization:

  * ADMIN: Full access to all endpoints
  * DEPARTMENT\_MANAGER: Can edit customers in their department, view all
  * VIEWER: Read-only access

* Secure endpoints with `@PreAuthorize` annotations

#### 2. Entity Models

Create JPA entities for all tables with:

* Proper relationships (@ManyToOne, @OneToMany)
* Cascade operations where appropriate
* Lazy/Eager fetch strategies optimized for performance
* Use `@EntityListeners` for audit fields (created\_at, updated\_at)
* Add validation annotations (@NotNull, @Email, @Size, etc.)

#### 3. DTOs (Data Transfer Objects)

Create separate DTOs for:

* CustomerDTO, CustomerDetailDTO, CustomerCreateDTO, CustomerUpdateDTO
* DepartmentDTO
* UserDTO, LoginRequestDTO, LoginResponseDTO
* PotentialNeedDTO
* CsvUploadResponseDTO
* NetworkDiagramDTO (for visualization data)

#### 4. REST API Endpoints

##### Authentication Endpoints (`/api/auth`)

* `POST /login` - Authenticate user, return JWT token
* `POST /register` - Register new user (admin only)
* `GET /me` - Get current user info

##### Department Endpoints (`/api/departments`)

* `GET /` - Get all departments
* `GET /{id}` - Get department by ID
* `GET /{id}/customers` - Get all customers in department
* `POST /` - Create department (admin only)
* `PUT /{id}` - Update department (admin only)
* `GET /{id}/statistics` - Get department stats (customer count, revenue sum, cross-sell opportunities)

##### Customer Endpoints (`/api/customers`)

* `GET /` - Get all customers with pagination, search, filter
  * Query params: `search`, `departmentId`, `status`, `page`, `size`, `sort`
* `GET /{id}` - Get customer detail with potential needs
* `POST /` - Create customer (must be in user's department unless admin)
* `PUT /{id}` - Update customer (only if in user's department or admin)
* `DELETE /{id}` - Soft delete customer (only if in user's department or admin)
* `GET /{id}/cross-sell-opportunities` - Get suggested departments based on potential needs

##### Potential Needs Endpoints (`/api/potential-needs`)

* `GET /customer/{customerId}` - Get all potential needs for a customer
* `POST /` - Add potential need
* `PUT /{id}` - Update potential need status/priority
* `DELETE /{id}` - Remove potential need

##### CSV Upload Endpoints (`/api/csv`)

* `GET /template` - Download CSV template file

* `POST /upload` - Upload and process CSV file

  * Validate CSV format
  * Parse and create/update customers
  * Create potential needs from "Potential Needs" column
  * Return success/error counts and detailed error messages
  * Log upload history

* `GET /upload-history` - Get upload history for current user

##### Network Diagram Endpoint (`/api/network`)

* `GET /diagram-data` - Get formatted data for network visualization

  * Return departments with positions
  * Return customers grouped by department
  * Return cross-sell connections
  * Apply current user's filters if any

#### 5. Service Layer Logic

##### CustomerService

* Implement business logic for CRUD operations
* Add method to check if user has permission to edit customer
* Implement search/filter logic with JPA Specifications
* Calculate cross-sell opportunities based on potential needs
* Handle cascading operations for potential needs

##### CsvService

* Parse CSV file using OpenCSV or Apache POI
* Validate each row (required fields, data types, department exists)
* Batch insert/update customers for performance
* Parse "Potential Needs" column (comma or pipe-separated) and create records
* Handle duplicate detection (by name + department)
* Generate detailed error report for failed rows

##### NetworkDiagramService

* Format data for frontend visualization
* Calculate node positions (can be simple circular layout)
* Identify cross-sell connections between customers and departments
* Apply user's department filter if they're not admin

#### 6. Exception Handling

Create global exception handler with `@ControllerAdvice`:

* ResourceNotFoundException (404)
* UnauthorizedException (403)
* ValidationException (400)
* CsvProcessingException (custom)
* Return consistent error response format with message, timestamp, and error details

#### 7. File Upload Configuration

* Configure multipart file size limits (e.g., max 10MB)
* Create temp directory for CSV processing
* Implement cleanup for processed files

#### 8. Database Initialization

* Use Flyway or Liquibase for database migrations
* Create migration scripts for schema creation
* Add data seeding script for initial departments and admin user

#### 9. Application Properties

Configure in `application.yml`:

* Database connection (PostgreSQL)
* JWT secret key and expiration time
* File upload settings (max size, allowed extensions)
* CORS allowed origins
* Logging levels
* Server port

#### 10. Testing Considerations

* Unit tests for services with Mockito
* Integration tests for repositories
* Controller tests with MockMvc
* Test CSV parsing with sample files

***

## 🎨 FRONTEND INSTRUCTIONS (ReactJS)

### Project Structure

```
src/
├── components/
│   ├── common/          # Reusable components (Button, Input, Modal, etc.)
│   ├── layout/          # Layout components (Header, Sidebar, Footer)
│   ├── auth/           # Login, Register components
│   ├── dashboard/      # Dashboard components
│   ├── customer/       # Customer list, detail, form
│   ├── network/        # Network diagram visualization
│   └── csv/            # CSV upload/download components
├── pages/              # Page components (Home, Customers, Network, etc.)
├── services/           # API service functions
├── hooks/              # Custom React hooks
├── context/            # React Context (Auth, Theme, etc.)
├── utils/              # Helper functions
├── types/              # TypeScript types (if using TS)
└── App.jsx             # Main app component
```

### Core Requirements

#### 1. Setup & Configuration

* Initialize React app with Create React App or Vite

* Install dependencies:

  * `axios` for API calls
  * `react-router-dom` for routing
  * `tailwindcss` for styling
  * `d3` or `cytoscape` for network visualization
  * `lucide-react` for icons
  * `react-hot-toast` or `react-toastify` for notifications
  * `zustand` or `react-query` for state management

* Setup Tailwind CSS with custom color palette

* Configure axios base URL and interceptors for JWT token

#### 2. Authentication Context

Create AuthContext to manage:

* Current user state
* Login/logout functions
* JWT token storage (localStorage)
* Auto-attach token to all API requests
* Redirect to login if token expired (401 response)
* Check user permissions (isAdmin, canEditDepartment)

#### 3. Routing Structure

Setup React Router with protected routes:

* `/login` - Public route
* `/` - Dashboard (protected)
* `/customers` - Customer list (protected)
* `/customers/:id` - Customer detail (protected)
* `/network` - Network diagram (protected)
* `/upload` - CSV upload page (protected)
* `/admin/users` - User management (admin only)
* `/admin/departments` - Department management (admin only)

#### 4. API Service Layer

Create service functions in `services/api.js`:

##### authService

* `login(username, password)` - POST /api/auth/login
* `getCurrentUser()` - GET /api/auth/me
* `logout()` - Clear token and redirect

##### departmentService

* `getAllDepartments()` - GET /api/departments
* `getDepartmentById(id)` - GET /api/departments/{id}
* `getDepartmentCustomers(id)` - GET /api/departments/{id}/customers
* `getDepartmentStats(id)` - GET /api/departments/{id}/statistics

##### customerService

* `getCustomers(params)` - GET /api/customers with query params
* `getCustomerById(id)` - GET /api/customers/{id}
* `createCustomer(data)` - POST /api/customers
* `updateCustomer(id, data)` - PUT /api/customers/{id}
* `deleteCustomer(id)` - DELETE /api/customers/{id}
* `getCrossSellOpportunities(id)` - GET /api/customers/{id}/cross-sell-opportunities

##### csvService

* `downloadTemplate()` - GET /api/csv/template, trigger download
* `uploadCsv(file, onProgress)` - POST /api/csv/upload with FormData
* `getUploadHistory()` - GET /api/csv/upload-history

##### networkService

* `getNetworkDiagramData()` - GET /api/network/diagram-data

#### 5. Key Components to Build

##### LoginPage

* Form with username/password inputs
* Submit handler that calls authService.login()
* Show loading state during authentication
* Display error messages
* Redirect to dashboard on success

##### Dashboard

* Display summary cards:

  * Total customers count
  * Customers by department (chart or cards)
  * Recent cross-sell opportunities
  * Upload history summary

* Quick action buttons (Add Customer, Upload CSV, View Network)

##### CustomerList Component

* Data table with columns: Name, Department, Contact, Phone, Status, Revenue, Actions
* Implement search input with debouncing
* Department filter dropdown
* Status filter (Active, Inactive, Prospect)
* Pagination controls
* Sort by columns (clickable headers)
* Row actions: View, Edit, Delete (with permission check)
* Bulk actions if needed

##### CustomerDetail Component

* Display all customer information in organized sections
* Show contact details, products used, revenue
* List all potential needs with target departments
* Highlight cross-sell opportunities in special cards
* Edit button (if user has permission)
* Action buttons: Send Email, Add Note, etc.

##### CustomerForm Component

* Reusable form for create/edit customer
* Form fields: Name, Department, Contact Person, Phone, Email, Products Used, Status, Revenue, Notes
* Multi-select or tags input for potential needs (select departments)
* Form validation with error messages
* Submit handler to call API
* Cancel button to go back

##### NetworkDiagram Component

* Canvas-based or SVG-based visualization using D3.js or Cytoscape.js
* Display departments as large center nodes with distinct colors
* Display customers as smaller nodes around their department
* Draw connections between customers and departments they belong to
* Draw dashed red lines for cross-sell opportunities (customer to target department)
* Implement zoom and pan controls
* Click on customer node to show detail modal or sidebar
* Hover on node to show tooltip with basic info
* Legend explaining node types and connection types
* Toggle to show/hide cross-sell connections

##### CsvUpload Component

* Download template button with file download

* Drag-and-drop file upload area

* File input as fallback

* Show selected file name and size

* Upload button to submit file

* Progress bar during upload

* Display upload results:

  * Success count
  * Error count
  * Detailed error list (which rows failed and why)

* Option to download error report as CSV

* Link to view newly imported customers

##### DepartmentStats Component

* Display department information
* Statistics: Total customers, Active customers, Revenue sum
* Chart showing status breakdown (pie or bar chart)
* List of top customers by revenue
* Cross-sell opportunities count with details

#### 6. Custom Hooks

##### useAuth

* Return current user, login, logout functions, isAuthenticated, hasRole

##### useCustomers

* Fetch customers with filters using react-query or similar
* Return data, loading, error, refetch function
* Handle caching and background refetching

##### useDebounce

* Debounce search input value to avoid excessive API calls

##### usePermission

* Check if current user can perform action (edit, delete) on resource
* Return boolean and helper functions

#### 7. State Management

Use React Query (TanStack Query) for server state:

* Cache API responses
* Auto-refetch on window focus
* Handle loading and error states
* Optimistic updates for mutations

Use Zustand or Context for client state:

* UI state (modals open/closed, selected filters)
* Form state
* Temporary data

#### 8. UI/UX Considerations

* Use Tailwind CSS for consistent styling
* Create design system with color palette matching departments
* Implement loading skeletons for better perceived performance
* Show toast notifications for success/error actions
* Confirm dialogs before delete operations
* Responsive design for mobile/tablet/desktop
* Accessibility: proper ARIA labels, keyboard navigation
* Dark mode toggle (optional)

#### 9. Error Handling

* Display user-friendly error messages
* Network error fallback component
* Retry mechanism for failed requests
* Global error boundary to catch React errors

#### 10. Performance Optimization

* Lazy load routes with React.lazy()
* Memoize expensive computations with useMemo
* Optimize re-renders with React.memo
* Virtual scrolling for large customer lists
* Debounce search inputs
* Code splitting for network visualization library

***

## 🚀 IMPLEMENTATION WORKFLOW

### Phase 1: Backend Setup

1. Initialize Spring Boot project with dependencies
2. Create database schema and run migrations
3. Implement entity models and repositories
4. Build authentication and security
5. Create basic CRUD endpoints for departments and customers
6. Test with Postman/Insomnia

### Phase 2: Frontend Setup

1. Initialize React project and install dependencies
2. Setup routing and authentication flow
3. Create reusable components (buttons, inputs, modals)
4. Implement API service layer
5. Build login page and protect routes

### Phase 3: Core Features

1. Backend: Implement CSV upload/download endpoints
2. Frontend: Build customer list and detail pages
3. Backend: Implement search, filter, pagination
4. Frontend: Add search and filter UI
5. Backend: Implement potential needs and cross-sell logic
6. Frontend: Display cross-sell opportunities in customer detail

### Phase 4: Visualization

1. Backend: Create network diagram data endpoint
2. Frontend: Integrate D3.js or Cytoscape.js
3. Frontend: Build interactive network diagram with all features
4. Test visualization with various data scenarios

### Phase 5: Polish & Testing

1. Add error handling and validation
2. Implement loading states and notifications
3. Add access control and permission checks
4. Write unit and integration tests
5. Perform end-to-end testing
6. Optimize performance

***

## 📝 NOTES FOR GITHUB COPILOT

### Best Practices to Follow

* Use meaningful variable and function names
* Add JSDoc comments for all service functions
* Follow REST API naming conventions
* Use DTOs to avoid exposing entity internals
* Implement proper error handling with try-catch
* Log important operations and errors
* Use transactions for operations that modify multiple tables
* Validate all user inputs on backend
* Never trust frontend validation alone
* Use parameterized queries to prevent SQL injection
* Hash passwords with BCrypt
* Set appropriate HTTP status codes

### Security Considerations

* Never expose sensitive data in API responses
* Always check user permissions before operations
* Sanitize file uploads (CSV)
* Limit file upload size
* Rate limit API endpoints (Spring Security)
* Use HTTPS in production
* Set secure cookie flags for tokens
* Implement CSRF protection

### Code Style

* Backend: Follow Google Java Style Guide
* Frontend: Use ESLint with Airbnb config
* Use consistent indentation (2 spaces)
* Keep functions small and focused
* Extract magic numbers to constants
* Use environment variables for configuration

***

## 🎯 SUCCESS CRITERIA

The project is complete when:

* ✅ Users can login and see dashboard
* ✅ Users can upload CSV and see customers imported
* ✅ Users can search, filter, and view customer details
* ✅ Network diagram displays all departments and customers
* ✅ Cross-sell opportunities are identified and highlighted
* ✅ Users can only edit customers in their department (unless admin)
* ✅ All API endpoints are secured with JWT
* ✅ Error handling is comprehensive and user-friendly
* ✅ Application is responsive and performant
* ✅ Basic tests are written and passing

***

## 📚 ADDITIONAL RESOURCES

### Recommended Libraries & Documentation

* Spring Boot: https://spring.io/projects/spring-boot
* Spring Security: https://spring.io/projects/spring-security
* React: https://react.dev
* Tailwind CSS: https://tailwindcss.com
* D3.js: https://d3js.org
* Cytoscape.js: https://js.cytoscape.org
* React Query: https://tanstack.com/query

### Sample CSV Format

```csv
Department,Customer Name,Contact Person,Phone,Email,Products Used,Potential Needs,Status,Revenue
Rice,Tư Hùng,Anh Hùng,0901234567,tuhung@example.com,Gạo ST25,Chemical,Active,500M
Chemical,ABC Company,Chị Lan,0902345678,abc@example.com,Thuốc trừ sâu,Feed|Rice,Active,800M
```

***

**End of Instructions**
