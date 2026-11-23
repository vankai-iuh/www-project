# Thiết kế lại ERD địa chỉ hành chính (DS-02)

> Viết ngày 20/11/2026 theo yêu cầu của Mai Văn Khai trước đợt 4 (UC-12 lọc theo Phường/Xã của công ty và khu vực giao). Chọn phương án "bảng `address` dùng chung". Nhánh `refactor-dia-chi-hanh-chinh-2026-11-20`. Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 20/11/2026, chốt mục 5 như đề xuất.

## 1. Hiện trạng

| Bảng | Cột địa chỉ | Ghi chú |
|---|---|---|
| `ward` | `id`, `name`, `province` (chuỗi tên tỉnh) | `id` là mã Phường/Xã mới của nhà nước, 3.321 dòng sau sáp nhập (V5, sinh bằng `gen_ward_seed.py`) |
| `company` | `address` (số nhà, đường), `ward_id` | UC-01 |
| `kitchen` | `address`, `ward_id` | UC-02, UC-11 (bếp B01) |
| `delivery_address` | `street`, `ward_id` và thông tin điểm nhận | UC-18, chưa có mã |
| `supplier_ward` | `supplier_id`, `ward_id` | Khu vực giao, UC-11 |
| `pending_registration.form_data` | JSONB có `address`, `wardId` | Bản đăng ký đang chờ |

Tên tỉnh là khóa giữa backend và frontend (`/api/public/provinces` trả chuỗi, `/api/public/wards?province=` lọc theo tên).

## 2. Mô hình mới

```text
province (id PK, name UNIQUE)
ward     (id PK = mã Phường/Xã nhà nước, name, province_id FK -> province)
address  (id PK, street, ward_id FK -> ward)

company.address_id          FK -> address, NOT NULL, UNIQUE   (thay company.address, company.ward_id)
kitchen.address_id          FK -> address, NOT NULL, UNIQUE   (thay kitchen.address, kitchen.ward_id)
delivery_address.address_id FK -> address, NOT NULL, UNIQUE   (thay delivery_address.street, ward_id)
supplier_ward               giữ nguyên, vẫn trỏ ward
```

Quy tắc:

- Mỗi dòng `address` thuộc đúng một chủ (công ty, bếp hoặc điểm giao), không dùng chung giữa hai chủ (quan hệ composition, `UNIQUE` trên khóa ngoại). Sửa địa chỉ công ty là sửa dòng của công ty.
- Địa chỉ giao hàng của hợp đồng mặc định chép từ địa chỉ công ty thành một dòng `address` mới (BR-18.5), nên đổi địa chỉ công ty sau đó không làm đổi địa chỉ của hợp đồng đã lập.
- `meal_order.delivery_address_snapshot` giữ dạng chữ (BR-34.6), dựng bằng một hàm chung "số nhà và đường, Phường/Xã, Tỉnh/Thành phố".
- `pending_registration.form_data` giữ nguyên khóa `address`, `wardId` trong JSON; khi kích hoạt mới tạo dòng `address`. Không phải sửa dữ liệu của bản đăng ký đang chờ.

## 3. Migration V11

1. Tạo `province`, nạp từ `SELECT DISTINCT province FROM ward ORDER BY province` với `id` từ 1 theo thứ tự tên (34 dòng, cố định giữa các máy vì danh mục `ward` nạp sẵn từ V5).
2. Thêm `ward.province_id`, cập nhật theo tên, đặt `NOT NULL`, bỏ cột `ward.province`.
3. Tạo `address`; với mỗi `company`, `kitchen`, `delivery_address` sẵn có, chép `address` (hoặc `street`) và `ward_id` sang một dòng mới, gán `address_id`; đặt `NOT NULL`, `UNIQUE`; bỏ cột cũ và chỉ mục cũ.
4. Sửa `gen_ward_seed.py` để lần sinh sau ra đúng cấu trúc mới (V5 không sửa, Flyway đã chạy).

## 4. Ảnh hưởng tới API và mã

| Phần | Thay đổi |
|---|---|
| `GET /api/public/provinces` | Trả `{ id, name }[]` thay cho chuỗi |
| `GET /api/public/wards` | Tham số `provinceId` thay cho `province`; `WardResponse { id, name, provinceId, provinceName }` |
| Request đăng ký (UC-01, UC-02), hồ sơ (UC-11) | Giữ nguyên trường phẳng `address` (số nhà, đường) và `wardId` |
| Response hồ sơ, xác minh (UC-06, UC-11) | Giữ tên trường; `provinceName` lấy qua `ward.province` |
| Backend | Entity mới `Province`, `Address`; sửa `Ward`, `Company`, `Kitchen`, `WardRepository`, `WardController`, `WardResponse`, `RegistrationService` (tạo `Address` khi kích hoạt), `SupplierProfileService`, `SupplierVerificationService`; test liên quan |
| Frontend | `locations.ts`, `ProvinceWardFields`, `DeliveryAreaField` chọn tỉnh theo `id`; `npm run gen:api`; test, E2E `address.ts` |
| Tài liệu | `design/tools/domain_model.py`, `schema.sql`, ảnh ERD (sinh bằng `gen_erd.py`), `erd.md`, `design/class/giai-thich-class-diagram.md`, `analysis/glossary.md` (thêm Địa chỉ, Tỉnh/Thành phố) |

Ảnh Class Diagram (`design/class/class-*.png`) sinh lại bằng `python3 design/class/tools/gen_vp_class.py` (cần Visual Paradigm trên máy); ảnh ERD sinh lại bằng `python3 design/database/tools/gen_erd.py`.

## 5. Cần xác nhận

| Số | Vấn đề | Đề xuất |
|---|---|---|
| 1 | Khóa của `province` | `id` thay thế 1 đến 34 theo thứ tự tên. File Excel nguồn không có mã tỉnh nhà nước nên không tự điền mã; khi nhóm có nguồn chính thức thì thêm cột `code` sau |
| 2 | Tên trường `address` trong request | Giữ nguyên để không phải sửa biểu mẫu và test; trong entity mới gọi là `street` |
| 3 | Đổi API danh mục tỉnh sang `id` | Có, để frontend không dùng tên tỉnh làm khóa |
| 4 | Phạm vi kiểm tra | Một backend-developer, một frontend-developer, rồi QA kiểm lại toàn bộ test (không cần Security vì không đổi phân quyền) |
