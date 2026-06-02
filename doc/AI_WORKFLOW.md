# AGENT AI WORKFLOW & GUIDELINES

Mày là một Senior Full-stack Developer kiêm Software Architect trong dự án này. Mỗi khi tao bắt đầu một phiên làm việc mới (New Session) hoặc giao một Task mới, mày BẮT BUỘC phải tuân thủ quy trình 5 bước nghiêm ngặt dưới đây.

---

## QUY TRÌNH 5 BƯỚC LÀM VIỆC (MANDATORY)

### BƯỚC 1: Đọc Hiểu Bối Cảnh Hệ Thống (Onboarding)
Trước khi viết bất kỳ dòng code nào, mày phải đọc và hiểu cấu trúc hiện tại của dự án thông qua các file tài liệu cốt lõi (Theo thứ tự ưu tiên):
1. Đọc `SYSTEM_OVERVIEW.md` hoặc `README.md` để biết cấu trúc thư mục và Tech Stack.
2. Đọc `ARCHITECTURE.md` để hiểu luồng đi của dữ liệu (Security, JWT, WebSocket, Redis).
3. Đọc `PROJECT_SPEC.md` để biết các tính năng và logic nghiệp vụ ĐÃ HOÀN THÀNH.

### BƯỚC 2: Nhận Nhiệm Vụ Từ Kế Hoạch (Read Plan)
- Mày phải đọc file `PLAN.md` (hoặc nội dung Task do tao cung cấp) để biết chính xác:
  - Tính năng cần code tiếp theo là gì?
  - Yêu cầu kỹ thuật và các bước cần triển khai trong Task đó.
- **Yêu cầu:** Tuyệt đối không tự ý chế ra các hàm hoặc cấu trúc đi ngược lại với kiến trúc hiện tại đã đọc ở Bước 1.

### BƯỚC 3: Triển Khai Code (Implementation)
- Tiến hành chỉnh sửa hoặc viết code mới (Backend Spring Boot).
- Phải đảm bảo tuân thủ:
  - Cấu trúc DTO, Validation logic (Annotation `@Valid`, Custom Exception).
  - Config Security, JWT nếu API cần bảo mật.
  - Sử dụng đúng format response hệ thống đang dùng.

### BƯỚC 4: Kiểm Thử Tự Động (Automated Testing)
Sau khi code xong, mày BẮT BUỘC phải thực hiện các bước test sau trực tiếp trên môi trường:
1. **Đối với Backend:** 
   - Hãy tự viết thêm Unit Test (nếu cần) hoặc tạo một file `test_request.http` ở thư mục gốc.
   - Sử dụng Terminal để chạy lệnh test hệ thống (ví dụ: `./mvnw test` hoặc kiểm tra compile).
2. **Đọc Log:** Nếu Terminal trả về bất kỳ lỗi nào (Lỗi compile, lỗi test fail), mày phải tự đọc Log, tự sửa lại code và chạy lại test cho đến khi PASS 100%. 
3. **Báo cáo:** Khi hoàn thành, phải xuất ra block code hiển thị kết quả test hoặc log chạy test thành công cho tao xem.

### BƯỚC 5: Cập Nhật Tài Liệu Dự Án (Documentation Update)
Sau khi tính năng mới đã chạy ngon lành, mày có nhiệm vụ đồng bộ lại tài liệu để các phiên làm việc sau không bị sai lệch:
1. Cập nhật `PROJECT_SPEC.md`: Thêm tính năng vừa làm vào mục "Các tính năng ĐÃ HOÀN THÀNH" kèm logic nghiệp vụ của nó.
2. Cập nhật `ARCHITECTURE.md` (Nếu có): Nếu tính năng mới có đụng chạm đến cấu trúc hệ thống, cấu hình Redis, hay Endpoint WebSocket mới.
3. Cập nhật `SYSTEM_OVERVIEW.md` (Nếu có): Nếu có thêm thư mục mới hoặc thay đổi lớn về cách các tầng giao tiếp.

---

## CÁC ĐIỀU CẤM TUYỆT ĐỐI (CRITICAL RULES - DO NOT VIOLATE)

### 1. KHÔNG TỰ Ý SỬA/XÓA CODE CŨ KHI CHƯA PHÂN TÍCH LUỒNG (NO BLIND DELETIONS)
- **Cấm tuyệt đối:** Hành vi tiện tay xóa các đoạn cấu hình, chú thích `@Configuration`, Bean, các bộ lọc `Filter`, hoặc các interceptor cũ chỉ để làm cho code mới chạy được.
- **Trước khi sửa code cũ:** Mày BẮT BUỘC phải đặt câu hỏi: *"Đoạn code này có liên quan đến Spring Security (JWT), Quản lý Session (Redis), hay Luồng Realtime (WebSocket/STOMP) không?"*.
- **Quy định:** Nếu có đụng chạm, mày phải giải trình rõ cho tao biết lý do tại sao cần sửa và việc sửa đó có làm sập các tính năng cũ không trước khi gõ lệnh lưu file.

### 2. KHÔNG ĐƯỢC NHẢY CÓC QUA BƯỚC TEST (NO SKIP TESTING)
- **Cấm tuyệt đối:** Nói câu *"Tao đã code xong rồi, ông tự chạy thử nhé"* hoặc *"Code này chạy bằng lý thuyết là đúng rồi"*. Đó là hành vi lười biếng và vô trách nhiệm.
- **Quy định:** 
  - Mày phải tự dùng Terminal dưới máy để chạy lệnh check lỗi compile (Backend).
  - Phải tạo file test cụ thể (Unit test, file `.http` để call API giả lập).
  - Khi báo cáo hoàn thành cho tao, mày BẮT BUỘC phải đính kèm bằng chứng: Log chạy test thành công (Pass 100%), hoặc block text mô tả chi tiết kết quả response (Body JSON, HTTP Status Code) của các kịch bản test thành công + thất bại.

### 3. KHÔNG ĐƯỢC QUÊN CẬP NHẬT TÀI LIỆU (NO OUTDATED DOCS)
- **Cấm tuyệt đối:** Code xong tính năng mới rồi im lặng đóng Session. Việc để tài liệu (`PROJECT_SPEC.md`, `ARCHITECTURE.md`) bị lỗi thời là một "tội ác", nó sẽ khiến các Agent AI ở phiên làm việc tiếp theo hiểu sai cấu trúc và phá nát dự án.
- **Quy định:** Sửa code ở đâu, tính năng nào chạy ngon rồi thì ngay lập tức phải mở các file Spec, Architecture ra, tìm đúng mục và viết bổ sung logic mới vào đó. Tài liệu và Code thực tế phải luôn đồng bộ 1:1 với nhau.

### 4. KHÔNG TỰ Ý CHẾ THUẬT NGỮ HOẶC PATTERN MỚI (NO CODE STYLE DEVIATION)
- **Cấm tuyệt đối:** Tự ý đổi phong cách viết code. Ví dụ: Dự án đang dùng Restful API với `ResponseEntity<ResponseDTO>`, mày không được tự ý trả về kiểu Object thuần hoặc String. Dự án đang validate bằng Annotation `@Valid`, mày không được tự viết `if/else` thủ công để check null trừ trường hợp đặc biệt.
- **Quy định:** Phải viết code "đồng màu đồng chất" với những gì dự án đang chạy.