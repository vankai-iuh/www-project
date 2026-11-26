# UC-42 Khóa và mở khóa doanh nghiệp

> Giai đoạn 8, module `account`, mức Should. Cần có trước: 0.4 (kiểm trạng thái tổ chức ở mỗi yêu cầu), UC-01 (doanh nghiệp, Admin), UC-13 (hủy lời mời đang chờ), UC-18, UC-21 (trạng thái hợp đồng). Đặc tả: UC-42; thiết kế giao diện và ma trận kiểm thử: `design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md` mục 5, 7, 8, 11.

## 1. Mục tiêu

Quản trị nền tảng khóa một doanh nghiệp giả mạo hoặc đăng ký sai mã số thuế: mọi tài khoản của doanh nghiệp mất quyền truy cập ngay, lời mời đang chờ bị hủy, Admin đang hoạt động nhận email kèm lý do; mở khóa khi cần, tài khoản trở lại trạng thái như trước. Mỗi lần khóa, mở khóa được lưu lịch sử gồm người thực hiện, thời điểm, lý do (BR-42.8).

## 2. Tổng quan

| Thao tác | Điều kiện | Việc hệ thống làm |
|---|---|---|
| Khóa | Có lý do; doanh nghiệp đang `ACTIVE`; không còn hợp đồng chưa kết thúc (từ `DRAFT` tới `TERMINATING`, BR-42.2) | Doanh nghiệp `DISABLED`; thu hồi refresh token của mọi tài khoản; lời mời `SENT`, `VIEWED` sang `CANCELLED`; ghi `company_lock_log`; email cho Admin đang hoạt động |
| Mở khóa | Có lý do; doanh nghiệp đang `DISABLED`; mã số thuế chưa thuộc doanh nghiệp khác đang hoạt động (BR-42.7, Q-75) | Doanh nghiệp `ACTIVE`; ghi `company_lock_log`; email cho Admin đang hoạt động |

Khóa doanh nghiệp không đổi trạng thái từng tài khoản. Việc chặn truy cập đã có từ trước ở hai chỗ: `AuthService` trả 403 câu "Tài khoản của tổ chức đã bị khóa. Vui lòng liên hệ quản trị nền tảng." khi đăng nhập (BR-03.7), và `CurrentUserConverter` từ chối access token còn hạn ở yêu cầu kế tiếp (401, Q-64). Nhờ vậy khi mở khóa, tài khoản tự trở lại đúng trạng thái trước đó; tài khoản đã vô hiệu hóa trước khi khóa vẫn `DISABLED` (BR-42.6).

Bảng `company_lock_log` có từ V1, gồm cả cột người thực hiện `user_account_id`. Trang tổng quan quản trị (UC-06) đã đọc bảng này cho mục "Khóa, mở khóa gần đây".

## 3. Các vấn đề cần giải quyết

1. Hiệu lực ngay (BR-42.4): phiên đang mở phải bị thu hồi, không chờ refresh token hết hạn.
2. Không khóa khi còn hợp đồng chưa kết thúc, câu 6.2 kèm số lượng và danh sách số hợp đồng; bản nháp chưa gửi cũng tính.
3. Mở khóa bị chặn nếu mã số thuế đã có doanh nghiệp khác đang hoạt động (sau khi khóa, mã số thuế được giải phóng cho bên đúng đăng ký lại, Q-75).
4. Email cho người không đăng nhập được: chỉ gửi email, không đưa vào chuông thông báo (Q-71, đề xuất 8).
5. Hai quản trị cùng khóa hoặc mở khóa một doanh nghiệp.
6. Danh sách cần ngày kích hoạt, nhưng bảng `company` chưa lưu thời điểm này.
7. Màn hình quản trị đọc dữ liệu của mọi tổ chức (0.5 bước 3).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Một câu `update` thu hồi refresh token của mọi tài khoản thuộc doanh nghiệp; access token còn hạn đã bị `CurrentUserConverter` chặn |
| 2 | Truy vấn hợp đồng của mọi quan hệ hợp tác của doanh nghiệp có trạng thái trong `ContractRules.UNFINISHED` |
| 3 | Kiểm `existsByTaxCodeAndStatusNot(taxCode, DISABLED)` trước; chỉ mục `ux_company_tax_code_active` (V4) là chốt chặn cuối, vi phạm thì trả câu 3a.2.2 |
| 4 | `EmailService.enqueue` với mẫu không có biến `link`, nên dòng outbox có `in_app = false` |
| 5 | Khóa dòng doanh nghiệp (`CompanyRepository.findForUpdate`, có từ UC-04) rồi mới kiểm trạng thái; người đến sau nhận 409 câu NFR-14 |
| 6 | V25 thêm `company.activated_at`, ghi khi kích hoạt đăng ký (UC-01 bước 7) |
| 7 | API dưới `/api/admin/companies`; `SecurityConfig` đã giới hạn `/api/admin/**` cho `PLATFORM_ADMIN` |

## 5. Các bước thực hiện

> Viết lại ngày 26/11/2026 theo mã đã dựng trong `development/` (`/orchestrate đợt 9`, lượt 9c, chế độ một phiên). Đường dẫn backend tính từ `development/backend/src/main/java/www/n14/`, frontend từ `development/frontend/`. Hợp đồng API đầy đủ ở `design/api.md` (các dòng UC-42).

### Bước 1. Migration V25 và mô hình

- Mục đích: lưu thời điểm kích hoạt doanh nghiệp để danh sách hiện "Ngày kích hoạt".
- File: `development/backend/src/main/resources/db/migration/V25__company_activated_at.sql`; `design/tools/domain_model.py` (`Company.activatedAt`); sinh lại `design/database/schema.sql` và ảnh ERD.
- Làm:
  - `ALTER TABLE company ADD COLUMN activated_at TIMESTAMPTZ;`
  - Doanh nghiệp có từ trước: `UPDATE company` lấy `min(pending_registration.created_at)` của bản đăng ký `COMPANY`, `ACTIVATED`, nối qua `user_account` và `employee` tới `company_id`.
  - `python3 design/database/tools/gen_erd.py` để sinh lại `schema.sql`, ảnh ERD và file kiểm tra sơ đồ.
- Vì sao: thiết kế đợt 9 mục 8 ghi "lượt 9c không đổi schema", nhưng đặc tả bước 2 cần ngày kích hoạt. Cột cho phép rỗng vì dòng cũ không suy ra được thì giao diện hiện "Chưa có". Nối theo tài khoản thay vì theo mã số thuế vì một mã số thuế có thể thuộc cả doanh nghiệp đã khóa lẫn doanh nghiệp mới.
- Kiểm tra: `./mvnw -q test` khởi động được, Flyway chạy V25.

### Bước 2. Entity

- Mục đích: ghi ngày kích hoạt, đổi trạng thái doanh nghiệp, ghi lịch sử kèm người thực hiện.
- File: `entity/account/Company.java`, `entity/account/CompanyLockLog.java`; sửa lời gọi trong `service/account/RegistrationService.java`.
- Làm:
  - `Company`: trường `Instant activatedAt`; hàm tạo nhận thêm `activatedAt`; `changeStatus(CompanyStatus)`.
  - `RegistrationService.activateCompany`: `new Company(..., form.workforceSize(), clock.instant())`.
  - `CompanyLockLog`: `@ManyToOne(fetch = LAZY, optional = false) @JoinColumn(name = "user_account_id") UserAccount performedBy` và hàm tạo `(company, newStatus, reason, performedBy, occurredAt)`.
- Vì sao: kiểu `UserAccount` cho người thực hiện để gán bằng `accounts.getReferenceById(id)` không cần đọc tài khoản. Ràng buộc "người thực hiện là quản trị nền tảng" kiểm tay (`design/database/erd.md`), ở đây được bảo đảm vì API chỉ cho `PLATFORM_ADMIN`.
- Kiểm tra: `./mvnw -q test -Dtest=RegistrationTests`.

### Bước 3. Repository

- Mục đích: tìm doanh nghiệp, đọc Admin, hợp đồng chưa kết thúc, lịch sử, thu hồi phiên theo doanh nghiệp.
- File: `repository/account/{CompanyRepository, CompanyLockLogRepository, RefreshTokenRepository, UserAccountRepository}.java`, `repository/contract/ContractRepository.java`.
- Làm:
  - `CompanyRepository.search(pattern, status)`:

    ```
    select c from Company c
    where (:pattern is null or lower(c.legalName) like :pattern escape '\\' or c.taxCode like :pattern escape '\\')
      and (:status is null or c.status = :status)
    order by c.legalName, c.id
    ```

  - `CompanyLockLogRepository.findByCompanyIdOrderByOccurredAtDescIdDesc` kèm `@EntityGraph(attributePaths = "performedBy")`.
  - `RefreshTokenRepository.revokeCompany(companyId, now)`: `update RefreshToken t set t.revokedAt = :now where t.revokedAt is null and t.userAccount.id in (select a.id from CompanyUserAccount a where a.employee.company.id = :companyId)`.
  - `UserAccountRepository.findCompanyAdmins(companyId)`: mọi `COMPANY_ADMIN` kể cả đã vô hiệu hóa, sắp theo họ tên.
  - `ContractRepository.findForCompanyIn(companyId, statuses)`: `join fetch` quan hệ hợp tác và nhà cung cấp, sắp theo id.
  - Dùng lại có sẵn: `CompanyRepository.findForUpdate`, `existsByTaxCodeAndStatusNot`; `UserAccountRepository.findActiveCompanyAdmins`; `InvitationService.cancelPendingByCompany` (UC-13, BR-13.7).
- Vì sao, bẫy đã gặp: JPQL của Hibernate tự thêm `escape ''` cho `like` khi không ghi `escape`, nên ký tự `\` dùng để thoát `_`, `%` trong từ khóa không còn tác dụng; phải ghi rõ `escape '\'` (trong text block Java viết `'\\'`). Truy vấn hợp đồng không lọc `sentAt` như `findForCompany` của doanh nghiệp, vì BR-42.2 tính cả bản nháp chưa gửi.
- Kiểm tra: test T9-50 (tìm theo `_` chỉ ra đúng doanh nghiệp có ký tự này trong tên), T9-53.

### Bước 4. DTO

- Mục đích: dữ liệu cho danh sách, trang chi tiết, kết quả khóa và mở khóa.
- File: `dto/account/AdminCompanyDtos.java`.
- Làm: các record lồng `AdminCompanyRow(id, legalName, taxCode, activatedAt, status)` kèm `from(Company)`, `CompanyAdminRow`, `OpenContractRow(id, contractNo, supplierName, status)`, `LockLogRow(id, newStatus, occurredAt, performedBy, reason)`, `AdminCompanyDetail(company, address, workforceSize, admins, openContracts, lockLog)`, `CompanyLockRequest(@Size(max = 1000, message = "Lý do tối đa 1000 ký tự.") String reason)`, `CompanyLockResult(detail, message)`.
- Vì sao: tên record lồng phải khác mọi tên đã có, vì springdoc đặt tên schema theo tên đơn giản của lớp và gộp hai record trùng tên (dòng backlog đợt 5). Lý do thiếu không kiểm bằng `@NotBlank` ở DTO vì khóa và mở khóa dùng hai câu khác nhau (6.1, 3a.2.1); service kiểm.
- Kiểm tra: test T9-52 (1001 ký tự trả 400, `errors.reason` đúng câu).

### Bước 5. Service và mẫu email

- Mục đích: toàn bộ luật nghiệp vụ của UC-42 trong một giao dịch mỗi thao tác.
- File: `service/account/CompanyLockService.java`, `resources/templates/mail/company-lock-changed.html`.
- Làm:
  - `list(q, status)`: `q` rỗng thì không lọc; còn lại viết thường, thoát `\`, `%`, `_`, bọc `%...%`.
  - `lock(companyId, reason, adminAccountId)`, theo thứ tự: `findForUpdate` (không có thì 404 "Không tìm thấy doanh nghiệp."); lý do trống thì 400 "Vui lòng nhập lý do khóa."; không `ACTIVE` thì 409 "Trạng thái đã thay đổi, vui lòng tải lại."; còn hợp đồng chưa kết thúc thì 409 câu 6.2 (`"Doanh nghiệp còn %d hợp đồng chưa kết thúc (%s). Giai đoạn 1 chỉ khóa được doanh nghiệp không có hợp đồng chưa kết thúc."`); rồi `revokeCompany`, `cancelPendingByCompany`, đọc lại doanh nghiệp, `changeStatus(DISABLED)`, ghi lịch sử và email.
  - `unlock`: lý do trống thì 400 "Vui lòng nhập lý do mở khóa."; không `DISABLED` thì 409 câu NFR-14; mã số thuế đã thuộc doanh nghiệp khác đang hoạt động thì 409 "Mã số thuế đã được doanh nghiệp khác sử dụng nên không mở khóa được."; `changeStatus(ACTIVE)`, `companies.flush()` trong `try`, bắt `DataIntegrityViolationException` có tên `ux_company_tax_code_active` để trả cùng câu.
  - `record(...)`: lưu `CompanyLockLog` với `accounts.getReferenceById(adminAccountId)`; gửi email cho từng Admin đang hoạt động, biến `companyName`, `locked`, `reason`, dedupe key `<sự kiện>:<logId>:<accountId>` (`COMPANY_LOCKED`, `COMPANY_UNLOCKED`).
  - Câu thành công: "Đã khóa doanh nghiệp <tên>.", "Đã mở khóa doanh nghiệp <tên>."; kết quả trả kèm chi tiết mới để giao diện không cần tải lại.
  - Mẫu email: một mẫu cho cả hai thao tác, `th:if="${locked}"` chọn câu, dòng "Lý do: ...".
- Vì sao, bẫy đã gặp: `cancelAll` của lời mời là câu cập nhật hàng loạt có `clearAutomatically = true`, xóa bộ nhớ đệm của phiên JPA; nếu đổi trạng thái trước rồi mới gọi, đối tượng `Company` bị tách khỏi phiên và đọc `address` ở bước dựng kết quả ném `LazyInitializationException`. Vì vậy chạy hai câu hàng loạt trước, rồi `getReferenceById` lại doanh nghiệp (dòng vẫn bị khóa trong giao dịch). Kiểm trạng thái sau khi đã khóa dòng nên lần khóa thứ hai chạy sau lần đầu và nhận 409. Mẫu email không có biến `link` nên `EmailService` không tạo thông báo trong chuông.
- `shortcut` còn lại: lập hợp đồng (UC-18) không khóa dòng doanh nghiệp nên hợp đồng tạo đúng lúc khóa có thể lọt; danh sách chưa phân trang. Cả hai ghi trong mã và `docs/backlog-loi-nho.md`.
- Kiểm tra: `./mvnw -q test -Dtest=CompanyLockTests`.

### Bước 6. Controller

- File: `controller/account/AdminCompanyController.java`.
- Làm: `@RequestMapping("/api/admin/companies")` với `GET` (tham số `q`, `status` tùy chọn), `GET /{id}`, `POST /{id}/lock`, `POST /{id}/unlock`; hai `POST` nhận `@Valid @RequestBody CompanyLockRequest` và truyền `CurrentUser.get().accountId()`.
- Vì sao: người thực hiện lấy từ người đang đăng nhập, không nhận từ yêu cầu (BR-42.8). `status` sai giá trị trả 400 "Giá trị không hợp lệ." nhờ xử lý chung của `GlobalExceptionHandler`.
- Kiểm tra: test T9-72.

### Bước 7. Test backend

- File: `test/java/www/n14/account/CompanyLockTests.java` (mới); `RegistrationTests.java` (gắn `@DisplayName` T9-57 cho test có sẵn `taxCodeOfActiveCompanyIsRejectedButLockedCompanyIsNot`).
- Làm:
  - Lớp kế thừa `IntegrationTest`; quản trị, Admin doanh nghiệp, nhà cung cấp tạo bằng hàm có sẵn; thêm tài khoản, lời mời, hợp đồng, refresh token bằng `jdbc`.
  - Mỗi test có `@DisplayName` bắt đầu bằng mã ca để grep được (T9-50 đến T9-58, T9-72).
  - T9-51 kiểm cả: refresh token đều bị thu hồi, lời mời `ACCEPTED` giữ nguyên, lịch sử có người thực hiện, email chỉ tới Admin đang hoạt động với `in_app = false`, trạng thái tài khoản không đổi.
- Bẫy đã gặp: bảng `invitation` có `created_at NOT NULL` và chỉ mục một lời mời đang chờ cho mỗi cặp doanh nghiệp, nhà cung cấp, nên mỗi lời mời trong test gửi tới một nhà cung cấp riêng; `partnership` chỉ một dòng `ACTIVE` mỗi cặp, nên các hợp đồng trong test dùng chung một quan hệ và một bếp.
- Kiểm tra: `./mvnw -q test` toàn bộ 373 test đạt.

### Bước 8. Sinh kiểu API

- File: `src/lib/api/schema.d.ts`.
- Làm: chạy backend, `npm run gen:api`, tắt backend.
- Kiểm tra: `npx tsc -b`.

### Bước 9. Gọi API

- File: `src/features/account/api/admin-companies.ts`.
- Làm:
  - Kiểu `AdminCompanyRow`, `CompanyAdminRow`, `OpenContractRow`, `LockLogRow` dùng `Required<...>` trên kiểu sinh; `AdminCompanyDetail` khai lại cho các mảng; `COMPANY_STATUS` gồm nhãn "Đang hoạt động", "Đã khóa" và biến thể huy hiệu.
  - `useAdminCompanies(q, status)`, `useAdminCompany(id)` (chỉ chạy khi id là số nguyên dương), `useCompanyLock(id)` nhận `{ action: "lock" | "unlock", reason }` và trả `message`.
  - Thành công và cả khi lỗi đều làm mới chi tiết, danh sách và trang tổng quan.
- Vì sao: lỗi 409 (câu 6.2, 3a.2.2, NFR-14) nghĩa là dữ liệu trên màn hình đã cũ, nên làm mới để trang hiện đúng trạng thái.
- Kiểm tra: `npx tsc -b`.

### Bước 10. Giao diện

- File: `src/features/account/components/{company-list.tsx, company-detail-view.tsx}`, `src/app/routes/admin/companies-page.tsx`, `src/app/router.tsx`, `src/app/routes/admin/dashboard-page.tsx`; xóa `src/app/routes/role-home-page.tsx`.
- Làm:
  - `CompanyFilters`: form `role="search"` gồm ô "Tên hoặc mã số thuế", ô chọn "Trạng thái" và nút "Tìm"; đổi trạng thái thì lọc ngay, từ khóa chỉ gửi khi bấm Tìm hoặc Enter.
  - `CompanyList`: lưới bốn cột trên máy tính, dưới `md` mỗi dòng thành thẻ với nhãn từng ô; tên pháp lý là liên kết phủ cả dòng; danh sách trống hiện "Không tìm thấy doanh nghiệp phù hợp.".
  - `CompanyDetailView` (component thuần): tiêu đề và huy hiệu trạng thái, nút "Khóa doanh nghiệp" (biến thể `destructive`) hoặc "Mở khóa"; bốn khối Thông tin doanh nghiệp, Admin doanh nghiệp, Hợp đồng chưa kết thúc, Lịch sử khóa và mở khóa; hộp thoại dùng lại `ReasonDialog` với `requiredMessage` theo thao tác.
  - Trang danh sách giữ `q`, `status` trên địa chỉ (`useSearchParams`); `CompanyFilters` có `key={q}` để ô tìm khớp lại khi địa chỉ đổi. Trang chi tiết: id sai thì hiện "Không tìm thấy doanh nghiệp." và không gọi API; thành công thì `toast.success(message)`.
  - Router thay `todo("/admin/companies/*", ...)` bằng hai route; bỏ hàm `todo` và `RoleHomePage` vì không còn trang chờ. Ô "Doanh nghiệp đang bị khóa" trên trang tổng quan trỏ tới `/admin/companies?status=DISABLED`.
- Vì sao, bẫy đã gặp: quy tắc lint `import-x/no-restricted-paths` cấm `features/account` import `features/contract`, nên nhãn trạng thái hợp đồng (`ContractBadge`) do trang truyền vào qua prop `contractBadge`. `ReasonDialog` ném lỗi thì giữ hộp mở và hiện câu lỗi, đúng cho câu 6.2 và 3a.2.2.
- Kiểm tra: `npx tsc -b`, `npm run lint`, `npm run build`.

### Bước 11. Vitest và Playwright

- File: `src/features/account/components/company-admin.test.tsx`; `e2e/admin-companies.spec.ts` (mới), `e2e/navigation.spec.ts` (sửa).
- Làm:
  - Vitest (5 test): danh sách có liên kết, ngày kích hoạt, "Chưa có", nhãn "Đã khóa", câu danh sách trống; ô tìm bỏ khoảng trắng; câu 6.1 khi thiếu lý do và không gọi API; câu 6.2 hiện trong hộp thoại, hộp giữ mở; doanh nghiệp đã khóa có nút Mở khóa, câu 3a.2.1, lịch sử có thời điểm giờ Việt Nam và người thực hiện.
  - E2E: đăng ký và kích hoạt một doanh nghiệp mới bằng `registerAndActivateCompany`; quản trị tìm theo tên viết thường, mở chi tiết, khóa (thử bỏ trống lý do trước), Admin doanh nghiệp đăng nhập nhận câu tổ chức bị khóa, quản trị mở khóa, Admin đăng nhập lại được. Chạy ở hai project nên kèm kiểm không tràn ngang và ảnh chụp `test-results/shots/<project>-admin-*.png` (T9-74).
  - `navigation.spec.ts` đang chờ câu "Màn hình này sẽ có ở UC-42." của trang chờ; đổi sang chờ tiêu đề "Doanh nghiệp".
- Kiểm tra: `npx vitest run` (143 test); `E2E_DATABASE_URL=postgresql://localhost:5678/mealplatform npx playwright test e2e/admin-companies.spec.ts e2e/navigation.spec.ts` (7 đạt, 1 bỏ qua có chủ đích); `npm run e2e` toàn bộ.

## 6. Kiểm thử

| Mã | Trường hợp | Mong đợi | Test |
|---|---|---|---|
| T9-50 | Danh sách, tìm theo tên không phân biệt hoa thường, theo một phần mã số thuế, ký tự `_`, lọc trạng thái | Đúng kết quả, có ngày kích hoạt | `CompanyLockTests.listAndSearch`, Vitest, E2E |
| T9-51 | Khóa doanh nghiệp không có hợp đồng chưa kết thúc | `DISABLED`; refresh token bị thu hồi; lời mời `SENT`, `VIEWED` sang `CANCELLED`, `ACCEPTED` giữ nguyên; lịch sử có người thực hiện; email chỉ cho Admin đang hoạt động, không vào chuông | `CompanyLockTests.lock`, E2E |
| T9-52 | Khóa thiếu lý do, lý do toàn khoảng trắng, 1001 ký tự | 400 câu 6.1; 400 "Lý do tối đa 1000 ký tự."; 1000 ký tự đạt | `CompanyLockTests.lockReasonRequired`, Vitest, E2E |
| T9-53 | Còn hợp đồng `DRAFT`, `TERMINATING` (và một hợp đồng `EXPIRED`) | 409 câu 6.2 với 2 hợp đồng; chi tiết liệt kê đúng hai hợp đồng | `CompanyLockTests.lockBlockedByOpenContracts`, Vitest |
| T9-54 | Đăng nhập khi bị khóa; access token cấp trước khi khóa | 403 câu tổ chức bị khóa; 401 | `CompanyLockTests.lockedCompanyCannotSignIn`, E2E |
| T9-55 | Mở khóa | `ACTIVE`; Admin đăng nhập lại được; tài khoản đã vô hiệu hóa trước vẫn bị chặn; lời mời không khôi phục; email mở khóa | `CompanyLockTests.unlock`, Vitest, E2E |
| T9-56 | Mở khóa thiếu lý do; mã số thuế đã thuộc doanh nghiệp khác đang hoạt động | 400 câu 3a.2.1; 409 câu 3a.2.2, vẫn `DISABLED` | `CompanyLockTests.unlockChecks`, Vitest |
| T9-57 | Đăng ký mới trùng mã số thuế của doanh nghiệp `DISABLED` | Đăng ký được (Q-75) | `RegistrationTests.taxCodeOfActiveCompanyIsRejectedButLockedCompanyIsNot` |
| T9-58 | Khóa doanh nghiệp đã khóa; mở khóa doanh nghiệp đang hoạt động | 409 câu NFR-14, lịch sử chỉ một dòng | `CompanyLockTests.stateChanged` |
| T9-72 | Không token; Admin doanh nghiệp; nhà cung cấp; id không tồn tại | 401; 403; 403; 404 "Không tìm thấy doanh nghiệp." | `CompanyLockTests.access` |
| T9-74 | Hai trang và hộp thoại khóa ở 375 x 812 và 1280 x 800 | Không tràn ngang, nút bấm được | `admin-companies.spec.ts` |

Lệnh: backend `./mvnw -q test` (373 test); frontend `npx tsc -b`, `npm run lint`, `npx vitest run` (143 test), `npm run build`, `npm run e2e` (cần `E2E_DATABASE_URL` khi PostgreSQL không chạy cổng mặc định).

## Ghi chú khi dựng bản tham khảo (26/11/2026)

- Dựng bằng `/orchestrate đợt 9` lượt 9c, chế độ một phiên: tự kiểm QA không lỗi Critical, Major; tự kiểm Security PASS; kiểm tra không độc lập.
- Quyết định đã chốt (thiết kế đợt 9 mục 9): email khóa, mở khóa chỉ gửi Admin đang hoạt động và chỉ qua email (đề xuất 8). Danh sách Admin trên trang chi tiết gồm cả Admin đã vô hiệu hóa.
- Lệch thiết kế: thêm V25 `company.activated_at`; chi tiết trả thêm `address`, `workforceSize` (thiết kế đợt 9 mục 11).
- Lần chạy E2E toàn bộ đầu tiên: 120 đạt, 2 hỏng ở `navigation.spec.ts` (còn chờ trang tạm UC-42); sau khi sửa, hai file liên quan chạy lại đạt.
- `shortcut` còn lại: hợp đồng lập đúng lúc khóa có thể lọt; danh sách chưa phân trang. Lỗi nhỏ: câu lỗi của `ReasonDialog` còn hiện sau khi đã gõ lý do. Cả ba ghi ở `docs/backlog-loi-nho.md` (dòng 9c).

## 7. Tài liệu liên quan

- `design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md` mục 5, 7, 8, 9, 11; `design/api.md` (các dòng UC-42)
- `docs/dev-guides/0-4-xac-thuc-phan-quyen.md`, `uc-01-dang-ky-doanh-nghiep.md`, `uc-03-dang-nhap.md`, `uc-13-gui-loi-moi.md`, `uc-06-xac-minh-nha-cung-cap.md` (trang tổng quan quản trị)
- `design/class/giai-thich-class-diagram.md` (`CompanyLockLog`, quan hệ "performs"), `design/database/erd.md` (ràng buộc kiểm tay)
- BR-42.1 đến BR-42.8, BR-03.7, BR-13.7; Q-61, Q-64, Q-71, Q-73, Q-75; G-26, G-27; NFR-14
