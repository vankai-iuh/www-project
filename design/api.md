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
| GET | `/api/public/suppliers?q=&wardId=&minCapacity=&vegetarian=&mealTypeId=&maxPrice=&sort=&page=` | UC-12 | Khách, mọi vai trò | Tìm nhà cung cấp đang hiển thị (BR-12.1), 20 thẻ mỗi trang, sắp theo giá mẫu thấp nhất `price_asc` hoặc `price_desc`, chưa có giá xếp cuối (BR-12.4); tìm tên không phân biệt hoa thường và dấu (BR-12.7). Có token hợp lệ thì đọc người gọi, token sai xem như khách. Admin doanh nghiệp không gửi `wardId` và không có `q` thì lọc theo Phường/Xã công ty, `wardId` rỗng là mọi khu vực; `defaultWard` chỉ có với Admin doanh nghiệp (BR-12.2). 400 tham số sai kiểu |
| GET | `/api/public/suppliers/{id}` | UC-12 | Khách, mọi vai trò | Hồ sơ công khai (không có mã số thuế, tên pháp lý, giấy phép), gói mẫu và giá tham khảo, `relation` (`GUEST`, `NONE`, `PENDING_INVITATION` kèm `pendingInvitationId`, `PARTNER`); 404 câu 6.1 khi không hiển thị và người gọi không phải Admin doanh nghiệp đang hợp tác (BR-12.8) |
| GET | `/api/public/suppliers/{id}/avatar`, `/api/public/suppliers/{id}/menu-photos/{photoId}` | UC-12 | Khách, mọi vai trò | Ảnh `inline`, cùng điều kiện như hồ sơ; ảnh không thuộc nhà cung cấp 404 |
| GET | `/api/company/invitations/prefill?supplierId=` | UC-13 | Admin doanh nghiệp | Kiểm điều kiện gửi, điền sẵn doanh nghiệp và người liên hệ; 404 câu 6.1 của UC-12 khi nhà cung cấp không hiển thị, 409 câu 2.1 kèm `invitationId`, 409 câu 2.2 |
| GET, POST | `/api/company/invitations?status=` | UC-13 | Admin doanh nghiệp | Lời mời đã gửi, mới nhất trước, lọc `PENDING`, `ACCEPTED`, `DECLINED`, `CANCELLED`; gửi lời mời 201 câu bước 4: 400 câu 4.1 kèm `errors`, 400 lời nhắn quá 1000 ký tự, 404, 409 câu 2.1 (cả khi chỉ mục `ux_invitation_pending` chặn), 409 câu 2.2 |
| POST | `/api/company/invitations/{id}/cancel` | UC-13 | Admin doanh nghiệp | Hủy lời mời `SENT`, `VIEWED` (1a), báo nhà cung cấp; 409 "Lời mời không còn ở trạng thái chờ phản hồi."; 404 |
| GET | `/api/supplier/invitations?status=`, `/api/supplier/invitations/new-count` | UC-14 | Admin nhà cung cấp | Lời mời nhận được, mới nhất trước; số lời mời `SENT` cho trang tổng quan |
| GET | `/api/supplier/invitations/{id}` | UC-14 | Admin nhà cung cấp | Chi tiết lời mời; lần mở đầu chuyển `SENT` sang `VIEWED` (BR-14.1); 404 khi không thuộc nhà cung cấp |
| POST | `/api/supplier/invitations/{id}/accept`, `/api/supplier/invitations/{id}/decline` | UC-14 | Admin nhà cung cấp | Chấp nhận (tạo quan hệ hợp tác `ACTIVE`, trả `partnershipId`) hoặc từ chối kèm `reason` (5a), báo các Admin doanh nghiệp; 400 câu 5a.2.1 hoặc lý do quá 1000 ký tự, 409 câu 6.1 khi đã hủy, 409 "Lời mời đã được phản hồi.", 404 |
| GET | `/api/company/employees?departmentId=`, `/api/company/departments` | UC-04 | Admin doanh nghiệp | Nhân viên kèm tài khoản sắp theo mã NV, `self` đánh dấu người đang đăng nhập; phòng ban sắp theo tên |
| POST | `/api/company/employees` | UC-04 | Admin doanh nghiệp | Thêm nhân viên (tạo phòng ban nếu tên chưa có), tài khoản `PENDING_ACTIVATION`, email đặt mật khẩu 24 giờ; 201 kèm câu bước 5; 400 `errors`, 409 câu 4.1 |
| PUT | `/api/company/employees/{id}` | UC-04 | Admin doanh nghiệp | Sửa mã NV, họ tên, phòng ban, số điện thoại (3a; email không đổi); 409 câu 4.1; 404 |
| POST | `/api/company/employees/{id}/role` | UC-04 | Admin doanh nghiệp | Nâng, hạ quyền Admin (3b), email báo nhân viên; khóa dòng doanh nghiệp rồi đếm Admin, 409 câu 3b.2.1; 400 "Không thể tự vô hiệu hóa hoặc hạ quyền chính mình."; 404 |
| POST | `/api/company/employees/{id}/disable`, `/api/company/employees/{id}/enable` | UC-04 | Admin doanh nghiệp | Vô hiệu hóa (3c: thu hồi refresh token, 409 câu 3c.2.1, 400 tự vô hiệu hóa) và kích hoạt lại (3d: link đặt mật khẩu mới, câu 3d.2; 409 khi không ở `DISABLED`); 404 |
| POST | `/api/company/employees/{id}/resend-setup` | UC-04 | Admin doanh nghiệp | Gửi lại link đặt mật khẩu cho tài khoản `PENDING_ACTIVATION` (BR-04.9), link cũ hết hiệu lực; 204; 409 khi trạng thái khác |
| POST | `/api/public/password/set` | UC-04 | Khách | Đặt mật khẩu bằng token trong email; `PENDING_ACTIVATION` thành `ACTIVE`; 400 mật khẩu sai quy tắc (`errors.password`), 410 khi token sai, đã dùng, hết hạn hoặc tài khoản đã bị vô hiệu hóa |
| GET | `/api/company/dashboard` | UC-04, UC-13, UC-17 | Admin doanh nghiệp | Nhắc mã nhân viên tạm `ADMIN-01` của người đang đăng nhập, số lời mời đang chờ, `pendingPriceLists`, `pendingContracts` (số hợp đồng `SENT`) |
| GET | `/api/supplier/dashboard` | UC-16, UC-18 | Admin nhà cung cấp | `{ rejectedPriceLists, sentContracts }`: số cặp có phiên bản được cấp số mới nhất `REJECTED`; `sentContracts` là số hợp đồng `SENT` |
| GET, PUT | `/api/supplier/template-prices` | UC-16 | Admin nhà cung cấp | Bảng giá mẫu (1a): gói mẫu chưa xóa theo id kèm `samplePrice`, `included`; PUT thay cả tập `{ items: { packageId, samplePrice }[] }`, câu "Đã lưu bảng giá mẫu."; 400 câu 1a.4.1 với `errors["items[i].samplePrice"]`, 400 "Gói <mã> đang ngừng dùng.", 400 gói trùng, 404 |
| GET | `/api/supplier/partners`, `/api/supplier/partners/{partnershipId}` | UC-16 | Admin nhà cung cấp | Doanh nghiệp đang hợp tác (sắp theo tên, kèm bảng giá mới nhất) và chi tiết đối tác kèm các phiên bản (nháp trước, số phiên bản giảm dần); 404 |
| GET | `/api/company/partners`, `/api/company/partners/{partnershipId}` | UC-17 | Admin doanh nghiệp | Như phía nhà cung cấp, tên là tên hiển thị nhà cung cấp, không có bản nháp; 404 |
| POST | `/api/supplier/partners/{partnershipId}/price-lists` | UC-16 | Admin nhà cung cấp | Tạo phiên bản mới 201 (chép theo BR-16.12) hoặc mở bản nháp sẵn có 200 (3b); 409 câu 2.1, 3.1 kèm `priceListId`, 4.1; 404 |
| GET | `/api/supplier/price-lists?status=`, `/api/supplier/price-lists/{id}` | UC-16 | Admin nhà cung cấp | Phiên bản mọi đối tác, mới nhất trước; chi tiết `PriceListDetail` kèm `diff` so với phiên bản đã xác nhận mới nhất (cả bản nháp); 404 |
| PUT | `/api/supplier/price-lists/{id}` | UC-16 | Admin nhà cung cấp | Lưu nháp (5a) ngày đề xuất, ghi chú, lý do, đơn giá; chỉ `DRAFT`, không thì 409 "Trạng thái đã thay đổi, vui lòng tải lại."; 400 định dạng; 404 |
| POST, DELETE | `/api/supplier/price-lists/{id}/packages`, `/api/supplier/price-lists/{id}/packages/{itemId}` | UC-16 | Admin nhà cung cấp | Thêm gói chép từ gói mẫu (201; 409 "Gói <mã> đã có trong phiên bản.", 400 gói ngừng dùng) và bỏ gói khỏi bản nháp; 409 trạng thái; 404 |
| GET, PUT | `/api/supplier/price-lists/{id}/packages/{itemId}` | UC-16 | Admin nhà cung cấp | Cơ cấu bản chép (`PackageResponse` của UC-28); PUT kiểm như UC-28, giữ mã (400 `errors.code` "Không đổi được mã gói trong bảng giá."); 409 trạng thái; 404 |
| POST | `/api/supplier/price-lists/{id}/send` | UC-16 | Admin nhà cung cấp | Gửi `{ confirmDroppedPackages }`: 409 trạng thái, 409 câu 2.1, 400 câu 6.1 (`errors["packages.<itemId>"]`), 400 câu 6.2, 6.3, 409 câu 6.4, 409 câu 5b.2 kèm `droppedPackages`; cấp số phiên bản, `PENDING`, email |
| POST | `/api/supplier/price-lists/{id}/withdraw` | UC-16 | Admin nhà cung cấp | Thu hồi `PENDING` về `DRAFT` (3a), giữ số phiên bản, email; 409 trạng thái |
| GET | `/api/company/price-lists?status=`, `/api/company/price-lists/{id}` | UC-17 | Admin doanh nghiệp | Phiên bản mọi đối tác trừ `DRAFT`; chi tiết kèm `diff`; bản nháp hoặc của doanh nghiệp khác 404 |
| POST | `/api/company/price-lists/{id}/confirm`, `/api/company/price-lists/{id}/reject` | UC-17 | Admin doanh nghiệp | Xác nhận (ngày hiệu lực BR-17.2, câu bước 4) hoặc từ chối kèm `reason` (400 câu 3a.2.1); 409 câu 3.1 "Bảng giá không còn chờ xác nhận."; email nhà cung cấp |
| POST | `/api/company/price-lists/{id}/activate` | UC-17 | Admin doanh nghiệp | Chuyển `CONFIRMED` đã tới ngày hiệu lực sang `ACTIVE`, phiên bản cũ sang `SUPERSEDED` (thay tác vụ 00:00 BR-17.4); 409 "Chưa tới ngày hiệu lực <ngày>.", 409 trạng thái |
| GET | `/api/supplier/contracts?status=`, `/api/supplier/contracts/{id}` | UC-18 | Admin nhà cung cấp | Hợp đồng mọi đối tác (`ContractRow`, mới nhất trước), chi tiết `ContractDetail` (Phần A, Phần B, `supplierMealTypes`); 404 |
| GET | `/api/supplier/partners/{partnershipId}/contract-eligibility` | UC-18 | Admin nhà cung cấp | Kiểm điều kiện (bước 2), trả `templates`; 409 câu 2.1, 409 câu 2.2 kèm `contractId`; 404 |
| POST | `/api/supplier/partners/{partnershipId}/contracts` | UC-18 | Admin nhà cung cấp | `{ templateId }`, 201 `{ contract, message }`: khóa quan hệ hợp tác, kiểm lại 2.1, 2.2, cấp số `HĐ-<năm>-<4 chữ số>` qua `contract_number_counter`, điền người đại diện từ hợp đồng gần nhất, địa chỉ giao chép từ công ty, Phần B chép từ mẫu; 404 mẫu |
| PUT | `/api/supplier/contracts/{id}` | UC-18 | Admin nhà cung cấp | `ContractRequest`, 200 `{ contract, warnings }`; chỉ `DRAFT`, `REJECTED` (409 trạng thái); 400 câu 6.1 kèm `errors` theo đường dẫn (`scopes[i].expectedMax`, `delivery.receiverPhone`); 409 câu 6.2 kèm `errors.startDate`; cảnh báo khu vực giao, ngày hiệu lực bảng giá |
| GET | `/api/supplier/contracts/{id}/pdf` | UC-18 | Admin nhà cung cấp | Xem trước `application/pdf` `inline`, sinh tại chỗ (openhtmltopdf, mẫu `pdf/contract.html`); 404 |
| POST | `/api/supplier/contracts/{id}/send` | UC-18 | Admin nhà cung cấp | 200 `{ contract, message, warnings }`; 409 trạng thái, 409 câu 2.1, 400 câu 6.1, 400 câu 10.1 (`errors.startDate`), 409 câu 6.2; lưu PDF (`contract-pdf`), `SENT`, email kèm file qua outbox (`attachment_file_key`) |
| POST | `/api/supplier/contracts/{id}/withdraw`, `/api/supplier/contracts/{id}/cancel` | UC-18 | Admin nhà cung cấp | Thu hồi `SENT` về `DRAFT` (1b, bỏ `sent_pdf_key`, email); hủy `DRAFT`, `REJECTED` kèm `reason` (1c, 400 câu 1c.2.1, email nếu đã từng gửi); 409 trạng thái |
| GET | `/api/supplier/contracts/{id}/sent-pdf`, `/api/supplier/contracts/{id}/scan` | UC-18 | Admin nhà cung cấp | File PDF đã gửi (`attachment`), bản scan (`inline`, `nosniff`); 404 khi không có |
| GET | `/api/company/contracts?status=`, `/api/company/contracts/{id}`, `.../sent-pdf`, `.../scan` | UC-19 | Admin doanh nghiệp | Chỉ hợp đồng đã từng gửi; chưa gửi hoặc của doanh nghiệp khác 404 |
| POST | `/api/company/contracts/{id}/confirm` | UC-19 | Admin doanh nghiệp | `multipart/form-data`, phần `scan` tùy chọn; 409 câu 3.1, 409 câu 4.2, 400 câu 4.1 (`errors.scan`); `CONFIRMED` (câu bước 5) hoặc `ACTIVE` khi đã tới ngày bắt đầu (câu 5a.1); email |
| POST | `/api/company/contracts/{id}/reject`, `/api/company/contracts/{id}/activate` | UC-19 | Admin doanh nghiệp | Từ chối kèm `reason` (400 câu 3a.2.1, 409 câu 3.1); chuyển hiệu lực `CONFIRMED` thay tác vụ 00:00 (409 "Chưa tới ngày bắt đầu <ngày>.", 409 câu 4.2, đã `ACTIVE` trả nguyên); email hai bên |
| GET | `/api/admin/dashboard` | UC-06, UC-42 | Quản trị nền tảng | Số liệu trang tổng quan quản trị, hàng chờ tối đa 5, 5 lần khóa, mở khóa gần nhất |
| GET | `/api/account/me` | UC-03 | Đã đăng nhập | Id, email, họ tên, vai trò, tên tổ chức; frontend chọn trang chủ theo vai trò |
