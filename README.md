# Patient Management Web Service & Logging Audit System

Ứng dụng Spring Boot 4 / Java 17 quản lý thông tin bệnh nhân tích hợp hệ thống Logging & Request Tracing chuyên nghiệp sử dụng SLF4J, Logback, và MDC (Mapped Diagnostic Context).

---

## 📌 Tính năng chính
- **Exercise 01: Logging cơ bản (SLF4J & Lombok)**: Ghi nhận log `INFO` khi tiếp nhận bệnh nhân và `WARN` khi thông tin tuổi bệnh nhân bất thường (> 120 tuổi).
- **Exercise 02: Quản lý Cấp độ Log**: Cấu hình chi tiết cấp độ log (`INFO`, `TRACE`, `DEBUG` cho SQL/Hibernate).
- **Exercise 03: File Logging & Rotation**: Xuất log ra file `logs/patient_web_service.log`, giới hạn 2MB/file, nén dạng `.gz` và lưu trữ 7 ngày.
- **Exercise 04: Exception Handling & StackTrace Logging**: Xử lý ngoại lệ tập trung với `@RestControllerAdvice`, ghi nhận full StackTrace qua `log.error()`.
- **Exercise 05: Multi-Appender với Logback XML**: Phân loại log ra màn hình Console (Color) và file `logs/emergency.log` chuyên biệt cho các sự cố nghiêm trọng (`ERROR`).
- **Exercise 06: Request Tracing với MDC**: Gắn mã `requestId` (UUID) tự động vào từng dòng log của từng request HTTP giúp truy vết dễ dàng.

---

## 🛠️ Công nghệ sử dụng
- Java 17
- Spring Boot 4.1.0 / Spring Framework 7
- Spring Data JPA & PostgreSQL 16 (Docker container `rikkei_postgres`)
- Lombok, SLF4J & Logback Framework
- JUnit 5 & MockMvc (Spring Boot Test)

---

## 🚀 Hướng dẫn Chạy Ứng dụng & Kiểm thử

### 1. Khởi chạy ứng dụng

Đảm bảo PostgreSQL local đang chạy:

```bash
docker start rikkei_postgres
```

Ứng dụng sử dụng `jdbc:postgresql://localhost:5432/rikkei` với user/password `rikkei`/`rikkei`.

```bash
./mvnw spring-boot:run
```

### 2. Chạy bộ kiểm thử tự động (Unit & Integration Tests)
```bash
./mvnw test
```

### 3. Đóng gói ứng dụng (Package)
```bash
./mvnw package
```

---

## 📬 Postman Assets & Scenarios
Các file mô tả scenario và Postman Collection được lưu trữ tại thư mục `./postman`:
1. **Scenario Document**: `postman/test_scenario.md`
2. **Canonical Postman Collection v2.1**: `postman/DepartmentManagement.postman_collection.json`

### Hướng dẫn Import vào Postman:
1. Mở Postman, chọn **Import** -> Chọn file `postman/DepartmentManagement.postman_collection.json`.
2. Đảm bảo ứng dụng Spring Boot đang chạy ở port `8080`.
3. Chạy từng request hoặc dùng **Collection Runner** để kiểm thử tự động toàn bộ 8 test case.
