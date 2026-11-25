# Thiết kế giao diện: UC-25 Quản lý ngân hàng món và nhóm món

> **Cập nhật 25/11/2026 (Q-91).** Mã món do hệ thống cấp khi lưu (M00001), không nhập và không sửa được; nhóm món bỏ mã, tên nhóm duy nhất không phân biệt hoa thường ("Tên nhóm món đã tồn tại."). Hộp thoại hiện "Mã món được cấp khi lưu." khi thêm mới và ô mã chỉ đọc khi sửa. Danh sách sắp theo thứ tự tạo. Các mục nói về nhập mã, định dạng mã, mã trùng bên dưới không còn áp dụng.

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1). Viết ngày 20/11/2026 theo đặc tả UC-25 (BR-25.1 đến BR-25.7), `docs/dev-guides/uc-25-ngan-hang-mon.md` và hợp đồng API ở mục 9. Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 20/11/2026, chốt cả sáu mục ở mục 8 như đề xuất.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn |
|---|---|---|---|
| Ngân hàng món, thẻ "Món" | `/supplier/dishes` | `SUPPLIER_ADMIN` | UC-25 bước 1 đến 5; luồng 3a đến 3d, 4a |
| Ngân hàng món, thẻ "Nhóm món" | `/supplier/dishes?tab=categories` | `SUPPLIER_ADMIN` | UC-25 luồng 3e |

Một trang hai thẻ (component `Tabs`), vì sitemap chỉ có một đường dẫn cho ngân hàng món và nhóm món. Nhà cung cấp chưa xác minh vẫn vào được (sitemap mục 7, BR-02.4). Trang mở từ mục menu có sẵn "Món và gói suất" (`/supplier/dishes`, `khung-dieu-huong.md`), mục này dùng chung với UC-28 nên giữ nguyên nhãn.

## 2. Luồng thao tác

Luồng chính (thẻ "Món"):

1. Nhà cung cấp bấm menu "Ngân hàng món".
2. Trang hiện danh sách món: ảnh nhỏ, mã, tên, các nhóm món (thẻ nhỏ), trạng thái. Trên danh sách có hai ô lọc: Nhóm món (tất cả hoặc một nhóm) và Trạng thái (tất cả, Đang dùng, Ngừng sử dụng). Sắp theo mã món.
3. Bấm "Thêm món": hộp thoại có Mã món, Tên món, Nhóm món (ô đánh dấu, chỉ nhóm đang dùng), Mô tả, Ảnh (tùy chọn), nút "Lưu".
4. Bấm "Lưu" khi chưa chọn nhóm nào: hộp thoại xác nhận "Món chưa thuộc nhóm món nào nên sẽ không chọn được khi điền thực đơn." với nút "Vẫn lưu" và "Quay lại" (luồng 4a).
5. Lưu thành công: thông báo ngắn "Đã thêm món <tên món> (<mã món>)."; nếu có chọn ảnh thì tải ảnh lên ngay sau khi tạo món.

Luồng thay thế:

- 3a Sửa: nút "Sửa" mở cùng hộp thoại với dữ liệu sẵn, mã món chỉ đọc. Ảnh tải lên lưu ngay, thông báo ngắn "Đã cập nhật ảnh món.". Nhóm đã ngừng dùng mà món đang có vẫn hiện, đánh dấu sẵn, kèm chữ "(ngừng dùng)"; bỏ đánh dấu được nhưng không đánh dấu lại được. Lưu thành công: "Đã cập nhật món <tên món> (<mã món>)."
- 3b Ngừng sử dụng: nút "Ngừng sử dụng" trên món `ACTIVE`, không cần xác nhận. Không có chỗ đang dùng: thông báo ngắn "Đã ngừng sử dụng món <tên món>.". Có chỗ đang dùng: hộp thoại "Các chỗ đang dùng món" (mục 3) với câu "Món <tên món> đã ngừng sử dụng nhưng vẫn còn ở các chỗ sau. Vui lòng đổi món ở các chỗ này." để nhà cung cấp tự đổi.
- 3c Dùng lại: nút "Dùng lại" trên món `INACTIVE`; thông báo ngắn "Đã dùng lại món <tên món>.".
- 3d Xóa: nút "Xóa" mở hộp thoại xác nhận "Xóa món <tên món> (<mã món>)? Thao tác này không hoàn tác được."; thành công: "Đã xóa món <tên món> (<mã món>).".

Luồng 3e (thẻ "Nhóm món"):

- Danh sách: mã, tên, trạng thái, nút "Sửa tên", "Ngừng dùng" hoặc "Dùng lại". Nút "Thêm nhóm món" mở hộp thoại Mã, Tên.
- Thông báo ngắn: "Đã thêm nhóm món <tên nhóm>.", "Đã cập nhật nhóm món <tên nhóm>.", "Đã ngừng dùng nhóm món <tên nhóm>.", "Đã dùng lại nhóm món <tên nhóm>.".
- Dưới tiêu đề thẻ có ghi chú: "Nhóm ngừng dùng không chọn được cho món mới và cơ cấu mới; món, gói và thực đơn đang dùng nhóm giữ nguyên."

Ngoại lệ:

| Ngoại lệ | Câu thông báo | Hiển thị |
|---|---|---|
| 4.1 Mã món đã tồn tại | "Mã món đã tồn tại." | Dưới ô Mã món |
| 3e.2.1 Mã nhóm món đã tồn tại | "Mã nhóm món đã tồn tại." | Dưới ô Mã |
| 3a.2.1 Bỏ nhóm khi món đang được dùng | "Món đang được dùng ở <số ô> ô và <số món mặc định> món mặc định thuộc nhóm <tên nhóm món>. Vui lòng đổi món ở các chỗ này trước." | Câu ở đầu hộp thoại sửa, kèm danh sách chỗ đang dùng (mục 3); hộp thoại giữ nguyên dữ liệu đang nhập |
| 3d.2.1 Món đã dùng trong thực đơn tuần | "Món đã được dùng trong thực đơn tuần nên không xóa được. Bạn có thể chọn Ngừng sử dụng." | Câu trong hộp thoại xác nhận xóa, nút "Xóa" bị khóa, thêm nút "Ngừng sử dụng" |
| Món đang là món mặc định (mục 8, đề xuất 2) | "Món đang là món mặc định của thực đơn phục vụ nên không xóa được. Bạn có thể chọn Ngừng sử dụng." | Như 3d.2.1 |
| Gắn nhóm đã ngừng dùng (gửi API trực tiếp, giao diện không cho chọn) | "Nhóm món <tên nhóm> đã ngừng dùng." | Câu chung trong hộp thoại |
| Ảnh sai loại hoặc quá 5 MB | "Chỉ chấp nhận ảnh JPG, PNG, tối đa 5 MB." | Dưới ô Ảnh |

## 3. Bố cục

```
Máy tính (1280)
+------------------------------------------------------------------+
| Ngân hàng món                                                    |
| [ Món ] [ Nhóm món ]                                             |
| Nhóm món [Tất cả v]  Trạng thái [Tất cả v]          [Thêm món]   |
| +--------------------------------------------------------------+ |
| | Ảnh | Mã  | Tên món          | Nhóm món        | Trạng thái  | |
| | [ ] | M00001 | Gà kho gừng      | [Món mặn]       | Đang dùng   | |
| |     |     |                  |    [Sửa] [Ngừng sử dụng] [Xóa]| |
| | [ ] | M00007 | Đậu hũ sốt cà    | [Món chay][Xào] | Ngừng s.dụng| |
| |     |     |                  |         [Sửa] [Dùng lại] [Xóa]| |
| +--------------------------------------------------------------+ |
+------------------------------------------------------------------+
```

- Máy tính: bảng, các nút thao tác ở cột cuối cùng hàng.
- Điện thoại (375): mỗi món là một thẻ: ảnh 48 px bên trái, mã và tên, các nhóm món, trạng thái; các nút thao tác ở hàng dưới thẻ. Hai ô lọc xếp dọc, "Thêm món" rộng hết hàng ở trên danh sách.
- Hộp thoại món: một cột; ô Nhóm món là danh sách ô đánh dấu chia hai cột trên máy tính, một cột trên điện thoại. Ảnh: ô vuông 96 px với nút "Chọn ảnh"; khi sửa thì ảnh tải lên lưu ngay (như ảnh đại diện UC-11).
- Hộp thoại "Các chỗ đang dùng món": hai nhóm "Ô thực đơn tuần từ hôm nay" (ngày phục vụ, loại bữa, mã gói, cơ cấu món) và "Món mặc định của thực đơn phục vụ" (tên thực đơn phục vụ, mã gói, cơ cấu món). Chưa có liên kết tới thực đơn tuần, thực đơn phục vụ cho tới UC-27, UC-29.
- Thẻ "Nhóm món": bảng (điện thoại: thẻ) mã, tên, trạng thái, thao tác.
- Ảnh món lấy qua API có xác thực, dùng `AuthImage` của UC-11; chưa có ảnh thì ô nền xám có chữ cái đầu của tên món.

## 4. Biểu mẫu

| Biểu mẫu | Ô | Kiểu nhập | Kiểm |
|---|---|---|---|
| Món | Mã món | Chữ, tự đổi sang chữ hoa, tối đa 20 | Bắt buộc: "Vui lòng nhập mã món."; định dạng: "Mã chỉ gồm chữ cái không dấu, chữ số, dấu gạch dưới, tối đa 20 ký tự." |
| | Tên món | Chữ, tối đa 255 | Bắt buộc: "Vui lòng nhập tên món." |
| | Nhóm món | Chọn nhiều | Không bắt buộc; không chọn thì hỏi xác nhận (luồng 4a) |
| | Mô tả | Đoạn chữ, tối đa 1000 | Không bắt buộc |
| | Ảnh | JPG, PNG, tối đa 5 MB | Câu ảnh ở mục 2 |
| Nhóm món | Mã | Như mã món | Bắt buộc: "Vui lòng nhập mã nhóm món."; định dạng như mã món |
| | Tên | Chữ, tối đa 255 | Bắt buộc: "Vui lòng nhập tên nhóm món." |

## 5. Trạng thái

| Trạng thái | Hiển thị |
|---|---|
| Đang tải | "Đang tải…" |
| Lỗi tải | Câu lỗi trong ô nền đỏ nhạt |
| Chưa có món | "Chưa có món nào. Bấm Thêm món để bắt đầu." |
| Lọc không ra món | "Không có món phù hợp với bộ lọc." |
| Đang lưu, đang tải ảnh, đang đổi trạng thái | Nút tương ứng bị khóa |

## 6. Trang tổng quan nhà cung cấp

Không thêm ô (sitemap mục 5.3 không có ô của UC-25).

## 7. Kiểm thử giao diện

- Vitest: thiếu mã, tên hiện đúng câu; mã sai định dạng; lưu không có nhóm thì hiện hộp xác nhận; lỗi 409 hiện câu 3a.2.1 và danh sách chỗ đang dùng; nhóm ngừng dùng không đánh dấu thêm được.
- Playwright (hai cỡ màn hình): nhà cung cấp mới thấy tám nhóm mặc định; thêm món có nhóm Món mặn, lọc theo nhóm ra món đó; thêm món trùng mã ra câu 4.1; ngừng sử dụng rồi dùng lại; xóa món; thêm nhóm trùng mã ra câu 3e.2.1; ngừng dùng một nhóm thì nhóm không còn trong hộp thoại thêm món. Thêm `/supplier/dishes` vào `responsive.spec.ts`.

## 8. Đã chốt (20/11/2026)

1. Mã món và mã nhóm món: tự đổi sang chữ hoa, chỉ gồm `A-Z`, `0-9`, `_`, tối đa 20 ký tự; mã không sửa được sau khi tạo (đặc tả luồng 3e chỉ cho sửa tên nhóm, áp dụng tương tự cho món để mã trên thực đơn không đổi).
2. Xóa món đang là món mặc định của thực đơn phục vụ (nhưng chưa có trong thực đơn tuần): đề xuất chặn với câu mới ở mục 2, vì đặc tả chỉ nói tới thực đơn tuần và nếu xóa thì món mặc định sẽ mất mà nhà cung cấp không biết.
3. Nhóm món có thêm nút "Dùng lại" (đặc tả chỉ có ngừng dùng), để sửa được khi bấm nhầm.
4. Danh sách món không phân trang (một nhà cung cấp có vài trăm món); lọc theo nhóm và trạng thái ở backend. `shortcut`: thêm phân trang khi ngân hàng món vượt khoảng 500 món.
5. Ảnh món: JPG, PNG, tối đa 5 MB như UC-11; chỉ nhà cung cấp xem được ảnh ở UC này, quyền xem của doanh nghiệp, nhân viên làm ở UC-29, UC-32.
6. Các câu mới: thông báo ngắn ở mục 2, câu kiểm ở mục 4, câu "Nhóm món <tên nhóm> đã ngừng dùng.", câu xóa món mặc định.

## 9. Hợp đồng API

Đường dẫn theo `design/api.md` (`/api/<module>/...`); thêm vào `SecurityConfig` quy tắc `/api/menu/dishes/**`, `/api/menu/dish-categories/**` chỉ cho `SUPPLIER_ADMIN`. Mọi endpoint lấy nhà cung cấp từ người đăng nhập; món hoặc nhóm của nhà cung cấp khác trả 404 "Không tìm thấy món." hoặc "Không tìm thấy nhóm món.". Lỗi trả `ProblemDetail` như các UC trước (`detail` là câu thông báo, `errors` là lỗi theo ô).

Nhóm món:

| Phương thức, đường dẫn | Request | Response | Lỗi |
|---|---|---|---|
| `GET /api/menu/dish-categories` | | 200 `DishCategoryResponse[]` sắp theo mã | |
| `POST /api/menu/dish-categories` | `{ code, name }` | 201 `DishCategoryResponse` | 400 lỗi theo ô (mục 4); 409 "Mã nhóm món đã tồn tại." (`errors.code`) |
| `PUT /api/menu/dish-categories/{id}` | `{ name }` | 200 `DishCategoryResponse` | 400; 404 |
| `POST /api/menu/dish-categories/{id}/deactivate`, `/activate` | | 200 `DishCategoryResponse` | 404 |

`DishCategoryResponse { id, code, name, status: "ACTIVE" | "INACTIVE" }`.

Món:

| Phương thức, đường dẫn | Request | Response | Lỗi |
|---|---|---|---|
| `GET /api/menu/dishes?categoryId=&status=` | | 200 `DishResponse[]` sắp theo mã | |
| `POST /api/menu/dishes` | `DishRequest` | 201 `DishResponse` | 400 lỗi theo ô; 400 câu 4a.1 khi không có nhóm và `confirmNoCategory` khác `true`; 400 "Nhóm món <tên> đã ngừng dùng."; 404 nhóm không thuộc nhà cung cấp; 409 "Mã món đã tồn tại." (`errors.code`) |
| `PUT /api/menu/dishes/{id}` | `DishRequest` (bỏ qua `code`) | 200 `DishResponse` | Như trên trừ mã trùng; 409 câu 3a.2.1 với thuộc tính `usage` (`DishUsage`) cho nhóm bị bỏ đầu tiên đang được dùng; 404 |
| `POST /api/menu/dishes/{id}/deactivate` | | 200 `{ dish: DishResponse, usage: DishUsage }` (chỗ dùng mọi nhóm, ô từ hôm nay) | 404 |
| `POST /api/menu/dishes/{id}/activate` | | 200 `DishResponse` | 404 |
| `DELETE /api/menu/dishes/{id}` | | 204 | 409 câu 3d.2.1 nếu có `menu_cell.dish_id` (mọi ngày); 409 câu món mặc định nếu có `default_dish.dish_id`; 404 |
| `POST /api/menu/dishes/{id}/image` (multipart `file`) | | 200 `DishResponse` | 400 "Chỉ chấp nhận ảnh JPG, PNG, tối đa 5 MB."; 404 |
| `GET /api/menu/dishes/{id}/image` | | 200 ảnh (`nosniff`, đúng `Content-Type`) | 404 "Không tìm thấy file." |

- `DishRequest { code, name, description?, categoryIds: number[], confirmNoCategory?: boolean }`. Nhóm đã ngừng dùng chỉ được giữ nếu món đã có, không được thêm mới.
- `DishResponse { id, code, name, description, hasImage, status, categories: DishCategoryResponse[] }`.
- `DishUsage { cells: [{ serviceDate, mealTypeName, packageCode, structureItemName }], defaults: [{ servingMenuName, packageCode, structureItemName }] }`.

Dữ liệu: migration V9 thêm `CREATE UNIQUE INDEX ux_dish_supplier_code ON dish (supplier_id, code)`; đổi cột `dish.image_url` thành `image_file_key` (khóa lưu trữ của `FileStorage`, cùng cách đặt tên với `supplier.avatar_file_key` ở V8), sửa cả `domain_model.py`. `dish_category` đã có chỉ mục duy nhất ở V6, bộ mặc định đã khởi tạo khi đăng ký (V6).
