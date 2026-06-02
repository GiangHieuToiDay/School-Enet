# ĐẶC TẢ DỰ ÁN (PROJECT SPECIFICATION)

## 1. Tổng quan Dự án (Project Overview)
- **Tên dự án:** MyFSchool
- **Mục đích cốt lõi:** MyFSchool là một hệ thống quản lý giáo dục trường học toàn diện, được thiết kế để quản lý và theo dõi các hoạt động học tập của một trường học. Hệ thống hỗ trợ quản lý hồ sơ học sinh, vai trò của giáo viên, phụ huynh, thông tin trường học, lớp học, năm học, môn học, phân công giảng dạy, thời khóa biểu lớp học, theo dõi điểm danh, bảng điểm (với các chức năng tự động tính điểm trung bình theo hệ số và xếp loại học tập dạng tổng quát dựa trên Overall GPA), và đánh giá hạnh kiểm học sinh.

---

## 2. Các Tính năng Đã Hoàn Thành & Quy tắc Nghiệp vụ Chi tiết

### 2.1. Xác thực & Phân quyền (Authentication & Authorization)
- **Các tính năng đã triển khai:**
  - **Đăng ký Tài khoản (`/users/register`):** Tạo một tài khoản người dùng tạm thời trong cơ sở dữ liệu cục bộ.
  - **Xác thực Người dùng (`/users/verify`):** Xác thực mã OTP được gửi qua email. Nếu hợp lệ, xóa tài khoản tạm thời và tạo tài khoản chính thức trong cả Keycloak và cơ sở dữ liệu cục bộ với ID đồng nhất.
  - **Xem Hồ sơ Người dùng (`/users/{userId}`):** Lấy thông tin hồ sơ người dùng cục bộ.
  - **Lấy Danh sách Tất cả Người dùng (`/users`):** Lấy danh sách tất cả các tài khoản người dùng đã đăng ký.
  - **Xóa Người dùng (`/users/{userId}`):** Xóa người dùng khỏi cả Keycloak và cơ sở dữ liệu cục bộ.
  - **Đăng nhập hệ thống (`/api/v1/auth/login`):** Xác thực người dùng qua Keycloak bằng luồng OAuth2 Password Grant. Backend proxy request đến Keycloak token endpoint, nhận access token, refresh token, và trả về cho client.
  - **Đăng xuất hệ thống (`/api/v1/auth/logout`):** Hủy session Keycloak thông qua refresh token. Backend gửi request đến Keycloak logout endpoint để vô hiệu hóa refresh token.
  - **Phân quyền dựa trên vai trò (Role-based Authorization):** Toàn bộ hệ thống API được bảo vệ bằng `@PreAuthorize` thông qua Spring Security Method Security (`@EnableMethodSecurity`). Mỗi endpoint đều được gán quyền truy cập cụ thể theo vai trò.
- **Quy tắc Nghiệp vụ (Business Rules):**
  - **Quy định về Tài khoản & Tên đăng nhập:** Được kiểm tra bằng code trong `UserServiceImpl`. Tên đăng nhập (username) là bắt buộc; nếu không được cung cấp, hệ thống sẽ tự động lấy địa chỉ email làm username. Hệ thống bắt buộc tính duy nhất đối với cả email và tên đăng nhập.
  - **Cơ chế Xác thực OTP:**
    - Đăng ký tài khoản sẽ tạo ra một mã xác thực ngẫu nhiên gồm 6 chữ số bằng cách sử dụng `SecureRandom` (trong khoảng từ `100000` đến `900000`).
    - Mã này được gửi qua email bằng `MailService` dưới dạng nội dung HTML được thiết kế riêng.
    - Mã OTP này có hiệu lực trong chính xác **5 phút**. Nếu yêu cầu xác thực gửi sau 5 phút kể từ lúc tạo OTP (`Duration.between(otpCreatedAt, now) > 5`), giao dịch sẽ thất bại với lỗi `OTP_EXPIRED`.
  - **Luồng Tích hợp Keycloak:**
    - Người dùng đã xác thực sẽ được đăng ký vào realm `my-realm` của Keycloak thông qua SDK `keycloak-admin-client`.
    - Giao dịch bù trừ (Compensation Transaction): Nếu việc tạo người dùng trong cơ sở dữ liệu cục bộ thất bại sau khi đã đăng ký trên Keycloak, một yêu cầu xóa người dùng tương ứng trên Keycloak sẽ được kích hoạt để ngăn chặn việc tạo ra các tài khoản "ma" không đồng nhất.
  - **Cơ chế Token:** Xác thực không lưu trạng thái (stateless) bằng cách sử dụng OAuth2 JWT. Thời gian hết hạn của token và việc lưu trữ refresh token được xử lý hoàn toàn trên máy chủ Keycloak. Backend Spring Boot hoạt động như một Resource Server, thực hiện xác thực các token Bearer JWT gửi đến dựa trên issuer `http://localhost:8080/realms/my-realm`.
  - **Luồng Login/Logout qua Backend Proxy:** Bổ sung 2 endpoint proxy ở phía backend:
    - **Login (`POST /api/v1/auth/login`):** Client gửi username/password, backend dùng `RestTemplate` gửi Password Grant request đến Keycloak token endpoint (`/realms/my-realm/protocol/openid-connect/token`). Keycloak trả về bộ token, backend bọc vào `LoginResponse` (accessToken, refreshToken, expiresIn, tokenType, scope) và trả về client. Endpoint này được `permitAll` trong SecurityConfig.
    - **Logout (`POST /api/v1/auth/logout`):** Client gửi refresh_token, backend gửi request đến Keycloak logout endpoint (`/realms/my-realm/protocol/openid-connect/logout`) kèm client_id, client_secret để hủy session. Endpoint yêu cầu `isAuthenticated()`.
  - **Mã lỗi mới:** Bổ sung `INVALID_CREDENTIALS(1104)` trả về 401 khi sai username/password, và `LOGOUT_FAILED(1105)` trả về 400 khi logout thất bại.
  - **Các Quyền / Vai trò (Roles / Authorities):** Các vai trò trên Keycloak được ánh xạ thành các quyền người dùng cục bộ. Các vai trò chính được khởi tạo bởi `DataInitializer` bao gồm:
    - `ADMIN`: Quyền quản trị hệ thống, có toàn quyền CRUD trên toàn bộ API.
    - `USER`: Vai trò người dùng mặc định.
    - `USER_TEACHER`: Được gán cho giáo viên, có quyền ghi (create/update/delete) trên các API nghiệp vụ (điểm, điểm danh, hạnh kiểm, v.v.).
    - `USER_PARENT`: Được gán cho phụ huynh.
    - `USER_STUDENT`: Được gán cho học sinh.
  - **Phân quyền API (Authorization Matrix):** Hệ thống sử dụng `@PreAuthorize` trên từng phương thức Controller với 3 mức:
    - `isAuthenticated()`: Áp dụng cho các endpoint **đọc** (GET), thống kê, tính GPA — tất cả người dùng đã xác thực đều có thể truy cập.
    - `hasAuthority('ADMIN')`: Áp dụng cho các endpoint **quản trị hệ thống** (tạo trường học, năm học, môn học, lớp học, quản lý người dùng).
    - `hasAnyAuthority('ADMIN', 'USER_TEACHER')`: Áp dụng cho các endpoint **ghi nghiệp vụ** (tạo/sửa/xóa điểm, điểm danh, hạnh kiểm, học sinh, giáo viên, lịch học).
    - **Danh sách endpoint public:** Các endpoint `POST /users/register`, `POST /users/verify` và `POST /api/v1/auth/login` được cấu hình public qua `SecurityConfig.securityFilterChain()`. Đăng ký và xác thực OTP phục vụ tạo tài khoản mới; login phục vụ xác thực người dùng đã có tài khoản Keycloak.

### 2.2. Quản lý Giáo dục Trường học (Học tập / Lớp học / Môn học)
- **Các tính năng đã triển khai:**
  - Quản lý hồ sơ trường học (`/schools`).
  - Cấu hình năm học (`/academic-years`).
  - Đăng ký môn học theo trường học/khối lớp (`/subjects`).
  - Tạo lớp học (`/classes`).
  - Đăng ký học sinh vào lớp học đơn lẻ hoặc hàng loạt (`/classes/{classId}/students`).
  - Phân công giáo viên chủ nhiệm (`/classes/{classId}/homeroom`).
  - Phân công giảng dạy (`/teacher-class-subjects/assign`). Xác định rõ ai dạy môn gì ở lớp nào.
- **Quy tắc Nghiệp vụ & Xác thực (Business Rules & Validations):**
  - **Tạo & Xóa mềm Lớp học:**
    - Tên lớp học phải là duy nhất trong cùng một trường học và năm học.
    - Không thể tạo lớp học cho một năm học trong quá khứ (ví dụ: `startYear < currentYear - 1`).
    - Một giáo viên chỉ có thể làm giáo viên chủ nhiệm (`homeroomTeacher`) cho duy nhất một lớp học.
    - Xóa cứng lớp học chỉ được phép nếu lớp đó chưa có học sinh nào đăng ký học. Nếu đã có học sinh đăng ký, hệ thống sẽ thực hiện **xóa mềm** bằng cách chuyển trạng thái lớp học thành `"INACTIVE"`.
  - **Đăng ký Học sinh vào Lớp:**
    - Một học sinh không thể được đăng ký vào cùng một lớp học nhiều lần.
  - **Phân công Giảng dạy (`TeacherClassSubject`):**
    - Giáo viên, lớp học và môn học phải thuộc **cùng một trường học**.
    - Lớp học phải ở trạng thái hoạt động `"ACTIVE"`.
    - Một môn học chỉ có thể có duy nhất một giáo viên được phân công giảng dạy trong một lớp học cụ thể (`SUBJECT_ALREADY_ASSIGNED_IN_CLASS`).
    - Ngăn chặn việc phân công trùng lặp (`ASSIGNMENT_ALREADY_EXISTS`).

### 2.3. Kết quả Học tập & Hạnh kiểm Học sinh (Điểm số & Hạnh kiểm)
- **Các tính năng đã triển khai:**
  - Nhập điểm đơn lẻ và hàng loạt (`/marks` và `/marks/batch`).
  - Truy vấn điểm số học sinh (`/marks/student/{studentId}`).
  - Tính điểm trung bình (GPA) học kỳ và năm học (`/marks/gpa/...`).
  - Xếp loại học lực học sinh (`/marks/performance/...`).
  - Đánh giá hạnh kiểm theo học kỳ và năm học (`/conducts`).
- **Quy tắc Nghiệp vụ & Xác thực (Business Rules & Validations):**
  - **Quy tắc Nhập điểm:**
    - Học sinh phải được đăng ký học chủ động trong lớp học đó.
    - Giáo viên nhập điểm phải được phân công giảng dạy môn học đó cho lớp học đó (`TeacherClassSubject`).
    - Điểm số phải nằm trong khoảng từ `0.0` đến `10.0`.
    - Không thể nhập điểm cho các năm học trong tương lai.
    - Các loại điểm hợp lệ và hệ số nhân tương ứng:
      - `ORAL` (Kiểm tra miệng) - Hệ số: **1**
      - `FIFTEEN_MIN` (Kiểm tra 15 phút) - Hệ số: **1**
      - `ONE_PERIOD` (Kiểm tra 1 tiết) - Hệ số: **2**
      - `MID_TERM` (Thi giữa kỳ) - Hệ số: **2**
      - `FINAL_TERM` (Thi cuối kỳ) - Hệ số: **3**
    - Chỉ cho phép **một** điểm `FINAL_TERM` duy nhất cho mỗi học sinh, môn học, học kỳ và năm học.
  - **Công thức Tính Điểm Trung bình (GPA) dạng tổng quát (Generic Weighted Average):**
    - **Hệ số điểm (Mark Multipliers):** Tuân thủ đúng quy định của Bộ GD&ĐT:
      - `ORAL` (Kiểm tra miệng) — Hệ số **1**
      - `FIFTEEN_MIN` (Kiểm tra 15 phút) — Hệ số **1**
      - `ONE_PERIOD` (Kiểm tra 1 tiết) — Hệ số **2**
      - `MID_TERM` (Thi giữa kỳ) — Hệ số **2**
      - `FINAL_TERM` (Thi cuối kỳ) — Hệ số **3**
    - **Điểm Trung bình Môn Học kỳ (ĐTBmhk):**
      $$\text{ĐTBmhk} = \frac{\sum (\text{Điểm số} \times \text{Hệ số})}{\sum \text{Các hệ số}}$$
    - **Điểm Trung bình Học kỳ Chung (GPA Học kỳ):** Trung bình cộng đơn giản của ĐTBmhk của tất cả các môn học.
    - **Điểm Trung bình Môn Cả năm (ĐTBmcn):** Tính theo đúng công thức Thông tư 22 (HK2 nhân hệ số 2):
      $$\text{ĐTBmcn} = \frac{\text{ĐTBmhk HK1} + (\text{ĐTBmhk HK2} \times 2)}{3}$$
      - **Lưu ý:** Nếu học sinh chỉ có điểm 1 học kỳ, ĐTBmcn lấy luôn điểm học kỳ đó. Chỉ khi có đủ cả 2 học kỳ mới áp dụng công thức `(HK1 + HK2*2)/3`.
    - **Điểm Trung bình Cả năm Chung (GPA Cả năm):** Trung bình cộng đơn giản của ĐTBmcn của tất cả các môn học.
  - **Xếp loại Học lực (Tổng quát - chỉ dựa trên Overall GPA):**
    - Hệ thống xếp loại học lực được thiết kế ở dạng **tổng quát (Generic)**, áp dụng đồng đều cho tất cả các môn học, không có logic khống chế riêng cho bất kỳ môn học cụ thể nào (bao gồm cả Toán, Văn hay bất kỳ môn nào khác).
    - **Tốt (`TỐT`):** Điểm trung bình chung (GPA) $\ge 8.0$.
    - **Khá (`KHÁ`):** Điểm trung bình chung (GPA) $\ge 6.5$.
    - **Đạt (`ĐẠT`):** Điểm trung bình chung (GPA) $\ge 5.0$.
    - **Chưa Đạt (`CHƯA ĐẠT`):** Điểm trung bình chung (GPA) $< 5.0$.
  - **Đánh giá Hạnh kiểm:**
    - Xếp loại hạnh kiểm phải thuộc một trong các loại: `TỐT` (Tốt), `KHÁ` (Khá), `TRUNG_BÌNH` (Trung bình), `YẾU` (Yếu).
    - **Chỉ giáo viên chủ nhiệm** của lớp mới có quyền đánh giá hạnh kiểm cho học sinh trong lớp đó (`TEACHER_NOT_HOMEROOM`).
    - Mỗi học sinh chỉ có tối đa một bản ghi đánh giá hạnh kiểm cho mỗi năm học và học kỳ.

### 2.4. Điểm danh & Thời khóa biểu
- **Các tính năng đã triển khai:**
  - Điểm danh đơn lẻ với cơ chế **upsert** (`POST /attendance`): tự động cập nhật nếu bản ghi đã tồn tại cho cùng học sinh, lớp, ngày và tiết học.
  - Điểm danh hàng loạt với cơ chế **upsert và two-phase validation** (`POST /attendance/batch`): validate tất cả học sinh trước, sau đó upsert từng bản ghi, tránh rollback toàn bộ khi một học sinh lỗi.
  - Cập nhật điểm danh (`PUT /attendance/{id}`).
  - Truy vấn điểm danh theo lớp và ngày (`GET /attendance/class/{classId}`).
  - Truy vấn điểm danh theo học sinh (`GET /attendance/student/{studentId}`).
  - Thống kê tỷ lệ điểm danh của từng học sinh (`/attendance/stats/student/{studentId}`).
  - Thống kê tỷ lệ điểm danh toàn lớp (`/attendance/stats/class/{classId}`).
  - Đăng ký thời khóa biểu lớp học (`/schedules`).
- **Quy tắc Nghiệp vụ & Xác thực (Business Rules & Validations):**
  - **Quy tắc Điểm danh:**
    - Các trạng thái điểm danh hợp lệ: `PRESENT` (Có mặt), `ABSENT_PERMITTED` (Vắng có phép), `ABSENT_UNPERMITTED` (Vắng không phép), `LATE` (Đi muộn).
    - Nếu trạng thái là `ABSENT_PERMITTED` (Vắng có phép), bắt buộc phải **cung cấp lý do nghỉ**.
    - Không thể ghi nhận điểm danh cho một ngày trong tương lai.
    - Tỷ lệ điểm danh được tính theo công thức:
      $$\text{Tỷ lệ Điểm danh} = \frac{\text{Số lần Có mặt} + \text{Số lần Đi muộn}}{\text{Tổng số Tiết học}} \times 100\%$$
    - Cả hai chức năng tạo đơn lẻ (`create`) và tạo hàng loạt (`createBatch`) đều sử dụng cơ chế **upsert**: nếu bản ghi điểm danh cho học sinh, lớp học, ngày học và tiết học đó đã tồn tại, hệ thống sẽ tự động cập nhật (update status/reason) thay vì báo lỗi trùng.
    - Trong `createBatch`, toàn bộ danh sách học sinh được **validate trước** (two-phase validation: kiểm tra status, reason, student tồn tại, student trong lớp) rồi mới lưu xuống DB, tránh tình trạng lỗi 1 học sinh làm rollback toàn bộ batch.
    - **Phân quyền điểm danh:** Chỉ `ADMIN` và `USER_TEACHER` mới có quyền tạo/sửa điểm danh. Các endpoint truy vấn và thống kê yêu cầu `isAuthenticated()`.
  - **Quy tắc Thời khóa biểu:**
    - Ngày trong tuần phải nằm trong khoảng từ `2` (Thứ Hai) đến `8` (Chủ Nhật).
    - Lớp học phải đang hoạt động (`clazz.getStatus() == "ACTIVE"`).
    - Giáo viên phải được phân công giảng dạy môn học đó cho lớp học đó.
    - **Trùng lịch Giáo viên (Teacher Conflict):** Giáo viên không thể được xếp lịch dạy hai lớp khác nhau vào cùng một ngày và cùng một tiết học.
    - **Trùng lịch Lớp học (Class Conflict):** Lớp học không thể có nhiều hơn một môn học được xếp vào cùng một ngày và cùng một tiết học.
    - **Trùng lịch Phòng học (Room Conflict):** Nếu có cung cấp tên phòng học, phòng học đó không thể được xếp cho lớp học khác vào cùng một ngày và cùng một tiết học.

### 2.5. Liên kết Phụ huynh - Học sinh
- **Các tính năng đã triển khai:**
  - Liên kết phụ huynh với học sinh (`/parent-students/link`).
  - Hủy liên kết phụ huynh khỏi học sinh (`/parent-students/unlink`).
  - Xem thông tin liên kết mối quan hệ của phụ huynh/học sinh.
- **Quy tắc Nghiệp vụ (Business Rules):**
  - Mối quan hệ liên kết hợp lệ: `FATHER` (Cha), `MOTHER` (Mẹ), `GUARDIAN` (Người giám hộ), `OTHER` (Mối quan hệ khác).
  - Mỗi học sinh bắt buộc phải có một phụ huynh chính. Phụ huynh đầu tiên được liên kết sẽ tự động được thiết lập làm phụ huynh chính (`isPrimary = true`).
  - Thiết lập một phụ huynh làm phụ huynh chính sẽ tự động hạ vai trò của phụ huynh chính cũ xuống thành phụ huynh phụ.
  - **Hạn chế hủy liên kết:** Không thể hủy liên kết của phụ huynh chính nếu học sinh đó vẫn còn các phụ huynh khác liên kết (`CANNOT_UNLINK_PRIMARY_PARENT`). Bạn phải chỉ định vai trò chính cho phụ huynh khác trước khi thực hiện hủy liên kết phụ huynh cũ.

---

## 3. Xác thực Dữ liệu & Xử lý Ngoại lệ

### 3.1. Xử lý Ngoại lệ Tập trung (Global Exception Handling)
Ứng dụng sử dụng một bộ xử lý ngoại lệ tập trung dạng `@ControllerAdvice` ([GlobalExceptionHandler.java](file:///e:/SU26/PRM/Project/myfschool-be/MyFSchool/src/main/java/com/education/fschool/exception/GlobalExceptionHandler.java)) để bắt tất cả các ngoại lệ xảy ra trong quá trình chạy và định dạng phản hồi JSON chuẩn hóa qua đối tượng `ApiResponse<T>`:
```json
{
  "code": 1002,
  "message": "User existed"
}
```
- **Cấu trúc của `ApiResponse<T>`:**
  - `code` (int): Mã thành công mặc định là `1000`. Các mã lỗi nghiệp vụ tùy chỉnh nằm trong khoảng từ `1001` đến `1103` (được định nghĩa trong enum `ErrorCode`). Các lỗi hệ thống chưa được phân loại sẽ trả về mã `9999`.
  - `message` (String): Mô tả chi tiết về lỗi xảy ra.
  - `result` (T): Dữ liệu đầu ra đi kèm. Trường này sẽ bị bỏ qua và không xuất hiện trong JSON nếu giá trị của nó là null nhờ cấu hình `@JsonInclude(JsonInclude.Include.NON_NULL)`.

- **Xử lý xác thực dữ liệu Jakarta:** Trong hàm `GlobalExceptionHandler.handlingValidation`, nếu bắt được ngoại lệ `MethodArgumentNotValidException`:
  1. Hệ thống sẽ trích xuất khóa ràng buộc xác thực bị vi phạm (ví dụ: `INVALID_PASSWORD`, `USERNAME_INVALID`).
  2. Ánh xạ lỗi đó với `ErrorCode` tương ứng.
  3. Trích xuất các thuộc tính ràng buộc (như `min`) và thay thế các placeholder động trong mẫu thông báo lỗi (ví dụ: chuyển thông báo `"Password must be at least {min} characters"` thành `"Password must be at least 8 characters"`).

### 3.2. Các Mã Trạng thái HTTP Thường Dùng (HTTP Status Codes)
Hệ thống ánh xạ các giá trị trong enum `ErrorCode` thành các mã trạng thái HTTP chuẩn của Spring (`HttpStatus`):
- **`200 OK` / `201 Created`:** Thực hiện giao dịch thành công.
- **`400 Bad Request`:** Được dùng cho các lỗi xác thực dữ liệu, trùng lịch học, tham số không hợp lệ, dữ liệu nằm ngoài khoảng cho phép, trùng khóa cơ sở dữ liệu, và mã OTP không hợp lệ hoặc hết hạn.
- **`401 Unauthorized`:** Trả về khi yêu cầu chưa được xác thực thông tin đăng nhập (ánh xạ với `UNAUTHENTICATED` / `1006`).
- **`403 Forbidden`:** Trả về khi người dùng thiếu vai trò/quyền truy cập cần thiết để thực hiện thao tác (ánh xạ với `UNAUTHORIZED` / `1007`).
- **`404 Not Found`:** Trả về khi tài nguyên yêu cầu (Người dùng, Phụ huynh, Học sinh, Môn học, Lớp học, Điểm số, Bản ghi điểm danh) không tồn tại trong cơ sở dữ liệu (ánh xạ với `HttpStatus.NOT_FOUND`).
- **`500 Internal Server Error`:** Trả về cho các ngoại lệ chưa được phân loại phát sinh trong quá trình chạy ứng dụng (ánh xạ với `HttpStatus.INTERNAL_SERVER_ERROR`).
