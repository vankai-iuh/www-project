# Dự án tham khảo (development)

Bản dựng thử theo `docs/dev-guides/thu-vien.md`, Bước 0 đến Bước 9 và Bước 17, để kiểm tra hướng dẫn chạy được thật và để đối chiếu khi tự triển khai trong repo mã nguồn `enterprise-catering-platform` (ADR-007). Mã ở đây là khung nền tảng của giai đoạn 0, một module mẫu (loại bữa) và UC-03 Đăng nhập (ghi chú ở cuối `docs/dev-guides/uc-03-dang-nhap.md`).

## Có gì

| Phần | Nội dung | Ứng với |
|---|---|---|
| `backend/pom.xml` | Starter Spring Boot 4.1.2 sinh từ start.spring.io, thêm springdoc 3.2.0, bỏ `thymeleaf-extras-springsecurity6` | Bước 1 đến 6 |
| `backend/src/main/resources/` | `application.yaml`, `application-local.example.yaml`, `db/migration/V1__init_schema.sql`, `V2__meal_type_unique_name.sql` | Bước 1, 2, 3, 7, 8 |
| `backend/.../config/` | `SecurityConfig` (JWT HS256, BCrypt, phân quyền theo đường dẫn), `SchedulingConfig` (Clock giờ Việt Nam) | Bước 4, 7 |
| `backend/.../exception/` | `BusinessException`, `GlobalExceptionHandler` (ProblemDetail, lỗi kiểm dữ liệu có `errors`, 409) | Bước 3 |
| `backend/.../security/` | `JwtService` (cấp access token), `CurrentUser` | Bước 4, 5 |
| `backend/.../{controller,service,repository,entity,dto}/menu/` | Module mẫu loại bữa theo MVC nhiều tầng | Bước 3, ADR-007 |
| `backend/.../{controller,service,repository,entity,dto}/account/`, `security/CurrentUserConverter`, `config/AdminBootstrap`, `V3__login_lockout.sql` | UC-03: đăng nhập, làm mới, đăng xuất, khóa 15 phút, kiểm trạng thái tài khoản và tổ chức ở mỗi yêu cầu, tài khoản quản trị đầu tiên | 0.4, 0.5, UC-03 |
| `backend/.../controller/SpaController` | Trả `index.html` cho route của React khi chạy một origin | Bước 17 |
| `backend/src/test/` | `AuthTests` 11 test cho UC-03; `support/IntegrationTest` (dọn dữ liệu, tạo tài khoản bằng SQL, đồng hồ tua được); cùng 11 test trên PostgreSQL thật: khởi động, 401, token hợp lệ, token bị sửa, 403, tạo và xem, ProblemDetail, lỗi trùng, cơ sở dữ liệu chặn trùng tên không phân biệt hoa thường, giờ lưu đúng trong bảng, OpenAPI | Bước 2 đến 4 |
| `frontend/` | Vite, React 19, TypeScript ~6.0, Tailwind 4, shadcn/ui (radix, nova), React Router, TanStack Query, openapi-fetch, react-hook-form, zod, Vitest, ESLint với `import-x` | Bước 1.2, 9 |
| `frontend/e2e/`, `playwright.config.ts` | Playwright: đăng nhập, giữ phiên khi tải lại, đăng xuất, chặn trang khi chưa đăng nhập, không tràn ngang ở 375 x 812 và 1280 x 800 | Quy tắc mục 4, `design/ui/UC-03-dang-nhap.md` |
| `frontend/src/` | `app/` (router, provider, route theo vai trò), `features/menu/` (api, components), `lib/api` (client, `schema.d.ts` sinh tự động), `lib/auth`, `lib/format`, `testing/setup.ts` | Bước 9, ADR-007 |

## Chạy

Cần JDK 21, Node 24, PostgreSQL 17 (Bước 0). Tạo cơ sở dữ liệu `mealplatform` và `mealplatform_test` với locale ICU tiếng Việt (lệnh ở Bước 0), chép hai file mẫu rồi điền cổng, tài khoản, khóa JWT của máy mình:

```bash
cp backend/src/main/resources/application-local.example.yaml backend/src/main/resources/application-local.yaml
cp backend/src/test/resources/application-test.example.yaml backend/src/test/resources/application-test.yaml
```

| Việc | Lệnh |
|---|---|
| Chạy backend | `cd backend && ./mvnw spring-boot:run` (http://localhost:8080, Swagger ở `/swagger-ui.html`) |
| Test backend | `cd backend && ./mvnw test` |
| Cài frontend | `cd frontend && npm ci` |
| Chạy frontend | `npm run dev` (http://localhost:5173, `/api` chuyển sang backend) |
| Sinh kiểu API | `npm run gen:api` (backend phải đang chạy) |
| Test, lint, build frontend | `npx vitest run`, `npm run lint`, `npm run build` |
| End-to-End và Responsive | `npm run e2e` (Playwright; lần đầu chạy `npx playwright install chromium`; tự khởi động backend và Vite). Kịch bản UC-01 đọc link kích hoạt từ cơ sở dữ liệu bằng `psql`: đặt `E2E_DATABASE_URL` nếu không phải `postgresql://localhost:5432/mealplatform`, vd `E2E_DATABASE_URL=postgresql://<user>@localhost:5678/mealplatform npm run e2e`. Mỗi lần chạy thêm vài doanh nghiệp thử vào cơ sở dữ liệu chạy (mã số thuế bắt đầu bằng 09, email `e2e+…@example.test`) |
| Chạy một origin như khi demo | Bước 17 của `docs/dev-guides/thu-vien.md` |
| Nạp dữ liệu demo dùng chung | Hướng dẫn đầy đủ và danh sách tài khoản ở `demo-data/README.md` (Windows: `demo-data\Load-DemoData.ps1`; bash: `demo-data/load-demo-data.sh`) |

Trang thử: `http://localhost:5173/login`, đăng nhập bằng `app.admin.email`, `app.admin.password` trong `application-local.yaml` (tài khoản quản trị tạo lúc khởi động), rồi vào `/admin/meal-types/new`; `http://localhost:5173/meal-types` xem không cần đăng nhập.

## Kết quả chạy thử (19/11/2026)

- Backend: biên dịch, Flyway chạy V1 đến V3, Hibernate `validate` không lỗi; `./mvnw test` 22/22 đạt; `./mvnw package` tạo jar chạy được.
- Danh mục Phường/Xã (19/11/2026): `V5__seed_wards.sql`, 3.321 Phường/Xã, 34 Tỉnh/Thành phố, sinh từ file Excel của nhóm; API danh mục chạy thử đạt.
- UC-01 backend (19/11/2026): 33/33 test backend; migration V4; email qua hàng đợi `notification_outbox` (chưa kiểm gửi SMTP thật vì máy chưa có Mailpit, đã kiểm bằng `JavaMailSender` giả). Giao diện chờ xác nhận `design/ui/UC-01-dang-ky-doanh-nghiep.md`.
- UC-11 (20/11/2026, `/orchestrate`): backend 89/89, Vitest 59/59, Playwright 51 đạt, 1 bỏ qua có chủ đích. Kịch bản UC-11 tự tạo loại bữa "Trưa" qua API quản trị khi danh mục trống (`ensureMealType`).
- UC-06 (20/11/2026, `/orchestrate`): backend 69/69, Vitest 40/40, Playwright 41 đạt, 1 bỏ qua có chủ đích. Kịch bản "Xem file" chỉ kiểm tab mới được mở và file trả về là PDF, vì Chromium chạy ẩn không có trình xem PDF.
- UC-02 (20/11/2026, `/orchestrate`): backend 53/53, Vitest 28/28, Playwright 33 đạt, 1 bỏ qua có chủ đích. Sửa migration chưa commit (V6) trên cơ sở dữ liệu đã chạy bản cũ thì Flyway báo lệch checksum: gỡ thay đổi của migration đó và xóa dòng của nó trong `flyway_schema_history`, hoặc tạo lại cơ sở dữ liệu.
- UC-01 giao diện và khung điều hướng (19/11/2026): Vitest 19/19, Playwright 25 đạt, 1 bỏ qua có chủ đích (chỉ chạy ở điện thoại).
- Playwright (19/11/2026): 12/12 (6 kịch bản x 2 cỡ màn hình); phát hiện và sửa trang đăng nhập thiếu tiêu đề `h1`.
- UC-03 (19/11/2026): frontend 9/9 test; chạy thử qua proxy: đăng nhập, cookie HttpOnly đúng đường dẫn, làm mới, `/me`, đăng xuất rồi làm mới bị từ chối, sai mật khẩu nhận câu 4.1.
- Sửa sau lần rà: bỏ `hibernate.jdbc.time_zone` (làm lệch giờ trong cột `TIME`); tạo lại cơ sở dữ liệu với locale ICU `vi` (locale `C` làm `lower()` bỏ qua chữ có dấu); thêm ràng buộc duy nhất và xử lý 409 cho vi phạm ràng buộc.
- Frontend: `tsc -b`, `npm run lint`, `npx vitest run` (3/3), `npm run build` đều đạt; proxy `/api` tới backend hoạt động; quy tắc chặn import chéo bắt đúng hai trường hợp thử.
- Một origin: `/`, `/meal-types`, `/admin/meal-types/new` trả `index.html`; `/api/public/meal-types` trả JSON; `/swagger-ui.html` hoạt động.
- Health báo `DOWN` khi chưa chạy Mailpit (thành phần `mail`); các thành phần khác `UP`.
