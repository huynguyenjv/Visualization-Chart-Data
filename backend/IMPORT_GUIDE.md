# Hướng dẫn Import Maven Project vào IntelliJ IDEA

## Bước 1: Đóng project hiện tại (nếu đang mở)
- File → Close Project

## Bước 2: Import project
1. Chọn **Open** hoặc **Import Project**
2. Tìm và chọn thư mục: `/home/huynguyen/source/Visualization-Chart-Data/backend`
3. IntelliJ sẽ tự động phát hiện `pom.xml`

## Bước 3: Cấu hình Maven
1. Khi hộp thoại import xuất hiện, đảm bảo:
   - **Import project from external model** → chọn **Maven**
   - ✅ Import Maven projects automatically
   - ✅ Create module groups for multi-module Maven projects
   - ✅ Keep source and test folders on reimport
   
2. Click **Next** → **Finish**

## Bước 4: Cấu hình JDK
1. File → Project Structure (Ctrl+Alt+Shift+S)
2. Project Settings → Project
   - **SDK**: Chọn JDK 17 hoặc 21
   - **Language level**: 21 (nếu dùng JDK 21) hoặc 17

## Bước 5: Cài đặt Lombok Plugin
1. File → Settings (Ctrl+Alt+S)
2. Plugins → Marketplace
3. Tìm "Lombok" → Install
4. Restart IntelliJ

## Bước 6: Enable Annotation Processing
1. File → Settings (Ctrl+Alt+S)
2. Build, Execution, Deployment → Compiler → Annotation Processors
3. ✅ Enable annotation processing

## Bước 7: Reload Maven Project
1. Mở Maven tool window (View → Tool Windows → Maven)
2. Click icon "Reload All Maven Projects" (biểu tượng mũi tên tròn)
3. Chờ IntelliJ download dependencies

## Bước 8: Verify Build
Chạy lệnh trong Terminal của IntelliJ:
```bash
mvn clean install
```

## Bước 9: Run Application
1. Tìm file `CustomerNetworkBackendApplication.java`
2. Right-click → Run 'CustomerNetworkBackendApplication'
3. Hoặc dùng run configuration đã tạo

## Kiểm tra kết quả
- ✅ Backend chạy trên: http://localhost:8080
- ✅ Test login: POST http://localhost:8080/api/auth/login
  ```json
  {
    "username": "admin",
    "password": "admin123"
  }
  ```

## Nếu vẫn gặp lỗi Gradle
Chạy lệnh sau để force Maven:
```bash
cd /home/huynguyen/source/Visualization-Chart-Data/backend
mvn clean install -U
```

Sau đó trong IntelliJ:
- View → Tool Windows → Maven
- Right-click trên project → Reimport
