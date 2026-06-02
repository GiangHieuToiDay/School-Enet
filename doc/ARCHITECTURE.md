# KIẾN TRÚC HỆ THỐNG (SYSTEM ARCHITECTURE)

## 1. Công nghệ Sử dụng (Technology Stack)

### Backend (Spring Boot Core)
- **Framework chính:** Spring Boot `3.5.14`
- **Phiên bản Java:** `21`
- **Bảo mật:** Spring Security & Spring Boot OAuth2 Resource Server (được cấu hình qua cơ chế xác thực mã JWT)
- **Truy cập Dữ liệu:** Spring Data JPA tích hợp Hibernate ORM
- **Ánh xạ Đối tượng (Object Mapping):** MapStruct `1.5.5.Final` (tự động hóa việc chuyển đổi qua lại giữa các DTO và Entity)
- **Giảm thiểu mã boilerplate:** Lombok
- **Dịch vụ gửi Mail:** Spring Starter Mail (JavaMailSender) phục vụ việc gửi mã OTP qua email

### Frontend (Ứng dụng Mobile Client)
- **Framework:** Flutter (Dart) (nằm ở thư mục đồng cấp `myfschoolse1912`)
- **Giao tiếp:** Gọi REST API (thông qua các HTTP client tiêu chuẩn) có đính kèm mã xác thực Keycloak JWT Access Token ở phần header

### Cơ sở Dữ liệu & Middleware
- **Cơ sở Dữ liệu Quan hệ:** MySQL (tên cơ sở dữ liệu `keycloakdemo` được cấu hình trong `application.yml`)
- **Quản lý Định danh & Quyền truy cập (IAM):** Keycloak `24.0.5` hoạt động như một nhà cung cấp định danh trung tâm (Identity Provider - IdP)
- **Caching & Giao thức Real-time (Redis & WebSocket):** 
  > [!IMPORTANT]
  > **Các tính năng Bộ nhớ đệm (Redis) hoặc WebSocket (STOMP) hiện chưa được triển khai** trong dự án này. Không có bất kỳ thư viện Redis hay WebSocket nào được khai báo trong file `pom.xml`, và cũng không có thành phần hoặc cấu hình nào liên quan đến Redis/WebSocket tồn tại trong mã nguồn. Toàn bộ các giao tiếp đều không lưu trạng thái (stateless) và được xác thực thời gian thực thông qua mã token Keycloak OAuth2 JWT.

### Cấu hình & Biến môi trường (Environment Variables & Configuration)
Dự án sử dụng file `.env` tại thư mục gốc và file `application.yml` tại `src/main/resources/` để quản lý cấu hình:

**File `.env` (Biến môi trường):**
```properties
MAIL:g.trung.hieu.08@gmail.com
MAIL_PASSWORD:dnsg penf abkq bhhk
```

**File `application.yml` (Cấu hình Spring Boot):**
```yaml
server:
  port: 8083
  servlet:
    context-path: /
spring:
  datasource:
    url: "jdbc:mysql://localhost:3306/keycloakdemo"
    driverClassName: "com.mysql.cj.jdbc.Driver"
    username: root
    password: 1234
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
  mail:
    host: smtp.gmail.com
    port: 587
    username: ${MAIL}
    password: ${MAIL_PASSWORD}
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8080/realms/my-realm
      client:
        registration:
          keycloak:
            client-id: my-app
            client-secret: ${KEYCLOAK_CLIENT_SECRET}
        provider:
          keycloak:
            issuer-uri: http://localhost:8080/realms/my-realm
            user-name-attribute: preferred_username
keycloak:
  server-url: http://localhost:8080
  realm: my-realm
  admin-client-id: admin-cli
  admin-username: admin
  admin-password: ${KEYCLOAK_ADMIN_PASSWORD}
```

**Giải thích các cấu hình quan trọng:**
- **`server.port: 8083`:** Cổng chạy backend.
- **`spring.datasource`:** Kết nối MySQL database `keycloakdemo` tại `localhost:3306`.
- **`spring.jpa.hibernate.ddl-auto: update`:** Hibernate tự động tạo/cập nhật bảng từ Entity.
- **`spring.mail`:** Cấu hình Gmail SMTP — username và password được đọc từ biến môi trường `MAIL` và `MAIL_PASSWORD` trong `.env`.
- **`spring.security.oauth2.resourceserver.jwt.issuer-uri`:** URL của Keycloak realm dùng để xác thực JWT.
- **`keycloak.*`:** Cấu hình kết nối đến Keycloak Admin API — admin dùng tài khoản `admin` với mật khẩu lấy từ biến môi trường `KEYCLOAK_ADMIN_PASSWORD`.
- **Biến môi trường cần thiết:** `KEYCLOAK_CLIENT_SECRET` và `KEYCLOAK_ADMIN_PASSWORD` phải được cung cấp qua OS environment variables hoặc file `.env` bổ sung (không có sẵn trong `.env` hiện tại).

---

## 2. Cấu trúc các Tầng Hệ thống (System Layering)

Hệ thống backend tuân thủ cấu trúc phân tầng sạch cổ điển (Classic Layered Clean Architecture):

```mermaid
graph TD
    Client[Flutter Client] -->|HTTP Request + JWT| Controller[Controller Layer]
    Controller -->|DTO Requests| Service[Service Layer]
    Service -->|Entities| Repository[Repository Layer]
    Repository -->|SQL| Database[(MySQL DB)]
    Service -->|Admin Client SDK| Keycloak[Keycloak IAM]
    Service -->|JavaMailSender| Mailer[SMTP Server]
```

### 2.1. Tầng Controller/API (API Layer)
Nơi định nghĩa các API Endpoints trong package `com.education.fschool.controller`. Tiếp nhận các yêu cầu HTTP, xử lý biến đường dẫn (path variables), tham số yêu cầu (request params), và giải tuần tự hóa (deserialize) các chuỗi JSON gửi lên thành các DTO Request. Tầng này sẽ bọc mọi phản hồi trả về bằng đối tượng generic `ApiResponse<T>` nhằm duy trì một hợp đồng API đồng nhất với Flutter Client.

### 2.2. Tầng Service (Business Logic Layer)
Nằm trong package `com.education.fschool.service` (các interface) và `com.education.fschool.service.impl` (các lớp triển khai cụ thể). Tầng này đảm nhận:
- Thực thi tất cả các quy tắc nghiệp vụ (ví dụ: tính toán điểm trung bình môn, kiểm tra tuổi học sinh, phát hiện lịch học trùng lặp).
- Quản lý các ranh giới giao dịch cơ sở dữ liệu bằng cách sử dụng `@Transactional`.
- Giao tiếp trực tiếp với Keycloak bằng bean `Keycloak` admin client để tạo/xóa tài khoản và gán quyền.
- Liên kết với dịch vụ mailer để phân phối mã xác thực OTP.

### 2.3. Tầng Repository (Data Access Layer)
Nằm trong package `com.education.fschool.repository`. Gồm các interface kế thừa `JpaRepository` cung cấp sẵn các chức năng CRUD và các truy vấn tùy chỉnh nâng cao (ví dụ: `existsByTeacherIdAndDayOfWeekAndTimeSlotId`).

### 2.4. Khớp dịch chuyển DTOs & Entities (DTOs & Entities Matrix)
Nhằm tách biệt hợp đồng dữ liệu công khai ra khỏi sơ đồ cơ sở dữ liệu thực tế, hệ thống sử dụng hai mô hình riêng biệt:
- **Entities (`com.education.fschool.entity`):** Các mô hình dữ liệu ánh xạ trực tiếp đến các bảng trong MySQL thông qua các annotation JPA/Hibernate.
- **DTOs (`com.education.fschool.dto`):** Được chia tách rạch ròi thành DTO `request` (nhận dữ liệu đầu vào) và DTO `response` (định dạng dữ liệu đầu ra).
- **Mapper:** Các interface MapStruct (nằm trong package `com.education.fschool.mapper`) được đánh dấu bằng `@Mapper(componentModel = "spring")`. Trình xử lý MapStruct sẽ biên dịch các interface này thành các Spring Bean cụ thể tại thời điểm build dự án, giúp chuyển đổi nhanh chóng giữa DTO và Entity với hiệu năng cao và an toàn tuyệt đối.

---

## 3. Các Luồng Kỹ thuật Chính (Core Technical Flows)

### 3.1. Bảo mật & Vòng đời Yêu cầu (Security & Request Lifecycle)

```mermaid
sequenceDiagram
    autonumber
    actor Client as Flutter Client
    participant Keycloak as Keycloak Server
    participant Backend as Spring Boot Backend
    
    Client->>Keycloak: POST /protocol/openid-connect/token (Thông tin đăng nhập)
    Keycloak-->>Client: 200 OK (Mã JWT Access Token)
    Client->>Backend: GET /marks/student/123 (Authorization: Bearer <JWT>)
    Note over Backend: Bộ JwtDecoder xác thực chữ ký token & issuer-uri
    Backend->>Backend: Nhúng thông tin xác thực vào SecurityContextHolder
    Backend->>Backend: Thực thi logic trong Controller & Service
    Backend-->>Client: 200 OK (Chuỗi JSON ApiResponse)
```

1. **Xác thực tài khoản (Authentication):** Ứng dụng Flutter Client gửi thông tin đăng nhập trực tiếp đến Keycloak Server (`http://localhost:8080/realms/my-realm`) sử dụng các luồng OpenID Connect (OIDC) tiêu chuẩn. Client sẽ nhận về mã xác thực JWT access token đã được ký.
2. **Ủy quyền yêu cầu (Authorization):** Đối với mọi yêu cầu gọi API bảo mật, client sẽ đính kèm mã xác thực JWT này vào header HTTP dạng: `Authorization: Bearer <Token>`.
3. **Kiểm tra tính hợp lệ của Token (Token Verification):** Spring Boot backend sử dụng thư viện `spring-boot-starter-oauth2-resource-server` để tự động giải mã JWT:
   - Tải về các khóa công khai (JWKS) từ đường dẫn Keycloak `issuer-uri` để kiểm tra tính hợp lệ của chữ ký số token.
   - Phân tích các claim trong token và thiết lập ngữ cảnh bảo mật cho người dùng trong bộ `SecurityContextHolder`.
4. **Các đường dẫn Bảo mật và Công khai (Protected Paths vs Public Paths):**
   - **Đường dẫn Công khai (PermitAll):** API đăng ký `/users/register` và xác thực `/users/verify` được mở công khai cho mọi client để phục vụ luồng tạo tài khoản mới trước khi đăng nhập.
   - **Đường dẫn Bảo mật:** Tất cả các API chức năng còn lại (`/marks/**`, `/classes/**`, `/students/**`, v.v.) đều được bảo vệ nghiêm ngặt và yêu cầu phải đính kèm mã Keycloak JWT token hợp lệ.

### 3.2. Luồng Đăng nhập & Đăng xuất qua Backend Proxy (Login/Logout Flow)
Bổ sung luồng xác thực mới: Backend Spring Boot đóng vai trò proxy trung gian giữa Client và Keycloak, thay vì Client gọi trực tiếp Keycloak.

```mermaid
sequenceDiagram
    autonumber
    actor Client as Flutter Client
    participant Backend as Spring Boot Backend
    participant Keycloak as Keycloak Server
    
    rect rgb(200, 220, 250)
        Note over Client,Keycloak: LOGIN FLOW
        Client->>Backend: POST /api/v1/auth/login (username, password)
        Note over Backend: AuthController nhận request
        Backend->>Keycloak: POST /realms/my-realm/protocol/openid-connect/token (grant_type=password, client_id, client_secret, username, password)
        alt Thành công
            Keycloak-->>Backend: 200 OK (access_token, refresh_token, expires_in)
            Backend-->>Client: 200 OK (ApiResponse<LoginResponse>)
        else Thất bại (sai credentials)
            Keycloak-->>Backend: 401 Unauthorized
            Backend-->>Client: 401 (ApiResponse{code:1104, message:"Invalid username or password"})
        end
    end
    
    rect rgb(220, 240, 200)
        Note over Client,Keycloak: LOGOUT FLOW
        Client->>Backend: POST /api/v1/auth/logout (refresh_token) Authorization: Bearer <JWT>
        Note over Backend: Xác thực JWT token trước
        Backend->>Keycloak: POST /realms/my-realm/protocol/openid-connect/logout (client_id, client_secret, refresh_token)
        alt Thành công
            Keycloak-->>Backend: 204 No Content
            Backend-->>Client: 200 OK (ApiResponse success)
        else Thất bại
            Keycloak-->>Backend: 400 Bad Request
            Backend-->>Client: 400 (ApiResponse{code:1105, message:"Logout failed"})
        end
    end
```

**Chi tiết triển khai:**
- **Controller:** `AuthController` tại package `controller`, mapping `/api/v1/auth`.
- **Service:** `AuthServiceImpl` sử dụng `RestTemplate` để gọi Keycloak token/logout endpoints.
- **Config:** Endpoint `/api/v1/auth/login` được thêm vào `permitAll()` trong `SecurityConfig.securityFilterChain()`. Endpoint `/api/v1/auth/logout` yêu cầu `isAuthenticated()` (theo fallback `.anyRequest().authenticated()`).
- **RestTemplate Bean:** Được khai báo trong `SecurityConfig` để inject vào `AuthServiceImpl`.
- **Thông tin đăng nhập:** `client_id` là `my-app`, `client_secret` được đọc từ biến môi trường `KEYCLOAK_CLIENT_SECRET`.
- **Mã lỗi mới:** `INVALID_CREDENTIALS(1104)` - sai username/password; `LOGOUT_FAILED(1105)` - logout thất bại.

### 3.3. Giao thức Realtime WebSocket
> [!NOTE]
> **Hiện chưa triển khai.** Không có bất kỳ bộ xử lý thông điệp WebSocket hay cấu hình broker nào trong mã nguồn dự án. Mọi giao tiếp đều tuân thủ mô hình REST API dạng kéo (pull-based) thông thường.

### 3.4. Cấu hình Security Filter Chain (Security Configuration)
Cấu hình bảo mật tập trung tại lớp `SecurityConfig` trong package `config`:

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/users/register", "/users/verify").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            )
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }
}
```

**Chi tiết cấu hình:**
- **Public Endpoints:** Có 3 endpoint được permitAll — `POST /users/register`, `POST /users/verify` và `POST /api/v1/auth/login` — phục vụ luồng đăng ký OTP và đăng nhập hệ thống.
- **Yêu cầu Xác thực:** Mọi request khác đều yêu cầu `authenticated()`, tức phải có JWT token hợp lệ trong header `Authorization: Bearer <token>`.
- **OAuth2 Resource Server:** Cấu hình `oauth2ResourceServer` với JWT decoder tự động tải JWKS từ issuer-uri `http://localhost:8080/realms/my-realm` để xác thực chữ ký số token.
- **CSRF:** Tắt hoàn toàn (`csrf.disable()`) do hệ thống sử dụng cơ chế stateless JWT, không dùng session cookie.
- **Session Management:** Chế độ `STATELESS` — không tạo HTTP session, mỗi request đều được xác thực độc lập qua JWT.
- **Method Security:** `@EnableMethodSecurity` kích hoạt các annotation `@PreAuthorize` trên từng phương thức Controller, cho phép kiểm soát quyền truy cập chi tiết đến từng endpoint.

### 3.5. Trích xuất Vai trò từ Keycloak JWT (Role Extraction)
Quá trình trích xuất vai trò từ JWT được thực hiện thông qua `JwtAuthenticationConverter` tùy chỉnh trong `SecurityConfig`:

```java
@Bean
public JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(jwt -> {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null) return List.of();
        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) realmAccess.get("roles");
        if (roles == null) return List.of();
        return roles.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    });
    return converter;
}
```

**Cơ chế hoạt động:**
1. Keycloak phát hành JWT access token chứa claim `realm_access` với cấu trúc:
   ```json
   {
     "realm_access": {
       "roles": ["USER_TEACHER", "offline_access", "uma_authorization"]
     }
   }
   ```
2. `JwtAuthenticationConverter` đọc claim `realm_access.roles` từ JWT.
3. Mỗi role string được bọc trong `SimpleGrantedAuthority` **không có prefix** (không dùng `ROLE_`). Ví dụ: role `"ADMIN"` trở thành authority `"ADMIN"`.
4. Các authority này được nạp vào `SecurityContextHolder` và sử dụng trong `@PreAuthorize` annotations.

**Các authority name được sử dụng trong toàn hệ thống:**
- `ADMIN` — Quyền quản trị hệ thống, toàn quyền CRUD.
- `USER_TEACHER` — Giáo viên, quyền ghi trên các API nghiệp vụ.
- `USER_STUDENT` — Học sinh, quyền đọc và truy vấn.
- `USER_PARENT` — Phụ huynh, quyền đọc và truy vấn.
- `USER` — Vai trò mặc định.

**Authorization expressions (`@PreAuthorize`) phổ biến:**
| Expression | Mục đích |
|---|---|
| `isAuthenticated()` | Endpoint đọc — tất cả người dùng đã xác thực |
| `hasAuthority('ADMIN')` | Endpoint quản trị hệ thống |
| `hasAnyAuthority('ADMIN', 'USER_TEACHER')` | Endpoint ghi nghiệp vụ (điểm, điểm danh, ...) |

### 3.6. Luồng Đồng bộ hóa Người dùng Keycloak & Giao dịch Bù trừ (Keycloak User Sync & Compensation Flow)
Khi người dùng đăng ký tài khoản, backend quản lý việc lưu thông tin trên cơ sở dữ liệu cục bộ và Keycloak theo mô hình giao dịch phân tán có bù trừ:

```mermaid
sequenceDiagram
    autonumber
    Client->>Backend: POST /users/register (UserRequest)
    Backend->>Backend: Kiểm tra tính duy nhất trong DB bằng code
    Backend->>Backend: Tạo mã OTP & Lưu bản ghi TEMP_user (verified=false) vào DB cục bộ
    Backend->>Mailer: sendMail(otp)
    Backend-->>Client: Trả về UserResponse (TEMP_ID)
    
    Client->>Backend: POST /users/verify (Email, OTP)
    Backend->>Backend: Xác thực mã OTP hợp lệ & chưa quá 5 phút
    Backend->>Keycloak: Tạo người dùng qua Admin client SDK & gán các role tương ứng
    Note over Backend: Keycloak tạo thành công và trả về mã UUID
    
    alt Lưu DB Cục bộ Thành công
        Backend->>Backend: Xóa bản ghi TEMP_user
        Backend->>Backend: Lưu bản ghi người dùng chính thức với ID là Keycloak UUID
        Backend-->>Client: 200 OK (Thông tin UserResponse đã xác thực)
    else Lưu DB Cục bộ Thất bại (Ngoại lệ phát sinh)
        Note over Backend: Giao dịch DB cục bộ tự động rollback
        Backend->>Keycloak: Gửi yêu cầu xóa Người dùng vừa tạo (Giao dịch bù trừ)
        Backend-->>Client: 500 Internal Error
    end
```

- **Giai đoạn Tạm thời (Temp Stage):** Đăng ký ban đầu sẽ lưu một bản ghi tạm trong DB với ID có tiền tố `TEMP_` và trạng thái `verified = false`. OTP được phân phối qua email.
- **Xác thực & Đồng bộ (Verification & Sync):** Khi gửi yêu cầu xác thực OTP:
  1. Backend gọi API đến Keycloak để đăng ký tài khoản và thông tin mật khẩu chính thức.
  2. Backend thực hiện gán các vai trò tương ứng trên Keycloak dựa trên quyền của người dùng.
  3. Keycloak trả về mã định danh duy nhất dạng UUID.
  4. Giao dịch cơ sở dữ liệu cục bộ sẽ xóa bản ghi người dùng tạm thời (`TEMP_user`), đồng thời chèn bản ghi người dùng chính thức mới với `id` được đặt chính xác bằng UUID của Keycloak.
- **Giao dịch Bù trừ (Compensating Rollback):** Nếu giao dịch lưu cơ sở dữ liệu cục bộ thất bại không thể commit sau khi tài khoản Keycloak đã được khởi tạo, backend sẽ bắt ngoại lệ và ngay lập tức gửi một yêu cầu xóa tài khoản Keycloak tương ứng theo ID vừa tạo. Việc này đảm bảo tính nhất quán dữ liệu giữa hai hệ thống và ngăn chặn hoàn toàn việc phát sinh các tài khoản "rác/ma" trên Keycloak.
