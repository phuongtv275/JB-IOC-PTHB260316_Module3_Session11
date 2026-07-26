# Test Scenario: Patient Management Web Service & Logging Audit

Tài liệu này mô tả chi tiết kịch bản kiểm thử (Test Scenario) cho hệ thống Web Service Quản lý Bệnh nhân (Patient Management), bao gồm các kiểm thử chức năng API và xác minh cơ chế Logging / Request Tracing (SLF4J, Logback, MDC).

---

## 📋 Cấu hình Môi trường
- **Base URL**: `{{baseUrl}}` (Mặc định: `http://localhost:8080`)
- **Headers chung**:
  - `Content-Type`: `application/json`
  - `X-Request-ID`: Optional (Tự động sinh GUID nếu không truyền)

---

## 🧪 Các Bước Thực Hiện Kịch Bản Kiểm Thử (Test Steps)

### Kịch bản 1: Thêm mới bệnh nhân hợp lệ (Exercise 01 & 06)
- **Endpoint**: `POST /api/v1/patients`
- **Mục đích**: Kiểm tra thêm bệnh nhân thành công, phản hồi HTTP 201 Created và ghi log `INFO` tên bệnh nhân kèm `requestId` MDC.
- **Request Body**:
```json
{
  "name": "Nguyen Van A",
  "age": 35,
  "gender": "Male",
  "medicalCondition": "Sot sieu vi"
}
```
- **Expected Response**: Status `201 Created`, envelope `success: true`.
- **Log Verification**: Console hiển thị log `INFO` chứa tên `"Nguyen Van A"` và mã MDC `[req:UUID]`.

---

### Kịch bản 2: Thêm mới bệnh nhân với tuổi > 120 (Exercise 01 - Warning Log)
- **Endpoint**: `POST /api/v1/patients`
- **Mục đích**: Kiểm tra log mức `WARN` khi tuổi quá cao (>120).
- **Request Body**:
```json
{
  "name": "Cu Ong Le Van C",
  "age": 125,
  "gender": "Male",
  "medicalCondition": "Suat giam tri nho"
}
```
- **Expected Response**: Status `201 Created`, `success: true`.
- **Log Verification**: Console hiển thị log mức `WARN` cảnh báo tuổi bệnh nhân > 120.

---

### Kịch bản 3: Thêm mới bệnh nhân vi phạm Validation (Validation Failure)
- **Endpoint**: `POST /api/v1/patients`
- **Mục đích**: Kiểm tra xử lý lỗi đầu vào qua Global Exception Handler.
- **Request Body**:
```json
{
  "name": "",
  "age": -10,
  "gender": "",
  "medicalCondition": null
}
```
- **Expected Response**: Status `400 Bad Request`, `success: false`, `error.code: "VALIDATION_FAILED"`.

---

### Kịch bản 4: Tìm kiếm bệnh nhân (Exercise 02 - JPA SQL Debug Logging)
- **Endpoint**: `GET /api/v1/patients/search?name=Nguyen`
- **Mục đích**: Tìm kiếm bệnh nhân theo tên và kiểm tra SQL query log của Hibernate ở mức `DEBUG`.
- **Expected Response**: Status `200 OK`, `success: true`, danh sách chứa bệnh nhân khớp từ khóa.
- **Log Verification**: Console xuất hiện câu lệnh SQL `select p1_0.id, ... from patients p1_0 where lower(p1_0.name) like ...`.

---

### Kịch bản 5: Lấy danh sách phân trang (Pagination & Keyset/Pageable)
- **Endpoint**: `GET /api/v1/patients?page=0&size=10`
- **Mục đích**: Lấy danh sách bệnh nhân phân trang.
- **Expected Response**: Status `200 OK`, `success: true`, chứa thông tin `page`, `size`, `totalElements`.

---

### Kịch bản 6: UUID không hợp lệ (400 Bad Request)
- **Endpoint**: `GET /api/v1/patients/not-a-uuid`
- **Mục đích**: Kiểm tra dữ liệu path không đúng định dạng UUID không bị xử lý như lỗi hệ thống.
- **Expected Response**: Status `400 Bad Request`, `success: false`, `error.code: "VALIDATION_FAILED"`.

### Kịch bản 7: Truy vấn bệnh nhân không tồn tại (404 Not Found)
- **Endpoint**: `GET /api/v1/patients/00000000-0000-0000-0000-000000000000`
- **Mục đích**: Kiểm tra xử lý tài nguyên không tồn tại.
- **Expected Response**: Status `404 Not Found`, `success: false`, `error.code: "NOT_FOUND"`.

---

### Kịch bản 8: Gây lỗi hệ thống cố ý (Exercise 04 & 05 - Emergency Error Logging)
- **Endpoint**: `GET /api/v1/patients/trigger-error`
- **Mục đích**: Gây lỗi 500 (Division by Zero) để kiểm tra:
  1. Client nhận `ApiResponse` mã `INTERNAL_ERROR`.
  2. Log stack trace được ghi vào file `logs/emergency.log` và `logs/patient_web_service.log`.
- **Expected Response**: Status `500 Internal Server Error`, `success: false`, `error.code: "INTERNAL_ERROR"`.
- **Log Verification**:
  - Check file `logs/emergency.log`: chứa dòng log `ERROR` cùng đầy đủ Stack Trace.
  - Check file `logs/patient_web_service.log`: chứa log `ERROR` và các log ứng dụng.

---

## 📂 Kiểm tra Log Files & Rotation (Exercise 03 & 05)
1. Thư mục `logs/` được tự động khởi tạo khi ứng dụng chạy.
2. File `logs/patient_web_service.log`: Lưu trữ toàn bộ log của hệ thống (Console & File).
3. File `logs/emergency.log`: Chỉ lọc và lưu duy nhất các log mức `ERROR`.
4. Cấu hình xoay vòng file: Giới hạn kích thước `2MB`, tự động nén `.gz` và lưu trữ tối đa `7 ngày`.
