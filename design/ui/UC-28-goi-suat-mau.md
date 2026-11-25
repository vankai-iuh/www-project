# Thiết kế giao diện: UC-28 Thiết lập gói suất mẫu và cơ cấu suất

> **Cập nhật 25/11/2026 (Q-91).** Mã gói do hệ thống cấp khi lưu (G00001), không nhập và không sửa được; không còn luồng 3a.2.1 và 12.4. Hộp thoại và trình soạn hiện "Mã gói được cấp khi lưu." khi thêm mới và ô mã chỉ đọc khi sửa. Danh sách sắp theo thứ tự tạo. Các mục nói về nhập mã, định dạng mã, mã trùng bên dưới không còn áp dụng.

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1), phần còn lại của đợt 3 (UC-25 đã xong, thiết kế ở `UC-25-ngan-hang-mon.md`). Viết ngày 20/11/2026 theo đặc tả UC-28 (BR-28.1 đến BR-28.11), `docs/dev-guides/uc-28-goi-suat-co-cau.md` và hợp đồng API ở mục 9. Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 20/11/2026, chốt mục 8 như đề xuất, riêng mục 4 chọn quản lý đầy đủ danh mục cơ cấu món.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn |
|---|---|---|---|
| Danh sách gói suất mẫu | `/supplier/packages` | `SUPPLIER_ADMIN` | UC-28 bước 1, 2; luồng 3b, 3c |
| Thêm gói | `/supplier/packages/new` | `SUPPLIER_ADMIN` | UC-28 bước 3 đến 12; luồng 8a, 9a |
| Sửa gói | `/supplier/packages/:id` | `SUPPLIER_ADMIN` | UC-28 luồng 3a |
| Ngân hàng món, thẻ "Cơ cấu món" | `/supplier/dishes?tab=structure-items` | `SUPPLIER_ADMIN` | UC-28 luồng 8a, BR-28.9 |

Nhà cung cấp chưa xác minh vẫn vào được (sitemap mục 7, BR-02.4). Mục menu "Món và gói suất" có sẵn sáng cho cả `/supplier/dishes` và `/supplier/packages`. Đầu hai trang có một hàng liên kết "Ngân hàng món" và "Gói suất mẫu" để chuyển qua lại (mục 8, đề xuất 6).

## 2. Luồng thao tác

Luồng chính:

1. Nhà cung cấp bấm "Gói suất mẫu".
2. Trang hiện danh sách gói sắp theo mã: mã, tên, cơ cấu tóm tắt (mỗi phần một dòng, ví dụ "Phần mặn: Món mặn (Chọn 1 trong 2), Cơm (Đi kèm), Canh (Đi kèm)"), giá mẫu (hiện "Chưa có giá mẫu" cho tới UC-16), trạng thái. Ô lọc Trạng thái (Tất cả, Đang dùng, Ngừng dùng).
3. Bấm "Thêm gói": mở trang trình soạn với ô Mã gói, Tên gói và một phần trống.
4. Trong mỗi phần: ô Tên phần, nút "Thêm nhóm món". Mỗi nhóm món có ô chọn Nhóm món (chỉ nhóm đang dùng, nhóm đã có trong phần bị ẩn), ô chọn Loại món (Món chính, Món phụ; nhóm đầu tiên của phần mặc định Món chính, các nhóm sau mặc định Món phụ), danh sách ô đánh dấu các cơ cấu món đang dùng của nhóm, ô Số lượng chọn (mặc định 1) và dòng nghĩa của số lượng chọn ngay bên cạnh ("Chọn 1 trong 2", "Đi kèm cả 2", "Đi kèm").
5. Cơ cấu món đã được chọn ở một nhóm khác của gói thì vẫn hiện nhưng bị khóa, kèm chữ "(đã dùng ở <tên phần>)" (BR-28.7).
6. Bên phải (điện thoại: phía dưới) là cây tóm tắt cập nhật theo từng thay đổi: phần, nhóm món kèm loại và nghĩa, cơ cấu món (bước 10).
7. Bấm "Lưu": kiểm ở trình duyệt theo mục 4; đạt thì gửi, thành công thì thông báo ngắn "Đã lưu gói <tên gói> (<mã gói>)." và quay về danh sách.

Luồng thay thế:

- 3a Sửa: bấm tên gói hoặc nút "Sửa" mở trình soạn với dữ liệu sẵn. Mã gói sửa được khi gói chưa được dùng trong bảng giá; đã dùng thì ô Mã chỉ đọc kèm câu "Mã gói đã được dùng trong bảng giá nên không sửa được.". Nhóm món, cơ cấu món đã ngừng dùng mà gói đang có thì vẫn hiện, đánh dấu sẵn, kèm chữ "(ngừng dùng)"; bỏ được nhưng không chọn lại được (như UC-25).
- 3b Xóa: nút "Xóa" mở hộp thoại xác nhận "Xóa gói <tên gói> (<mã gói>)? Mã gói sẽ không dùng lại được."; thành công: "Đã xóa gói <tên gói> (<mã gói>).".
- 3c Ngừng dùng: nút "Ngừng dùng" trên gói đang dùng, không cần xác nhận; thông báo ngắn "Đã ngừng dùng gói <tên gói>.". Gói ngừng dùng có nút "Dùng lại" (mục 8, đề xuất 3), thông báo "Đã dùng lại gói <tên gói>.".
- 8a Thêm cơ cấu món: dưới danh sách ô đánh dấu của nhóm có nút "Thêm cơ cấu món", mở ô nhập nội dòng điền sẵn tên gợi ý "<tên nhóm món> <số kế tiếp>" (ví dụ "Món mặn 3"), nút "Thêm" và "Hủy". Tạo xong thì cơ cấu món mới được đánh dấu sẵn trong nhóm.
- 9a Thêm cơ cấu món vào nhóm đã lưu: khi sửa gói, nếu số cơ cấu món của một nhóm đã lưu thay đổi làm đổi nghĩa của số lượng chọn, dưới nhóm hiện khung vàng nhạt "Số lượng chọn <n>: đổi từ <nghĩa cũ> thành <nghĩa mới>" với hai nút "Giữ" (đóng khung) và "Đổi" (đưa con trỏ vào ô Số lượng chọn). Khung không chặn việc lưu; lưu khi chưa trả lời coi như giữ (mục 8, đề xuất 5).

Thẻ "Cơ cấu món" (trang ngân hàng món, BR-28.9):

- Danh sách sắp theo nhóm món rồi theo thứ tự tạo: tên hiển thị, nhóm món, trạng thái, thao tác. Ô lọc Nhóm món và Trạng thái như thẻ "Món".
- "Thêm cơ cấu món" mở hộp thoại Nhóm món (chỉ nhóm đang dùng), Tên hiển thị (điền sẵn tên gợi ý khi đã chọn nhóm); thành công: "Đã thêm cơ cấu món <tên>.".
- "Đổi tên" (chỉ mục đang dùng; mục đã ngừng không được dùng cho nghĩa khác nên không đổi tên): "Đã cập nhật cơ cấu món <tên>.". Đổi tên không ảnh hưởng việc khớp dòng.
- "Ngừng dùng", "Dùng lại", không cần xác nhận: "Đã ngừng dùng cơ cấu món <tên>.", "Đã dùng lại cơ cấu món <tên>.".
- "Xóa" mở hộp thoại "Xóa cơ cấu món <tên>?"; thành công: "Đã xóa cơ cấu món <tên>.".
- Dưới tiêu đề thẻ có ghi chú: "Mỗi cơ cấu món trong gói là một dòng trên thực đơn tuần. Cơ cấu món đã dùng trong gói chỉ ngừng dùng được, không xóa."

Ngoại lệ:

| Ngoại lệ | Câu thông báo | Hiển thị |
|---|---|---|
| Xóa cơ cấu món đã dùng trong gói, món mặc định hoặc thực đơn tuần | "Cơ cấu món đã được dùng trong gói suất nên không xóa được. Bạn có thể chọn Ngừng dùng." | Câu trong hộp thoại xác nhận, nút "Xóa" bị khóa, thêm nút "Ngừng dùng" |
| Đổi tên cơ cấu món đã ngừng dùng (gửi API trực tiếp) | "Cơ cấu món <tên> đã ngừng dùng." | Câu chung trong hộp thoại |
| 3a.2.1 Sửa mã gói đã dùng trong bảng giá (gửi API trực tiếp) | "Mã gói đã được dùng trong bảng giá nên không sửa được." | Dưới ô Mã gói |
| 3b.2.1 Xóa gói đã có trong bảng giá | "Gói đã được dùng trong bảng giá nên không xóa được. Bạn có thể chọn Ngừng dùng." | Câu trong hộp thoại xác nhận, nút "Xóa" bị khóa, thêm nút "Ngừng dùng" |
| 12.1 Phần không có hoặc có hơn một nhóm Món chính | "Mỗi phần cần đúng một nhóm Món chính." | Dưới tên phần đó |
| 12.2 Nhóm không có cơ cấu món, nhóm lặp trong phần, cơ cấu món lặp trong gói | "Mỗi nhóm món cần ít nhất một cơ cấu món; nhóm món và cơ cấu món không được lặp lại." | Dưới nhóm món đó |
| 12.3 Số lượng chọn ngoài khoảng 1 tới k | "Số lượng chọn phải từ 1 tới số cơ cấu món của nhóm." | Dưới ô Số lượng chọn |
| 12.4 Mã gói trùng, kể cả mã của gói đã xóa | "Mã gói đã tồn tại." | Dưới ô Mã gói |
| Gói chưa có phần nào | "Gói cần ít nhất một phần." | Câu chung ở đầu trình soạn |
| BR-28.3 Cơ cấu món không thuộc nhóm (gửi API trực tiếp) | "Cơ cấu món <tên> không thuộc nhóm món <tên nhóm>." | Dưới nhóm món đó |
| Thêm mới nhóm hoặc cơ cấu món đã ngừng dùng (gửi API trực tiếp) | "Nhóm món <tên nhóm> đã ngừng dùng."; "Cơ cấu món <tên> đã ngừng dùng." | Dưới nhóm món đó |
| 8a Tên cơ cấu món trùng trong nhóm | "Tên cơ cấu món đã tồn tại trong nhóm." | Dưới ô nhập nội dòng |
| Rời trình soạn khi có thay đổi chưa lưu | "Bạn có thay đổi chưa lưu. Rời trang?" | Hộp thoại xác nhận |

Có lỗi khi lưu thì trình soạn cuộn tới lỗi đầu tiên; dữ liệu đang nhập giữ nguyên.

## 3. Bố cục

```
Máy tính (1280), trình soạn
+--------------------------------------------------------------------------+
| [Ngân hàng món] [Gói suất mẫu]                                           |
| Thêm gói suất mẫu                                                        |
| Mã gói [G00001      ]  Tên gói [Suất thường            ]                    |
| +--------------------------------------------+  +----------------------+ |
| | Phần [Phần mặn          ]       [Xóa phần] |  | Cơ cấu suất          | |
| | +----------------------------------------+ |  | G00001 Suất thường      | |
| | | Nhóm [Món mặn v] Loại [Món chính v] [x]| |  |  Phần mặn            | |
| | | [x] Món mặn 1  [x] Món mặn 2           | |  |   Món mặn, chính,    | |
| | | [ ] Món mặn 3  + Thêm cơ cấu món       | |  |   Chọn 1 trong 2     | |
| | | Số lượng chọn [1]  Chọn 1 trong 2      | |  |    Món mặn 1         | |
| | +----------------------------------------+ |  |    Món mặn 2         | |
| | | Nhóm [Cơm v]     Loại [Món phụ v]   [x]| |  |   Cơm, phụ, Đi kèm   | |
| | | [x] Cơm 1        + Thêm cơ cấu món     | |  |    Cơm 1             | |
| | | Số lượng chọn [1]  Đi kèm              | |  |  Phần chay           | |
| | +----------------------------------------+ |  |   ...                | |
| | [+ Thêm nhóm món]                          |  +----------------------+ |
| +--------------------------------------------+                           |
| [+ Thêm phần]                                                            |
|                                              [Hủy]  [Lưu]                |
+--------------------------------------------------------------------------+
```

- Máy tính: trình soạn chiếm hai phần ba bên trái, cây tóm tắt bên phải dính khi cuộn. Danh sách gói là bảng; cột cơ cấu tóm tắt xuống dòng theo phần; nút thao tác ở cột cuối.
- Điện thoại (375): một cột; mỗi phần là một thẻ, mỗi nhóm món là một khối viền trong thẻ, ô chọn Nhóm và Loại xếp dọc; cây tóm tắt nằm cuối trang dưới tiêu đề "Cơ cấu suất". Nút "Lưu", "Hủy" ở thanh dính dưới cùng (trên thanh tab). Danh sách gói là thẻ: mã và tên, trạng thái, cơ cấu tóm tắt, hàng nút bên dưới.
- Ô Số lượng chọn là ô số rộng nhỏ (tối đa bằng số cơ cấu món đang đánh dấu); dòng nghĩa đứng ngay bên phải ô.

## 4. Biểu mẫu

| Ô | Kiểu nhập | Kiểm |
|---|---|---|
| Mã gói | Chữ, tự đổi sang chữ hoa, tối đa 20 | Bắt buộc: "Vui lòng nhập mã gói."; định dạng: "Mã chỉ gồm chữ cái không dấu, chữ số, dấu gạch dưới, tối đa 20 ký tự." |
| Tên gói | Chữ, tối đa 255 | Bắt buộc: "Vui lòng nhập tên gói." |
| Tên phần | Chữ, tối đa 100 | Bắt buộc: "Vui lòng nhập tên phần." |
| Nhóm món | Chọn một | Bắt buộc: "Vui lòng chọn nhóm món." |
| Loại món | Món chính, Món phụ | Bắt buộc; kiểm 12.1 theo phần |
| Cơ cấu món | Chọn nhiều | Kiểm 12.2 |
| Số lượng chọn | Số nguyên | Kiểm 12.3 |
| Tên cơ cấu món (8a) | Chữ, tối đa 100 | Bắt buộc: "Vui lòng nhập tên cơ cấu món." |

Trình duyệt kiểm đủ các câu 12.1 đến 12.3 trước khi gửi (cùng câu với backend); backend kiểm lại toàn bộ.

## 5. Trạng thái

| Trạng thái | Hiển thị |
|---|---|
| Đang tải | "Đang tải…" |
| Lỗi tải | Câu lỗi trong ô nền đỏ nhạt |
| Chưa có gói | "Chưa có gói suất mẫu nào. Bấm Thêm gói để bắt đầu." |
| Lọc không ra gói | "Không có gói phù hợp với bộ lọc." |
| Nhóm món chưa có cơ cấu món đang dùng | "Nhóm chưa có cơ cấu món. Bấm Thêm cơ cấu món." trong khối nhóm |
| Đang lưu, đang đổi trạng thái | Nút tương ứng bị khóa |

## 6. Trang tổng quan nhà cung cấp

Không thêm ô (sitemap mục 5.3 không có ô của UC-28).

## 7. Kiểm thử giao diện

- Vitest: `quantityMeaning` (n = 1, k = 2 ra "Chọn 1 trong 2"; n = 2, k = 2 ra "Đi kèm cả 2"; n = 1, k = 1 ra "Đi kèm"); schema Zod của trình soạn ra đúng câu 12.1, 12.2, 12.3, câu thiếu phần; lỗi 400 có `errors` theo đường dẫn gắn đúng vào phần, nhóm; khung 9a hiện khi sửa gói đã lưu và thêm cơ cấu món.
- Playwright (hai cỡ màn hình): nhà cung cấp mới tạo gói G00001 hai phần (Phần mặn: Món mặn chính chọn 1 trong 2, Cơm, Canh; Phần chay: Món chay chính), thêm cơ cấu món mới bằng 8a, lưu và thấy cơ cấu tóm tắt trên danh sách; tạo gói trùng mã ra câu 12.4; phần không có Món chính ra câu 12.1; sửa tên gói; ngừng dùng rồi dùng lại; xóa gói rồi tạo gói mới cùng mã ra câu 12.4. Thẻ "Cơ cấu món": thêm, đổi tên, ngừng dùng rồi dùng lại; xóa cơ cấu món đang dùng trong gói ra câu chặn, xóa mục chưa dùng được. Thêm `/supplier/packages` và `/supplier/packages/new` vào `responsive.spec.ts`.

## 8. Đã chốt (20/11/2026)

1. Mã gói: cùng quy tắc với mã món (chữ hoa, `A-Z`, `0-9`, `_`, tối đa 20). Khác mã món, mã gói sửa được khi gói chưa được dùng trong bảng giá, vì đặc tả luồng 3a cho sửa.
2. Xóa gói: không xóa hẳn mà ghi thời điểm xóa (cột mới `meal_package.deleted_at`), ẩn khỏi mọi danh sách, để giữ mã và chặn tái sử dụng (BR-28.7, BR-28.11). Gói chưa dùng trong bảng giá mới xóa được; tới UC-16 mới có chỗ dùng nên hiện tại mọi gói đều xóa được.
3. Gói ngừng dùng có thêm nút "Dùng lại" (đặc tả chỉ có ngừng dùng), như nhóm món ở UC-25.
4. Danh mục cơ cấu món: tạo mới trong trình soạn (luồng 8a, tên gợi ý "<tên nhóm> <số kế tiếp>", tên không trùng trong nhóm) và quản lý đầy đủ ở thẻ "Cơ cấu món" của trang ngân hàng món (thêm, đổi tên, ngừng dùng, dùng lại, xóa mục chưa dùng; BR-28.9). Xóa gói (mục 2) xóa luôn cây cơ cấu của gói, nên cơ cấu món chỉ dùng trong gói đã xóa thì xóa được.
5. Luồng 9a làm thành khung báo nội dòng không chặn, chỉ hiện khi sửa nhóm đã lưu, thay cho hộp thoại hỏi mỗi lần đánh dấu (khi tạo gói mới, đánh dấu liên tiếp nhiều cơ cấu món mà mỗi lần hiện hộp thoại thì rất phiền).
6. Điều hướng: không thêm mục menu (sitemap mục 6 chỉ có "Món và gói suất"); thêm hàng liên kết "Ngân hàng món", "Gói suất mẫu" ở đầu hai trang.
7. Thứ tự phần, nhóm, cơ cấu món theo thứ tự nhập, không kéo thả. Không phân trang danh sách gói. `shortcut`: thêm kéo thả, phân trang khi nhóm cần.
8. Các câu mới: thông báo ngắn ở mục 2, câu kiểm ở mục 4, "Gói cần ít nhất một phần.", câu BR-28.3, câu ngừng dùng của cơ cấu món, câu tên cơ cấu món trùng, câu rời trang.

## 9. Hợp đồng API

Đường dẫn theo `design/api.md`; thêm vào `SecurityConfig` quy tắc `/api/menu/packages/**`, `/api/menu/structure-items/**` chỉ cho `SUPPLIER_ADMIN`. Mọi endpoint lấy nhà cung cấp từ người đăng nhập; gói, nhóm món, cơ cấu món của nhà cung cấp khác (hoặc gói đã xóa) trả 404 "Không tìm thấy gói suất.", "Không tìm thấy nhóm món.", "Không tìm thấy cơ cấu món.". Lỗi trả `ProblemDetail` như UC-25 (`detail` là câu thông báo, `errors` là lỗi theo ô hoặc theo đường dẫn).

Gói suất mẫu:

| Phương thức, đường dẫn | Request | Response | Lỗi |
|---|---|---|---|
| `GET /api/menu/packages?status=` | | 200 `PackageSummary[]` sắp theo mã, bỏ gói đã xóa | |
| `GET /api/menu/packages/{id}` | | 200 `PackageResponse` | 404 |
| `POST /api/menu/packages` | `PackageRequest` | 201 `PackageResponse` | 400 lỗi theo ô (mục 4); 400 lỗi cơ cấu (mục 2) với `errors` theo đường dẫn; 404 nhóm hoặc cơ cấu món không thuộc nhà cung cấp; 409 "Mã gói đã tồn tại." (`errors.code`) |
| `PUT /api/menu/packages/{id}` | `PackageRequest` | 200 `PackageResponse` | Như trên; 409 câu 3a.2.1 (`errors.code`) khi đổi mã gói đã dùng trong bảng giá; 404 |
| `DELETE /api/menu/packages/{id}` | | 204 | 409 câu 3b.2.1; 404 |
| `POST /api/menu/packages/{id}/deactivate`, `/activate` | | 200 `PackageResponse` | 404 |

- `PackageRequest { code, name, portions: [{ name, groups: [{ dishCategoryId, role: "MAIN" | "SIDE", selectionQuantity, structureItemIds: number[] }] }] }`.
- `PackageResponse { id, code, name, status: "ACTIVE" | "INACTIVE", usedInPriceList, samplePrice: number | null, portions: [{ id, name, groups: [{ id, dishCategoryId, categoryName, categoryStatus, role, selectionQuantity, items: [{ id, displayName, status }] }] }] }`.
- `PackageSummary`: như `PackageResponse` nhưng mỗi nhóm thay `items` bằng `itemCount` (frontend tự tính nghĩa số lượng chọn).
- Đường dẫn trong `errors`: `portions` (thiếu phần), `portions[i]` (12.1), `portions[i].groups[j]` (12.2, BR-28.3, ngừng dùng), `portions[i].groups[j].selectionQuantity` (12.3), `portions[i].name`, `portions[i].groups[j].dishCategoryId` (thiếu ô). `detail` là câu của lỗi đầu tiên theo thứ tự 12.1, 12.2, BR-28.3, 12.3.
- `usedInPriceList`: có dòng `template_price_item` của gói, hoặc có bản chép (`meal_package.price_list_package_id` có giá trị) cùng mã thuộc bảng giá của nhà cung cấp này (qua `price_list_version.partnership_id`). `samplePrice` lấy từ `template_price_item`; cả hai luôn là `false`, `null` cho tới UC-16.
- Nhóm món, cơ cấu món đã ngừng dùng chỉ được giữ nếu gói đã có trong lần lưu trước, không được thêm mới.
- Xóa gói: ghi `deleted_at` và xóa cây cơ cấu (phần, nhóm, `portion_item`) của gói; giữ dòng `meal_package` để chặn tái sử dụng mã.
- Sửa gói: xóa toàn bộ phần cũ rồi tạo lại theo request (bảng giá giữ bản chép riêng, Q-84; danh tính dòng là cặp mã gói, cơ cấu món, BR-28.7). Phần, nhóm trả về theo thứ tự trong request (id tăng dần); cơ cấu món trong nhóm theo id của cơ cấu món, vì `portion_item` không có cột thứ tự.
- Ghi thêm khi dựng: `selectionQuantity` không gửi thì mặc định 1; mỗi danh sách (phần, nhóm, cơ cấu món) tối đa 50 phần tử; Loại món thiếu trả "Giá trị không hợp lệ." ở `portions[i].groups[j].role`; kiểm mã trùng (409) chạy trước kiểm cơ cấu (400); lỗi ngừng dùng xếp sau BR-28.3, trước 12.3 khi chọn `detail`.

Danh mục cơ cấu món:

| Phương thức, đường dẫn | Request | Response | Lỗi |
|---|---|---|---|
| `GET /api/menu/structure-items?categoryId=&status=` | | 200 `StructureItemResponse[]` sắp theo id | 404 nhóm |
| `POST /api/menu/structure-items` | `{ dishCategoryId, displayName }` | 201 `StructureItemResponse` | 400 "Vui lòng nhập tên cơ cấu món."; 400 "Nhóm món <tên nhóm> đã ngừng dùng."; 404 nhóm; 409 "Tên cơ cấu món đã tồn tại trong nhóm." (`errors.displayName`) |
| `PUT /api/menu/structure-items/{id}` | `{ displayName }` | 200 `StructureItemResponse` | 400 như trên; 400 "Cơ cấu món <tên> đã ngừng dùng."; 404; 409 tên trùng |
| `POST /api/menu/structure-items/{id}/deactivate`, `/activate` | | 200 `StructureItemResponse` | 404 |
| `DELETE /api/menu/structure-items/{id}` | | 204 | 409 "Cơ cấu món đã được dùng trong gói suất nên không xóa được. Bạn có thể chọn Ngừng dùng." nếu có `portion_item`, `default_dish` hoặc `menu_cell` trỏ tới; 404 |

`StructureItemResponse { id, dishCategoryId, categoryName, displayName, status }`. `categoryId` không truyền thì trả mọi cơ cấu món của nhà cung cấp, sắp theo mã nhóm rồi id. Nhà cung cấp lấy qua `dish_structure_item.dish_category_id` tới `dish_category.supplier_id` (bảng không có `supplier_id`).

Dữ liệu (migration V10):

- `ALTER TABLE meal_package ADD COLUMN deleted_at TIMESTAMPTZ;`
- `CREATE UNIQUE INDEX ux_meal_package_supplier_code ON meal_package (supplier_id, code) WHERE supplier_id IS NOT NULL;` (gồm cả gói đã xóa, bản chép trong bảng giá không có `supplier_id` nên không tính).
- `CREATE UNIQUE INDEX ux_dish_structure_item_category_name ON dish_structure_item (dish_category_id, lower(display_name));`
- `CREATE UNIQUE INDEX ux_portion_dish_group_portion_category ON portion_dish_group (portion_id, dish_category_id);`
- `ALTER TABLE portion_dish_group ADD CONSTRAINT ck_portion_dish_group_quantity CHECK (selection_quantity >= 1);`
- Sửa `design/tools/domain_model.py`, `design/database/schema.sql` theo cột mới.
