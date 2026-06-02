# TỔNG QUAN HỆ THỐNG (SYSTEM OVERVIEW)

## 1. Giới thiệu & Công nghệ Sử dụng

### Mô tả Dự án
MyFSchool là một cổng thông tin quản lý giáo dục được thiết kế cho các trường học hiện đại. Hệ thống tối ưu hóa các quy trình học tập bằng cách cung cấp các giao diện tích hợp để quản lý thông tin trường học, năm học, phân lớp học sinh, xếp thời khóa biểu, quản lý bảng điểm (với tính năng tự động tính điểm trung bình GPA dạng tổng quát và phân loại học lực dựa trên Overall GPA), điểm danh học sinh, đánh giá hạnh kiểm, và kết nối thông tin với phụ huynh học sinh. Nền tảng quản lý bảo mật, thông tin đăng nhập và ánh xạ hồ sơ người dùng bằng cách tích hợp trực tiếp với Keycloak đóng vai trò là nhà cung cấp định danh trung tâm (Identity Provider - IdP) kết hợp cùng dịch vụ Spring Boot cục bộ.

### Công nghệ Sử dụng
- **Dịch vụ Backend:** Spring Boot `3.5.14`, Java `21`, Spring Data JPA, Hibernate, MapStruct, Lombok.
- **Ứng dụng Client:** Ứng dụng di động Flutter (Dart) được thiết kế để triển khai đa nền tảng (Android, iOS).
- **Hệ thống Quản lý Định danh:** Keycloak `24.0.5` (cung cấp khả năng cấp phát mã xác thực OpenID Connect OAuth2 JWT mạnh mẽ).
- **Cơ sở Dữ liệu:** MySQL (hệ quản trị cơ sở dữ liệu quan hệ).
- **Dịch vụ gửi Thông báo:** Spring Starter Mail (JavaMailSender) phục vụ việc gửi mã OTP qua email.
- **Caching & WebSockets:** **Hiện chưa triển khai** (không sử dụng bộ nhớ đệm Redis hay các kết nối WebSocket real-time trong kiến trúc hiện tại).

---

## 2. Sơ đồ Cấu trúc Thư mục Dự án

### 2.1. Cấu trúc Backend (`MyFSchool/`)
Ứng dụng Spring Boot nằm trong thư mục `MyFSchool/` và tuân thủ cấu trúc phân gói theo tầng (package-by-layer):

- [MyFSchoolApplication.java](file:///e:/SU26/PRM/Project/myfschool-be/MyFSchool/src/main/java/com/education/fschool/MyFSchoolApplication.java): Lớp khởi chạy chính của ứng dụng Spring Boot.
- `config/`: Chứa các bean cấu hình tích hợp Keycloak ([KeycloakConfig.java](file:///e:/SU26/PRM/Project/myfschool-be/MyFSchool/src/main/java/com/education/fschool/config/KeycloakConfig.java) và [KeycloakProperties.java](file:///e:/SU26/PRM/Project/myfschool-be/MyFSchool/src/main/java/com/education/fschool/config/KeycloakProperties.java)) và lớp khởi tạo dữ liệu mẫu ([DataInitializer.java](file:///e:/SU26/PRM/Project/myfschool-be/MyFSchool/src/main/java/com/education/fschool/config/DataInitializer.java)).
- `controller/`: Các lớp REST Controller định nghĩa các HTTP endpoint công khai (ví dụ: `MarkController`, `UserController`, `ClazzController`).
- `dto/`: Các đối tượng chuyển đổi dữ liệu (Data Transfer Objects) được chia tách thành:
  - `request/`: Chứa các schema nhận dữ liệu JSON từ client gửi lên (ví dụ: `UserRequest`, `VerifyRequest`).
  - `response/`: Các mô hình dữ liệu đầu ra trả về cho client (ví dụ: `ApiResponse`, `GpaResponse`, `UserResponse`).
- `entity/`: Các thực thể database ánh xạ trực tiếp đến các bảng trong MySQL bằng các annotation JPA (ví dụ: `User`, `Student`, `Mark`, `Clazz`).
- `exception/`: Bộ quản lý và xử lý lỗi tập trung của ứng dụng:
  - [ErrorCode.java](file:///e:/SU26/PRM/Project/myfschool-be/MyFSchool/src/main/java/com/education/fschool/exception/ErrorCode.java): Định nghĩa danh sách các mã lỗi nghiệp vụ, thông báo lỗi mặc định, và mã lỗi HTTP tương ứng.
  - [AppException.java](file:///e:/SU26/PRM/Project/myfschool-be/MyFSchool/src/main/java/com/education/fschool/exception/AppException.java): Ngoại lệ tùy chỉnh kế thừa `RuntimeException` chứa thông tin của một đối tượng `ErrorCode`.
  - [GlobalExceptionHandler.java](file:///e:/SU26/PRM/Project/myfschool-be/MyFSchool/src/main/java/com/education/fschool/exception/GlobalExceptionHandler.java): Bộ bắt lỗi tập trung giúp định dạng mọi ngoại lệ phát sinh thành cấu trúc `ApiResponse` thống nhất.
- `mapper/`: Các interface MapStruct dùng để tự động ánh xạ dữ liệu giữa Entity và DTO khi biên dịch mã nguồn.
- `repository/`: Các interface Spring Data JPA đảm nhận việc kết nối và thao tác dữ liệu với database MySQL.
- `service/`: Chứa các tầng xử lý logic nghiệp vụ, phân tách thành:
  - `service/` (Interface): Khai báo các phương thức nghiệp vụ (ví dụ: `UserService`, `MarkService`).
  - `service/impl/` (Lớp triển khai): Hiện thực hóa các phương thức nghiệp vụ, chứa toàn bộ logic kiểm tra ràng buộc và đánh dấu quản lý giao dịch `@Transactional`.

### 2.2. Cấu trúc Frontend Đồng cấp (`myfschoolse1912/`)
Dự án client là ứng dụng di động Flutter được tổ chức theo cấu trúc MVC sạch sẽ nằm trong thư mục `lib/vn/edu/fpt/`:

- `lib/main.dart`: Điểm khởi chạy chính của ứng dụng di động Flutter.
- `lib/vn/edu/fpt/model/`: Định nghĩa các model phía client ánh xạ trực tiếp với cấu trúc DTO trả về từ backend.
- `lib/vn/edu/fpt/controller/`: Đảm nhận việc thực hiện các cuộc gọi API, nắm giữ thông tin đăng nhập, lưu trữ token JWT cục bộ và đồng bộ dữ liệu giữa giao diện với các endpoint Spring Boot.
- `lib/vn/edu/fpt/view/`: Các widget màn hình hiển thị tương tác với người dùng theo từng vai trò (Bảng điểm dành cho giáo viên, Báo cáo học tập dành cho phụ huynh, Giao diện quản trị hệ thống).

---

## 3. Các API Endpoints Chính & Giao tiếp Dữ liệu

### 3.1. Địa chỉ Base URL
Backend được cấu hình để lắng nghe tại cổng `8083` với context path mặc định là gốc `/`:
```text
http://localhost:8083/
```

### 3.2. Danh sách các API Chính

| Nhóm chức năng | Phương thức HTTP | Đường dẫn Endpoint | Mô tả chức năng | Quyền truy cập |
| :--- | :--- | :--- | :--- | :--- |
| **Bảo mật / User** | `POST` | `/users/register` | Đăng ký ban đầu (tạo user tạm thời chưa kích hoạt và gửi OTP qua email) | Công khai (Public) |
| **Bảo mật / User** | `POST` | `/users/verify` | Gửi mã OTP 6 chữ số để xác thực tài khoản và tạo hồ sơ trên Keycloak | Công khai (Public) |
| **Xác thực** | `POST` | `/api/v1/auth/login` | Đăng nhập hệ thống (proxy qua Backend đến Keycloak Password Grant) | Công khai (Public) |
| **Xác thực** | `POST` | `/api/v1/auth/logout` | Đăng xuất, hủy session Keycloak qua refresh token | Bảo mật (Secure) |
| **Bảo mật / User** | `GET` | `/users/{userId}` | Lấy thông tin hồ sơ chi tiết của một người dùng | Bảo mật (Secure) |
| **Bảo mật / User** | `GET` | `/users` | Lấy danh sách tất cả người dùng | Bảo mật (Secure) |
| **Học vụ** | `POST` | `/classes` | Tạo lớp học mới (kiểm tra các ràng buộc năm học quá khứ) | Bảo mật (Secure) |
| **Học vụ** | `POST` | `/classes/{classId}/students` | Đăng ký danh sách học sinh vào lớp học | Bảo mật (Secure) |
| **Học vụ** | `POST` | `/teacher-class-subjects/assign`| Phân công một giáo viên dạy một môn cụ thể trong một lớp học | Bảo mật (Secure) |
| **Bảng điểm** | `POST` | `/marks` | Nhập một cột điểm cụ thể cho một học sinh | Bảo mật (Secure) |
| **Bảng điểm** | `POST` | `/marks/batch` | Nhập điểm hàng loạt cho học sinh cả lớp học | Bảo mật (Secure) |
| **Bảng điểm** | `GET` | `/marks/gpa/student/{studentId}` | Tính toán điểm trung bình môn và ĐTB học kỳ chung | Bảo mật (Secure) |
| **Bảng điểm** | `GET` | `/marks/gpa/student/{studentId}/year`| Tính toán điểm trung bình môn và ĐTB môn cả năm (công thức tổng quát HK2*2) | Bảo mật (Secure) |
| **Bảng điểm** | `GET` | `/marks/performance/student/...`| Đánh giá xếp loại học lực (Tốt, Khá, Đạt, Chưa đạt) | Bảo mật (Secure) |
| **Hạnh kiểm** | `POST` | `/conducts` | Giáo viên chủ nhiệm đánh giá hạnh kiểm học kỳ cho học sinh | Bảo mật (Secure) |
| **Điểm danh** | `POST` | `/attendance/batch` | Điểm danh hàng loạt học sinh của lớp học trong ngày | Bảo mật (Secure) |
| **Điểm danh** | `GET` | `/attendance/stats/student/...` | Lấy thống kê số buổi đi học, nghỉ học, đi muộn của học sinh | Bảo mật (Secure) |
| **Thời khóa biểu** | `POST` | `/schedules` | Xếp lịch học cho lớp (kiểm tra trùng phòng học, trùng lịch giáo viên)| Bảo mật (Secure) |

### 3.3. Luồng Giao tiếp Tích hợp giữa Frontend và Backend
Ứng dụng Flutter client giao tiếp với backend Spring Boot thông qua các yêu cầu REST HTTP tiêu chuẩn. Quy trình tích hợp khép kín hoạt động như sau:

1. **Bắt tay xác thực (Client Handshake):** Ứng dụng Flutter có thể gửi thông tin đăng nhập thông qua Backend proxy tại `POST /api/v1/auth/login` (Backend sẽ gửi Password Grant request đến Keycloak). Hoặc client có thể gửi trực tiếp đến máy chủ Keycloak tại `http://localhost:8080/realms/my-realm` sử dụng client-id là `my-app` cùng mật khẩu client secret.
2. **Lưu trữ Access Token:** Sau khi xác thực thành công, máy chủ Keycloak trả về cặp mã token JWT gồm Access Token và Refresh Token tuân thủ chuẩn OpenID Connect. Ứng dụng Flutter sẽ lưu trữ an toàn mã token này trong bộ nhớ thiết bị (hoặc bộ quản lý trạng thái state controller).
3. **Mẫu cấu trúc HTTP Interceptor:** Mọi yêu cầu API gửi từ Flutter tới backend Spring Boot (`http://localhost:8083/*`) đều đi qua một bộ lọc tự động đính kèm mã xác thực JWT Access Token vào phần header HTTP:
   ```http
   Authorization: Bearer <JWT_ACCESS_TOKEN>
   ```
4. **Xác thực mã Token trên Backend:** Backend Spring Boot sử dụng các filter nội bộ của Spring Security để kiểm tra chữ ký số, nhà cấp phát (issuer), và hạn sử dụng của mã token trong thời gian thực. Sau khi token được xác định là hợp lệ, backend sẽ chuyển tiếp yêu cầu đến REST Controller tương ứng để xử lý và trả kết quả về cho client.
