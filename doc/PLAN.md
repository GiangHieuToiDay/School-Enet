# 📋 TECHNICAL SPECIFICATION: AUTHENTICATION (LOGIN & LOGOUT)

## 🎯 1. MỤC TIÊU (OBJECTIVE)
Thiết kế và triển khai các API phục vụ luồng **Đăng nhập (Login)** và **Đăng xuất (Logout)** của hệ thống, tích hợp trực tiếp với Keycloak OAuth2 Resource Server. Hệ thống sử dụng cơ chế xử lý Token an toàn, hỗ trợ cơ chế Refresh Token và tích hợp phân quyền (RBAC).

---

## 🔑 2. LUỒNG NGHIỆP VỤ (AUTHENTICATION FLOW)

### A. Luồng Đăng Nhập (Login Flow)
1. Client gửi `username` và `password` lên Backend API (`/api/v1/auth/login`).
2. Backend sử dụng `WebClient` hoặc `RestTemplate` để gửi request theo chuẩn OAuth2 (Password Grant Type) sang Endpoint của Keycloak (`/realms/{realm}/protocol/openid-connect/token`).
3. Keycloak xác thực thông tin:
    - **Nếu hợp lệ:** Trả về bộ Token bao gồm: `access_token`, `refresh_token`, `expires_in`.
    - **Nếu sai thông tin:** Trả về lỗi 401/400.
4. Backend nhận dữ liệu từ Keycloak, xử lý bọc lại thành cấu hình DTO chuẩn của hệ thống và trả về cho Client.

### B. Luồng Đăng Xuất (Logout Flow)
1. Client gửi request chứa `refresh_token` lên Backend API (`/api/v1/auth/logout`).
2. Backend gửi request sang Endpoint hủy session của Keycloak (`/realms/{realm}/protocol/openid-connect/logout`) kèm theo `client_id`, `client_secret`, và `refresh_token`.
3. Keycloak hủy bỏ Session của User trên Server, làm vô hiệu hóa `refresh_token` đó.
4. Backend trả về trạng thái thành công, Client tự xóa Access Token khỏi bộ nhớ (Memory/State).

---

## 🛠️ 3. CHI TIẾT API ENDPOINTS (API SPECIFICATION)

### 📌 API 1: Đăng nhập hệ thống (Login)
- **URL:** `/api/v1/auth/login`
- **Method:** `POST`
- **Auth:** `PermitAll` (Không cần token)

**📩 Request Body (`LoginRequest`):**
```json
{
  "username": "teacher_nguyenvana",
  "password": "SecurePassword123"
}