# UC-06 Xác minh tài khoản nhà cung cấp

> Giai đoạn 1, module `account`, mức Must. Cần có trước: UC-02 (có lần gửi xác minh), 0.5 (màn hình quản trị), 0.8 (đọc file). Đặc tả: UC-06; thiết kế giao diện: `design/ui/UC-06-xac-minh-nha-cung-cap.md`; Activity: `design/activity/UC-06-xac-minh-tai-khoan-nha-cung-cap.md`.

## 1. Mục tiêu

Quản trị nền tảng xem các nhà cung cấp đang chờ xét, đối chiếu giấy tờ, rồi xác minh (nhà cung cấp hiện trên trang tìm kiếm) hoặc từ chối kèm lý do (nhà cung cấp bổ sung và gửi lại ở UC-11). Mọi lần xử lý được lưu lịch sử: người xử lý, thời điểm, kết quả, lý do (BR-06.4).

## 2. Tổng quan

Hai đối tượng có trạng thái:

| Đối tượng | Trạng thái | Chuyển khi |
|---|---|---|
| Nhà cung cấp (`supplier.status`) | `PENDING_VERIFICATION` sang `VERIFIED` | Quản trị bấm "Xác minh" |
| Lần gửi xác minh (`verification_submission.status`) | `SUBMITTED` hoặc `RESUBMITTED` sang `VERIFIED` (Q-85) hoặc `NEEDS_INFO` | Quản trị xác minh hoặc từ chối |

Mỗi lần nhà cung cấp gửi là một dòng `verification_submission` mới; các dòng cũ là lịch sử. Người xử lý là quan hệ "reviews" từ `PlatformAdminAccount` (cột `user_account_id`, kèm `reviewed_at`). UC-02 từng ghi nhầm tài khoản người đăng ký vào cột này; V7 của UC-06 sửa lại.

## 3. Các vấn đề cần giải quyết

1. **Danh sách chờ đúng điều kiện** (BR-06.5): chỉ nhà cung cấp `PENDING_VERIFICATION` có lần gửi gần nhất ở `SUBMITTED` hoặc `RESUBMITTED`, sắp theo ngày của lần gửi gần nhất, cũ nhất lên trước.
2. **Hai quản trị cùng xử lý một lần gửi** (một xác minh, một từ chối cùng lúc).
3. **Người xử lý phải là quản trị nền tảng** (ràng buộc kiểm tay ở `design/database/erd.md`).
4. **Xem file giấy tờ** của tổ chức khác trong khi quy tắc tenant (0.5) chặn đọc chéo.
5. **Từ chối phải có lý do** (BR-06.3, ngoại lệ 5a.2.1).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Truy vấn JPQL dùng `not exists` để lấy lần gửi mới nhất của mỗi nhà cung cấp (so `submitted_at` rồi `id`), lọc trạng thái, sắp cũ nhất trước |
| 2 | `@Version` trên `verification_submission` và kiểm "lần gửi mới nhất, đang chờ xét" trước khi chuyển; người đến sau nhận 409 câu NFR-14 |
| 3 | API dưới `/api/admin/**` (`SecurityConfig` đã yêu cầu `PLATFORM_ADMIN`); người xử lý lấy từ `CurrentUser`, không nhận từ yêu cầu |
| 4 | API tải file riêng dưới `/api/admin/…`, tra lần gửi theo cặp `(supplierId, submissionId)` |
| 5 | `@NotBlank` và `@Size(max = 1000)` ở DTO từ chối; frontend kiểm sớm cùng câu |

## 5. Các bước thực hiện

> Viết lại ngày 20/11/2026 theo mã đã dựng trong `development/` (`/orchestrate UC-06`). Đường dẫn backend tính từ `development/backend/src/main/java/www/n14/`, frontend từ `development/frontend/`. Hợp đồng API đầy đủ ở `design/api.md` (các dòng UC-06).

### Bước 1. Migration V7

- Mục đích: sửa nghĩa cột người xử lý, thêm cột khóa lạc quan và thời điểm xác minh.
- File: `development/backend/src/main/resources/db/migration/V7__supplier_verification.sql`; `design/tools/domain_model.py` (`Supplier.verifiedAt`).
- Làm:
  - `UPDATE verification_submission SET user_account_id = NULL WHERE reviewed_at IS NULL;`
  - `ALTER TABLE verification_submission ADD COLUMN version BIGINT NOT NULL DEFAULT 0;`
  - `ALTER TABLE supplier ADD COLUMN verified_at TIMESTAMPTZ;`
- Vì sao: theo mô hình, `user_account_id` của lần gửi là người xử lý; người đăng ký tìm được qua tài khoản của nhà cung cấp. `DEFAULT 0` để các dòng cũ có version hợp lệ.
- Kiểm tra: `./mvnw -q test` khởi động được, Flyway chạy V7.

### Bước 2. Entity

- Mục đích: ánh xạ cột mới, đặt luật chuyển trạng thái trong entity.
- File: `entity/supplier/VerificationSubmission.java`, `entity/supplier/Supplier.java`, `entity/account/CompanyLockLog.java` (mới, chỉ đọc); sửa lời gọi trong `service/account/RegistrationService.java`.
- Làm:
  - `VerificationSubmission`: `reason`, `reviewedAt`, `@ManyToOne(fetch = LAZY) @JoinColumn(name = "user_account_id") UserAccount reviewer`, `@Version long version`; `first(Supplier, StoredFile, Instant)` không còn nhận tài khoản; `awaitingReview()` (trạng thái `SUBMITTED` hoặc `RESUBMITTED` và nhà cung cấp `PENDING_VERIFICATION`); `verify(by, now)` gọi `supplier.verify(now)`; `requestInfo(by, reason, now)`.
  - `Supplier.verifiedAt` và `verify(Instant)` (package-private).
  - `CompanyLockLog`: chỉ `newStatus`, `occurredAt`, `reason`, `company` để trang tổng quan đọc; UC-42 bổ sung người thao tác và hàm tạo.
- Vì sao: kiểu `UserAccount` cho người xử lý để gán bằng `accounts.getReferenceById(id)` không cần ép kiểu.
- Kiểm tra: `./mvnw -q compile`.

### Bước 3. Repository

- Mục đích: danh sách chờ, lịch sử, lần gửi mới nhất, số đếm.
- File: `repository/supplier/{VerificationSubmissionRepository, SupplierRepository, KitchenRepository}.java`, `repository/account/{CompanyRepository, UserAccountRepository, CompanyLockLogRepository}.java`.
- Làm: danh sách chờ

  ```
  select v from VerificationSubmission v join fetch v.supplier s
  where s.status = PENDING_VERIFICATION and v.status in (SUBMITTED, RESUBMITTED)
    and not exists (select 1 from VerificationSubmission n where n.supplier = s
        and (n.submittedAt > v.submittedAt or (n.submittedAt = v.submittedAt and n.id > v.id)))
  order by v.submittedAt, v.id
  ```

  Các truy vấn khác: lịch sử `@EntityGraph("reviewer") findBySupplierIdOrderBySubmittedAtDescIdDesc`; lần gửi mới nhất `findFirstBySupplierIdOrderBySubmittedAtDescIdDesc`; `findByIdAndSupplierId`; `countByStatus` cho `supplier`, `company`; bếp B01 kèm Phường/Xã; tài khoản của nhà cung cấp; `findTop5ByOrderByOccurredAtDescIdDesc` cho lịch sử khóa.
- Vì sao: `not exists` thay cho `= max(submitted_at)` để hai lần gửi cùng thời điểm vẫn lấy đúng một dòng. `join fetch`, `@EntityGraph` tránh truy vấn lặp từng dòng.
- Kiểm tra: test danh sách và trang tổng quan.

### Bước 4. Trả file

- Mục đích: quản trị xem giấy tờ an toàn, dùng lại được cho UC sau.
- File: `file/FileStorage.java`.
- Làm: `FileType` thêm `MediaType`; `download(StoredFile)` dùng `resolve(key)` (chặn path traversal), không có file thì 404 "Không tìm thấy file."; header `ContentDisposition.attachment().filename(name, UTF_8)`, `Content-Type` theo đuôi khóa, thân `FileSystemResource`.
- Vì sao: đuôi khóa đã chốt theo chữ ký file lúc lưu; không ghép tên gốc vào header bằng chuỗi; `X-Content-Type-Options: nosniff` do Spring Security thêm.
- Kiểm tra: test tải file (đúng header, lần gửi của nhà cung cấp khác trả 404, file mất trên đĩa trả 404).

### Bước 5. DTO

- File: `dto/account/{PendingVerificationResponse, SupplierVerificationDetailResponse, RejectVerificationRequest, AdminDashboardResponse}.java`.
- Làm: record; `RejectVerificationRequest(@NotBlank(message = "Vui lòng nhập lý do từ chối.") @Size(max = 1000, message = "Lý do tối đa 1000 ký tự.") String reason)`. Không trả khóa lưu file.
- Kiểm tra: test lý do rỗng, toàn khoảng trắng, 1001 ký tự.

### Bước 6. Service, email, xử lý lỗi

- File: `service/account/{SupplierVerificationService, AdminDashboardService}.java`, `resources/templates/mail/{supplier-verified, supplier-needs-info}.html`, `exception/GlobalExceptionHandler.java`.
- Làm:
  - `awaitingReview(supplierId, submissionId)`: lấy lần gửi mới nhất của nhà cung cấp, đúng `submissionId` và `awaitingReview()`, không thỏa thì 409 "Trạng thái đã thay đổi, vui lòng tải lại.".
  - `verify`, `requestInfo` có `@Transactional`; người xử lý `accounts.getReferenceById(reviewerId)`; thời điểm `clock.instant()`; email cho từng tài khoản của nhà cung cấp với dedupe key `<sự kiện>:<submissionId>:<accountId>`.
  - Email từ chối: mẫu `th:text="|Hồ sơ cần bổ sung: ${reason}.|"`; service bỏ dấu câu cuối của lý do trước khi ghép (`[.!?…\s]+$`), lý do lưu giữ nguyên.
  - `GlobalExceptionHandler`: câu 409 của khóa lạc quan theo NFR-14; ghi đè `handleTypeMismatch` trả 400 "Giá trị không hợp lệ." cho id sai kiểu trên đường dẫn.
  - Trang tổng quan dùng chung truy vấn danh sách chờ để hai con số luôn khớp (`shortcut`: đọc cả hàng chờ để đếm, tách count khi hàng chờ lớn).
- Vì sao: kiểm trạng thái chặn lần gọi đến sau khi người kia đã commit; `@Version` chặn hai lần đọc cùng lúc. Cả hai cho cùng câu nên frontend chỉ xử lý một trường hợp. Không bỏ dấu câu thì lý do "Thiếu trang 2." thành "Thiếu trang 2..".
- Kiểm tra: test xác minh, từ chối, email.

### Bước 7. Controller

- File: `controller/account/{SupplierVerificationController, AdminDashboardController}.java`.
- Làm: `@RequestMapping("/api/admin/supplier-verifications")` với sáu endpoint; verify, reject truyền `CurrentUser.get().accountId()`; reject nhận `@Valid @RequestBody RejectVerificationRequest`. `GET /api/admin/dashboard`.
- Kiểm tra: test phân quyền 401, 403 cho bảy endpoint; nhà cung cấp đang chờ tự gọi verify nhận 403.

### Bước 8. Test backend

- File: `test/java/www/n14/account/{SupplierVerificationTests, SupplierVerificationConcurrencyTests}.java`; sửa `SupplierRegistrationTests.java` (người xử lý của lần gửi mới là null).
- Làm:
  - Tạo nhà cung cấp có file thật qua API đăng ký và kích hoạt; trường hợp `NEEDS_INFO`, `RESUBMITTED` chèn bằng jdbc.
  - Test quyết định cho `@Version`: trong giao dịch B đọc lần gửi, chạy giao dịch A (`PROPAGATION_REQUIRES_NEW`) verify và commit, rồi B `requestInfo` phải ném `ObjectOptimisticLockingFailureException`; ở mức API dùng `@MockitoSpyBean` cho repository để chen một cập nhật `version + 1` giữa lúc đọc và lúc ghi, API trả 409 câu NFR-14.
- Vì sao, bẫy đã gặp: dùng lại một `MockHttpServletRequestBuilder` cho nhiều lần gọi làm header `Authorization` cộng dồn; PostgreSQL lưu tới micro giây nên so thời điểm phải `truncatedTo(MICROS)`; test chạy hai luồng song song chỉ kiểm được kết quả, không chắc đi qua nhánh `@Version` (bỏ `@Version` vẫn có thể xanh), nên cần test dàn dựng thứ tự; `callRealMethod()` trên spy của repository báo lỗi vì repository là proxy của interface, đọc bằng một hàm không bị stub.
- Kiểm tra: `./mvnw -q test` (69 test). Tạm bỏ `@Version` thì ba test liên quan đỏ.

### Bước 9. Sinh kiểu API

- File: `src/lib/api/schema.d.ts`.
- Làm: chạy backend, `npm run gen:api`, tắt backend.
- Vì sao: springdoc sinh mọi trường là tùy chọn; frontend dùng `Required<...>` trên kiểu sinh cho danh sách và trang tổng quan.
- Kiểm tra: `npx tsc -b`.

### Bước 10. Gọi API và mở file

- File: `src/features/account/api/{supplier-verification.ts, admin-dashboard.ts}`; thêm `src/components/ui/textarea.tsx` (`npx shadcn@latest add textarea`).
- Làm:
  - `useVerificationList`, `useVerificationDetail(id)` (chỉ chạy khi id là số nguyên dương), `useVerifySupplier`, `useRejectSupplier`; sau thành công và cả khi lỗi đều làm mới ba truy vấn (danh sách, chi tiết, trang tổng quan).
  - `useAdminDashboard` gọi `api.GET("/api/admin/dashboard")`, bỏ dữ liệu minh họa.
  - `openFile`: mở tab trống ngay khi bấm, tải file bằng `api.GET(..., { parseAs: "blob" })`; chỉ khi `blob.type` là `application/pdf`, `image/png`, `image/jpeg` thì đặt `tab.opener = null` rồi gán `tab.location.href = URL.createObjectURL(blob)`; kiểu khác thì đóng tab và tải xuống bằng thẻ `a` có `download`; lỗi thì đóng tab và hiện câu lỗi; thu hồi URL sau 60 giây.
- Vì sao: tab mới không tự gửi token nên phải tải bằng client có token. Mở tab sau khi tải xong thì trình duyệt chặn popup. `window.open(..., "noopener")` trả `null` nên không gán được địa chỉ, vì vậy đặt `opener = null` ngay trước khi gán. Kiểu có thể chạy script (SVG, HTML) mở cùng origin sẽ đọc được trạng thái của ứng dụng, nên chỉ mở ba kiểu an toàn.
- Kiểm tra: Vitest `supplier-verification.test.tsx`.

### Bước 11. Giao diện

- File: `src/features/account/components/{verification-queue.tsx, reject-dialog.tsx, verification-detail-view.tsx}`, `src/app/routes/admin/{supplier-verifications-page.tsx, supplier-verification-detail-page.tsx, dashboard-page.tsx}`, `src/app/router.tsx`.
- Làm:
  - `VerificationQueue` dùng lại cho trang danh sách (thêm `emptyText`), liên kết theo `supplierId`.
  - `RejectDialog`: zod `z.string().trim().min(1, "Vui lòng nhập lý do từ chối.").max(1000, "Lý do tối đa 1000 ký tự.")`, `Textarea`, nút gửi ngoài form gắn `form="reject-form"`.
  - `VerificationDetailView` là component thuần (nhận dữ liệu và hàm qua props): hai thẻ thông tin, lịch sử có huy hiệu theo trạng thái, hai nút chỉ hiện khi lần gửi mới nhất đang chờ xét; hộp xác nhận và hộp từ chối chỉ đóng khi thành công, khóa nút khi đang gửi, và tự đóng khi dữ liệu tải lại không còn chờ xét (`open={confirming && canReview}`).
  - Trang chi tiết: id không phải số nguyên dương thì hiện "Không tìm thấy nhà cung cấp." và không gọi API; thành công thì thông báo ngắn bằng câu `message` và về danh sách; lỗi thì thông báo câu lỗi, giữ hộp và lý do.
  - Router thay trang giữ chỗ bằng hai route.
- Vì sao: component thuần cho phép Vitest không cần mạng. Đóng hộp trước khi có kết quả làm mất lý do đã nhập khi gặp lỗi mạng; nhưng giữ hộp mở sau 409 thì nút trong hộp vẫn bấm được trên dữ liệu cũ, nên hộp đóng theo `canReview` (lỗi mạng giữ hộp và lý do, 409 đóng hộp vì trang đã tải lại).
- Kiểm tra: `npx tsc -b`, `npm run lint`, `npm run build`.

### Bước 12. Vitest và Playwright

- File: `verification-detail-view.test.tsx`, `supplier-verification.test.tsx`, `admin-dashboard.test.tsx`; `e2e/{supplier-helpers.ts, verify-supplier.spec.ts, register-supplier.spec.ts, responsive.spec.ts, navigation.spec.ts}`.
- Làm:
  - Vitest: lý do rỗng, toàn khoảng trắng, quá dài; hộp xác nhận; ẩn hai nút khi không chờ xét; danh sách trống; lỗi giữ hộp và lý do; nút khóa khi đang gửi; 409 cho câu NFR-14; `openFile` theo kiểu file và lỗi 404; trang tổng quan gọi API thật (mock `fetch`).
  - E2E: tách `registerAndActivateSupplier`, `login` sang `supplier-helpers.ts`; tìm nhà cung cấp theo tên pháp lý duy nhất của lần chạy; từ chối có lý do, xác minh qua hộp xác nhận; "Xem file" kiểm tab mới được mở và API trả `application/pdf`; `responsive.spec.ts` có trang danh sách và trang chi tiết (cuộn tới hai nút trước khi kiểm).
- Vì sao, bẫy đã gặp: khi hộp thoại mở, nút ngoài hộp bị chặn bấm nên phải lấy nút trong hộp (`within(getByRole("dialog"))`, `exact: true`); quy tắc ESLint cấm feature import trang nên test hook thay vì render trang; Chromium chạy ẩn không có trình xem PDF nên tải file thay vì hiện ở tab, kịch bản không kiểm địa chỉ `blob:`; kịch bản thanh tab của đợt 0 dựa vào tên trong dữ liệu minh họa nên đổi sang phần tử cuối của trang.
- Kiểm tra: `npx vitest run` (40 test); `E2E_DATABASE_URL=… npm run e2e` (41 đạt, 1 bỏ qua có chủ đích).

## 6. Kiểm thử

| Trường hợp | Mong đợi | Test |
|---|---|---|
| Hai nhà cung cấp chờ, một gửi lại | Danh sách đúng hai dòng, cũ nhất trên cùng | `SupplierVerificationTests` |
| Lần gửi mới nhất `NEEDS_INFO`; nhà cung cấp đã `VERIFIED`; không ai chờ | Không có trong danh sách; rỗng trả `[]`, giao diện hiện câu 2.1 | Backend, Vitest |
| Chi tiết | Đủ thông tin, lịch sử mới nhất trước có người xử lý; id không tồn tại 404; id không phải số 400 "Giá trị không hợp lệ." và giao diện hiện "Không tìm thấy nhà cung cấp." | Backend, Vitest |
| Tải file | `attachment`, `Content-Type` đúng, `nosniff`; lần gửi của nhà cung cấp khác 404; file mất 404 | Backend, E2E |
| Xác minh | Lần gửi và nhà cung cấp `VERIFIED`, người xử lý, `reviewed_at`, `verified_at`, email đúng câu; gọi lại 409 | Backend, E2E |
| Từ chối | Thiếu lý do, toàn khoảng trắng, quá 1000 ký tự: 400 đúng câu; thành công `NEEDS_INFO`, email "Hồ sơ cần bổ sung: <lý do>." không dư dấu chấm, rời danh sách | Backend, Vitest, E2E |
| Hai quản trị xử lý cùng lúc | Một thành công, một 409 câu NFR-14 qua `@Version` | `SupplierVerificationConcurrencyTests` |
| Xử lý chéo lần gửi giữa hai nhà cung cấp | 409, không đổi trạng thái | Backend |
| Quyền | Không token 401; Admin doanh nghiệp, Admin nhà cung cấp (kể cả đang chờ, tự xác minh mình) 403 | Backend |
| Trang tổng quan | Số đếm đúng, hàng chờ tối đa 5, lịch sử khóa trống | Backend, Vitest |
| Hai trang ở 375 x 812 và 1280 x 800 | Không tràn ngang, hai nút bấm được | `responsive.spec.ts` |

Lệnh: backend `./mvnw -q test` (69 test); frontend `npx tsc -b`, `npm run lint`, `npx vitest run`, `npm run build`, `npm run e2e`.

## Ghi chú khi dựng bản tham khảo (20/11/2026)

- Dựng bằng `/orchestrate UC-06`. Backend làm trước trong lúc chờ xác nhận thiết kế; frontend làm sau khi đã sinh kiểu API thật. Lần kiểm đầu QA từ chối vì thiếu test responsive trang chi tiết và thiếu test chắc chắn đi qua `@Version`; Security PASS. Sửa trong vòng 1. Lần kiểm thứ hai QA duyệt, báo hộp thoại còn mở sau 409; sửa trong vòng 2.
- Quyết định đã chốt (thiết kế giao diện mục 7): câu cho quản trị "Đã xác minh nhà cung cấp.", "Đã gửi yêu cầu bổ sung."; lý do tối đa 1000 ký tự; hộp xác nhận trước khi xác minh; báo nhà cung cấp qua email; trang tổng quan dùng dữ liệu thật.
- Thay đổi dùng chung: câu 409 của khóa lạc quan là câu NFR-14 cho mọi UC; lỗi sai kiểu trên đường dẫn trả "Giá trị không hợp lệ.".
- `shortcut` còn lại: thông báo cho nhà cung cấp chỉ qua email; trang tổng quan đọc cả hàng chờ để đếm.
- Chưa làm: xem file của các lần gửi cũ trong lịch sử; tiêu đề tab xem file là mã của blob; E2E kiểm số liệu trang tổng quan (phụ thuộc dữ liệu có sẵn).

## 7. Tài liệu liên quan

- `design/class/giai-thich-class-diagram.md` (quan hệ "reviews"), `design/database/erd.md` (ràng buộc kiểm tay), `design/ui/admin-dashboard.md`
- BR-06.1 đến BR-06.5; Q-65, Q-85; NFR-09, NFR-14
