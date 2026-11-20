# DS-03: Danh sách endpoint

> Backend là REST API (ADR-004, chốt 19/11/2026). Danh sách endpoint đầy đủ lấy từ đặc tả OpenAPI do springdoc sinh ra khi chạy backend (`/v3/api-docs`, giao diện xem tại `/swagger-ui.html`); frontend sinh kiểu TypeScript từ cùng đặc tả này. Bảng dưới chỉ ghi endpoint khi cần truy vết tới UC trước lúc có code.

## Quy ước

- Đường dẫn: `/api/<module>/<tài nguyên>`, với module là một trong `account`, `supplier`, `contract`, `menu`, `order`, `payment`, `report`. Ví dụ `/api/contract/contracts/{id}`.
- Xác thực bằng JWT (ADR-004): access token gửi trong header `Authorization: Bearer`; refresh token nằm trong cookie HttpOnly, chỉ gửi tới nhóm đường dẫn `/api/account/auth` (làm mới token, đăng xuất).
- Mã lỗi:

| Mã | Khi nào |
|---|---|
| 400 | Dữ liệu vào không hợp lệ; nội dung trả về có câu thông báo theo đặc tả |
| 401 | Chưa đăng nhập, access token hết hạn, hoặc tài khoản, doanh nghiệp đã bị khóa (NFR-01, BR-42.4) |
| 403 | Không đúng vai trò, hoặc truy cập dữ liệu của tenant khác (NFR-10) |
| 404 | Không có đối tượng |
| 409 | Xung đột phiên bản hoặc trạng thái đã đổi (NFR-14), vi phạm ràng buộc duy nhất (NFR-07) |
| 410 | Link trong email không còn hiệu lực: hết hạn, đã dùng, hoặc đã có link mới (UC-01 ngoại lệ 7.1; chốt 19/11/2026) |
| 429 | Đăng nhập khi tài khoản đang bị khóa 15 phút vì sai mật khẩu 5 lần liên tiếp (UC-03 ngoại lệ 4.4, BR-03.5; chốt 19/11/2026) |

## Endpoint

| Method | Path | UC | Vai trò | Mô tả |
|---|---|---|---|---|
| POST | `/api/account/auth/login` | UC-03 | Khách | Đăng nhập; trả access token, đặt cookie refresh token. Lỗi: 401 (4.1), 403 (4.2, 4.3, 4.5), 429 (4.4) |
| POST | `/api/account/auth/refresh` | UC-03 | Có cookie | Xoay vòng refresh token, trả access token mới; 401 khi đã thu hồi, hết hạn, quá 30 phút không dùng (5b) |
| POST | `/api/account/auth/logout` | UC-03 | Có cookie | Thu hồi refresh token, xóa cookie, 204 (5a) |
| POST | `/api/public/registrations/company` | UC-01 | Khách | Đăng ký doanh nghiệp; 201 trả câu bước 5 và `registrationId`. Lỗi: 400 (4.1, có `errors` theo trường), 409 (4.2, 4.3, 4.4 có `registrationId`) |
| POST | `/api/public/registrations/supplier` | UC-02 | Khách | Đăng ký nhà cung cấp, `multipart/form-data` trường phẳng kèm file `businessLicense` (bắt buộc), `foodSafetyCert` và hai ngày (tùy chọn); 201 như UC-01. Lỗi: 400 (4.1 có `errors`; 4.3 file sai loại hoặc quá 5 MB; 4.4 ngày hết hạn), 409 (4.2, 4.5, 4.6 có `registrationId`) |
| POST | `/api/public/registrations/activate` | UC-01, UC-02 | Khách | Kích hoạt bằng token trong link; 200 câu bước 7 (doanh nghiệp) hoặc câu bước 8 của UC-02 (nhà cung cấp). Lỗi: 410 (7.1, có `registrationId` khi bản đăng ký còn chờ), 409 (7.2) |
| POST | `/api/public/registrations/{id}/resend` | UC-01, UC-02 | Khách | Gửi lại link tới email đã khai, link cũ hết hiệu lực (6a); 204 |
| GET | `/api/public/provinces`, `/api/public/wards?provinceId=` | UC-01 | Khách | Danh mục Tỉnh/Thành phố `{ id, name }` sắp theo tên và Phường/Xã `{ id, name, provinceId, provinceName }` (BR-01.2; đổi sang id ngày 20/11/2026, `design/database/thiet-ke-lai-dia-chi.md`) |
| GET | `/api/admin/supplier-verifications` | UC-06 | Quản trị nền tảng | Nhà cung cấp `PENDING_VERIFICATION` có lần gửi mới nhất `SUBMITTED` hoặc `RESUBMITTED`, cũ nhất trước (BR-06.5); rỗng trả `[]` (câu 2.1 ở frontend) |
| GET | `/api/admin/supplier-verifications/{supplierId}` | UC-06 | Quản trị nền tảng | Thông tin pháp lý, bếp, người liên hệ, giấy an toàn thực phẩm, lịch sử lần gửi (người xử lý, lý do); 404 |
| GET | `/api/admin/supplier-verifications/{supplierId}/submissions/{submissionId}/business-license`, `/api/admin/supplier-verifications/{supplierId}/food-safety-cert` | UC-06 | Quản trị nền tảng | Tải file (`Content-Disposition: attachment`, `Content-Type` theo loại đã nhận diện); 404 khi không thuộc nhà cung cấp |
| POST | `/api/admin/supplier-verifications/{supplierId}/submissions/{submissionId}/verify` | UC-06 | Quản trị nền tảng | Xác minh (bước 6); 409 "Trạng thái đã thay đổi, vui lòng tải lại." khi lần gửi không còn chờ xét (NFR-14) |
| POST | `/api/admin/supplier-verifications/{supplierId}/submissions/{submissionId}/reject` | UC-06 | Quản trị nền tảng | Từ chối kèm `reason` (5a); 400 câu 5a.2.1 hoặc lý do quá 1000 ký tự; 409 như trên |
| GET | `/api/supplier/profile` | UC-11 | Admin nhà cung cấp | Hồ sơ tự khai, bếp B01 (có `provinceId`), giấy an toàn thực phẩm (`valid` tính theo ngày hôm nay), ảnh, `missingFields` (BR-11.11), lần gửi xác minh gần nhất (lý do khi `NEEDS_INFO`); `priceRange`, `samplePackages` trống tới UC-16, UC-28 |
| PUT | `/api/supplier/profile` | UC-11 | Admin nhà cung cấp | Lưu hồ sơ; 400 câu 6.1 hoặc 6.2 hoặc câu chung, `errors` theo trường (khối bếp dùng khóa `kitchen.address`, `kitchen.wardId`); không nhận tên pháp lý, mã số thuế (BR-11.7) |
| POST, GET | `/api/supplier/profile/avatar` | UC-11 | Admin nhà cung cấp | Tải lên ảnh đại diện (JPG, PNG, 5 MB) và đọc ảnh (`inline`) |
| POST, GET, DELETE | `/api/supplier/profile/menu-photos`, `/api/supplier/profile/menu-photos/{photoId}` | UC-11 | Admin nhà cung cấp | Ảnh thực đơn mẫu, tối đa 10; ảnh của nhà cung cấp khác 404 |
| POST, GET | `/api/supplier/profile/food-safety-cert` | UC-11 | Admin nhà cung cấp | Giấy chứng nhận an toàn thực phẩm kèm ngày cấp, ngày hết hạn (3a; 3a.2.1, 3a.2.2) và tải file |
| POST | `/api/supplier/verification/resubmit` | UC-11 | Admin nhà cung cấp | Gửi xác minh lại khi lần gửi gần nhất `NEEDS_INFO` (1a): tên pháp lý, mã số thuế, file tùy chọn; tạo lần gửi `RESUBMITTED`; 400 câu 1a.2.1, 409 câu NFR-14 |
| GET, POST | `/api/menu/dish-categories` | UC-25 | Admin nhà cung cấp | Danh mục nhóm món sắp theo mã; thêm nhóm `{ code, name }` (mã trim, đổi chữ hoa, `A-Z0-9_` tối đa 20); 400 `errors` theo trường, 409 câu 3e.2.1 kèm `errors.code` |
| PUT | `/api/menu/dish-categories/{id}` | UC-25 | Admin nhà cung cấp | Sửa tên nhóm món (mã không đổi); 400; 404 "Không tìm thấy nhóm món." khi không thuộc nhà cung cấp |
| POST | `/api/menu/dish-categories/{id}/deactivate`, `/api/menu/dish-categories/{id}/activate` | UC-25 | Admin nhà cung cấp | Ngừng dùng, dùng lại nhóm món (BR-25.6: chỉ chặn dùng mới); 404 |
| GET, POST | `/api/menu/dishes?categoryId=&status=` | UC-25 | Admin nhà cung cấp | Danh sách món sắp theo mã, lọc theo nhóm và trạng thái; thêm món `DishRequest`: 400 `errors` theo trường, 400 câu 4a.1 khi không có nhóm và `confirmNoCategory` khác `true`, 400 "Nhóm món <tên> đã ngừng dùng.", 404 nhóm không thuộc nhà cung cấp, 409 câu 4.1 kèm `errors.code` |
| PUT | `/api/menu/dishes/{id}` | UC-25 | Admin nhà cung cấp | Sửa món (bỏ qua mã) như trên; 409 câu 3a.2.1 kèm `usage` khi bỏ nhóm mà món đang ở ô thực đơn tuần từ hôm nay hoặc là món mặc định thuộc nhóm đó (BR-25.7); 404 |
| POST | `/api/menu/dishes/{id}/deactivate`, `/api/menu/dishes/{id}/activate` | UC-25 | Admin nhà cung cấp | Ngừng sử dụng trả `{ dish, usage }` (chỗ dùng mọi nhóm, ô từ hôm nay; BR-25.5); dùng lại trả món; 404 |
| DELETE | `/api/menu/dishes/{id}` | UC-25 | Admin nhà cung cấp | Xóa món kèm nhóm và ảnh, 204; 409 câu 3d.2.1 khi món từng có trong thực đơn tuần hoặc đã được chọn khi đặt món, 409 câu món mặc định khi món là món mặc định của thực đơn phục vụ; 404 |
| POST, GET | `/api/menu/dishes/{id}/image` | UC-25 | Admin nhà cung cấp | Tải lên ảnh món (JPG, PNG, 5 MB, thay ảnh cũ) và đọc ảnh (`inline`); 400 "Chỉ chấp nhận ảnh JPG, PNG, tối đa 5 MB."; 404 |
| GET, POST | `/api/menu/packages?status=` | UC-28 | Admin nhà cung cấp | Danh sách gói suất mẫu sắp theo mã, bỏ gói đã xóa (`PackageSummary`: cơ cấu tóm tắt, `samplePrice`, `usedInPriceList`); thêm gói `PackageRequest` (cây phần, nhóm món, cơ cấu món): 400 `errors` theo đường dẫn với câu 12.1, 12.2, BR-28.3, 12.3, "Gói cần ít nhất một phần."; 404 nhóm, cơ cấu món không thuộc nhà cung cấp; 409 câu 12.4 kèm `errors.code` (gồm mã của gói đã xóa) |
| GET, PUT, DELETE | `/api/menu/packages/{id}` | UC-28 | Admin nhà cung cấp | Cả cây; sửa gói (xóa phần cũ rồi tạo lại), 409 câu 3a.2.1 khi đổi mã gói đã dùng trong bảng giá; xóa ghi `deleted_at` và xóa cây, 409 câu 3b.2.1 khi gói đã có trong bảng giá; 404 |
| POST | `/api/menu/packages/{id}/deactivate`, `/api/menu/packages/{id}/activate` | UC-28 | Admin nhà cung cấp | Ngừng dùng, dùng lại gói (BR-28.11); 404 |
| GET, POST | `/api/menu/structure-items?categoryId=&status=` | UC-28 | Admin nhà cung cấp | Danh mục cơ cấu món (BR-28.9); thêm `{ dishCategoryId, displayName }`: 400, 400 nhóm ngừng dùng, 404 nhóm, 409 "Tên cơ cấu món đã tồn tại trong nhóm." |
| PUT, DELETE | `/api/menu/structure-items/{id}` | UC-28 | Admin nhà cung cấp | Đổi tên (chỉ mục đang dùng); xóa 204, 409 khi có `portion_item`, `default_dish` hoặc `menu_cell` trỏ tới; 404 |
| POST | `/api/menu/structure-items/{id}/deactivate`, `/api/menu/structure-items/{id}/activate` | UC-28 | Admin nhà cung cấp | Ngừng dùng, dùng lại cơ cấu món; 404 |
| GET | `/api/admin/dashboard` | UC-06, UC-42 | Quản trị nền tảng | Số liệu trang tổng quan quản trị, hàng chờ tối đa 5, 5 lần khóa, mở khóa gần nhất |
| GET | `/api/account/me` | UC-03 | Đã đăng nhập | Id, email, họ tên, vai trò, tên tổ chức; frontend chọn trang chủ theo vai trò |
