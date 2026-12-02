# Mã nguồn hệ thống E-Catering (development)

Thư mục chứa mã nguồn của nền tảng E-Catering do Nhóm 14 xây dựng: backend Spring Boot cung cấp REST API, frontend React cho bốn vai trò (Quản trị nền tảng, Doanh nghiệp, Nhân viên, Nhà cung cấp) và bộ dữ liệu demo. Phạm vi là 26 use case của giai đoạn 1 (`analysis/use-cases.md`); thiết kế ở `design/`, quyết định công nghệ ở `docs/decisions/004-tech-stack.md`.

## Chức năng theo module

| Module | Use case | Chức năng chính |
|---|---|---|
| `account` | UC-01, UC-02, UC-03, UC-04, UC-06, UC-41, UC-42 | Đăng ký doanh nghiệp và nhà cung cấp, kích hoạt qua email, đăng nhập bằng JWT, quản lý nhân viên, xác minh nhà cung cấp, tài khoản cá nhân và thông báo, khóa và mở khóa doanh nghiệp |
| `supplier` | UC-11, UC-12, UC-13, UC-14 | Hồ sơ công khai của nhà cung cấp, tìm kiếm (kể cả tìm kiếm ngữ nghĩa), lời mời hợp tác và phản hồi |
| `contract` | UC-16, UC-17, UC-18, UC-19, UC-21 | Bảng giá có phiên bản, hợp đồng (PDF và email), xác nhận, kết thúc và hủy hợp đồng |
| `menu` | UC-25, UC-26, UC-27, UC-28, UC-29 | Ngân hàng món và nhóm món, gói suất và cơ cấu suất, ca ăn, thực đơn phục vụ, thực đơn tuần |
| `order` | UC-32, UC-34, UC-37, UC-38 | Nhân viên đặt món, chốt đơn tự động theo giờ đóng ca, giao hàng, xác nhận nhận hàng |
| `payment` | UC-22 | Bảng kê theo chu kỳ thanh toán, ghi nhận thanh toán, mã VietQR, nhắc quá hạn |

## Công nghệ

| Phần | Công nghệ |
|---|---|
| Backend | Java 21, Spring Boot 4.1 (Web MVC, Security với OAuth2 Resource Server cho JWT, Data JPA, Mail, Thymeleaf cho email), Flyway, springdoc OpenAPI, Maven |
| Cơ sở dữ liệu | PostgreSQL 17 |
| Frontend | Node 24, React 19, TypeScript 6, Vite 8, Tailwind CSS 4, shadcn/ui, React Router, TanStack Query, React Hook Form với Zod, openapi-fetch (kiểu API sinh từ OpenAPI) |
| Kiểm thử | JUnit và Spring Boot Test trên PostgreSQL thật, Vitest, Playwright (End-to-End và Responsive) |
| Tùy chọn | Spring AI với Ollama và Qdrant cho tìm kiếm ngữ nghĩa nhà cung cấp (ADR-009); không cài thì hệ thống dùng tìm kiếm thường |

## Cấu trúc

```
development/
  backend/                 Spring Boot, gói gốc www.n14
    src/main/java/www/n14/
      config/              Bảo mật, JWT, lập lịch, email, lưu file, AI
      controller/ service/ repository/ entity/ dto/
                           Các tầng MVC, mỗi tầng chia thư mục con theo module
      scheduler/           Tác vụ theo lịch: mở ca, chốt đơn, chuyển trạng thái, gửi email
      security/ exception/ file/
    src/main/resources/
      db/migration/        Migration Flyway V1 đến V29
      templates/mail/      Mẫu email
    src/test/              Test tích hợp theo module
  frontend/
    src/app/               Router, bố cục, trang theo vai trò
    src/features/          Mã theo module (api, components); các module không import lẫn nhau
    src/lib/               Client API, xác thực, định dạng dùng chung
    e2e/                   Kịch bản Playwright
  demo-data/               Dữ liệu demo, script nạp và script tiền kiểm cho buổi demo
```

## Cài đặt và chạy

Cần JDK 21, Node 24 và PostgreSQL 17 (cài đặt chi tiết ở `docs/dev-guides/thu-vien.md`, Bước 0).

1. Tạo hai cơ sở dữ liệu `mealplatform` (chạy) và `mealplatform_test` (kiểm thử) với locale ICU tiếng Việt, để `lower()` và sắp xếp xử lý đúng chữ có dấu:

   ```bash
   createdb --template=template0 --encoding=UTF8 --locale-provider=icu --icu-locale=vi --locale=C mealplatform
   createdb --template=template0 --encoding=UTF8 --locale-provider=icu --icu-locale=vi --locale=C mealplatform_test
   ```

2. Chép hai file cấu hình mẫu rồi điền cổng, tài khoản cơ sở dữ liệu, khóa JWT, tài khoản gửi email và tài khoản quản trị đầu tiên của máy mình:

   ```bash
   cp backend/src/main/resources/application-local.example.yaml backend/src/main/resources/application-local.yaml
   cp backend/src/test/resources/application-test.example.yaml backend/src/test/resources/application-test.yaml
   ```

3. Chạy backend và frontend:

| Việc | Lệnh |
|---|---|
| Chạy backend | `cd backend && ./mvnw spring-boot:run` (http://localhost:8080, Swagger ở `/swagger-ui.html`). Flyway tự tạo và cập nhật bảng khi khởi động |
| Cài frontend | `cd frontend && npm ci` |
| Chạy frontend | `npm run dev` (http://localhost:5173, các yêu cầu `/api` chuyển sang backend) |
| Sinh kiểu API | `npm run gen:api` (backend phải đang chạy) |
| Chạy một origin như khi triển khai | Bước 17 của `docs/dev-guides/thu-vien.md` |

Đăng nhập lần đầu tại http://localhost:5173/login bằng `app.admin.email` và `app.admin.password` trong `application-local.yaml`; tài khoản quản trị nền tảng được tạo lúc backend khởi động.

## Dữ liệu demo

`demo-data/` có bộ dữ liệu đủ các trạng thái của doanh nghiệp, nhà cung cấp, bảng giá, hợp đồng, thực đơn, đơn hàng và bảng kê, kèm ảnh mẫu. Cách nạp và danh sách tài khoản ở `demo-data/README.md`; các bước chuẩn bị cho buổi demo ở `docs/huong-dan-demo.md`.

## Tìm kiếm ngữ nghĩa bằng AI (tùy chọn)

Tính năng mở rộng của UC-12 (ADR-009, hướng dẫn chi tiết ở `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant-gon.md`). Mô hình chạy trên máy, không gửi dữ liệu ra dịch vụ bên ngoài.

| Thành phần | Vai trò |
|---|---|
| Ollama với mô hình `bge-m3` | Đổi đoạn mô tả hồ sơ nhà cung cấp và câu tìm kiếm thành vector để so độ gần nghĩa, ví dụ tìm "cơm chay cho công nhân" ra được bếp ghi "suất ăn thuần chay" |
| Ollama với mô hình chat `qwen3:8b` | Đọc câu tìm kiếm và tách số suất, mức giá, suất chay, ca ăn thành bộ lọc, ví dụ "bếp chay dưới 35 nghìn cho 200 suất" |
| Qdrant | Lưu vector của các hồ sơ nhà cung cấp và tìm các hồ sơ gần nghĩa nhất |

Kết quả tìm kiếm gộp hồ sơ khớp tên với hồ sơ gần nghĩa. Người dùng chọn "Tìm đúng nguyên văn" thì chỉ khớp chữ. Khi không cấu hình AI, hoặc Ollama hay Qdrant không chạy, hệ thống tự dùng tìm kiếm thường và không báo lỗi cho người dùng.

Cài đặt:

1. Cài Ollama từ https://ollama.com rồi tải hai mô hình (khoảng 1,2 GB và 5,2 GB; máy nên có từ 16 GB RAM):

   ```bash
   ollama pull bge-m3
   ollama pull qwen3:8b
   ```

2. Chạy Qdrant bằng Docker. Backend gọi Qdrant qua cổng 6334 (gRPC); cổng 6333 là trang quản trị http://localhost:6333/dashboard:

   ```bash
   docker run -d --name qdrant -p 6333:6333 -p 6334:6334 \
     -v "$HOME/qdrant-data:/qdrant/storage" qdrant/qdrant
   ```

3. Trong `application-local.yaml`, giữ khối `spring.ai` của file mẫu và đặt `initialize-schema: true` ở lần chạy đầu để Spring AI tự tạo collection `supplier_profile_bge_m3`. Máy không cài AI thì xóa khối này; cấu hình mặc định trong `application.yaml` đã tắt AI.
4. Khởi động backend. Tác vụ nền đồng bộ vector của nhà cung cấp lần đầu sau 20 giây, sau đó mỗi 5 phút (`app.ai.semantic-search.sync-delay`). Quản trị nền tảng xem trạng thái hoặc đồng bộ ngay qua API `/api/admin/supplier-embeddings` (`GET`, `POST /sync`, `POST /rebuild`, có trong Swagger).

Kiểm tra: `curl http://localhost:11434/api/embed -d '{"model": "bge-m3", "input": "suất chay"}'` trả JSON có mảng `embeddings`, và trang quản trị Qdrant mở được.

## Mở truy cập từ bên ngoài bằng ngrok (tùy chọn)

Dùng khi cần mở hệ thống trên điện thoại hoặc máy khác ngoài mạng nội bộ, hoặc khi link trong email (kích hoạt tài khoản, đặt lại mật khẩu, xem đơn) phải mở được từ hộp thư thật. ngrok tạo một địa chỉ HTTPS công khai và chuyển tiếp về cổng của máy mình.

1. Cài ngrok (`brew install ngrok` trên macOS, hoặc tải từ https://ngrok.com/download), đăng ký tài khoản miễn phí rồi gắn token:

   ```bash
   ngrok config add-authtoken <token trong trang quản lý ngrok>
   ```

2. Chuyển tiếp cổng 5173 của Vite. Chỉ cần một đường hầm, vì Vite đã chuyển `/api` sang backend; trình duyệt thấy một origin nên cookie refresh token hoạt động như khi chạy trên máy:

   ```bash
   ngrok http 5173
   # Tài khoản miễn phí có một tên miền cố định, dùng để địa chỉ không đổi giữa các lần chạy:
   ngrok http --url=<ten-mien>.ngrok-free.dev 5173
   ```

   Khi chạy một origin (Bước 17 của `docs/dev-guides/thu-vien.md`) thì chuyển tiếp cổng 8080 thay cho 5173.
3. Đặt `app.mail.link-base-url` trong `application-local.yaml` bằng địa chỉ ngrok (không có dấu `/` ở cuối) rồi khởi động lại backend, để link trong email trỏ tới địa chỉ công khai. Không dùng ngrok thì để `http://localhost:5173`.
4. `vite.config.ts` đã đặt `server.allowedHosts: true` nên Vite nhận yêu cầu từ tên miền ngrok. Lần đầu mở địa chỉ ngrok, trang cảnh báo của ngrok hiện ra; bấm "Visit Site" để vào.

Lưu ý: ai có địa chỉ ngrok đều truy cập được hệ thống. Chỉ bật đường hầm khi cần, đổi mật khẩu quản trị mặc định, và tắt ngrok sau buổi demo.

## Kiểm thử

| Loại | Lệnh |
|---|---|
| Test backend | `cd backend && ./mvnw test` (chạy trên `mealplatform_test`, dữ liệu bị xóa giữa các test) |
| Test, lint, build frontend | `npx vitest run`, `npm run lint`, `npm run build` |
| End-to-End và Responsive | `npm run e2e` (Playwright, lần đầu chạy `npx playwright install chromium`; tự khởi động backend và Vite) |

Kịch bản End-to-End của UC-01 đọc link kích hoạt từ cơ sở dữ liệu bằng `psql`: đặt `E2E_DATABASE_URL` nếu không phải `postgresql://localhost:5432/mealplatform`, ví dụ `E2E_DATABASE_URL=postgresql://<user>@localhost:5678/mealplatform npm run e2e`. Mỗi lần chạy thêm vài doanh nghiệp thử vào cơ sở dữ liệu (mã số thuế bắt đầu bằng 09, email `e2e+…@example.test`).

## Lưu ý khi chạy

- Không đặt biến `SPRING_DATASOURCE_URL` trỏ tới cơ sở dữ liệu đang dùng khi chạy `./mvnw test`, vì test xóa dữ liệu của cơ sở dữ liệu nó kết nối.
- Sửa một migration đã chạy trên máy thì Flyway báo lệch checksum. Gỡ thay đổi, hoặc xóa dòng của migration đó trong `flyway_schema_history`, hoặc tạo lại cơ sở dữ liệu. Thay đổi cấu trúc mới luôn thêm migration mới.
- Health (`/actuator/health`) báo `DOWN` khi chưa cấu hình được máy chủ gửi email; các thành phần khác vẫn hoạt động.
- Gửi email thật qua Gmail cần Mật khẩu ứng dụng; cấu hình ở mục `spring.mail` của `application-local.yaml`.
