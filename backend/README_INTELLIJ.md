# Customer Network Backend - IntelliJ IDEA Setup

## 📋 Prerequisites

- IntelliJ IDEA Ultimate (recommended) or Community Edition
- JDK 17 or higher
- PostgreSQL 15+
- Maven (bundled with IntelliJ)

## 🚀 Setup trong IntelliJ IDEA

### 1. Mở Project

1. Mở IntelliJ IDEA
2. Chọn **File → Open**
3. Chọn thư mục `backend`
4. IntelliJ sẽ tự động nhận diện Maven project và import

### 2. Configure JDK

1. **File → Project Structure** (Ctrl+Alt+Shift+S)
2. **Project Settings → Project**
3. **Project SDK**: Chọn JDK 17
4. **Project language level**: 17 - Sealed types, always-strict floating-point semantics
5. Click **OK**

### 3. Enable Annotation Processing (for Lombok)

1. **File → Settings** (Ctrl+Alt+S)
2. **Build, Execution, Deployment → Compiler → Annotation Processors**
3. Check ✅ **Enable annotation processing**
4. Click **OK**

### 4. Install Lombok Plugin (nếu chưa có)

1. **File → Settings** (Ctrl+Alt+S)
2. **Plugins**
3. Search "Lombok"
4. Install **Lombok Plugin** by JetBrains
5. Restart IntelliJ

### 5. Setup Database

```bash
# Kết nối PostgreSQL
psql -U postgres

# Tạo database
CREATE DATABASE customer_network;

# Kiểm tra
\l

# Thoát
\q
```

### 6. Configure Database trong IntelliJ

1. Mở tab **Database** (View → Tool Windows → Database)
2. Click **+** → **Data Source** → **PostgreSQL**
3. Nhập thông tin:
   - Host: `localhost`
   - Port: `5432`
   - Database: `customer_network`
   - User: `postgres`
   - Password: `postgres`
4. Test Connection → OK

## ▶️ Run Application

### Cách 1: Sử dụng Run Configuration (Recommended)

Run configuration đã được tạo sẵn: **CustomerNetworkBackendApplication**

1. Chọn configuration ở toolbar (góc trên bên phải)
2. Click nút **Run** (Shift+F10) hoặc **Debug** (Shift+F9)

### Cách 2: Run từ Main Class

1. Mở file `CustomerNetworkBackendApplication.java`
2. Click vào mũi tên xanh bên cạnh class hoặc main method
3. Chọn **Run 'CustomerNetworkBackendApplication'**

### Cách 3: Maven trong IntelliJ

1. Mở tab **Maven** (View → Tool Windows → Maven)
2. Expand **backend → Plugins → spring-boot**
3. Double-click **spring-boot:run**

### Cách 4: Terminal trong IntelliJ

```bash
# Trong Terminal tab của IntelliJ (Alt+F12)
./mvnw spring-boot:run

# Hoặc với profile cụ thể
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## 🔧 Run Configurations

### Development (mặc định)
- Profile: `dev`
- Port: `8080`
- Show SQL: `true`
- Log level: `DEBUG`

### Production
```bash
# Set environment variable trong Run Configuration:
# VM options: -Dspring.profiles.active=prod
```

## 🧪 Testing

### Run All Tests
1. Mở tab **Maven**
2. **backend → Lifecycle → test**

Hoặc:
```bash
./mvnw test
```

### Run Single Test Class
1. Mở test file
2. Click mũi tên xanh bên cạnh class name
3. Chọn **Run 'TestClassName'**

## 📊 View Application

- Application URL: http://localhost:8080
- Swagger UI (nếu có): http://localhost:8080/swagger-ui.html
- H2 Console (dev only): http://localhost:8080/h2-console

## 🔍 Debug trong IntelliJ

1. Đặt breakpoint: Click vào lề bên trái dòng code (hoặc Ctrl+F8)
2. Debug application: Shift+F9
3. Debug controls:
   - **F8**: Step Over
   - **F7**: Step Into
   - **Shift+F8**: Step Out
   - **F9**: Resume Program
   - **Ctrl+F8**: Toggle Breakpoint

## 🗄️ Database Tools trong IntelliJ

### View Tables
1. Mở tab **Database**
2. Expand **customer_network → schemas → public → tables**

### Execute SQL
1. Right-click database → **New → Query Console**
2. Viết SQL và Execute (Ctrl+Enter)

### View Flyway Migrations
```sql
SELECT * FROM flyway_schema_history;
```

### Sample Queries
```sql
-- View all departments
SELECT * FROM departments;

-- View all customers with department
SELECT c.name, c.tax_code, d.name as department 
FROM customers c 
JOIN departments d ON c.department_id = d.id;

-- View cross-sell opportunities
SELECT c.name as customer, 
       d1.name as current_dept,
       d2.name as target_dept,
       pn.product_service,
       pn.estimated_value
FROM potential_needs pn
JOIN customers c ON pn.customer_id = c.id
JOIN departments d1 ON c.department_id = d1.id
JOIN departments d2 ON pn.target_department_id = d2.id;
```

## 🔄 Hot Reload (Spring Boot DevTools)

Spring Boot DevTools đã được include trong pom.xml.

### Enable trong IntelliJ:
1. **File → Settings → Build, Execution, Deployment → Compiler**
2. Check ✅ **Build project automatically**
3. **File → Settings → Advanced Settings**
4. Check ✅ **Allow auto-make to start even if developed application is currently running**

Bây giờ khi bạn save file (Ctrl+S), application sẽ tự động reload!

## 📝 Useful Shortcuts

- **Ctrl+Alt+L**: Format code
- **Ctrl+Alt+O**: Optimize imports
- **Ctrl+Shift+F10**: Run context configuration
- **Shift+F10**: Run
- **Shift+F9**: Debug
- **Alt+F12**: Open Terminal
- **Ctrl+F9**: Build project
- **Ctrl+Shift+F9**: Rebuild project

## 🐛 Troubleshooting

### Lỗi: Cannot resolve symbol
**Fix**: File → Invalidate Caches → Invalidate and Restart

### Lỗi: Lombok annotations not working
**Fix**: 
1. Install Lombok plugin
2. Enable Annotation Processing (xem bước 3 ở trên)
3. Rebuild project (Ctrl+Shift+F9)

### Lỗi: Port 8080 already in use
**Fix**:
```bash
# Linux/Mac
lsof -i :8080
kill -9 <PID>

# Hoặc thay đổi port trong application.yml
server:
  port: 8081
```

### Lỗi: Database connection failed
**Fix**:
1. Kiểm tra PostgreSQL đang chạy: `sudo systemctl status postgresql`
2. Kiểm tra credentials trong `application.yml`
3. Kiểm tra database tồn tại: `psql -U postgres -l`

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [IntelliJ IDEA Spring Boot Guide](https://www.jetbrains.com/help/idea/spring-boot.html)
- [Project API Documentation](../API_DOCUMENTATION.md)

## 🎯 Default Credentials

```
Username: admin
Password: admin123
Role: ADMIN
```

**⚠️ Remember to change in production!**

---

**Happy Coding! 🚀**
