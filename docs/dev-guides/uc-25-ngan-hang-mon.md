# UC-25 Quản lý ngân hàng món và nhóm món

> Giai đoạn 3, module `menu`, mức Must. Cần có trước: UC-02 (nhà cung cấp và bộ nhóm món mặc định), 0.8 (ảnh). Làm song song với giai đoạn 2. Đặc tả: UC-25.

## 1. Mục tiêu

Nhà cung cấp quản lý danh mục nhóm món và ngân hàng món (mã, tên, các nhóm món, mô tả, ảnh, trạng thái), để dùng khi khai cơ cấu suất (UC-28) và điền thực đơn tuần (UC-29). Giữ được quy tắc "mỗi dòng thực đơn chỉ chứa món thuộc nhóm của dòng" khi sửa món.

## 2. Tổng quan

| Đối tượng | Thuộc tính | Quy tắc chính |
|---|---|---|
| Nhóm món (`dish_category`) | mã, tên, trạng thái | Mã duy nhất trong nhà cung cấp; ngừng dùng chỉ chặn dùng mới (BR-25.6) |
| Món (`dish`) | mã, tên, mô tả, ảnh, trạng thái | Mã duy nhất trong nhà cung cấp (BR-25.1); thuộc một hoặc nhiều nhóm (BR-25.2) |
| Quan hệ món với nhóm (`dish_dish_category`) | | Nhiều–nhiều; thêm nhóm luôn được, bỏ nhóm có thể bị chặn (BR-25.7) |

Trạng thái món: `ACTIVE`, `INACTIVE`. Món đã dùng trong thực đơn tuần không xóa được, chỉ ngừng sử dụng (BR-25.5).

Một số kiểm tra của UC này cần dữ liệu của UC-27 (món mặc định) và UC-29 (ô thực đơn tuần). Khi làm UC-25 trước, các truy vấn đó trả 0 vì bảng còn trống; vẫn viết đủ để không phải quay lại.

## 3. Các vấn đề cần giải quyết

1. **Bỏ một nhóm khỏi món đang được dùng** (BR-25.7): nếu món nằm ở ô thực đơn tuần từ hôm nay trở đi thuộc nhóm đó, hoặc là món mặc định của cơ cấu món thuộc nhóm đó, thì chặn và liệt kê các chỗ đang dùng (câu 3a.2.1 có số ô và số món mặc định).
2. **"Đã được dùng"** để quyết xóa hay chỉ ngừng sử dụng: món từng xuất hiện ở bất kỳ ô thực đơn tuần nào (kể cả ngày đã qua).
3. **Ngừng sử dụng** không gỡ món khỏi ô đã điền; liệt kê các ô từ hôm nay và các thực đơn phục vụ dùng món làm mặc định để nhà cung cấp tự đổi (BR-25.5).
4. **Món chưa có nhóm** vẫn lưu được nhưng cần cảnh báo và xác nhận (4a.1).
5. **Lọc danh sách theo nhóm.**

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Khi lưu món, tính các nhóm bị bỏ (tập cũ trừ tập mới); với mỗi nhóm bị bỏ, đếm ô `menu_cell` (dòng có cơ cấu món thuộc nhóm đó, ngày phục vụ từ hôm nay, đang chứa món) và `default_dish` (cơ cấu món thuộc nhóm đó, món là món này) |
| 2 | `exists` trên `menu_cell` có `dish_id` là món |
| 3 | Sau khi chuyển `INACTIVE`, trả kèm danh sách chỗ đang dùng trong phản hồi |
| 4 | Frontend hỏi xác nhận trước khi gửi; backend nhận cờ `confirmNoCategory` |
| 5 | Truy vấn món nối bảng quan hệ, lọc theo `categoryId` |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

Migration: ràng buộc duy nhất `dish (supplier_id, code)`, `dish_category (supplier_id, code)`; cột ảnh (khóa file) cho `dish` (ERD có `image_url`; đổi nghĩa thành khóa lưu trữ hoặc thêm cột, sửa qua `domain_model.py`).

### Bước 2. API nhóm món

- `GET /api/menu/dish-categories`, `POST` (mã trùng: câu 3e.2.1 "Mã nhóm món đã tồn tại."), `PUT /{id}` (sửa tên), `POST /{id}/deactivate`, `POST /{id}/activate`.
- Danh sách chọn cho món mới và cơ cấu mới chỉ lấy nhóm `ACTIVE`.

### Bước 3. API món

- `GET /api/menu/dishes?categoryId=&status=&page=`.
- `POST`: kiểm mã trùng (câu 4.1 "Mã món đã tồn tại."); các nhóm phải thuộc nhà cung cấp và `ACTIVE`; không có nhóm mà thiếu cờ xác nhận thì trả 400 với câu cảnh báo 4a.1 để frontend hỏi; lưu `ACTIVE`; câu "Đã thêm món <tên món> (<mã món>)."
- `PUT /{id}`: như trên, cộng kiểm bỏ nhóm (vấn đề 1). Bị chặn thì 409 với câu 3a.2.1 và danh sách chỗ đang dùng trong thuộc tính của `ProblemDetail`.
- `POST /{id}/deactivate`: chuyển `INACTIVE`, trả danh sách ô từ hôm nay và thực đơn phục vụ đang dùng món làm mặc định.
- `POST /{id}/activate`: về `ACTIVE`.
- `DELETE /{id}`: đã dùng trong thực đơn tuần thì câu 3d.2.1; chưa thì xóa (kèm dòng quan hệ nhóm, file ảnh).
- Ảnh: `POST /{id}/image` dùng `FileStorage.save` với JPG, PNG.

### Bước 4. Truy vấn "chỗ đang dùng"

Đặt trong service của module `menu` để UC-29 và UC-27 cũng dùng:

```java
record DishUsage(List<CellRef> cells, List<DefaultDishRef> defaults) {}
DishUsage usageFrom(Long dishId, Long categoryId, LocalDate from);
```

`categoryId` rỗng nghĩa là mọi nhóm (dùng cho ngừng sử dụng).

### Bước 5. Frontend

- Trang "Ngân hàng món": bảng có lọc theo nhóm và trạng thái; hộp thoại thêm, sửa (chọn nhiều nhóm, tải ảnh); menu thao tác Ngừng sử dụng, Dùng lại, Xóa.
- Khi lỗi 3a.2.1 hoặc sau khi ngừng sử dụng: hiện danh sách chỗ đang dùng, mỗi dòng có liên kết tới ô thực đơn tuần hoặc thực đơn phục vụ (khi UC-27, UC-29 đã có).
- Trang "Danh mục nhóm món".

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Thêm món mã trùng | Câu 4.1 |
| Thêm món không có nhóm, chưa xác nhận | Câu cảnh báo; xác nhận thì lưu |
| Bỏ nhóm Món mặn khỏi món đang ở ô ngày mai thuộc nhóm Món mặn | Câu 3a.2.1 với số ô đúng |
| Bỏ nhóm khi món chỉ ở ô ngày hôm qua | Cho phép (ô đã qua là lịch sử) |
| Xóa món đã từng có trong thực đơn tuần | Câu 3d.2.1 |
| Ngừng sử dụng | `INACTIVE`; ô đã điền giữ nguyên; trả danh sách chỗ đang dùng |
| Nhóm ngừng dùng | Không chọn được cho món mới; món cũ giữ nhóm |
| Nhà cung cấp G sửa món của F | 404 |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-27-thuc-don-phuc-vu.md`, `uc-29-thuc-don-tuan.md` (nơi tạo dữ liệu mà các kiểm tra ở đây đọc)
- BR-25.1 đến BR-25.7; Q-42, Q-58, Q-59, Q-80
