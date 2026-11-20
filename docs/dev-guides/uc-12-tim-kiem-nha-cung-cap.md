# UC-12 Tìm kiếm và xem hồ sơ nhà cung cấp

> Ghi chú 20/11/2026: bản tham khảo đợt 4 dùng đường dẫn API theo `design/ui/dot-4-hop-tac-nhan-vien.md` mục 9 (`/api/company/**`, `/api/supplier/**`, `/api/public/**`), khác các đường dẫn bên dưới; hướng dẫn này sẽ viết lại theo mã sau khi xong hết tính năng.

> Giai đoạn 2, module `supplier`, mức Must. Cần có trước: UC-11 (hồ sơ, cờ hiển thị). Giá tham khảo cần UC-16 (bảng giá mẫu) và UC-28 (gói mẫu); trước khi có thì hiển thị "Chưa có giá tham khảo". Đặc tả: UC-12.

## 1. Mục tiêu

Khách và Admin doanh nghiệp tìm nhà cung cấp theo tên hoặc bộ lọc (khu vực giao, năng lực, loại hình, ca phục vụ, mức giá), xem danh sách thẻ kết quả sắp theo giá tham khảo và mở hồ sơ chi tiết; Admin doanh nghiệp gửi lời mời ngay trên hồ sơ (UC-13).

## 2. Tổng quan

Hai API công khai (không cần đăng nhập):

1. **Tìm kiếm:** trả danh sách thẻ kết quả có phân trang.
2. **Hồ sơ chi tiết:** trả hồ sơ của một nhà cung cấp.

Nếu người gọi là Admin doanh nghiệp đã đăng nhập thì có thêm: khu vực giao mặc định là Phường/Xã của công ty (BR-12.2), và quyền xem hồ sơ của nhà cung cấp đang hợp tác dù nhà cung cấp không còn hiển thị (BR-12.8).

Chỉ nhà cung cấp được hiển thị mới có trong kết quả: `VERIFIED` và đủ thông tin bắt buộc (BR-12.1, cờ hiển thị của UC-11).

## 3. Các vấn đề cần giải quyết

1. **Bộ lọc kết hợp tùy ý** (BR-12.3): có bộ lọc thì thêm điều kiện, không có thì bỏ qua.
2. **Giá tham khảo** là giá mẫu thấp nhất trong bảng giá mẫu; nhà cung cấp chưa có gói nào thì không khớp bộ lọc giá và xếp cuối khi sắp (BR-12.3, BR-12.4); bằng giá thì xếp theo tên hiển thị.
3. **Tìm theo tên không phân biệt hoa thường và dấu** (BR-12.7), so khớp tên hiển thị hoặc tên pháp lý; có từ khóa thì bỏ bộ lọc khu vực mặc định.
4. **API công khai nhưng đọc được người dùng nếu có token** (để áp mặc định khu vực và BR-12.8).
5. **Đường dẫn trực tiếp tới nhà cung cấp không còn hiển thị** (ngoại lệ 6.1).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Spring Data JPA `Specification`: mỗi bộ lọc là một điều kiện, ghép bằng `and` khi có giá trị |
| 2 | Truy vấn con tính `min(sample_price)` trên `template_price_item` của nhà cung cấp; sắp với `NULLS LAST` |
| 3 | Cột tìm kiếm chuẩn hóa (`search_text`): tên hiển thị và tên pháp lý viết thường, bỏ dấu (dùng `java.text.Normalizer` tách dấu rồi xóa, đổi riêng `đ` thành `d`), cập nhật mỗi lần lưu hồ sơ hoặc đổi tên pháp lý; tìm bằng `like '%từ khóa đã chuẩn hóa%'` |
| 4 | Đường dẫn công khai trong cấu hình bảo mật nhưng vẫn đọc JWT nếu có; controller nhận `CurrentUser` có thể rỗng |
| 5 | Kiểm cờ hiển thị; không hiển thị thì chỉ cho xem khi người gọi là Admin doanh nghiệp có quan hệ `ACTIVE` với nhà cung cấp, không thì câu 6.1 |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

Thêm cột `search_text` cho `supplier` (bảng kỹ thuật hay thuộc tính kỹ thuật: ghi nguồn BR-12.7) và chỉ mục phù hợp; cập nhật ở service của UC-11 và UC-06 khi tên đổi.

### Bước 2. API tìm kiếm `GET /api/public/suppliers`

Tham số: `q` (tên), `wardId`, `minCapacity` (số suất cần, so với năng lực tối đa), `vegetarian` (có chay), `mealTypeId`, `maxPrice`, `sort` (`price_asc` mặc định, `price_desc`), `page`.

Điều kiện (BR-12.3):

| Bộ lọc | Điều kiện |
|---|---|
| `wardId` | Có dòng khu vực giao của nhà cung cấp trùng Phường/Xã |
| `minCapacity` | `max_capacity >= minCapacity` |
| `vegetarian` | `serves_vegetarian = true` |
| `mealTypeId` | Có dòng ca phục vụ trùng loại bữa |
| `maxPrice` | Giá mẫu thấp nhất tồn tại và `<= maxPrice` |

Khu vực mặc định: nếu người gọi là Admin doanh nghiệp, không truyền `wardId` và không có `q`, dùng Phường/Xã của công ty. Có `q` thì bỏ khu vực mặc định (BR-12.7). Frontend cũng điền sẵn ô khu vực để người dùng thấy và đổi được.

Thẻ kết quả (bước 4): tên, ảnh, nhãn xác minh, khu vực giao, năng lực, loại hình, ca, khoảng giá tham khảo (thấp nhất, cao nhất) hoặc "Chưa có giá tham khảo" (BR-12.6). Danh sách rỗng: frontend hiện câu 4.1.

### Bước 3. API chi tiết `GET /api/public/suppliers/{id}`

1. Nhà cung cấp hiển thị: trả hồ sơ.
2. Không hiển thị: nếu người gọi là Admin doanh nghiệp có `partnership` `ACTIVE` với nhà cung cấp thì trả hồ sơ, `canInvite = false`; không thì 404 với câu 6.1 "Nhà cung cấp hiện không công khai."
3. `canInvite`: true khi người gọi là Admin doanh nghiệp, không có quan hệ `ACTIVE` (BR-12.8). Việc có lời mời đang chờ hay không do UC-13 kiểm khi bấm.

Hồ sơ chi tiết (bước 6): thông tin doanh nghiệp, năng lực phục vụ, gói mẫu kèm cơ cấu suất và giá tham khảo, thực đơn mẫu, ngày xác minh, nhãn ATTP; ghi chú "Giá tham khảo. Giá chính thức theo bảng giá hai bên xác nhận." (BR-11.3).

DTO công khai riêng, không chứa dữ liệu nội bộ (0.5 bước 4).

### Bước 4. Frontend

- Trang "Tìm nhà cung cấp" (công khai): ô tìm tên, bộ lọc, chọn cách sắp, danh sách thẻ, phân trang.
- Trang hồ sơ dùng `SupplierProfileView` (chung với UC-11).
- Nút "Gửi lời mời hợp tác": Admin doanh nghiệp thì mở biểu mẫu của UC-13 (6a); Khách thì hiện câu 6b.2 kèm nút đăng nhập, đăng ký.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Nhà cung cấp `PENDING_VERIFICATION` | Không có trong kết quả |
| Tìm "phuc loc", "PHÚC LỘC" | Tìm thấy "Suất ăn Phúc Lộc" |
| Lọc giá 40.000: nhà cung cấp có gói mẫu 35.000; nhà cung cấp chưa có gói | Có; không |
| Sắp giá tăng dần: nhà cung cấp chưa có giá | Xếp cuối |
| Admin doanh nghiệp A ở Phường Tân Thuận, không có `q` | Mặc định lọc Phường Tân Thuận |
| Có `q` | Bỏ lọc khu vực mặc định |
| Đường dẫn tới nhà cung cấp không hiển thị, Khách | Câu 6.1 |
| Như trên, Admin doanh nghiệp đang hợp tác | Xem được, không có nút mời |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-11-ho-so-nha-cung-cap.md`, `uc-13-gui-loi-moi.md`, `uc-16-lap-bang-gia.md`
- BR-12.1 đến BR-12.8, BR-11.3; Q-01, Q-07, Q-76; NFR-10
