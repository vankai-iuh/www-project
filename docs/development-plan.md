# Kế hoạch phát triển giai đoạn 1

> Lập ngày 19/11/2026. Phạm vi: 26 UC giai đoạn 1 (ADR-006), thứ tự ưu tiên Must trước Should (ADR-003). Công nghệ theo ADR-004: backend Spring Boot 4.1 (Java 21), frontend React 19 với Vite 8 và shadcn/ui, PostgreSQL 17, xác thực JWT. Thiết kế dùng làm nguồn: Class Diagram (DS-04, `design/class-diagram.md`), ERD và `design/database/schema.sql` (DS-02), quy ước API (DS-03, `design/api.md`), sơ đồ Activity của từng UC (`design/activity/UC-xx-*.md`).
> Kế hoạch này chỉ xếp thứ tự và cách làm; phân công người làm điền ở cột "Phụ trách" của `analysis/use-cases.md` sau khi nhóm họp.
> Hướng dẫn chi tiết cho từng mục (mục tiêu, vấn đề, cách tiếp cận, các bước, kiểm thử): `docs/dev-guides/` (mục lục ở `docs/dev-guides/README.md`).

## 1. Nguyên tắc chung

### 1.1. Thứ tự

Thứ tự đi theo vòng đời nghiệp vụ, vì mỗi bước cần dữ liệu của bước trước: tài khoản và tổ chức, kết nối hai bên, danh mục món và gói suất, bảng giá và hợp đồng, khung thực đơn, đặt món và đơn hàng, thanh toán. Giai đoạn 0 làm phần nền dùng chung, phải xong trước khi nhiều người cùng code.

| Giai đoạn | Nội dung | UC | Cần có trước |
|---|---|---|---|
| 0 | Nền tảng kỹ thuật | (dùng chung) | ADR-004, `schema.sql` |
| 1 | Tài khoản và tổ chức | UC-03, UC-01, UC-02, UC-06, UC-04 | Giai đoạn 0 |
| 2 | Nhà cung cấp và kết nối | UC-11, UC-12, UC-13, UC-14 | Giai đoạn 1 |
| 3 | Ngân hàng món và gói suất | UC-25, UC-28 | UC-02, UC-06 |
| 4 | Bảng giá và hợp đồng | UC-16, UC-17, UC-18, UC-19 | Giai đoạn 2, 3 |
| 5 | Khung thực đơn và thực đơn tuần | UC-26, UC-27, UC-29 | Giai đoạn 4 |
| 6 | Đặt món, chốt đơn, giao nhận | UC-32, UC-34, UC-37, UC-38 | Giai đoạn 5, UC-04 |
| 7 | Bảng kê và thanh toán | UC-22 | Giai đoạn 6 |
| 8 | Các UC mức Should | UC-41, UC-21, UC-42 | Giai đoạn 4 trở đi |
| 9 | Hoàn thiện và demo | (toàn hệ thống) | Giai đoạn 1 đến 8 |

Làm song song: sau giai đoạn 0, giai đoạn 3 (món, gói suất) làm song song với giai đoạn 2 vì chỉ cần nhà cung cấp đã xác minh. Trong một giai đoạn, mỗi người nhận trọn một UC (cả backend và frontend) để không chờ nhau.

### 1.2. Quy trình làm một UC

Mọi mục UC ở giai đoạn 1 đến 8 đi qua cùng các bước sau; phần riêng của từng UC ghi ở mục của UC đó.

1. **Hiểu yêu cầu:** đọc đặc tả UC trong `analysis/uc/uc-specs.md` (quy trình, quy tắc nghiệp vụ BR, luồng chính, thay thế, ngoại lệ, trạng thái) và sơ đồ Activity `design/activity/UC-xx-*.md`. Liệt kê các câu thông báo của hệ thống để dùng đúng chữ.
2. **Dữ liệu:** đối chiếu bảng và cột trong `schema.sql`. Thiếu thì sửa `design/tools/domain_model.py`, chạy lại `gen_vp_class.py`, `gen_erd.py`, `check_diagrams.py`, rồi viết migration Flyway mới (không sửa migration đã chạy).
3. **Backend:**
   - entity JPA (dùng Lombok), repository Spring Data;
   - service chứa quy tắc nghiệp vụ, kiểm quyền sở hữu tenant, chuyển trạng thái có `@Version` (NFR-14);
   - DTO là `record`, chuyển đổi bằng `from(entity)`; controller theo đường dẫn `/api/<module>/…` (DS-03);
   - lỗi trả theo bảng mã lỗi của DS-03, nội dung là câu thông báo trong đặc tả.
4. **Kiểm thử backend:** kiểm thử service cho từng quy tắc BR và từng ngoại lệ; kiểm thử tích hợp (trên cơ sở dữ liệu kiểm thử) cho chuyển trạng thái và cho truy cập chéo tenant (NFR-10).
5. **Frontend:** chạy lại bước sinh kiểu TypeScript từ OpenAPI; làm trang bằng component shadcn/ui, biểu mẫu bằng React Hook Form và Zod (kiểm tra giống backend), gọi API bằng TanStack Query.
6. **Rà theo kịch bản:** chạy tay luồng chính và từng ngoại lệ bằng dữ liệu mẫu của `analysis/scenario.md`.
7. **Ghi nhận:** cập nhật cột Code trong `analysis/use-cases.md`, thêm mục vào `docs/progress.md`, mở pull request vào `main` từ nhánh `<tên>/UC-xx-mo-ta-ngan`.

Một UC xong khi: luồng chính, thay thế và ngoại lệ chạy đúng câu thông báo; kiểm thử service và kiểm thử tenant đạt; pull request được một thành viên khác duyệt.

## 2. Giai đoạn 0: Nền tảng kỹ thuật

Mục tiêu: một khung chạy được từ đầu tới cuối (đăng nhập giả lập, gọi một API có kiểm quyền, hiển thị trên React) để mọi người code UC theo cùng một khuôn.

### 0.1. Khung project và môi trường chạy cục bộ

- **Vấn đề:** năm thành viên cần cùng một cấu trúc thư mục, cùng phiên bản, chạy được trên máy mà không dùng Docker.
- **Cách tiếp cận:** tạo hai project theo mục "Phiên bản" của ADR-004; cấu hình kết nối tách khỏi mã.
- **Triển khai:**
  1. Tạo `development/backend` trên start.spring.io với các dependency đã ghi trong ADR-004; thêm tay springdoc 3.x và openhtmltopdf.
  2. Tạo `development/frontend` bằng `npm create vite@latest frontend -- --template react-ts`; cài Tailwind 4 và chạy `npx shadcn@latest init`.
  3. Backend: `application.yml` chung, `application-local.yml` (bỏ qua trong git) chứa URL, tài khoản PostgreSQL, SMTP Mailpit và khóa ký JWT; có file mẫu `application-local.example.yml` để chép.
  4. Frontend: cấu hình Vite chuyển tiếp `/api` sang `http://localhost:8080`.
  5. Viết `development/README.md`: cài JDK 21, Node 24, PostgreSQL 17, Mailpit; tạo hai cơ sở dữ liệu (chạy và kiểm thử); lệnh `./mvnw spring-boot:run`, `npm run dev`.
- **Hoàn thành khi:** thành viên khác làm theo README và chạy được cả hai phần trên máy của mình.

### 0.2. Cơ sở dữ liệu, migration và dữ liệu danh mục

- **Vấn đề:** bảng phải giống ERD đã duyệt; nhiều UC cần dữ liệu danh mục có sẵn (Phường/Xã, loại bữa, mẫu hợp đồng, tài khoản quản trị nền tảng) mà giai đoạn 1 không có màn hình quản lý (UC-09 thuộc giai đoạn 2, ADR-003).
- **Cách tiếp cận:** Flyway quản lý mọi thay đổi; migration đầu tiên lấy nguyên `design/database/schema.sql`.
- **Triển khai:**
  1. `V1__init_schema.sql`: chép `schema.sql`.
  2. `V2__constraints.sql`: các ràng buộc EK-05 chưa có trong ERD: duy nhất email tài khoản, duy nhất mã số thuế theo loại tổ chức; chỉ mục duy nhất có điều kiện cho lượt đặt chưa hủy và lời mời đang chờ (NFR-07 mục 3); CHECK "đúng một trong hai" của `meal_package` (Q-84); CHECK giá trị cột trạng thái.
  3. `V3__seed_catalog.sql`: Phường/Xã dùng cho dữ liệu mẫu, loại bữa (Sáng, Trưa, Chiều, Tối kèm giờ mặc định), mẫu hợp đồng mặc định, một tài khoản quản trị nền tảng. Không chèn cột `id` (ADR-004 mục Hệ quả).
  4. Entity JPA ánh xạ bảng; `spring.jpa.hibernate.ddl-auto=validate` để phát hiện lệch giữa entity và bảng ngay khi khởi động.
- **Hoàn thành khi:** khởi động ứng dụng trên cơ sở dữ liệu rỗng thì Flyway chạy hết và Hibernate kiểm tra khớp.

### 0.3. Khuôn mã backend và xử lý lỗi

- **Vấn đề:** 26 UC do nhiều người viết dễ mỗi người một kiểu trả lỗi, kiểm tra dữ liệu và đặt tên.
- **Cách tiếp cận:** một module mẫu hoàn chỉnh (`account`) làm khuôn; xử lý lỗi tập trung.
- **Triển khai:**
  1. Package theo module (`account`, `supplier`, `contract`, `menu`, `order`, `payment`, `report`) và một package `common` (lỗi, bảo mật, thông báo, lưu file, tác vụ theo lịch).
  2. Ngoại lệ nghiệp vụ dùng chung (`BusinessException` mang mã HTTP và câu thông báo); `@RestControllerAdvice` chuyển ngoại lệ, lỗi kiểm tra dữ liệu, lỗi ràng buộc duy nhất của cơ sở dữ liệu (thành 409, NFR-07) và `OptimisticLockException` (thành 409, NFR-14) sang `ProblemDetail`.
  3. Bật springdoc; mỗi controller có mô tả để frontend sinh kiểu.
- **Hoàn thành khi:** gọi thử API mẫu với dữ liệu sai nhận 400 kèm câu thông báo tiếng Việt; Swagger UI hiện đủ API.

### 0.4. Xác thực và phân quyền

- **Vấn đề:** JWT phải vẫn thu hồi được ngay khi khóa tài khoản hay doanh nghiệp (BR-42.4, Q-64) và hết phiên sau 30 phút không thao tác (NFR-01).
- **Cách tiếp cận:** đúng mục "Xác thực bằng JWT" của ADR-004.
- **Triển khai:**
  1. Cấu hình Spring Security không lưu phiên; `oauth2ResourceServer().jwt()` với khóa HS256 lấy từ cấu hình; mật khẩu băm BCrypt.
  2. API `POST /api/account/auth/login`, `/refresh`, `/logout`: cấp access token 15 phút; refresh token ngẫu nhiên, lưu bản băm trong `refresh_token`, cookie HttpOnly, `SameSite=Strict`, đường dẫn `/api/account/auth`; xoay vòng mỗi lần làm mới; từ chối khi `last_used_at` quá 30 phút.
  3. Bộ lọc sau khi kiểm chữ ký: đọc tài khoản theo id, nạp `account_type`, vai trò, `company_id` hoặc `supplier_id` vào đối tượng người dùng hiện tại; tài khoản hoặc doanh nghiệp `DISABLED` thì trả 401.
  4. Phân quyền theo vai trò ở controller (`@PreAuthorize`): Admin doanh nghiệp, Nhân viên, Admin NCC, Quản trị nền tảng.
- **Kiểm thử:** đăng nhập, làm mới, đăng xuất rồi làm mới phải bị từ chối; khóa tài khoản thì yêu cầu kế tiếp nhận 401; refresh token cũ dùng lại bị từ chối.

### 0.5. Tách dữ liệu theo tenant

- **Vấn đề:** mỗi doanh nghiệp, nhà cung cấp chỉ thấy dữ liệu của mình (NFR-01, NFR-10), trong khi hợp đồng, bảng giá, đơn hàng thuộc cả hai bên.
- **Cách tiếp cận:** lọc ở tầng service theo `company_id` hoặc `supplier_id` của người dùng hiện tại (ADR-004), không tin id trên URL.
- **Triển khai:**
  1. Lớp `CurrentUser` cung cấp loại tài khoản và id tổ chức.
  2. Mỗi repository có phương thức tìm theo id kèm tổ chức (ví dụ tìm hợp đồng theo id và `company_id` hoặc `supplier_id`); không thấy thì trả 404, không lộ việc đối tượng có tồn tại.
  3. Một bộ kiểm thử tích hợp dùng chung: tạo hai doanh nghiệp, hai nhà cung cấp; mỗi UC thêm ca kiểm thử "tổ chức B mở đối tượng của tổ chức A" vào bộ này.
- **Hoàn thành khi:** bộ kiểm thử chéo tenant chạy trong lệnh kiểm thử chung.

### 0.6. Thông báo và email

- **Vấn đề:** hầu hết UC gửi thông báo theo bảng sự kiện (Q-71, `analysis/scenario.md` cuối mục 4); email lỗi không được làm hỏng thao tác nghiệp vụ, phải thử lại tối đa 5 lần (NFR-13).
- **Cách tiếp cận:** ghi thông báo vào `notification_outbox` trong cùng giao dịch nghiệp vụ; một tác vụ theo lịch đọc và gửi email.
- **Triển khai:**
  1. Service `NotificationService.notify(sựKiện, ngườiNhận, dữLiệu)` ghi outbox.
  2. Mẫu email bằng Thymeleaf, mỗi sự kiện một mẫu.
  3. Tác vụ gửi chạy mỗi phút, tăng `attempts`, ghi `sent_at`, dừng sau 5 lần.
  4. Thông báo trong hệ thống (chuông, danh sách, đánh dấu đã đọc, UC-41): đã làm ở đợt 9 bằng cách dùng chung `notification_outbox` có cột `in_app`, `link_path`, `read_at` (V22, `design/ui/dot-9-tai-khoan-thong-bao.md` mục 6 đề xuất 1, chờ xác nhận).
- **Hoàn thành khi:** gửi thử một sự kiện thì Mailpit nhận email; tắt Mailpit thì thao tác nghiệp vụ vẫn thành công và email gửi lại khi bật.

### 0.7. Tác vụ theo lịch

- **Vấn đề:** mở ca, chốt đơn, chuyển ngày lúc 00:00 phải idempotent và chạy bù khi khởi động lại (NFR-06).
- **Cách tiếp cận:** `@Scheduled` kèm bảng nhật ký lần chạy theo bộ (tên tác vụ, ngày nghiệp vụ, đối tượng).
- **Triển khai:**
  1. Bảng nhật ký lần chạy (bảng kỹ thuật, thêm vào `TECH_TABLES` và migration) có ràng buộc duy nhất theo bộ trên.
  2. Lớp nền: kiểm đã chạy chưa, chạy, ghi nhật ký trong một giao dịch; khi khởi động thì quét các mốc đã qua mà chưa chạy.
  3. Đồng hồ hệ thống lấy qua một `Clock` tiêm vào, để kiểm thử đổi được giờ.
- **Hoàn thành khi:** chạy tác vụ mẫu hai lần cùng ngày chỉ tạo một bản ghi; tắt ứng dụng qua mốc giờ rồi bật lại thì tác vụ chạy bù.

### 0.8. Lưu file tải lên

- **Vấn đề:** nhiều UC nhận file PDF tối đa 5 MB (giấy chứng nhận, bản scan hợp đồng, chứng từ thanh toán).
- **Cách tiếp cận:** lưu trên ổ đĩa trong thư mục cấu hình được, cơ sở dữ liệu giữ đường dẫn (ADR-004).
- **Triển khai:** service lưu và đọc file dùng chung: kiểm loại PDF và kích thước, đặt tên ngẫu nhiên, trả file chỉ khi người dùng có quyền với đối tượng chứa file.
- **Hoàn thành khi:** tải lên file khác PDF hoặc lớn hơn 5 MB nhận đúng câu thông báo của đặc tả.

### 0.9. Khung frontend

- **Vấn đề:** năm tác nhân, mỗi tác nhân một nhóm trang; gọi API phải có kiểu và tự làm mới token.
- **Cách tiếp cận:** theo bảng frontend của ADR-004.
- **Triển khai:**
  1. Cấu trúc `src/features/<module>`, `src/components/ui` (shadcn), `src/lib/api`.
  2. Lệnh `npm run gen:api` sinh kiểu từ `/v3/api-docs` bằng `openapi-typescript`; client `openapi-fetch` có middleware gắn access token và làm mới khi gặp 401 (một yêu cầu làm mới tại một thời điểm, Web Locks API giữa các tab).
  3. React Router: trang công khai (tìm nhà cung cấp, đăng ký, đăng nhập) và bốn bố cục theo vai trò, chặn trang khi chưa đăng nhập hoặc sai vai trò.
  4. Thành phần dùng chung: bảng dữ liệu (TanStack Table), biểu mẫu, chọn ngày, thông báo ngắn (Sonner), định dạng tiền `Intl.NumberFormat('vi-VN')`.
- **Hoàn thành khi:** đăng nhập bằng tài khoản quản trị mẫu thấy bố cục quản trị; để access token hết hạn thì trang vẫn chạy (đã tự làm mới).

## 3. Giai đoạn 1: Tài khoản và tổ chức

### UC-03 Đăng nhập (làm đầu tiên, dựa trên mục 0.4)

- **Vấn đề:** mọi UC khác của người đã đăng nhập cần UC này; tài khoản chưa kích hoạt, bị vô hiệu hóa hoặc thuộc doanh nghiệp bị khóa không được vào.
- **Cách tiếp cận:** dùng API của mục 0.4, thêm trang đăng nhập, đăng xuất và chuyển tới trang chủ theo vai trò.
- **Các bước:**
  1. Backend: kiểm trạng thái tài khoản và tổ chức trước khi cấp token; câu thông báo lỗi theo đặc tả (không tiết lộ email có tồn tại hay không nếu đặc tả quy định vậy).
  2. Frontend: trang đăng nhập; sau khi đăng nhập gọi `/api/account/me` rồi chuyển trang theo vai trò; nút đăng xuất gọi `/logout`.
  3. Kiểm thử: từng ngoại lệ của đặc tả; hết 30 phút không thao tác thì phải đăng nhập lại.

### UC-01 Đăng ký tài khoản doanh nghiệp

- **Vấn đề:** tạo doanh nghiệp và Admin đầu tiên qua kích hoạt email; mã số thuế và email phải duy nhất (doanh nghiệp `DISABLED` không tính vào ràng buộc mã số thuế, Q-75).
- **Cách tiếp cận:** lưu bản đăng ký chờ kích hoạt, gửi link có token ngẫu nhiên; chỉ tạo doanh nghiệp khi kích hoạt và kiểm lại mã số thuế lúc đó (B5).
- **Các bước:**
  1. Dữ liệu: kiểm `schema.sql` có chỗ lưu bản đăng ký chờ kích hoạt và token kích hoạt; nếu chưa có, bổ sung vào mô hình (bước 2 của mục 1.2).
  2. Backend: API đăng ký (kiểm định dạng, duy nhất), API kích hoạt (tạo `company`, phòng ban mặc định "Chưa phân loại" (BR-01.9), hồ sơ nhân viên của Admin với mã tạm (Q-62), tài khoản `CompanyUserAccount` vai trò Admin).
  3. Gửi email kích hoạt qua mục 0.6.
  4. Frontend: biểu mẫu đăng ký chọn Phường/Xã từ danh mục; trang kết quả kích hoạt.
  5. Kiểm thử: trùng email, trùng mã số thuế lúc đăng ký và lúc kích hoạt, link hết hạn hoặc dùng lại.

### UC-02 Đăng ký tài khoản nhà cung cấp

- **Vấn đề:** như UC-01, thêm giấy chứng nhận đăng ký kinh doanh và tạo nhà cung cấp ở trạng thái chờ xác minh.
- **Cách tiếp cận:** dùng chung phần đăng ký, kích hoạt của UC-01; dùng mục 0.8 cho file.
- **Các bước:**
  1. Backend: khi kích hoạt tạo `supplier` (`PENDING_VERIFICATION`), bếp đầu tiên (BR-11.8), lần gửi xác minh `SUBMITTED` (Q-65), tài khoản `SupplierUserAccount`; tạo bộ nhóm món mặc định (UC-25 B1) nếu đặc tả quy định tạo lúc này.
  2. Thông báo cho quản trị nền tảng.
  3. Frontend: biểu mẫu có tải file PDF.
  4. Kiểm thử: file sai loại, quá dung lượng; trùng mã số thuế giữa các nhà cung cấp.

### UC-06 Xác minh tài khoản nhà cung cấp

- **Vấn đề:** chỉ nhà cung cấp `VERIFIED` mới hiện trên trang tìm kiếm (BR-06.1); lưu lịch sử người xử lý, thời điểm, kết quả, lý do (BR-06.4).
- **Cách tiếp cận:** máy trạng thái của lần gửi xác minh (`SUBMITTED`, `NEEDS_INFO`, `RESUBMITTED`, `VERIFIED`, Q-65, Q-85).
- **Các bước:**
  1. Backend: danh sách chờ xét chỉ gồm lần gửi `SUBMITTED`, `RESUBMITTED`, sắp theo ngày gửi gần nhất (BR-06.5); API xác minh (lần gửi và nhà cung cấp cùng chuyển `VERIFIED`, ghi `reviewed_at`, người xử lý); API từ chối bắt buộc lý do (BR-06.3).
  2. Kiểm người xử lý là tài khoản quản trị nền tảng (ràng buộc kiểm tay ở `design/database/erd.md`).
  3. Frontend: trang danh sách, trang chi tiết có xem file giấy chứng nhận và lịch sử các lần gửi.
  4. Kiểm thử: từ chối không lý do; hai quản trị cùng xử lý một lần gửi (409 nhờ `@Version`).

### UC-04 Quản lý nhân viên doanh nghiệp

- **Vấn đề:** Admin thêm từng nhân viên (import Excel thuộc giai đoạn 2), nhân viên đặt mật khẩu qua email; nghỉ việc thì vô hiệu hóa, không xóa; doanh nghiệp luôn còn ít nhất một Admin (BR-04.4).
- **Cách tiếp cận:** hồ sơ nhân viên và tài khoản tách riêng (`Employee` 1 với 0..1 `CompanyUserAccount`).
- **Các bước:**
  1. Backend: danh sách có lọc theo phòng ban (BR-04.10), thêm, sửa, nâng hoặc hạ quyền Admin, vô hiệu hóa và kích hoạt lại; email đặt mật khẩu có link hết hạn.
  2. Vô hiệu hóa thì thu hồi refresh token của tài khoản (mục 0.4).
  3. Frontend: bảng nhân viên, biểu mẫu thêm, sửa.
  4. Kiểm thử: hạ quyền hoặc vô hiệu hóa Admin cuối cùng bị chặn; trùng mã nhân viên trong doanh nghiệp (Q-79); Admin doanh nghiệp B không sửa được nhân viên của A.

## 4. Giai đoạn 2: Nhà cung cấp và kết nối

### UC-11 Quản lý hồ sơ công khai nhà cung cấp

- **Vấn đề:** hồ sơ hiển thị trên thẻ tìm kiếm và trang chi tiết; nhà cung cấp bị từ chối xác minh thì sửa và gửi lại.
- **Cách tiếp cận:** một trang sửa hồ sơ có xem trước; gửi lại tạo lần gửi `RESUBMITTED`.
- **Các bước:** API đọc, sửa hồ sơ (năng lực tối thiểu, tối đa BR-11.4, phục vụ chay, hạn giấy an toàn thực phẩm BR-11.5, khu vực giao chọn từ Phường/Xã BR-11.2); API gửi xác minh lại; trang sửa và trang xem trước dùng chung component với trang chi tiết của UC-12.

### UC-12 Tìm kiếm và xem hồ sơ nhà cung cấp

- **Vấn đề:** Khách và Admin doanh nghiệp tìm theo tên và bộ lọc, sắp theo giá tham khảo; chỉ hiện nhà cung cấp `VERIFIED`.
- **Cách tiếp cận:** API công khai (không cần đăng nhập), truy vấn có điều kiện động bằng Spring Data `Specification`, phân trang.
- **Các bước:** API tìm kiếm với các bộ lọc của B2; giá tham khảo lấy từ bảng giá mẫu (UC-16 B1); API chi tiết; trang tìm kiếm và trang chi tiết; nút "Gửi lời mời" chỉ hiện với Admin doanh nghiệp, Khách thì dẫn tới đăng ký.
- **Lưu ý:** giá tham khảo phụ thuộc bảng giá mẫu của UC-16; trước khi có UC-16 thì để trống và không sắp theo giá.

### UC-13 Gửi lời mời hợp tác

- **Vấn đề:** mỗi cặp doanh nghiệp và nhà cung cấp chỉ có một lời mời đang chờ (BR-13.2), bảo đảm ở mức cơ sở dữ liệu (NFR-07).
- **Cách tiếp cận:** chỉ mục duy nhất có điều kiện của mục 0.2; lỗi vi phạm ràng buộc chuyển thành câu thông báo nghiệp vụ.
- **Các bước:** API tạo lời mời (điền sẵn thông tin doanh nghiệp, người liên hệ), API hủy khi chưa phản hồi; thông báo cho nhà cung cấp; biểu mẫu trên trang chi tiết nhà cung cấp; kiểm thử hai yêu cầu gửi cùng lúc chỉ một yêu cầu thành công.

### UC-14 Phản hồi lời mời hợp tác

- **Vấn đề:** nhà cung cấp xem, chấp nhận hoặc từ chối kèm lý do; chấp nhận thì tạo quan hệ hợp tác `ACTIVE` (Q-66).
- **Cách tiếp cận:** máy trạng thái lời mời (`SENT`, `VIEWED`, `ACCEPTED`, `DECLINED`, `CANCELLED`).
- **Các bước:** mở lời mời chuyển `VIEWED`; chấp nhận tạo `partnership` trong cùng giao dịch; từ chối bắt buộc lý do; thông báo cho Admin doanh nghiệp; kiểm thử phản hồi lời mời đã bị hủy (409).

## 5. Giai đoạn 3: Ngân hàng món và gói suất (song song với giai đoạn 2)

### UC-25 Quản lý ngân hàng món và nhóm món

- **Vấn đề:** món có mã duy nhất trong nhà cung cấp (BR-25.1), thuộc một hoặc nhiều nhóm món (BR-25.2); món đã dùng thì chỉ ngừng sử dụng, không xóa.
- **Cách tiếp cận:** CRUD có kiểm "đã được dùng" trước khi xóa.
- **Các bước:** API nhóm món (BR-25.6) và món (ảnh tải lên qua mục 0.8 nếu đặc tả cho phép loại ảnh; nếu chỉ PDF thì mở rộng service lưu file); trang danh sách món có lọc theo nhóm; kiểm thử xóa món đã dùng bị chặn.

### UC-28 Thiết lập gói suất mẫu và cơ cấu suất

- **Vấn đề:** cơ cấu nhiều tầng: gói, phần, yêu cầu nhóm món, cơ cấu món; mỗi phần đúng một nhóm Món chính; 1 ≤ số lượng chọn ≤ số cơ cấu món của nhóm (Q-11, Q-74, BR-28.x).
- **Cách tiếp cận:** lưu cả cây trong một yêu cầu (một DTO lồng nhau), kiểm toàn bộ ràng buộc ở service trước khi ghi.
- **Các bước:**
  1. API tạo, sửa gói mẫu nhận cả cây; danh mục cơ cấu món của nhà cung cấp (BR-28.9) có API riêng để tạo nhanh.
  2. Kiểm ràng buộc của B4, B5 và các quy tắc BR-28.x; trả lỗi chỉ đúng phần, nhóm bị sai.
  3. Frontend: trình soạn gói dạng cây (phần, nhóm, cơ cấu món) dùng `useFieldArray` của React Hook Form.
  4. Kiểm thử: phần không có hoặc có hai nhóm Món chính; số lượng chọn vượt số cơ cấu món.

## 6. Giai đoạn 4: Bảng giá và hợp đồng

### UC-16 Lập và gửi bảng giá

- **Vấn đề:** bảng giá có phiên bản cho từng cặp hợp tác; phiên bản chép gói kèm cơ cấu suất và giá từ bảng giá mẫu hoặc phiên bản trước, mỗi gói là bản chép riêng (BR-16.12, Q-84).
- **Cách tiếp cận:** sao chép sâu gói (`MealPackage` kèm phần, nhóm, cơ cấu món) khi tạo phiên bản; máy trạng thái bảng giá (`DRAFT`, `PENDING`, `REJECTED`, `CONFIRMED`, `ACTIVE`, `SUPERSEDED`, `CANCELLED`).
- **Các bước:** bảng giá mẫu (B1) và giá tham khảo cho UC-12; API tạo phiên bản (đánh số tăng dần BR-16.2), sửa giá và cơ cấu bản chép, gửi (chuyển `PENDING`, thông báo); trang soạn phiên bản dùng lại trình soạn gói của UC-28; kiểm thử sửa phiên bản không làm đổi gói mẫu hay phiên bản khác.

### UC-17 Xác nhận bảng giá

- **Vấn đề:** Admin doanh nghiệp xem điểm khác so với phiên bản đang áp dụng, xác nhận hoặc từ chối; tới ngày hiệu lực thì tự chuyển phiên bản.
- **Cách tiếp cận:** API so sánh hai phiên bản; tác vụ 00:00 (mục 0.7) chuyển `CONFIRMED` sang `ACTIVE`, phiên bản cũ sang `SUPERSEDED` (NFR-06 thứ tự tác vụ chuyển ngày).
- **Các bước:** API xem, xác nhận (tính ngày hiệu lực thực tế, cập nhật cơ cấu theo B4), từ chối có lý do; trang so sánh; kiểm thử tác vụ chạy hai lần không chuyển trùng.

### UC-18 Tạo và gửi hợp đồng

- **Vấn đề:** hợp đồng từ mẫu mặc định, Phần A điền sẵn, phạm vi theo loại bữa (BR-18.7), địa chỉ giao hàng (BR-18.5), xuất PDF và gửi email kèm file.
- **Cách tiếp cận:** mẫu HTML Thymeleaf cho hợp đồng, OpenHTMLtoPDF xuất PDF; thời hạn các hợp đồng chưa kết thúc của một cặp không giao nhau (Q-10, Q-67).
- **Các bước:** API tạo nháp (điền sẵn), sửa, xem PDF, gửi (chuyển `SENT`, email kèm PDF qua mục 0.6); số hợp đồng không tái sử dụng (Q-78); trang soạn hợp đồng; kiểm thử thời hạn giao nhau bị chặn, PDF có đủ phông tiếng Việt.

### UC-19 Xác nhận hợp đồng

- **Vấn đề:** Admin doanh nghiệp xác nhận (kèm bản scan tùy chọn) hoặc từ chối; tới ngày bắt đầu thì hiệu lực.
- **Cách tiếp cận:** dùng mục 0.8 cho bản scan; tác vụ 00:00 chuyển hợp đồng (NFR-06 bước đầu của tác vụ chuyển ngày).
- **Các bước:** API xác nhận (chờ hiệu lực, hoặc hiệu lực ngay nếu đã tới ngày bắt đầu), từ chối có lý do; trang xem hợp đồng có tải PDF; kiểm thử chuyển trạng thái theo ngày bằng `Clock` giả lập.

## 7. Giai đoạn 5: Khung thực đơn và thực đơn tuần

### UC-26 Thiết lập ca ăn

- **Cách tiếp cận và các bước:** chỉ hợp đồng đã được doanh nghiệp xác nhận mới mở khung (Q-67); loại bữa chọn trong phạm vi hợp đồng, mỗi hợp đồng tối đa một ca mỗi loại bữa (BR-26.2); giờ mẫu lấy từ loại bữa (BR-26.10); kiểm giờ mở trước giờ đóng, giờ giao sau giờ đóng theo BR-26.x. Trang khung thực đơn của hợp đồng.

### UC-27 Thiết lập thực đơn phục vụ

- **Cách tiếp cận và các bước:** chọn mã gói trong bảng giá đã xác nhận của hợp đồng (BR-27.1); ngày áp dụng trong tuần (BR-27.3); trong một ca mỗi gói một thực đơn phục vụ (BR-27.4); món mặc định cho từng cơ cấu món là bảng `default_dish` (Association Class, BR-27.5). Cơ cấu và giá tra theo ngày phục vụ (Q-77).

### UC-29 Lập và công bố thực đơn tuần

- **Vấn đề:** khởi tạo tuần bằng cách chép khung thành các ngày và ca, mỗi ô là một cơ cấu món; công bố khi mọi ô có món, chậm nhất 17:00 Thứ Sáu tuần trước; sau công bố chỉ sửa được ngày chưa tới giờ mở đặt món.
- **Cách tiếp cận:** sinh `shift_day` và `menu_cell` khi khởi tạo; lưới tuần trên frontend là màn hình động nhất của hệ thống.
- **Các bước:** API khởi tạo tuần (chỉ trong thời hạn hợp đồng, BR-29.1), điền món (chỉ món thuộc nhóm của dòng, BR-29.2, BR-29.3), công bố, sửa sau công bố; frontend lưới ngày theo cột, ca và cơ cấu món theo dòng; kiểm thử ô thiếu món chặn công bố, sửa ngày đã mở bị chặn.

## 8. Giai đoạn 6: Đặt món, chốt đơn, giao nhận

### UC-32 Đặt món

- **Vấn đề:** nhân viên đặt khi ca đang mở theo giờ server; mỗi nhân viên một suất mỗi loại bữa mỗi ngày tính trên lượt chưa hủy (BR-32.4, Q-23, Q-83); chọn từ 1 tới n món ở mỗi nhóm có lựa chọn (BR-32.5); thông báo cho nhân viên không chứa giá (Q-46).
- **Cách tiếp cận:** NFR-07: giao dịch đặt món khóa bản ghi ngày và ca (`SELECT … FOR UPDATE`), kiểm cờ đã mở, chưa chốt và giờ server rồi mới ghi; ràng buộc duy nhất có điều kiện bắt trường hợp đặt trùng.
- **Các bước:** API thực đơn đã công bố cho nhân viên, API đặt, đổi, hủy (hủy rồi đặt lại tạo lượt mới, Q-83); trang đặt món trên điện thoại; kiểm thử đặt đúng 09:00:00 bị từ chối, hai yêu cầu đặt trùng chỉ một thành công.

### UC-34 Chốt đơn

- **Vấn đề:** đúng giờ đóng, gom lượt đặt theo hợp đồng thành đơn, lưu cố định đơn giá và bản sao tên (BR-34.2, BR-34.6, BR-34.8); lỗi ở một ca thì hủy cả thao tác của ca đó và chạy lại lần sau (BR-34.7).
- **Cách tiếp cận:** tác vụ quét mỗi phút (mục 0.7); mỗi ca một giao dịch; khóa ngày và ca giống UC-32.
- **Các bước:** tác vụ mở ca (lấp ô trống Q-55, đặt cờ `OPENED`); tác vụ chốt (đặt cờ chốt, gom thành `meal_order`, `order_line`); thông báo kết quả; kiểm thử chạy lại không tạo đơn trùng, đặt món sát giờ chốt không lọt.

### UC-37 Giao hàng

- **Cách tiếp cận và các bước:** phiếu giao nhận trên điện thoại; Xuất giao, Đã giao (ghi số giao theo gói và phần, giờ giao thực tế); xử lý theo chu kỳ thanh toán của hợp đồng (B4); sau 2 giờ kể từ giờ giao mà doanh nghiệp chưa xác nhận thì nhà cung cấp đánh dấu Hoàn thành (B5, Q-81).

### UC-38 Xác nhận nhận hàng

- **Cách tiếp cận và các bước:** Admin nhập số suất thực nhận theo gói và phần, lý do nếu thiếu (G-16); chuyển đơn hoàn thành và tính giá trị đơn từ bản sao đơn giá; chu kỳ Ngày thì thanh toán trước khi bàn giao (B5); kiểm thử số nhận lớn hơn số giao bị chặn.

## 9. Giai đoạn 7: Bảng kê và thanh toán

### UC-22 Đối soát bảng kê và ghi nhận thanh toán

- **Vấn đề:** nhà cung cấp lập bảng kê cho kỳ đã kết thúc theo chu kỳ của hợp đồng, chu kỳ Ngày lập cho từng đơn; hạn thanh toán ghi trên bảng kê (BR-22.1, BR-22.5, Q-94); không còn đơn để gom thì không lập; một bảng kê thu nhiều lần (BR-22.7); lần thu sau hạn gắn nhãn "Trễ hạn"; lần thu ghi nhầm thì hủy kèm lý do, giữ lại ở `VOIDED` (BR-22.11, Q-82); quá hạn đánh dấu `OVERDUE` và nhắc mỗi 7 ngày (Q-82).
- **Cách tiếp cận:** không có tác vụ tạo bảng kê; tác vụ theo lịch chỉ quét hạn thanh toán (NFR-06); tiền dùng `BigDecimal`, cột `numeric(14,0)`.
- **Các bước:** lập bảng kê; phương thức thanh toán của nhà cung cấp (BR-22.12); API xem bảng kê, doanh nghiệp tạo phiếu thanh toán `PENDING`, nhà cung cấp xác nhận phiếu và hủy lần thu (BR-22.14, Q-87; tính lại trạng thái `UNPAID`, `PARTIALLY_PAID`, `PAID`); sổ đối soát theo khoảng ngày (B5); kiểm thử tổng tiền khớp tổng đơn hoàn thành, hủy lần thu cập nhật lại trạng thái.

## 10. Giai đoạn 8: Các UC mức Should

### UC-41 Quản lý tài khoản cá nhân và thông báo

- **Các bước:** sửa họ tên, số điện thoại (email không đổi được, BR-41.2); đổi mật khẩu (thu hồi refresh token khác của tài khoản); quên mật khẩu (link 24 giờ, câu trả lời không tiết lộ email có tồn tại); danh sách thông báo, chuông, đánh dấu đã đọc (theo quyết định ở mục 0.6).

### UC-21 Kết thúc hợp đồng

- **Các bước:** nhắc 30 ngày trước ngày kết thúc; yêu cầu chấm dứt theo thỏa thuận hoặc đơn phương có số ngày báo trước; trạng thái `TERMINATING` vẫn vận hành; tác vụ 00:00 chuyển `EXPIRED` hoặc `TERMINATED` và hủy lượt đặt chưa chốt; hủy hợp đồng chưa hiệu lực (Q-68); kết thúc quan hệ hợp tác khi không còn hợp đồng chưa kết thúc (Q-66).

### UC-42 Khóa và mở khóa doanh nghiệp

- **Các bước:** chỉ khóa khi không còn hợp đồng chưa kết thúc (BR-42.2); bắt buộc lý do (BR-42.3); khóa thì thu hồi mọi refresh token của doanh nghiệp, hủy lời mời đang chờ (BR-42.5), gửi email cho mọi Admin; ghi `company_lock_log` (BR-42.8); mở khóa bị chặn nếu mã số thuế đã thuộc doanh nghiệp khác đang hoạt động (BR-42.7, Q-75).

## 11. Giai đoạn 9: Hoàn thiện và demo

Tiến độ ngày 26/11/2026: bước 1 và 2 dùng chung `frontend/e2e/scenario.spec.ts`; bước 3 ở `backend/src/test/java/www/n14/menu/PerformanceTests.java`.

1. **Kiểm thử theo kịch bản:** chạy trọn các giai đoạn nghiệp vụ của `analysis/scenario.md` bằng dữ liệu mẫu (doanh nghiệp, nhà cung cấp, nhân viên trong mục dữ liệu mẫu), từ đăng ký tới thanh toán; mỗi lỗi ghi thành issue.
2. **Dữ liệu demo:** một migration hoặc script riêng (chỉ chạy ở profile demo) tạo sẵn dữ liệu tới giữa vòng đời để trình bày nhanh.
3. **Hiệu năng chốt đơn:** tạo vài trăm lượt đặt trong một ca, đo thời gian tác vụ chốt và thời gian chờ khóa của yêu cầu đặt món.
4. **Đóng gói:** build frontend vào `static/` của backend, chạy một file jar; sau đó làm Docker theo ADR-004. Hoãn tới sau buổi demo (quyết định ngày 26/11/2026); khi demo chạy backend và Vite như khi phát triển.
5. **Tài liệu:** cột Code của `analysis/use-cases.md`; báo cáo Chương 4 (`development/README.md`); UC chưa làm ghi vào Hạn chế (ADR-003).

## 12. Rủi ro và cách xử lý

| Rủi ro | Cách xử lý |
|---|---|
| Phần nền (giai đoạn 0) kéo dài, các thành viên phải chờ | Một hoặc hai người làm giai đoạn 0; người khác đọc đặc tả, làm giao diện tĩnh của UC mình bằng dữ liệu giả, nối API sau |
| Thiếu bảng hoặc cột khi code | Sửa `domain_model.py`, sinh lại ERD, thêm migration mới; báo cả nhóm vì ảnh hưởng entity chung |
| Ví dụ trên mạng viết cho Spring Boot 3 | Ưu tiên tài liệu Spring Boot 4 (ADR-004 mục Phiên bản) |
| Lỗi thời gian, múi giờ ở đặt món và chốt đơn | Mọi chỗ lấy giờ đi qua `Clock` tiêm vào; kiểm thử với giờ giả lập sát mốc |
| Giao diện lưới thực đơn tuần (UC-29) và trình soạn gói (UC-28) tốn công | Giao cho người làm frontend vững nhất, bắt đầu sớm ở giai đoạn 3 |
