# UC-11 Quản lý hồ sơ công khai nhà cung cấp

> Giai đoạn 2, module `supplier`, mức Must. Cần có trước: UC-02, UC-06, 0.8. Đặc tả: UC-11.

## 1. Mục tiêu

Nhà cung cấp khai báo hồ sơ hiển thị trên trang tìm kiếm (thẻ kết quả và hồ sơ chi tiết), xem trước đúng như doanh nghiệp sẽ thấy, lưu; khi lần gửi xác minh bị từ chối thì sửa thông tin pháp lý, tải lại giấy tờ và gửi xác minh lại.

## 2. Tổng quan

Hồ sơ có ba nguồn dữ liệu:

| Nguồn | Nội dung | Ai nhập |
|---|---|---|
| Nhà cung cấp tự khai (BR-11.9) | Tên hiển thị, ảnh đại diện, khu vực giao (Phường/Xã), năng lực tối thiểu và tối đa, loại hình (có mặn, có chay), ca phục vụ được (loại bữa), liên hệ công việc, thông tin bếp B01, sản lượng, thời gian chuẩn bị đơn, ảnh thực đơn mẫu, giấy an toàn thực phẩm | Nhà cung cấp |
| Hệ thống tự lấy (BR-11.3, BR-11.6) | Nhãn "Đã xác minh" và ngày xác minh; khoảng giá tham khảo và gói mẫu kèm giá mẫu (từ bảng giá mẫu UC-16 và cơ cấu suất UC-28); nhãn "Có chứng nhận ATTP" | Hệ thống |
| Pháp lý (BR-11.7, BR-11.10) | Tên pháp lý, mã số thuế, giấy chứng nhận đăng ký kinh doanh | Chỉ sửa được khi lần gửi gần nhất ở `NEEDS_INFO` |

Hồ sơ chỉ hiện trên trang tìm kiếm khi nhà cung cấp `VERIFIED` **và** đủ bốn thông tin bắt buộc: tên hiển thị, khu vực giao, năng lực, ít nhất một ca phục vụ (BR-11.6, BR-11.9).

## 3. Các vấn đề cần giải quyết

1. **Mô hình thiếu nhiều trường của BR-11.9.** `Supplier` trong mô hình có `displayName`, `minCapacity`, `maxCapacity`, `servesVegetarian`, `foodSafetyCertExpiry`, `status` và quan hệ khu vực giao với `Ward` (entity trước UC-11 chưa ánh xạ năng lực và loại hình). Chưa có: ca phục vụ được (quan hệ nhiều–nhiều với `MealType`), ảnh đại diện, liên hệ công việc, sản lượng, thời gian chuẩn bị, ảnh thực đơn mẫu, ngày cấp và file giấy an toàn thực phẩm, loại hình "có mặn".
2. **Biết hồ sơ đã đủ để hiển thị chưa** và liệt kê mục còn thiếu (BR-11.11).
3. **Nhãn ATTP tính lúc hiển thị** theo ngày hôm nay (BR-11.5): hiện khi ngày hết hạn từ hôm nay trở đi.
4. **Xem trước** phải giống hệt trang của UC-12.
5. **Gửi xác minh lại** chỉ khi lần gửi gần nhất ở `NEEDS_INFO`, kiểm như lúc đăng ký (mã số thuế duy nhất trong nhà cung cấp, file).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Bổ sung mô hình (`domain_model.py`): sáu thuộc tính của `Supplier`, quan hệ "serves" với `MealType`, lớp `SupplierMenuPhoto`; migration V8 |
| 2 | `Supplier.missingProfileFields()` trả danh sách mục thiếu theo thứ tự; dùng cho màn hình (BR-11.11) và cho UC-12. Chưa lưu cờ `listable` |
| 3 | Không lưu nhãn; tính `valid = !expiresOn.isBefore(LocalDate.now(clock))` khi tạo DTO |
| 4 | Component `SupplierProfileView` nhận một model thuần; "Xem trước" dựng model từ giá trị đang nhập, UC-12 dựng từ dữ liệu công khai |
| 5 | Dùng lại `FileStorage`, chuẩn hóa mã số thuế của UC-02; khóa dòng `supplier` khi ghi |

## 5. Các bước thực hiện

> Viết lại ngày 20/11/2026 theo mã đã dựng trong `development/` (`/orchestrate UC-11`). Đường dẫn backend tính từ `development/backend/src/main/java/www/n14/`, frontend từ `development/frontend/`. Hợp đồng API ở `design/api.md` (các dòng UC-11).

### Bước 1. Mô hình và migration V8

- Mục đích: thêm phần hồ sơ tự khai của BR-11.9.
- File: `design/tools/domain_model.py` (chạy `python3 design/database/tools/gen_erd.py`, `python3 design/tools/check_diagrams.py`); `development/backend/src/main/resources/db/migration/V8__supplier_profile.sql`.
- Làm:
  - `supplier`: `avatar_file_key`, `avatar_file_name`, `business_contact VARCHAR(255)`, `daily_output INTEGER`, `preparation_lead_time_hours INTEGER`, `serves_savory BOOLEAN NOT NULL DEFAULT FALSE`; `serves_vegetarian`: `UPDATE ... SET FALSE WHERE NULL` rồi `SET DEFAULT FALSE`, `SET NOT NULL`.
  - `supplier_meal_type (supplier_id, meal_type_id)` khóa chính ghép, hai khóa ngoại; `supplier_menu_photo (id, supplier_id, file_key, file_name, sort_order, created_at)`; mỗi bảng một chỉ mục.
- Vì sao: phải cập nhật dòng cũ trước khi đặt `NOT NULL`. `supplier_ward` (khu vực giao) đã có từ V1.
- Kiểm tra: `./mvnw -q test -Dtest=BackendApplicationTests`.

### Bước 2. Entity

- File: `entity/supplier/{Supplier, Kitchen, VerificationSubmission, SupplierMenuPhoto}.java`.
- Làm:
  - `Supplier`: `@ManyToMany @JoinTable(name = "supplier_ward", ...) Set<Ward> deliveryWards`, tương tự `mealTypes` qua `supplier_meal_type`; các cột mới; `missingProfileFields()` trả "Tên hiển thị", "Khu vực giao", "Năng lực", "Ca phục vụ"; `updateProfile(...)` (`clear()` rồi `addAll()`), `changeAvatar`, `changeFoodSafetyCert` (trả khóa file cũ), `changeLegalInfo`.
  - `Kitchen.update(name, address, ward)`; `VerificationSubmission.resubmitted(supplier, file, now)`.
- Vì sao: tính mục còn thiếu trong entity để UC-12 dùng lại; trả khóa cũ để service xóa file sau commit; `Set` tránh trùng dòng khi thay danh sách.
- Kiểm tra: `./mvnw -q compile`.

### Bước 3. Repository

- File: `repository/supplier/{SupplierRepository, SupplierMenuPhotoRepository}.java`.
- Làm: `@Lock(PESSIMISTIC_WRITE) findForUpdate(id)`; `existsByTaxCodeAndIdNot`; `findBySupplierIdOrderBySortOrderAscIdAsc`, `countBySupplierId`, `findByIdAndSupplierId`.
- Vì sao: khóa dòng làm hai yêu cầu ghi chạy lần lượt, nên giới hạn 10 ảnh và "chỉ một lần gửi lại" kiểm trên dữ liệu mới nhất; tìm ảnh theo cả `supplierId` để chặn đọc chéo.
- Kiểm tra: compile.

### Bước 4. DTO

- File: `dto/supplier/{SupplierProfileRequest, SupplierProfileResponse, FoodSafetyCertRequest}.java`, `dto/account/ResubmitVerificationRequest.java`.
- Làm:
  - Bốn trường bắt buộc dùng `@NotBlank`, `@NotEmpty`, `@NotNull` với câu riêng; `@Positive(message = "Năng lực phải lớn hơn 0.")`; `@Size(max = 255)` cho chữ; `@Size(max = 3500)` cho `deliveryWardIds`, `@Size(max = 20)` cho `mealTypeIds`; `@Valid KitchenInput kitchen` (khối rỗng khi thiếu); `requiredFieldMissing()` để chọn câu 6.1.
  - Gửi lại: chuẩn hóa mã số thuế như UC-02, regex `(\d{10}(\d{3})?)?` để chuỗi rỗng chỉ vướng `@NotBlank`.
- Vì sao: không giới hạn danh sách id thì vài chục nghìn id làm `findAllById` vượt giới hạn tham số của PostgreSQL (lỗi 500). Chuỗi rỗng vướng cả `@NotBlank` lẫn `@Pattern` thì thứ tự báo lỗi không cố định.
- Kiểm tra: test `oversizedIdListsAreRejected`.

### Bước 5. File: ảnh inline

- File: `file/FileStorage.java`.
- Làm: tách `serve(StoredFile, ContentDisposition.Builder)`; `download` dùng `attachment()`, `inline` dùng `inline()`.
- Vì sao: ảnh đã kiểm chữ ký JPG, PNG nên hiển thị tại chỗ an toàn (kèm `nosniff`).
- Kiểm tra: test ảnh đại diện.

### Bước 6. Service hồ sơ

- File: `service/supplier/SupplierProfileService.java`.
- Làm: `profile(supplierId)` ghép bếp, giấy (tính `valid`), lần gửi gần nhất (lý do chỉ khi `NEEDS_INFO`), `priceRange = null`, `samplePackages = []`; `update` kiểm id danh mục bằng `findAllById` và so số lượng, kiểm 6.2, rồi khóa dòng và lưu; ảnh và giấy: `requireFile(file, EnumSet types, câu)`, `files.save`, `deleteAfterCommit(khóa cũ)`; thêm ảnh: đã có 10 thì 400.
- Vì sao: `Set.of(...).contains(null)` ném lỗi khi không nhận diện được loại file, nên dùng `EnumSet`. File cũ xóa sau commit để rollback không mất file còn được tham chiếu.
- Kiểm tra: `SupplierProfileTests`.

### Bước 7. Gửi xác minh lại

- File: `service/account/SupplierVerificationService.java` (`resubmit`), `service/account/RegistrationService.java` (dùng lại hằng tiêu đề, mẫu email), `resources/templates/mail/supplier-verification-request.html` (biến `resubmitted`).
- Làm: `findForUpdate`; lần gửi mới nhất phải `NEEDS_INFO` và nhà cung cấp `PENDING_VERIFICATION`, không thì 409 câu NFR-14; gom lỗi `taxCode` ("Mã số thuế đã được đăng ký."), `businessLicense`; `changeLegalInfo` rồi `suppliers.flush()` trong `try`, bắt vi phạm `ux_supplier_tax_code` thành 400 kèm `errors.taxCode`; sau đó mới lưu file mới hoặc dùng lại khóa file của lần gửi trước; tạo lần gửi `RESUBMITTED`; email cho từng quản trị nền tảng.
- Vì sao: flush trước khi lưu file nên khi trùng mã số thuế chưa có file nào được ghi. Không xóa file cũ vì lần gửi cũ trong lịch sử UC-06 còn tham chiếu.
- Kiểm tra: test gửi lại và `SupplierResubmitTaxCodeRaceTests` (bỏ flush thì test nhận 409 thay vì 400).

### Bước 8. Controller, phân quyền, xử lý lỗi

- File: `controller/supplier/SupplierProfileController.java`, `config/SecurityConfig.java`, `exception/GlobalExceptionHandler.java`.
- Làm: `@RequestMapping("/api/supplier")`, `supplierId` lấy từ `CurrentUser.get().supplierId()`; PUT `@Valid @RequestBody`, multipart `@Valid @ModelAttribute`, ảnh `@RequestParam(required = false) MultipartFile file`; `SecurityConfig` thêm `.requestMatchers("/api/supplier/**").hasRole("SUPPLIER_ADMIN")` trước `/api/**`; bộ xử lý lỗi dùng câu 6.1 khi `SupplierProfileRequest.requiredFieldMissing()`, chọn câu file quá cỡ theo đường dẫn.
- Vì sao: `required = false` để thiếu phần file trả câu tiếng Việt thay vì câu mặc định của Spring.
- Kiểm tra: test phân quyền 401, 403 cho mười endpoint.

### Bước 9. Test backend

- File: `test/java/www/n14/supplier/{SupplierProfileTests, SupplierResubmitTaxCodeRaceTests}.java`.
- Làm: tạo nhà cung cấp qua đăng ký và kích hoạt; nhãn ATTP với `MutableClock`; tải ảnh song song khi đã có 9 ảnh bằng `CountDownLatch`; trùng mã số thuế bằng `@MockitoSpyBean` cho `existsByTaxCodeAndIdNot`.
- Vì sao, bẫy đã gặp: ở Spring 7 `MockMultipartHttpServletRequestBuilder` không còn là `MockHttpServletRequestBuilder`, helper phải nhận `AbstractMockHttpServletRequestBuilder<?>`.
- Kiểm tra: `./mvnw -q test` (89 test).

### Bước 10. Sinh kiểu API và tách phần dùng chung

- File: `src/lib/api/schema.d.ts` (`npm run gen:api`); `src/lib/api/{locations.ts, meal-types.ts}`, `src/lib/{open-file.ts, validation.ts}`, `src/components/{text-input.tsx, province-ward-fields.tsx, file-picker.tsx}`, `src/components/ui/checkbox.tsx` (`npx shadcn@latest add checkbox`); sửa `src/features/account/{api/registration.ts, api/supplier-verification.ts, components/registration-fields.tsx, components/supplier-registration-form.tsx, registration-schema.ts}`, `src/features/menu/api/meal-types.ts`.
- Làm: chuyển `useProvinces`, `useWards`, `useMealTypes`, `openFile`, `TextInput`, `ProvinceWardFields` (thêm tham số tên trường), `FilePicker` (không gắn react-hook-form), các trường mã số thuế và tên pháp lý ra chỗ dùng chung; file cũ import lại hoặc re-export.
- Vì sao: ESLint cấm feature import lẫn nhau và cấm `src/components`, `src/lib` import từ feature; re-export giữ nguyên mock của test cũ.
- Kiểm tra: `npx tsc -b`; test của account vẫn đạt.

### Bước 11. Gọi API và ảnh có token

- File: `src/features/supplier/api/profile.ts`.
- Làm: `useSupplierProfile`; một hook bọc mọi thao tác ghi và làm mới hồ sơ khi thành công; multipart bằng `bodySerializer`; `useAuthImage(path, version)` tải ảnh `parseAs: "blob"`, `URL.createObjectURL`, thu hồi khi đổi ảnh hoặc rời trang.
- Vì sao: thẻ `img` không tự gửi token.
- Kiểm tra: `npx tsc -b`.

### Bước 12. Schema biểu mẫu và component hiển thị

- File: `src/features/supplier/profile-schema.ts`, `src/features/supplier/components/{supplier-profile-view.tsx, auth-image.tsx, verification-notice.tsx}`.
- Làm: schema zod với câu trùng backend, `superRefine` đặt câu 6.2 vào `minCapacity`, `REQUIRED_CARD_MESSAGES` để chỉ hiện câu 6.1 khi ô bắt buộc trống; `SupplierProfileView` nhận model gồm tên pháp lý, mã số thuế, ngày xác minh, ngày cấp và hết hạn giấy; thẻ kết quả và ba nhóm hồ sơ chi tiết (Thông tin doanh nghiệp, Năng lực phục vụ, Chất lượng và tuân thủ); khoảng giá "Chưa có giá tham khảo", gói mẫu "Chưa có gói mẫu" kèm ghi chú giá tham khảo.
- Vì sao: refine năng lực bỏ qua chuỗi rỗng, nếu không ô trống nhận hai lỗi và câu sau đè câu "Vui lòng nhập năng lực.".
- Kiểm tra: `npx vitest run`.

### Bước 13. Biểu mẫu, hộp thoại, trang

- File: `src/features/supplier/components/{supplier-profile-form.tsx, delivery-area-field.tsx, food-safety-dialog.tsx, image-upload-button.tsx, legal-info-form.tsx}`, `src/app/routes/supplier/{profile-page.tsx, profile-legal-page.tsx, dashboard-page.tsx}`, `src/app/router.tsx`.
- Làm:
  - Biểu mẫu bốn nhóm, mỗi nhóm là `div` thẻ trắng chứa `FieldSet`; lỗi backend gắn bằng `form.setError(key)` (khóa lồng `kitchen.address` khớp đường dẫn của react-hook-form, `deliveryWardIds` đổi sang `deliveryWards`); "Xem trước", "Lưu" ở đầu trang từ cỡ `md`, cuối trang trên điện thoại; xem trước dựng model từ giá trị đang nhập, tên Phường/Xã của bếp lấy từ danh mục đã tải.
  - Hộp chọn khu vực giao: chọn tỉnh, ô tìm, danh sách ô đánh dấu, thẻ nhỏ có nút bỏ. Hộp giấy an toàn thực phẩm chỉ đóng khi thành công. Ảnh kiểm JPG, PNG, 5 MB ở trình duyệt.
  - Trang pháp lý: biểu mẫu chỉ khi `NEEDS_INFO`; 409 thì tải lại. Trang tổng quan: ô trạng thái xác minh và ô hoàn thiện hồ sơ.
- Vì sao, bẫy đã gặp: trình duyệt vẽ `legend` đè lên viền trên của `fieldset`, nên nền và bo góc đặt ở `div` bọc ngoài; Checkbox của Radix cần `ResizeObserver` (jsdom không có, test phải giả lập); test trang để ở `src/app/routes` vì feature không được import từ `app`.
- Kiểm tra: `npx tsc -b`, `npm run lint`, `npm run build`.

### Bước 14. Vitest và Playwright

- File: `profile-schema.test.ts`, `supplier-profile-form.test.tsx`, `profile-legal-page.test.tsx`; `e2e/{supplier-profile.spec.ts, supplier-helpers.ts, responsive.spec.ts}`.
- Làm: Vitest cho từng câu bắt buộc, 6.2, câu chung khi năng lực bằng 0, khóa lồng của bếp, mục còn thiếu, nhãn ATTP, xem trước có tên pháp lý và ngày xác minh, trang pháp lý chỉ đọc. E2E: hồ sơ mới điền đủ và lưu, xem trước; giấy an toàn thực phẩm; ảnh đại diện và ảnh thực đơn; quản trị từ chối rồi gửi lại; `responsive.spec.ts` cho ba trang. `ensureMealType` tạo loại bữa "Trưa" qua API quản trị khi danh mục trống.
- Vì sao: cơ sở dữ liệu mới chưa có loại bữa nào nên không có ca để chọn.
- Kiểm tra: `npx vitest run` (59 test); `E2E_DATABASE_URL=… npm run e2e` (51 đạt, 1 bỏ qua có chủ đích).

## 6. Kiểm thử

| Trường hợp | Mong đợi | Test |
|---|---|---|
| Hồ sơ mới | Bốn mục còn thiếu, bếp có địa chỉ, lần gửi `SUBMITTED` | Backend, E2E |
| Lưu thiếu từng trường bắt buộc | Câu 6.1, câu riêng từng ô | Backend, Vitest, E2E |
| Năng lực tối thiểu lớn hơn tối đa; năng lực 0 | Câu 6.2; câu chung và "Năng lực phải lớn hơn 0." | Backend, Vitest |
| Id phường/xã, loại bữa không tồn tại; danh sách quá dài | 400 "Giá trị không hợp lệ." | Backend |
| Lưu đủ | Hết mục còn thiếu, danh sách thay toàn bộ, tên pháp lý và mã số thuế gửi kèm bị bỏ qua | Backend, E2E |
| Giấy hết hạn hôm qua; hôm nay | Không có nhãn; có nhãn | Backend, Vitest |
| Giấy: thiếu trường, file sai, ngày sai | Câu 4.1 chung, 3a.2.1, 3a.2.2 | Backend, E2E |
| Ảnh: PNG; PDF; quá 5 MB; thay ảnh | Nhận; câu ảnh; câu ảnh; file cũ bị xóa | Backend, E2E |
| Ảnh thực đơn: thêm, quá 10, tải song song khi có 9, xóa, ảnh của nhà cung cấp khác | 201; 400; một 201 một 400; 204; 404 | Backend, E2E |
| Gửi lại khi `SUBMITTED`, `VERIFIED`; sau khi bị từ chối có và không có file; mã số thuế của nhà cung cấp khác (kể cả cùng lúc) | 409; 200 và lần gửi `RESUBMITTED` vào danh sách chờ UC-06, email quản trị; 400 `errors.taxCode` | Backend, E2E |
| Quyền | Không token 401; Admin doanh nghiệp, quản trị nền tảng 403 | Backend |
| Ba trang ở 375 x 812 và 1280 x 800 | Không tràn ngang | `responsive.spec.ts` |

Lệnh: backend `./mvnw -q test` (89 test); frontend `npx tsc -b`, `npm run lint`, `npx vitest run`, `npm run build`, `npm run e2e`.

## Ghi chú khi dựng bản tham khảo (20/11/2026)

- Dựng bằng `/orchestrate UC-11`. Backend làm trong lúc chờ xác nhận thiết kế; frontend làm sau khi sinh kiểu API. Lần kiểm đầu QA từ chối vì "Xem trước" thiếu tên pháp lý, mã số thuế, ngày xác minh và tiêu đề nhóm đè mép thẻ; Security PASS. Sửa trong vòng 1.
- Quyết định đã chốt (thiết kế giao diện mục 8): chưa đủ bốn trường bắt buộc thì không lưu được, ảnh và giấy lưu ngay khi tải; "Sản lượng" là số suất/ngày, "Thời gian chuẩn bị đơn" tính bằng giờ, "Liên hệ công việc" là một ô chữ; ảnh JPG, PNG tối đa 5 MB, tối đa 10 ảnh thực đơn mẫu; gửi lại không bắt buộc tải lại giấy phép; khoảng giá và gói mẫu hiện "Chưa có" tới UC-16, UC-28.
- Cho UC-12: ảnh đại diện, ảnh thực đơn hiện chỉ đọc được bằng tài khoản nhà cung cấp; khi phục vụ ảnh công khai cần giữ `nosniff` và `Content-Type` ảnh, nên thêm `Content-Security-Policy: sandbox` hoặc mã hóa lại ảnh (security-reviewer). Lọc nhà cung cấp hiển thị bằng `missingProfileFields()` hoặc điều kiện SQL tương đương.
- Rủi ro đã ghi nhận: khóa file giấy phép dùng chung giữa các lần gửi, nên nếu sau này dọn file theo lần gửi phải đếm tham chiếu.
- Dữ liệu: cơ sở dữ liệu mới chưa có loại bữa; quản trị phải tạo loại bữa (`/admin/meal-types/new`) trước khi nhà cung cấp chọn được ca phục vụ.

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-02-dang-ky-nha-cung-cap.md`, `uc-06-xac-minh-nha-cung-cap.md`, `0-8-luu-file.md`; thiết kế giao diện `design/ui/UC-11-ho-so-nha-cung-cap.md`
- BR-11.1 đến BR-11.11; Q-01, Q-26, Q-63, Q-65, Q-76
