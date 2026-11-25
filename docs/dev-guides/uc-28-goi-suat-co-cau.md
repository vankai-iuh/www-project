# UC-28 Thiết lập gói suất mẫu và cơ cấu suất

> Giai đoạn 3, module `menu`, mức Must. Cần có trước: UC-25 (nhóm món). Mục sau dùng kết quả này: UC-16 (bảng giá chép gói), UC-27, UC-29, UC-32. Đặc tả: UC-28.

## 1. Mục tiêu

Nhà cung cấp định nghĩa gói suất mẫu (mã, tên) kèm cơ cấu suất nhiều tầng; hệ thống kiểm đủ ràng buộc trước khi lưu. Đây là phần dữ liệu phức tạp nhất của hệ thống vì mọi bước sau (bảng giá, thực đơn, đặt món, đơn hàng) đều đọc cơ cấu này.

## 2. Tổng quan

Cấu trúc một gói (ví dụ G00001 Suất thường):

```
Gói G00001 Suất thường
  Phần mặn
    Nhóm Món mặn  (Món chính, chọn 1)  : Món mặn 1, Món mặn 2       (nghĩa: Chọn 1 trong 2)
    Nhóm Cơm      (Món phụ, chọn 1)    : Cơm 1                     (nghĩa: Đi kèm)
    Nhóm Canh     (Món phụ, chọn 1)    : Canh 1                    (nghĩa: Đi kèm)
  Phần chay
    Nhóm Món chay (Món chính, chọn 1)  : Món chay 1
    ...
```

Ánh xạ sang bảng:

| Tầng | Bảng | Ghi chú |
|---|---|---|
| Gói | `meal_package` | `supplier_id` có giá trị (gói mẫu); bản chép trong bảng giá có `price_list_package_id` (Q-84) |
| Phần | `portion` | Thuộc một gói |
| Yêu cầu nhóm món | `portion_dish_group` | Nhóm món, loại (`MAIN`, `SIDE`), số lượng chọn |
| Cơ cấu món trong yêu cầu | `portion_item` | Bảng nối với `dish_structure_item` |
| Danh mục cơ cấu món | `dish_structure_item` | Của nhà cung cấp; mỗi mục thuộc đúng một nhóm món (BR-28.9) |

Giá không nằm ở đây; giá mẫu nhập ở bảng giá mẫu (UC-16, BR-28.8).

## 3. Các vấn đề cần giải quyết

1. **Lưu cả cây trong một lần** mà vẫn trả lỗi chỉ đúng chỗ sai.
2. **Bốn nhóm ràng buộc** của bước 12: đúng một Món chính mỗi phần (12.1); mỗi nhóm có ít nhất một cơ cấu món, nhóm món không lặp trong phần, cơ cấu món không lặp trong gói (12.2); 1 ≤ n ≤ k (12.3); mã gói duy nhất (12.4). Cộng thêm BR-28.3: cơ cấu món phải thuộc nhóm của yêu cầu.
3. **Sửa gói** trong khi các dòng con đã có id (thêm, bớt, đổi thứ tự).
4. **Mã gói** cố định sau khi đã chép vào bảng giá, và không tái sử dụng kể cả sau khi xóa (BR-28.7, BR-28.11).
5. **Nghĩa của số lượng chọn** ("Chọn 1 trong 2", "Đi kèm cả 2") và câu hỏi khi thêm cơ cấu món vào nhóm đã có (BR-28.10, 9a).
6. **Xóa hay ngừng dùng:** gói đã có trong bảng giá mẫu hoặc đã được chép thì chỉ ngừng dùng.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Một DTO lồng nhau cho cả gói; service kiểm toàn bộ trước, gom mọi lỗi kèm đường dẫn (ví dụ `portions[1].groups[0].quantity`) |
| 2 | Hàm `validateStructure(dto)` thuần (không đọc cơ sở dữ liệu ngoài danh mục), dễ kiểm thử đơn vị |
| 3 | Khi sửa: xóa toàn bộ phần cũ của gói (cascade) rồi tạo lại từ DTO. Đơn giản và đúng, vì danh tính dòng là cặp (mã gói, cơ cấu món), không phải id dòng (BR-28.7) |
| 4 | Không xóa vật lý gói đã từng có mã: dùng cờ đã xóa (ẩn khỏi mọi danh sách), giữ mã để chặn tái sử dụng; ràng buộc duy nhất `(supplier_id, code)` cho gói mẫu |
| 5 | Hàm thuần `quantityMeaning(n, k)`: n = k thì "Đi kèm cả k" (k = 1 thì "Đi kèm"), n < k thì "Chọn n trong k"; frontend tính lại khi người dùng sửa |
| 6 | Kiểm tồn tại trong `template_price_item` và trong các bản chép (bản chép giữ mã gói, nên tra theo mã) |

Giải thích lựa chọn ở vấn đề 3: cách "so khớp từng dòng để cập nhật" phức tạp và dễ lỗi. Xóa rồi tạo lại an toàn vì bảng giá đã có là **bản chép riêng** (Q-84), không tham chiếu tới dòng của gói mẫu; sửa gói mẫu không làm đổi bảng giá đã tạo (BR-28.6).

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

- Cột trạng thái và cờ đã xóa cho `meal_package` (kiểm ERD: có `status`).
- Ràng buộc duy nhất `meal_package (supplier_id, code) WHERE supplier_id IS NOT NULL` (bản chép trong bảng giá cùng mã nên không tính).
- `dish_structure_item`: duy nhất `(supplier_id, display_name)` nếu nhóm muốn tránh trùng tên; mục đã dùng thì chỉ ngừng (BR-28.9).
- Ràng buộc cơ sở dữ liệu làm chốt chặn: duy nhất `portion_dish_group (portion_id, dish_category_id)`; CHECK `selection_quantity >= 1`.

### Bước 2. DTO

```java
record PackageRequest(String code, String name, List<PortionDto> portions) {}
record PortionDto(String name, List<GroupDto> groups) {}
record GroupDto(Long dishCategoryId, DishGroupRole role, int selectionQuantity, List<Long> structureItemIds) {}
```

### Bước 3. Kiểm cơ cấu

`validateStructure` kiểm theo thứ tự và trả câu của đặc tả:

1. Gói có ít nhất một phần (BR-28.2).
2. Mỗi phần có đúng một nhóm `MAIN`: câu 12.1 "Mỗi phần cần đúng một nhóm Món chính."
3. Mỗi nhóm có ít nhất một cơ cấu món; nhóm món không lặp trong phần; cơ cấu món không lặp trong cả gói: câu 12.2.
4. Mỗi cơ cấu món thuộc nhóm món của yêu cầu (BR-28.3); nhóm và cơ cấu món đều của nhà cung cấp, đang dùng.
5. `1 <= n <= k`: câu 12.3 "Số lượng chọn phải từ 1 tới số cơ cấu món của nhóm."

### Bước 4. API

- `GET /api/menu/packages`: mã, tên, cơ cấu tóm tắt, giá mẫu nếu có (sau UC-16), trạng thái.
- `GET /api/menu/packages/{id}`: cả cây.
- `POST /api/menu/packages`: kiểm mã trùng hoặc đã từng dùng (câu 12.4 "Mã gói đã tồn tại."); kiểm cơ cấu; lưu cây; câu "Đã lưu gói <tên gói> (<mã gói>)."
- `PUT /api/menu/packages/{id}`: đổi mã khi gói đã được chép vào bảng giá thì câu 3a.2.1; kiểm cơ cấu; xóa phần cũ, tạo lại.
- `DELETE /api/menu/packages/{id}`: đã có trong bảng giá mẫu hoặc bảng giá riêng thì câu 3b.2.1; không thì đánh dấu đã xóa.
- `POST /api/menu/packages/{id}/deactivate`: `INACTIVE`; gói không hiện trên hồ sơ công khai, không chép được vào bảng giá mới (BR-28.11).
- Danh mục cơ cấu món: `GET /api/menu/structure-items?categoryId=`, `POST` (luồng 8a: tạo mục mới thuộc nhóm đang chọn).

### Bước 5. Frontend: trình soạn gói

- `useFieldArray` lồng hai cấp (phần, nhóm); danh sách cơ cấu món của nhóm là ô chọn nhiều.
- Mỗi nhóm hiện nghĩa số lượng chọn (BR-28.10). Khi thêm cơ cấu món vào nhóm đã có, hiện câu của 9a.2 (ví dụ "Số lượng chọn 1: đổi từ Đi kèm thành Chọn 1 trong 2") và hỏi giữ hay đổi.
- Lỗi từ backend gắn vào đúng phần, nhóm theo đường dẫn lỗi.
- Hiển thị cây tóm tắt (bước 10) bên cạnh trình soạn.

Component này được UC-16 dùng lại để sửa cơ cấu của bản chép trong phiên bản bảng giá, nên viết tách khỏi trang gói mẫu (nhận dữ liệu và hàm lưu qua props).

## 6. Kiểm thử

Kiểm thử đơn vị cho `validateStructure` và `quantityMeaning`:

| Trường hợp | Mong đợi |
|---|---|
| Phần không có nhóm `MAIN`; phần có hai nhóm `MAIN` | Câu 12.1 |
| Nhóm không có cơ cấu món; nhóm Canh xuất hiện hai lần trong phần; "Món mặn 1" ở hai phần | Câu 12.2 |
| Nhóm có 2 cơ cấu món, n = 3; n = 0 | Câu 12.3 |
| Cơ cấu món "Canh 1" đặt trong nhóm Món mặn | Lỗi BR-28.3 |
| n = 1, k = 2; n = 2, k = 2; n = 1, k = 1 | "Chọn 1 trong 2"; "Đi kèm cả 2"; "Đi kèm" |

Kiểm thử tích hợp: lưu gói G00001 theo ví dụ trên; sửa gói đã chép vào bảng giá giữ được cơ cấu bản chép (sau UC-16); xóa gói đã dùng bị chặn; tạo gói mới với mã của gói đã xóa bị chặn.

## 7. Tài liệu liên quan

- `design/class/giai-thich-class-diagram.md` mục 4.3, 5.4, 5.8 (`portion_item`)
- `CLAUDE.md` mục Thuật ngữ cốt lõi (cơ cấu suất, số lượng chọn)
- BR-28.1 đến BR-28.11; Q-11, Q-53, Q-58, Q-74, Q-76, Q-84
