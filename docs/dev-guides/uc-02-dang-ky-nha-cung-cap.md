# UC-02 Đăng ký tài khoản nhà cung cấp

> Giai đoạn 1, module `account`, mức Must. Cần có trước: UC-01 (dùng chung phần đăng ký và kích hoạt), 0.8 (lưu file). Đặc tả: UC-02; thiết kế giao diện: `design/ui/UC-02-dang-ky-nha-cung-cap.md`; Activity: `design/activity/UC-02-dang-ky-tai-khoan-nha-cung-cap.md`.

## 1. Mục tiêu

Khách đăng ký cho đơn vị cung cấp suất ăn, đính kèm giấy chứng nhận đăng ký kinh doanh; sau khi kích hoạt, nhà cung cấp ở trạng thái `PENDING_VERIFICATION` kèm bếp B01 và lần gửi xác minh `SUBMITTED`, quản trị nền tảng nhận được yêu cầu xác minh. Nhà cung cấp đăng nhập và chuẩn bị dữ liệu được ngay, nhưng chưa hiện trên trang tìm kiếm (BR-02.4).

## 2. Tổng quan

Giống UC-01 về hai pha đăng ký và kích hoạt, mã số thuế, email, link 24 giờ, hủy sau 7 ngày (BR-02.1). Khác ở:

| Điểm khác | Quy tắc |
|---|---|
| File đính kèm | Giấy chứng nhận đăng ký kinh doanh bắt buộc (BR-02.2); giấy an toàn thực phẩm tùy chọn kèm ngày cấp, ngày hết hạn (BR-02.3); PDF, JPG, PNG, tối đa 5 MB (BR-02.7) |
| Địa chỉ | Địa chỉ bếp (không phải địa chỉ công ty), Phường/Xã từ danh mục (BR-02.6) |
| Lúc kích hoạt tạo | `supplier` (`PENDING_VERIFICATION`), `kitchen` mã B01 (BR-02.8), `verification_submission` `SUBMITTED` (BR-02.9), tài khoản `SupplierUserAccount` vai trò `SUPPLIER_ADMIN` (Admin nhà cung cấp, BR-02.5; lấy từ `roles()`, chưa ghi cột `role`), bộ nhóm món mặc định (BR-25.6) |
| Thông báo | Báo quản trị nền tảng có yêu cầu xác minh mới (BR-02.11) |
| Câu sau kích hoạt | "Tài khoản đang chờ xác minh. Bạn có thể chuẩn bị hồ sơ, ngân hàng món và gói suất trong lúc chờ." |

## 3. Các vấn đề cần giải quyết

1. **Dùng lại UC-01 mà không sao chép mã.** Hai UC có cùng khung; chép hai lần thì sửa một chỗ quên chỗ kia.
2. **File tải lên trước khi tài khoản tồn tại.** Giấy tờ gửi lúc đăng ký, nhưng nhà cung cấp và lần gửi xác minh chỉ tạo lúc kích hoạt.
3. **Ngày hết hạn giấy an toàn thực phẩm trước ngày cấp** (ngoại lệ 4.4).
4. **Mã số thuế duy nhất theo loại tổ chức:** một pháp nhân vừa bán vừa mua thì có một doanh nghiệp và một nhà cung cấp cùng mã (BR-02.1). Kiểm trùng chỉ trong `supplier`.
5. **Bộ nhóm món mặc định** (BR-25.6): MM Món mặn, MCHAY Món chay, COM Cơm, MCANH Canh, CANHCHAY Canh chay, MX Xào, XAOCHAY Xào chay, TM Tráng miệng; tạo khi nhà cung cấp được tạo.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Một `RegistrationService` chung: phần chung (bản chờ cùng loại, email, Phường/Xã, tạo bản chờ, token, gửi lại, hủy) là hàm riêng; `activate` rẽ nhánh theo `organizationType`. Không tạo interface vì chỉ có hai loại. Frontend tách phần chung của hai biểu mẫu ra `registration-schema.ts`, `registration-fields.tsx`, `registration-card.tsx` |
| 2 | Lưu file ngay khi đăng ký (0.8), khóa lưu trữ ghi trong dữ liệu `jsonb` của `pending_registration`; lúc kích hoạt chép khóa sang `verification_submission`. Bản đăng ký bị hủy thì xóa file |
| 3 | Kiểm ở trình duyệt (zod) để báo sớm, kiểm lại ở service |
| 4 | Chỉ mục duy nhất `ux_supplier_tax_code` (V6) và tra `pending_registration` theo loại |
| 5 | `DishCategory.defaults(supplier)` trả 8 nhóm; tạo trong cùng giao dịch kích hoạt; chỉ mục duy nhất `(supplier_id, code)` |

## 5. Các bước thực hiện

> Viết lại ngày 20/11/2026 theo mã đã dựng trong `development/` (`/orchestrate UC-02`). Đường dẫn backend tính từ `development/backend/src/main/java/www/n14/`, frontend từ `development/frontend/`. Làm theo thứ tự; mỗi bước có lệnh kiểm tra.

### Bước 1. Migration V6

- Mục đích: thêm cột cho file và ngày cấp giấy an toàn thực phẩm, Phường/Xã của bếp, file giấy chứng nhận đăng ký kinh doanh, chỉ mục duy nhất.
- File: `development/backend/src/main/resources/db/migration/V6__supplier_registration.sql`; mô hình `design/tools/domain_model.py` (chạy `python3 design/database/tools/gen_erd.py` để sinh lại `schema.sql`).
- Làm:
  - `supplier`: `food_safety_cert_issued_on DATE`, `food_safety_cert_file_key`, `food_safety_cert_file_name`; `CREATE UNIQUE INDEX ux_supplier_tax_code ON supplier (tax_code)`.
  - `kitchen`: `ward_id BIGINT` kèm khóa ngoại tới `ward` và chỉ mục.
  - `verification_submission`: `business_license_file_key`, `business_license_file_name`.
  - `CREATE UNIQUE INDEX ux_dish_category_supplier_code ON dish_category (supplier_id, code)` (BR-25.6).
- Vì sao: không sửa V1 đến V5. Chỉ mục duy nhất là chốt chặn cuối khi hai bản đăng ký cùng mã kích hoạt cùng lúc; service vẫn kiểm trước để trả đúng câu. Bẫy: sửa một migration đã chạy trên một cơ sở dữ liệu thì Flyway báo "Migration checksum mismatch"; gỡ các thay đổi của migration đó và xóa dòng của nó trong `flyway_schema_history`, hoặc tạo lại cơ sở dữ liệu.
- Kiểm tra: `./mvnw -q test` khởi động được (Flyway chạy V6, Hibernate validate đạt sau bước 3).

### Bước 2. Lưu file (phần tối thiểu của 0.8)

- Mục đích: nhận diện loại file theo nội dung, lưu tên ngẫu nhiên, xóa file theo kết quả giao dịch.
- File: `config/StorageProperties.java`, `file/FileStorage.java`, `file/StoredFile.java`; khóa `app.storage.root` trong `application-local.yaml` (mẫu ở `application-local.example.yaml`).
- Làm:
  - `@ConfigurationProperties("app.storage") record StorageProperties(Path root)`.
  - `enum FileType { PDF("%PDF-"), PNG(89 50 4E 47 0D 0A 1A 0A), JPG(FF D8 FF) }`; `detect(MultipartFile)` đọc 8 byte đầu, không khớp thì trả `null`. Không tin đuôi file hay `Content-Type`.
  - `save(file, category)`: khóa `category + "/" + UUID + đuôi theo loại`; `root.resolve(key).normalize()` rồi kiểm `startsWith(root)` để chặn path traversal.
  - Sau khi lưu, đăng ký `TransactionSynchronization.afterCompletion` để xóa file khi giao dịch rollback; `deleteAfterCommit(keys)` xóa file sau khi giao dịch commit.
  - Tên gốc chỉ để hiển thị: `StringUtils.getFilename`, bỏ ký tự điều khiển, `\` và `"` (`replaceAll("[\\p{Cntrl}\\\\\"]", "")`), rỗng thì "file", cắt còn 255 ký tự.
- Vì sao: bẫy tên gói `storage` bị git bỏ qua vì `.gitignore` của backend có `storage/`, nên đặt gói `file`. Xóa sau commit để rollback không làm mất file còn được tham chiếu. Ký tự NUL làm PostgreSQL từ chối khi ghi; CR, LF, dấu nháy kép làm hỏng header `Content-Disposition` khi trả file (UC-06).
- Kiểm tra: `./mvnw -q compile`.

### Bước 3. Entity và repository

- Mục đích: ánh xạ đúng các cột để Hibernate validate đạt.
- File: `entity/supplier/{Supplier, Kitchen, VerificationSubmission, SupplierStatus, SubmissionStatus}.java`, `entity/menu/{DishCategory, RecordStatus}.java`, `entity/account/{RegistrationForm, PendingRegistration, SupplierUserAccount}.java` (xóa `CompanyForm.java`), `repository/supplier/{SupplierRepository, KitchenRepository, VerificationSubmissionRepository}.java`, `repository/menu/DishCategoryRepository.java`, `repository/account/UserAccountRepository.java`.
- Làm:
  - `Supplier`: `@GeneratedValue(IDENTITY)`, `taxCode`, `status`, các trường giấy an toàn thực phẩm, constructor tạo nhà cung cấp chờ xác minh. `Kitchen.first(address, ward, supplier)` mã `B01`, tên để trống. `VerificationSubmission.first(supplier, account, businessLicense, now)` trạng thái `SUBMITTED`. `DishCategory.defaults(supplier)` trả 8 nhóm `ACTIVE`.
  - `RegistrationForm`: một record chung cho hai loại tổ chức (các trường không dùng để null), thay `CompanyForm`; JSON cũ của UC-01 vẫn đọc được.
  - `PendingRegistration.userAccount` đổi kiểu thành `UserAccount`, constructor nhận `OrganizationType`. `SupplierUserAccount.pendingAdmin(...)`, `activateAsAdmin(Supplier)`.
  - `SupplierRepository.existsByTaxCode`; `UserAccountRepository.findPlatformAdmins(status)` với `@Query("select u from PlatformAdminAccount u where u.status = :status")`.
- Vì sao: cột `jsonb` chỉ ánh xạ một kiểu, nên một record chung đơn giản hơn cấu hình đa hình cho Jackson. Tên enum theo `domain_model.py`.
- Kiểm tra: `./mvnw -q test` không còn lỗi kiểm schema.

### Bước 4. DTO nhận multipart

- Mục đích: nhận biểu mẫu trường phẳng kèm file và báo mọi lỗi 4.1 trong một lượt.
- File: `dto/account/SupplierRegistrationRequest.java`, `dto/account/MaxUtf8Bytes.java`, `dto/account/CompanyRegistrationRequest.java`.
- Làm:
  - Chép annotation và cách chuẩn hóa mã số thuế, số điện thoại của `CompanyRegistrationRequest` (bỏ `workforceSize`).
  - `@NotNull(message = "Vui lòng đính kèm giấy chứng nhận đăng ký kinh doanh.") MultipartFile businessLicense`; constructor đổi file rỗng thành `null` (ô file để trống vẫn gửi một phần rỗng).
  - `@DateTimeFormat(iso = ISO.DATE) LocalDate foodSafetyIssuedOn, foodSafetyExpiresOn`.
  - Nhóm giấy an toàn thực phẩm: ba phương thức `@AssertTrue boolean isFoodSafetyIssuedOn()`, `isFoodSafetyExpiresOn()`, `isFoodSafetyCert()` (có file thì bắt buộc hai ngày; có ngày mà thiếu file thì lỗi ở ô file).
  - `@MaxUtf8Bytes(value = 72, message = "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số.")` cho `password` ở cả hai DTO.
- Vì sao: getter `isX` làm Hibernate Validator gắn lỗi vào trường `X`, nên `errors` có đúng tên ô; springdoc chỉ đọc field nên schema không có thêm thuộc tính boolean. BCrypt giới hạn 72 byte, chữ có dấu tốn 2 đến 3 byte: mật khẩu 72 ký tự có dấu làm `encode` ném lỗi, server trả 500 nếu không chặn ở DTO.
- Kiểm tra: test `missingBusinessLicenseIsMarkedOnItsField`, `foodSafetyGroupNeedsFileAndBothDates`, `passwordLongerThan72BytesIsMarked`.

### Bước 5. Service

- Mục đích: đăng ký, kích hoạt, gửi lại, hủy cho nhà cung cấp, dùng lại phần chung của UC-01.
- File: `service/account/RegistrationService.java`; mẫu email `resources/templates/mail/account-activation.html` (biến `organizationKind`, `organizationName`), `supplier-verification-request.html` (mới).
- Làm:
  - Hai hàm `register` dùng chung `checkPendingEmailAndWard(type, taxCode, email, wardId)` và `createPending(type, taxCode, form, account)`.
  - Nhánh nhà cung cấp kiểm theo thứ tự: file (`size <= 5 MB` và `FileType.detect != null`, câu 4.3), ngày hết hạn phải sau ngày cấp (`!expiresOn.isAfter(issuedOn)` thì câu 4.4), `suppliers.existsByTaxCode` (câu 4.2), bản chờ cùng loại (câu 4.6 kèm `registrationId`), email (câu 4.5). Lưu file ngay trước `createPending`, khóa và tên gốc ghi vào `form_data`.
  - `activate`: kiểm trùng mã số thuế theo loại (trùng thì `cancel` rồi 409 câu 7.2); `UserAccount account = (UserAccount) Hibernate.unproxy(registration.getUserAccount())`; rẽ nhánh `activateCompany` hoặc `activateSupplier`. `activateSupplier` tạo supplier, kitchen B01, 8 nhóm món, lần gửi xác minh, gắn tài khoản, rồi `email.enqueue` cho từng quản trị nền tảng `ACTIVE` (dedupe key `SUPPLIER_VERIFICATION_REQUEST:<submissionId>:<adminId>`); trả câu bước 8.
  - `cancel` gọi `files.deleteAfterCommit(form.fileKeys())`.
  - Tiêu đề email kích hoạt theo loại: "Kích hoạt tài khoản doanh nghiệp" hoặc "Kích hoạt tài khoản nhà cung cấp".
- Vì sao: liên kết LAZY tới lớp cha `UserAccount` trả proxy của lớp cha, ép kiểu thẳng sang lớp con sẽ lỗi. `activate` giữ `noRollbackFor = BusinessException.class` để việc hủy ở 7.2 được ghi và file bị xóa. Token kích hoạt đã khóa dòng (`@Lock(PESSIMISTIC_WRITE)` từ UC-01), nên bấm link hai lần cùng lúc thì lần sau nhận 410.
- Kiểm tra: `RegistrationTests` (UC-01) vẫn đạt.

### Bước 6. Controller, xử lý lỗi, cấu hình

- Mục đích: mở endpoint multipart và trả đúng câu cho các lỗi do Spring sinh ra.
- File: `controller/account/RegistrationController.java`, `exception/GlobalExceptionHandler.java`, `resources/application.yaml`.
- Làm:
  - `@PostMapping(path = "/supplier", consumes = MULTIPART_FORM_DATA_VALUE)` với `@Valid @ModelAttribute SupplierRegistrationRequest`.
  - Ghi đè `handleMaxUploadSizeExceededException`: 400 câu 4.3, không có `errors`.
  - Trong `handleMethodArgumentNotValid`, lỗi chuyển kiểu (`FieldError.isBindingFailure()`) dùng câu tiếng Việt: `wardId` "Vui lòng chọn Phường/Xã.", hai trường ngày "Ngày không đúng định dạng.", trường khác "Giá trị không hợp lệ.".
  - `spring.servlet.multipart.max-file-size: 5MB`, `max-request-size: 11MB` (hai file).
- Vì sao: `@ModelAttribute` với record bind theo constructor, kể cả file; lỗi ném ra là `MethodArgumentNotValidException` nên dùng lại bộ xử lý câu 4.1 sẵn có. Lỗi chuyển kiểu mặc định của Spring là câu tiếng Anh có tên lớp Java.
- Kiểm tra: `./mvnw -q test` (53 test đạt); `conversionErrorsUseVietnameseMessages`, test schema OpenAPI.

### Bước 7. Sinh kiểu API cho frontend

- Mục đích: frontend dùng kiểu của endpoint mới.
- File: `development/frontend/src/lib/api/schema.d.ts`.
- Làm: chạy backend (`./mvnw spring-boot:run`), trong frontend chạy `npm run gen:api`, tắt backend. Kiểu sinh ra coi file là `string` (format binary).
- Kiểm tra: `npx tsc -b`.

### Bước 8. Phần chung của hai biểu mẫu đăng ký

- Mục đích: UC-01 và UC-02 dùng chung ô nhập, kiểm dữ liệu, xử lý lỗi và khung trang, không chép hai bản.
- File: `src/features/account/registration-schema.ts`, `src/features/account/components/registration-fields.tsx`, `src/app/routes/public/registration-card.tsx`; sửa `company-registration-form.tsx`, `register-company-page.tsx`.
- Làm:
  - `registration-schema.ts`: `baseShape` (schema zod của các ô chung), `BASE_EMPTY`, `SubmitProblem`, `applySubmitError(e, form)` (gắn `errors` vào ô; có `errors` thì không trả câu chung để câu 4.1 chỉ hiện một lần; "Email đã được sử dụng." hiện dưới ô Email).
  - `registration-fields.tsx`: `TextInput`, `ProvinceWardFields`, `ContactFields`, generic theo `T extends FieldValues`.
  - `registration-card.tsx`: `RegistrationCard({ title, form })` giữ trạng thái đã gửi, nút "Gửi lại email kích hoạt", khung lỗi có nút "Gửi lại link".
  - Biểu mẫu doanh nghiệp: `z.object({ ...baseShape, workforceSize })`.
- Vì sao: tách component và hằng ra hai file vì quy tắc `react-refresh/only-export-components` của ESLint.
- Kiểm tra: `npx vitest run`, test UC-01 vẫn đạt.

### Bước 9. Gọi API multipart

- Mục đích: gửi biểu mẫu kèm file qua client sinh từ OpenAPI.
- File: `src/features/account/api/registration.ts`.
- Làm: kiểu `SupplierRegistration` thay hai trường file bằng `File`; `useRegisterSupplier` gọi `api.POST("/api/public/registrations/supplier", { body, bodySerializer })`, trong đó `bodySerializer` dựng `FormData` từ `Object.entries(body)`, bỏ giá trị `undefined` và chuỗi rỗng, giữ nguyên `File`.
- Vì sao: openapi-fetch không tự dựng multipart; khi thân là `FormData` thì trình duyệt tự đặt `Content-Type` kèm boundary. Cần ép kiểu `body` vì kiểu sinh coi file là `string`.
- Kiểm tra: `npx tsc -b`.

### Bước 10. Biểu mẫu nhà cung cấp, trang và route

- Mục đích: trang `/register/supplier` theo thiết kế.
- File: `src/features/account/components/supplier-registration-form.tsx`, `src/app/routes/public/register-supplier-page.tsx`, `src/app/router.tsx`.
- Làm:
  - Schema: `file = z.instanceof(File).nullable().refine(f => !f || validFile(f), FILE_ERROR)` (đuôi pdf, jpg, jpeg, png và `size <= 5 MB`); giấy chứng nhận đăng ký kinh doanh thêm `refine(f => f !== null, ...)`; nhóm giấy an toàn thực phẩm kiểm bằng `superRefine` trên object (ba nhánh như backend, so ngày dạng chuỗi `yyyy-MM-dd`).
  - `FileInput`: input file gốc ẩn bằng `sr-only` (giữ `id`, nhãn, `aria-invalid`), nút "Chọn file" mở hộp chọn; chưa chọn hiện "Chưa chọn file"; đã chọn hiện tên, dung lượng (dưới 0,1 MB theo KB, còn lại MB một chữ số thập phân) và nút "Bỏ". Chọn file thì gọi `form.trigger` để báo câu 4.3 ngay.
  - Ô ngày `Input type="date"`. Nút gửi hiện "Đang gửi…" khi đang gửi.
  - Trang bọc `useRegisterSupplier` và biểu mẫu trong `RegistrationCard`; route `/register/supplier` thay trang giữ chỗ.
- Vì sao: ô file gốc của trình duyệt hiện chữ tiếng Anh ("Choose File"), trái quy tắc chữ giao diện bằng tiếng Việt. Phải đặt lại `value` của input khi bấm "Bỏ", nếu không chọn lại đúng file đó thì trình duyệt không phát sự kiện `change`. Ở zod 4, `superRefine` của object vẫn chạy khi các ô khác đã lỗi, nên mọi câu lỗi hiện cùng lúc.
- Kiểm tra: `npx tsc -b`, `npm run lint`, `npm run build`.

### Bước 11. Vitest

- File: `src/features/account/components/supplier-registration-form.test.tsx`.
- Làm: `userEvent.setup({ applyAccept: false })` để chọn được file sai loại; file lớn giả bằng `Object.defineProperty(file, "size", { value: 5 * 1024 * 1024 + 1 })`; `vi.mock("./registration-fields")` thay ô Tỉnh/Phường bằng nút điền sẵn vì Select của Radix khó thao tác trong jsdom. Các trường hợp: thiếu giấy chứng nhận, file sai loại hoặc quá lớn, ba nhánh nhóm giấy an toàn thực phẩm, lỗi theo trường từ backend, câu 4.6 có `registrationId`, câu 4.5 dưới ô Email, nút "Bỏ".
- Kiểm tra: `npx vitest run`.

### Bước 12. Playwright

- File: `e2e/register-supplier.spec.ts`, `e2e/address.ts` (dùng chung với UC-01), `e2e/responsive.spec.ts` (thêm `/register/supplier`).
- Làm: file PDF tạo bằng `Buffer.from("%PDF-1.4 ...")` và `setInputFiles` vào `#businessLicense`; link kích hoạt đọc bằng `latestActivationToken` (`e2e/db.ts`); mã số thuế, email sinh mới mỗi lần.
- Vì sao: trong Chromium, ô file có vai trò nút mang tên nhãn của nó, nên nút gửi phải lấy bằng `getByRole("button", { name: "Đăng ký", exact: true })`. Danh sách Phường/Xã dài; ở cỡ điện thoại mục cần chọn có thể nằm dưới nút cuộn của Select và cú bấm chuột bị chặn, nên `pickLocation` trong `e2e/address.ts` chọn bằng bàn phím (`option.focus()` rồi `press("Enter")`).
- Kiểm tra: `E2E_DATABASE_URL=postgresql://<user>@localhost:<port>/mealplatform npm run e2e`.

## 6. Kiểm thử

| Trường hợp | Mong đợi | Test |
|---|---|---|
| Đăng ký đủ, kích hoạt | `supplier` `PENDING_VERIFICATION`, `kitchen` B01 có Phường/Xã, 8 nhóm món, lần gửi `SUBMITTED` có khóa file, email báo quản trị trong outbox, câu bước 8, đăng nhập được, `/me` trả `SUPPLIER_ADMIN`; gọi `/api/admin/**` nhận 403 | `SupplierRegistrationTests`; E2E luồng chính |
| Thiếu giấy chứng nhận (không gửi hoặc gửi phần rỗng) | Câu 4.1, `errors.businessLicense` | Backend, Vitest, E2E |
| File `.exe` đổi tên `.pdf`; file lớn hơn 5 MB | Câu 4.3 | Backend, Vitest, E2E |
| Request vượt giới hạn multipart | 400 câu 4.3, không có `errors` | Backend (gọi thẳng bộ xử lý); QA thử trên Tomcat với 6, 12, 30 MB |
| PNG đặt tên `.pdf`; file JPG | Nhận, lưu theo đuôi thật | Backend |
| Nhóm giấy an toàn thực phẩm: có file thiếu ngày; có ngày thiếu file | Câu 4.1 theo ô | Backend, Vitest |
| Ngày hết hạn trước hoặc bằng ngày cấp | Câu 4.4 | Backend, Vitest |
| Mã số thuế đã có doanh nghiệp, hoặc bản chờ của doanh nghiệp | Đăng ký được | Backend, E2E |
| Mã số thuế đã có nhà cung cấp | Câu 4.2, không lưu file | Backend |
| Bản chờ nhà cung cấp cùng mã | Câu 4.6 có `registrationId`, gửi lại link được, không lưu file | Backend, Vitest, E2E |
| Email đã dùng | Câu 4.5 dưới ô Email, không lưu file | Backend, Vitest |
| Hai bản đăng ký cùng mã kích hoạt lần lượt | Bản sau nhận câu 7.2, file bị xóa | Backend |
| Quá 7 ngày chưa kích hoạt | Bản đăng ký bị hủy, file bị xóa | Backend |
| Tên gốc có `\`, `"`, ký tự điều khiển | Lưu tên đã làm sạch | Backend |
| `wardId=abc`, ngày sai định dạng | Câu tiếng Việt, không có tên lớp Java | Backend |
| Mật khẩu quá 72 byte UTF-8 | 400 câu mật khẩu (trước đây 500) | Backend (cả UC-01) |
| Nhà cung cấp chưa kích hoạt đăng nhập | 403 câu 4.2 của UC-03 | Backend |
| `/register/supplier` ở 375 x 812 và 1280 x 800 | Không tràn ngang | `responsive.spec.ts` |

Lệnh: backend `./mvnw -q test` (53 test); frontend `npx tsc -b`, `npm run lint`, `npx vitest run`, `npm run build`, `npm run e2e`.

## Ghi chú khi dựng bản tham khảo (20/11/2026)

- Dựng bằng `/orchestrate UC-02`: backend-developer và frontend-developer làm song song theo hợp đồng API chốt trước; qa-reviewer, security-reviewer kiểm độc lập. Lần kiểm đầu QA từ chối vì thiếu kịch bản E2E và lỗi chuyển kiểu trả câu tiếng Anh; sửa trong vòng 1. Ảnh chụp phát hiện ô file hiện chữ tiếng Anh; sửa trong vòng 2.
- Quyết định đã chốt (thiết kế giao diện mục 7): có file giấy an toàn thực phẩm thì bắt buộc hai ngày; có ngày mà thiếu file thì báo ở ô file; câu bước 8 hiện ở trang đăng nhập.
- Câu mới chưa có trong đặc tả: "Vui lòng đính kèm giấy chứng nhận đăng ký kinh doanh.", "Vui lòng đính kèm giấy chứng nhận an toàn thực phẩm.", "Vui lòng nhập ngày cấp.", "Vui lòng nhập ngày hết hạn.", "Ngày không đúng định dạng.", "Giá trị không hợp lệ.".
- `shortcut` còn lại: BR-02.11 chỉ gửi email, thông báo trong hệ thống làm sau; câu 4.3 cứng trong bộ xử lý vượt giới hạn multipart cho mọi đường dẫn (UC-11, UC-19, UC-25 có câu riêng thì tách theo đường dẫn).
- Rủi ro chờ nhóm quyết (security-reviewer): chưa giới hạn tần suất các API đăng ký công khai (mỗi lần gửi có thể ghi 10 MB xuống đĩa trong 7 ngày); chưa có thời gian chờ giữa hai lần gửi lại link. UC-06 khi trả file phải dùng `ContentDisposition.attachment().filename(name, UTF_8)` và `Content-Type` theo loại đã nhận diện.

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-01-dang-ky-doanh-nghiep.md`, `0-8-luu-file.md`; thiết kế giao diện `design/ui/UC-02-dang-ky-nha-cung-cap.md`
- BR-02.1 đến BR-02.11, BR-25.6; Q-07, Q-26, Q-44, Q-60, Q-63, Q-65
