# Thiết kế giao diện đợt 6: Ca ăn, thực đơn phục vụ và thực đơn tuần

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1) cho đợt 6 của `sitemap-va-phan-quyen.md` mục 5.2, chế độ một phiên (ADR-008 cập nhật 25/11/2026). Viết ngày 25/11/2026 theo đặc tả UC-26, UC-27, UC-29 trong `analysis/uc/uc-specs.md`, Q-80 trong `analysis/scenario.md` và các hàm chờ nối của đợt 5 (`PriceListService.droppedPackages`, `afterOpenShifts`, `updateWeeklyMenus`). Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 25/11/2026, chốt mục 8 như đề xuất.

Đợt chia hai lượt nối tiếp: lượt 6a gồm mục 2, 3 (ca ăn, thực đơn phục vụ); lượt 6b gồm mục 4, 5 (thực đơn tuần, nối ba hàm của bảng giá).

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn | Lượt |
|---|---|---|---|---|
| Khung thực đơn của hợp đồng (ca và thực đơn phục vụ) | `/supplier/contracts/:id/setup` | `SUPPLIER_ADMIN` | UC-26, UC-27 bước 1, luồng 3a | 6a |
| Thêm thực đơn phục vụ | `/supplier/shifts/:shiftId/serving-menus/new` | `SUPPLIER_ADMIN` | UC-27 bước 1 đến 6 | 6a |
| Sửa thực đơn phục vụ | `/supplier/serving-menus/:id` | `SUPPLIER_ADMIN` | UC-27 luồng 3a | 6a |
| Thực đơn tuần (chọn hợp đồng và tuần) | `/supplier/weekly-menus` | `SUPPLIER_ADMIN` | UC-29 bước 1, luồng 1a | 6b |
| Lưới thực đơn tuần | `/supplier/weekly-menus/:id` | `SUPPLIER_ADMIN` | UC-29 bước 3 đến 7, luồng 4a, 4b, 5a | 6b |

Menu và liên kết:

- Mục "Thực đơn tuần" của nhà cung cấp (đang là trang chờ `todo`) trỏ `/supplier/weekly-menus`, sáng cả ở `/supplier/shifts`, `/supplier/serving-menus`. Trang `/supplier/contracts/:id/setup` nằm dưới tiền tố hợp đồng nên mục "Hợp đồng và bảng giá" sáng (mục 11).
- Trang hợp đồng `/supplier/contracts/:id` ở trạng thái `CONFIRMED`, `ACTIVE`, `TERMINATING` có thêm hai nút "Khung thực đơn" và "Thực đơn tuần" (mở `/supplier/weekly-menus?contractId=`).
- Đầu ba trang khung thực đơn có đường dẫn quay lại: "Hợp đồng <số> · <tên doanh nghiệp>".

Nhãn trạng thái thực đơn tuần: `DRAFT` "Nháp", `PUBLISHED` "Đã công bố".

Cách hiển thị mốc giờ: giờ kèm ngày tương đối, vd "14:00 ngày hôm trước", "09:00", "11:15". Tuần hiển thị "Tuần 44/2026 (26/10/2026 đến 01/11/2026)" theo ISO 8601 (BR-29.1).

## 2. UC-26 Ca ăn (trang khung thực đơn, 6a)

Bố cục trang `/supplier/contracts/:id/setup`:

- Đầu trang: số hợp đồng, tên doanh nghiệp, thời hạn, trạng thái hợp đồng; khối "Phạm vi hợp đồng" liệt kê từng loại bữa kèm ngày phục vụ (vd "Trưa: Thứ Hai đến Thứ Bảy").
- Nút "Thêm ca" (ẩn khi mọi loại bữa trong phạm vi đã có ca).
- Mỗi ca là một thẻ: tên loại bữa, ba mốc giờ, "Ngày phục vụ của ca" (hợp các ngày áp dụng, BR-26.4; chưa có thì "Chưa có thực đơn phục vụ, ca chưa mở đặt món"), nút "Sửa giờ", "Xóa", và danh sách thực đơn phục vụ của ca (mục 3) kèm nút "Thêm thực đơn phục vụ".
- Trống: "Hợp đồng chưa có ca nào. Bấm Thêm ca để bắt đầu."
- Hợp đồng chưa được doanh nghiệp xác nhận hoặc đã kết thúc: trang chỉ hiện khung báo câu lỗi mục 6.1, không có nút.

Hộp thoại "Thêm ca" và "Sửa giờ":

| Trường | Kiểu | Ràng buộc |
|---|---|---|
| Loại bữa | Chọn | Chỉ loại bữa trong phạm vi hợp đồng chưa có ca (BR-26.2). Khi sửa thì khóa |
| Giờ mở đặt món | Giờ và chọn ngày "Ngày hôm trước" hoặc "Ngày phục vụ" | Bắt buộc |
| Giờ đóng đặt món | Như trên | Bắt buộc |
| Giờ giao dự kiến | Giờ (trong ngày phục vụ) | Bắt buộc |

- Chọn loại bữa thì điền giờ mẫu của loại bữa (BR-26.10). Ngày của giờ mẫu suy ra: giờ mở hoặc giờ đóng muộn hơn hoặc bằng giờ giao thì là ngày hôm trước (vd Trưa mở 14:00, giao 11:15 thì mở 14:00 ngày hôm trước).
- Kiểm phía giao diện cùng câu với backend: thứ tự (câu 6.1). Câu 6.2 chỉ xảy ra khi request sai dạng nên chỉ có ở backend.
- Lưu thành công: câu bước 6 khi ca chưa có thực đơn phục vụ; khi đã có thì "Đã lưu ca <loại bữa>." Sửa giờ hiện thêm dòng chú thích dưới nút: "Các tuần đã khởi tạo không đổi cho tới khi bạn dùng Cập nhật cấu hình mới nhất." (luồng 3a, BR-26.8).
- "Xóa" mở `ConfirmDialog` "Xóa ca <loại bữa> cùng các thực đơn phục vụ của ca?"; ca đã có trong thực đơn tuần thì lỗi câu 3b.2.1.

## 3. UC-27 Thực đơn phục vụ (6a)

Trong thẻ ca, mỗi thực đơn phục vụ một dòng: tên, mã gói, tên gói, giá hiện hành (hoặc "Gói có hiệu lực từ <ngày>"), ngày áp dụng, số cơ cấu món có món mặc định trên tổng số (vd "Món mặc định 5/8"). Bấm dòng mở trang sửa.

Trang thêm `/supplier/shifts/:shiftId/serving-menus/new`:

1. Chọn gói (bước 2): danh sách thẻ hoặc ô chọn gồm mã gói, tên gói, giá hiện hành; gói chỉ có ở phiên bản chưa tới ngày hiệu lực thì ghi "Gói có hiệu lực từ <ngày>" (BR-27.7); gói đã gắn trong ca bị ẩn. Hết gói thì trang chỉ hiện câu 2.1 và nút quay lại.
2. Tên thực đơn phục vụ (bắt buộc, tối đa 100 ký tự), điền sẵn tên gói.
3. Ngày áp dụng: bảy ô chọn Thứ Hai đến Chủ Nhật; ngày ngoài phạm vi của loại bữa bị khóa (BR-27.3). Không chọn ngày nào thì câu 6.1.
4. Cây cơ cấu suất (bước 4) theo bố cục cây tóm tắt của `PackageEditor`: phần, nhóm món kèm loại (Món chính, Món phụ) và "chọn n", mỗi cơ cấu món một dòng có ô chọn "Món mặc định" (tùy chọn, chỉ món `ACTIVE` thuộc nhóm món của dòng, BR-27.5). Ô chọn có mục "Không có món mặc định".
5. Nút "Lưu" và "Hủy". Lưu xong quay lại trang khung, `toast` "Đã lưu thực đơn phục vụ <tên>."

Trang sửa `/supplier/serving-menus/:id`: như trang thêm, gói bị khóa (đổi gói thì xóa và thêm mới); có nút "Xóa" (`ConfirmDialog`). Chú thích như mục 2: thay đổi áp dụng cho tuần khởi tạo sau, hoặc khi dùng "Cập nhật cấu hình mới nhất" (luồng 3a).

Cây cơ cấu lấy từ bản chép của gói trong phiên bản bảng giá áp dụng hôm nay; gói chưa có ở phiên bản đó thì lấy phiên bản `CONFIRMED` sớm nhất có gói. Món mặc định lưu theo cơ cấu món, nên dùng được cho mọi phiên bản có cơ cấu món đó.

## 4. UC-29 Thực đơn tuần (6b)

### 4.1. Chọn hợp đồng và tuần `/supplier/weekly-menus`

- Ô chọn hợp đồng: các hợp đồng `CONFIRMED`, `ACTIVE`, `TERMINATING`, nhãn "<số hợp đồng> · <tên doanh nghiệp>". Có `?contractId=` thì chọn sẵn. Không có hợp đồng nào: "Chưa có hợp đồng đã được doanh nghiệp xác nhận."
- Bảng các tuần đã khởi tạo của hợp đồng (mới nhất trên cùng): tuần, trạng thái, số ô còn trống, nút "Mở".
- Khối "Khởi tạo": chọn tuần bằng ô ngày (chọn ngày nào thì lấy Thứ Hai của tuần đó), hiện nhãn tuần; nút "Khởi tạo thực đơn tuần". Tuần đã có thì nút đổi thành "Mở thực đơn tuần" (luồng 1a).
- Khởi tạo xong mở lưới; nếu có thực đơn phục vụ bị bỏ qua ở một số ngày (BR-29.12) thì lưới hiện khung thông tin liệt kê từng dòng "<tên thực đơn phục vụ> ngày <dd/MM/yyyy>: gói không có trong bảng giá áp dụng ngày này."

### 4.2. Lưới tuần `/supplier/weekly-menus/:id`

- Đầu trang: nhãn tuần, hợp đồng, trạng thái, "Còn <n> ô chưa có món", nút "Cập nhật cấu hình mới nhất", "Công bố" (chỉ khi `DRAFT`).
- Hàng thẻ bảy ngày (cả hai cỡ màn hình), mỗi thẻ ghi thứ, ngày và số ô trống của ngày; ngày không có ca thì mờ, ghi "Không phục vụ". Mặc định chọn ngày đầu tiên còn ô trống.
- Nội dung một ngày: mỗi ca một khối (tên loại bữa, giờ mở; ngày đã tới giờ mở thì nhãn "Đã mở đặt món, không sửa được" và mọi ô khóa). Trong ca, mỗi thực đơn phục vụ một thẻ, chia phần, nhóm món ("Món chính, chọn 1"), mỗi cơ cấu món một dòng có ô chọn món. Ô trống có viền cảnh báo và chữ "Chưa có món".
- Đổi món lưu ngay từng ô (không có nút lưu chung); lỗi hiện dưới ô; cảnh báo 5a hiện `toast` cảnh báo và chữ vàng dưới ô.
- "Công bố" thiếu món thì khung lỗi câu 7.1 kèm danh sách ô ("<ngày> · <ca> · <thực đơn phục vụ> · <cơ cấu món>"), bấm một dòng chuyển tới ô đó.
- "Cập nhật cấu hình mới nhất" mở hộp thoại bản xem trước (luồng 4b): "Được thêm", "Bị gỡ", "Đổi giờ ca", "Số ô mất món"; không có gì thay đổi thì "Thực đơn tuần đã khớp cấu hình mới nhất." và chỉ có nút "Đóng"; có thì nút "Áp dụng".

## 5. Nối với bảng giá (6b)

Ba hàm chờ trong `PriceListService` (đợt 5 mục 8, đề xuất 7) được nối:

| Hàm | Quy tắc | Cách làm |
|---|---|---|
| `droppedPackages` | BR-16.13 | Gói có ở phiên bản đang áp dụng nhưng không có ở phiên bản gửi, và đang gắn với thực đơn phục vụ chưa xóa của một hợp đồng của cặp: trả `Dropped(mã gói, tên thực đơn phục vụ)` để hiện cảnh báo 5b sẵn có |
| `afterOpenShifts` | BR-17.3 | Ngày ca đã mở là `shift_day` thuộc thực đơn tuần đã công bố, `open_at` không sau hiện tại. Có ngày như vậy từ ngày hiệu lực trở đi thì ngày hiệu lực lùi sang ngày sau ngày muộn nhất trong số đó |
| `updateWeeklyMenus` | BR-17.5, BR-29.8 | Với mọi `shift_day` của các hợp đồng của cặp từ ngày hiệu lực trở đi mà chưa tới `open_at`: khớp lại ô theo (mã gói, cơ cấu món) với cơ cấu của phiên bản áp dụng ngày đó; ô còn dòng giữ món, dòng mới thêm ô trống (đúng BR-29.8, không điền món mặc định), dòng bị bỏ xóa ô; gói không còn trong phiên bản thì gỡ thực đơn phục vụ khỏi ngày đó. Sau đó email nhà cung cấp số ô cần điền |

## 6. Thông báo (email) và kiểm thử

Chỉ email qua `notification_outbox` như các đợt trước.

| Sự kiện | Người nhận | Tiêu đề |
|---|---|---|
| Công bố thực đơn tuần | Admin doanh nghiệp và nhân viên đang hoạt động của doanh nghiệp | "Thực đơn tuần <số tuần> của <tên NCC> đã được công bố." |
| Phiên bản đổi cơ cấu được xác nhận và thực đơn tuần có ô mới cần điền | Nhà cung cấp | "Bảng giá phiên bản <số> đổi cơ cấu: <n> ô thực đơn tuần cần điền" (kèm danh sách tuần) |

Kiểm thử chi tiết ở mục 9 (ma trận). Ảnh hai cỡ màn hình cho năm trang mới; thêm vào `e2e/responsive.spec.ts`.

## 7. Ngoài phạm vi đợt 6

| Việc | Quy tắc | Làm ở |
|---|---|---|
| Tác vụ mở ca: đặt cờ `opened`, lấp ô trống bằng món mặc định, ẩn dòng, báo NCC và Admin doanh nghiệp | BR-29.9, BR-29.5 | Đợt 7 (UC-32, UC-34). Đợt 6 coi "đã tới giờ mở" là `open_at` không sau hiện tại |
| Mở ca ngay khi công bố muộn | BR-29.5, UC-29 bước 7 | Đợt 7 |
| Email nhắc 17:00 Thứ Sáu khi chưa công bố, báo khi tới giờ mở mà chưa công bố | BR-29.4, BR-29.5 | Đợt 7, cùng tác vụ hẹn giờ |
| Liệt kê ô và thực đơn phục vụ đang dùng món vừa ngừng sử dụng | Q-80 (1) | Ghi `docs/backlog-loi-nho.md` |
| Email cho NCC và doanh nghiệp khi gói bị bỏ tới ngày hiệu lực | BR-16.13 vế sau | Ghi backlog; đợt 6 chỉ cảnh báo lúc gửi |

## 8. Cần xác nhận

| Số | Vấn đề | Đề xuất |
|---|---|---|
| 1 | Chia lượt | Hai lượt 6a, 6b như đầu file. Làm trong phiên này nếu ngữ cảnh còn đủ, không thì `/handoff` sau 6a |
| 2 | Ngày của giờ đóng | Thêm cột `close_day_offset` (bảng chỉ có `open_day_offset`); hai cột nhận `-1` (ngày hôm trước) hoặc `0` (ngày phục vụ) |
| 3 | Sửa ca không làm đổi các tuần đã khởi tạo (BR-26.8) | `shift_day` lưu bản chép ba mốc giờ `open_at`, `close_at`, `delivery_at` (timestamptz, giờ Việt Nam) lúc khởi tạo; "Cập nhật cấu hình mới nhất" cập nhật lại các mốc này cho ngày chưa mở. Đợt 7 dùng luôn `open_at`, `close_at` cho tác vụ mở và chốt |
| 4 | Xóa thực đơn phục vụ | Xóa mềm (`deleted_at`), để thực đơn tuần đã khởi tạo vẫn hiện tên tới khi "Cập nhật cấu hình mới nhất" gỡ đi. `menu_cell` thêm `serving_menu_id` để biết ô thuộc thực đơn phục vụ nào |
| 5 | Giá hiện hành trong danh sách gói | Đơn giá ở phiên bản áp dụng hôm nay (`PriceLookup.versionFor`); gói chỉ có ở phiên bản `CONFIRMED` chưa tới ngày thì ghi "Gói có hiệu lực từ <ngày>" và giá của phiên bản đó |
| 6 | Ô của ngày đã mở khi công bố | Câu 7.1 chỉ đếm ô của các ngày chưa tới giờ mở, vì ô của ngày đã mở không sửa được nữa (đợt 7 tác vụ mở ca lấp ô trống) |
| 7 | Lịch sử đổi món sau công bố (luồng 4a) | Bảng mới `menu_cell_history` (ô, món cũ, món mới, người đổi, thời điểm); chưa có màn hình xem, chỉ ghi |
| 8 | Ai nhận email công bố | Admin doanh nghiệp và mọi nhân viên đang hoạt động (đặc tả bước 7). Chuông thông báo ở UC-41 đợt 9 |
| 9 | Câu thông báo đặc tả không ghi | Đề xuất các câu ở mục 10 có đánh dấu "(đề xuất)" |
| 10 | Lưu ô | Lưu ngay từng ô (`PUT` một ô), không có khóa lạc quan cho ô; công bố khóa dòng `weekly_menu` |
| 11 | Phân trang | Không phân trang các danh sách của đợt này |

## 9. Ma trận kiểm thử

Mã ca `T6-xx` ghi trong `@DisplayName` của test backend hoặc tên test Vitest, Playwright để grep được. Loại: B tích hợp backend, V Vitest, E Playwright, R responsive.

### 9.1. UC-26 Ca ăn

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T6-01 | Thêm ca Trưa với giờ mẫu, hợp đồng `ACTIVE` | B, E | 201; câu "Đã lưu ca Trưa. Ca chưa có thực đơn phục vụ nên chưa mở đặt món." |
| T6-02 | Hợp đồng `CONFIRMED` và `TERMINATING` thêm được ca; `DRAFT`, `SENT`, `EXPIRED` bị chặn | B | 409 câu "Hợp đồng chưa được doanh nghiệp xác nhận hoặc đã kết thúc nên không thiết lập được khung thực đơn." (đề xuất) |
| T6-03 | Loại bữa ngoài phạm vi hợp đồng | B | 400 "Loại bữa không có trong phạm vi hợp đồng." (đề xuất) |
| T6-04 | Loại bữa đã có ca | B, E | 409 câu 4.1 "Hợp đồng đã có ca cho loại bữa này." |
| T6-05 | Giờ mở sau giờ đóng; giờ đóng sau giờ giao | B, V | 400 câu 6.1 "Giờ mở đặt món phải trước giờ đóng, và giờ đóng phải trước giờ giao." |
| T6-06 | `openDayOffset` hoặc `closeDayOffset` khác -1 và 0 | B | 400 câu 6.2 "Giờ giao phải nằm trong ngày phục vụ; giờ mở và giờ đóng đặt món phải từ 00:00 ngày hôm trước tới trước giờ giao." |
| T6-07 | Sửa giờ ca (luồng 3a) | B, E | 200, giờ mới; `shift_day` đã khởi tạo giữ giờ cũ |
| T6-08 | Xóa ca chưa dùng, kèm thực đơn phục vụ của ca | B, E | 204; ca và thực đơn phục vụ mất |
| T6-09 | Xóa ca đã có trong thực đơn tuần | B | 409 câu 3b.2.1 "Ca đã được dùng trong thực đơn tuần nên không xóa được." |
| T6-10 | Hàm suy ngày từ giờ mẫu (Trưa 14:00, 09:00, 11:15) | V | Mở ngày hôm trước, đóng ngày phục vụ |

### 9.2. UC-27 Thực đơn phục vụ

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T6-11 | Danh sách gói: gói của phiên bản `ACTIVE` có giá; gói chỉ ở phiên bản `CONFIRMED` tương lai có `effectiveFrom`; gói đã gắn trong ca bị ẩn | B | 200 đúng ba trường hợp |
| T6-12 | Mọi gói đã gắn trong ca | B, E | Danh sách rỗng, trang hiện câu 2.1 "Tất cả các gói đã có thực đơn phục vụ trong ca này." |
| T6-13 | Thêm thực đơn phục vụ có món mặc định cho một số dòng | B, E | 201; ngày phục vụ của ca cập nhật |
| T6-14 | Không chọn ngày áp dụng | B, V | 400 câu 6.1 "Vui lòng chọn ít nhất một ngày áp dụng." |
| T6-15 | Ngày áp dụng ngoài phạm vi loại bữa | B | 400 "Ngày áp dụng phải nằm trong ngày phục vụ của hợp đồng." (đề xuất) |
| T6-16 | Gói không có trong bảng giá đã xác nhận của hợp đồng | B | 400 "Gói không có trong bảng giá đã xác nhận của hợp đồng." (đề xuất) |
| T6-17 | Gói đã gắn trong ca (gửi trực tiếp API) | B | 409 "Gói này đã có thực đơn phục vụ trong ca." (đề xuất) |
| T6-18 | Món mặc định ngừng sử dụng, khác nhóm món của dòng, của nhà cung cấp khác, hoặc cơ cấu món không có trong gói | B | 400 "Món không thuộc nhóm món của dòng hoặc đã ngừng sử dụng." (đề xuất) |
| T6-19 | Sửa tên, ngày, món mặc định; xóa (xóa mềm) | B, E | 200; xóa xong không còn trong danh sách, ô thực đơn tuần cũ vẫn hiện tên |

### 9.3. UC-29 Thực đơn tuần

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T6-20 | Khởi tạo tuần trong thời hạn: chép ca, thực đơn phục vụ theo ngày áp dụng, cơ cấu theo phiên bản của từng ngày, điền món mặc định `ACTIVE` | B, E | 201 `DRAFT`; ô đúng (mã gói, cơ cấu món); món mặc định đã ngừng không được điền |
| T6-21 | Tuần có ngày ngoài thời hạn hợp đồng | B | Chỉ tạo các ngày trong thời hạn |
| T6-22 | Tuần hoàn toàn ngoài thời hạn | B | 409 câu 2.1 "Tuần này nằm ngoài thời hạn của hợp đồng đã xác nhận." |
| T6-23 | Chưa có ca hoặc thực đơn phục vụ | B, E | 409 câu 2.2 "Chưa có khung thực đơn. Vui lòng thiết lập ca và thực đơn phục vụ trước." |
| T6-24 | Một ngày dùng phiên bản không có gói của thực đơn phục vụ | B | Ngày đó bỏ qua thực đơn phục vụ; `skipped` liệt kê |
| T6-25 | Tuần đã khởi tạo (luồng 1a) | B | 409 kèm `weeklyMenuId`; giao diện mở lưới |
| T6-26 | `weekStart` không phải Thứ Hai | B | 400 "Ngày bắt đầu tuần phải là Thứ Hai." (đề xuất) |
| T6-27 | Điền món đúng nhóm; món khác nhóm hoặc ngừng | B, E | 200; 400 "Món không thuộc nhóm món của dòng hoặc đã ngừng sử dụng." |
| T6-28 | Cùng món ở hai dòng của một nhóm có lựa chọn | B | 200 kèm `warning` câu 5a.1 |
| T6-29 | Công bố còn ô trống | B, E | 400 câu 7.1 "Còn <số ô> ô chưa có món." kèm danh sách |
| T6-30 | Công bố đủ ô | B, E | 200 `PUBLISHED`; email cho Admin doanh nghiệp và nhân viên đang hoạt động |
| T6-31 | Sau công bố đổi món ngày chưa mở (luồng 4a) | B | 200; có dòng `menu_cell_history` |
| T6-32 | Đổi món ngày đã tới giờ mở | B | 409 câu 4a.2.1 "Ca đã mở đặt món nên không đổi được món của ngày này." |
| T6-33 | Xem trước và áp dụng "Cập nhật cấu hình mới nhất": thêm thực đơn phục vụ, bớt ngày, đổi giờ ca; ngày đã mở không đổi | B, E | Bản xem trước đúng; áp dụng giữ món dòng còn lại |
| T6-34 | Nhãn tuần ISO (Tuần 53/2026, 28/12/2026 đến 03/01/2027) | V | Đúng nhãn |

### 9.4. Nối bảng giá

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T6-35 | Gửi phiên bản bỏ gói đang gắn với thực đơn phục vụ | B | Cảnh báo 5b có gói đó (BR-16.13) |
| T6-36 | Xác nhận phiên bản đổi cơ cấu khi đã có ngày ca mở của tuần đã công bố | B | Ngày hiệu lực lùi sang sau ngày mở muộn nhất (BR-17.3) |
| T6-37 | Xác nhận phiên bản thêm một cơ cấu món và bỏ một cơ cấu món | B | Ngày chưa mở: ô mới trống, ô bị bỏ mất, ô còn lại giữ món; ngày đã mở không đổi; email nhà cung cấp (BR-17.5) |

### 9.5. Phân quyền và tách dữ liệu (mọi endpoint mục 10)

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T6-38 | Không đăng nhập | B | 401 |
| T6-39 | `COMPANY_ADMIN`, `EMPLOYEE` gọi `/api/supplier/**` của đợt | B | 403 |
| T6-40 | Nhà cung cấp khác đọc hoặc sửa hợp đồng, ca, thực đơn phục vụ, thực đơn tuần, ô | B | 404 |
| T6-41 | Món mặc định hoặc món ô của nhà cung cấp khác | B | 400 như T6-18 |
| T6-42 | Năm trang mới ở 375 x 812 và 1280 x 800 | R | Không tràn ngang, ảnh đã xem |

## 10. Hợp đồng API

Quy ước như các đợt trước: `ProblemDetail` có `detail` là câu thông báo, `errors` theo trường khi 400; mọi endpoint chỉ cho `SUPPLIER_ADMIN` và lọc theo `supplierId` của người gọi, bản ghi của tổ chức khác trả 404. Ngày trong JSON `yyyy-MM-dd`, giờ gửi lên `HH:mm` và trả về `HH:mm:ss` (cách Jackson ghi `LocalTime`), thời điểm ISO 8601; "hiện tại" lấy từ `Clock`, múi giờ Asia/Ho_Chi_Minh (BR-26.6). Ngày trong tuần dùng `MON` đến `SUN` như `ContractScope`. Mọi thao tác ghi kiểm `ContractRules.isSetupOpen` (câu T6-02). Package Java module `menu`.

### 10.1. Thay đổi cơ sở dữ liệu (V15)

| Bảng | Thay đổi | Nguồn |
|---|---|---|
| `meal_shift` | Thêm `close_day_offset INTEGER`; bốn cột giờ và hai cột ngày NOT NULL; `CHECK (open_day_offset IN (-1, 0) AND close_day_offset IN (-1, 0))`; `UNIQUE (contract_id, meal_type_id)` | BR-26.2, BR-26.3, mục 8 đề xuất 2 |
| `serving_menu` | Thêm `deleted_at TIMESTAMPTZ`; `name`, `package_code`, `applicable_weekdays` NOT NULL; `UNIQUE INDEX (meal_shift_id, package_code) WHERE deleted_at IS NULL` | BR-27.1, BR-27.4, mục 8 đề xuất 4 |
| `default_dish` | `UNIQUE (serving_menu_id, dish_structure_item_id)` | BR-27.5 |
| `weekly_menu` | Thêm `version BIGINT NOT NULL DEFAULT 0`, `created_at TIMESTAMPTZ NOT NULL`, `published_at TIMESTAMPTZ`; `status`, `week_start_date` NOT NULL; `UNIQUE (contract_id, week_start_date)` | G-14, BR-29.1 |
| `shift_day` | Thêm `open_at`, `close_at`, `delivery_at TIMESTAMPTZ NOT NULL`; `opened`, `closed` NOT NULL DEFAULT false; `UNIQUE (meal_shift_id, service_date)` | BR-26.8, mục 8 đề xuất 3 |
| `menu_cell` | Thêm `serving_menu_id BIGINT NOT NULL` (FK `serving_menu`); `hidden` NOT NULL DEFAULT false; `UNIQUE (shift_day_id, serving_menu_id, dish_structure_item_id)` | BR-29.2, mục 8 đề xuất 4 |
| `menu_cell_history` (mới) | `id`, `menu_cell_id` FK, `old_dish_id`, `new_dish_id` FK `dish`, `changed_by_id` FK `user_account`, `changed_at TIMESTAMPTZ NOT NULL` | Luồng 4a, mục 8 đề xuất 7 |

Cập nhật `design/tools/domain_model.py`, `design/database/schema.sql`. Entity mới: `MealShift`, `ServingMenu`, `DefaultDish`, `WeeklyMenu`, `WeeklyMenuStatus`, `ShiftDay`, `MenuCell`, `MenuCellHistory`.

### 10.2. Ca ăn (6a)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/supplier/contracts/{contractId}/setup` | | 200 `MenuSetup { contractId, contractNo, companyName, status, startDate, endDate, editable, scopes: { mealTypeId, mealTypeName, weekdays }[], mealTypeOptions: { id, name, defaultOpenTime, defaultCloseTime, defaultDeliveryTime }[], shifts: ShiftView[] }`. `editable` là `isSetupOpen`; `mealTypeOptions` là loại bữa trong phạm vi chưa có ca. 404 |
| POST | `/api/supplier/contracts/{contractId}/shifts` | `ShiftRequest { mealTypeId, openDayOffset, openTime, closeDayOffset, closeTime, deliveryTime }` | 201 `{ shift: ShiftView, message }`. 409 T6-02; 400 T6-03; 409 T6-04; 400 T6-05, T6-06 (`errors` theo trường) |
| PUT | `/api/supplier/shifts/{id}` | `ShiftRequest` (`mealTypeId` bỏ qua) | 200 `{ shift, message }`. Như trên |
| DELETE | `/api/supplier/shifts/{id}` | | 204. 409 T6-09; 409 T6-02 |

`ShiftView { id, mealTypeId, mealTypeName, openDayOffset, openTime, closeDayOffset, closeTime, deliveryTime, servingWeekdays: string[], servingMenus: ServingMenuRow[] }`; `ServingMenuRow { id, name, packageCode, packageName, currentPrice: number | null, effectiveFrom: string | null, weekdays, defaultCount, itemCount }`.

### 10.3. Thực đơn phục vụ (6a)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/supplier/shifts/{shiftId}/package-options` | | 200 `{ shift: { id, mealTypeName, contractId, contractNo, allowedWeekdays }, packages: PackageOption[] }`, gói đã gắn trong ca bị bỏ. `PackageOption { code, name, currentPrice, effectiveFrom, portions: StructurePortion[] }` |
| POST | `/api/supplier/shifts/{shiftId}/serving-menus` | `ServingMenuRequest { packageCode, name, weekdays: string[], defaults: { structureItemId, dishId }[] }` | 201 `{ servingMenu: ServingMenuDetail, message: "Đã lưu thực đơn phục vụ <tên>." }`. 400 T6-14, T6-15, T6-16, T6-18, tên trống hoặc quá 100 ký tự; 409 T6-17, T6-02 |
| GET | `/api/supplier/serving-menus/{id}` | | 200 `ServingMenuDetail { id, shiftId, contractId, contractNo, mealTypeName, name, packageCode, packageName, currentPrice, effectiveFrom, weekdays, allowedWeekdays, portions: StructurePortion[] }`. 404 (kể cả đã xóa) |
| PUT | `/api/supplier/serving-menus/{id}` | `ServingMenuRequest` (`packageCode` phải trùng bản lưu, không thì 400) | 200 `{ servingMenu, message }`. Như POST |
| DELETE | `/api/supplier/serving-menus/{id}` | | 204 (xóa mềm). 409 T6-02 |

`StructurePortion { name, groups: { categoryId, categoryName, role, selectionQuantity, items: { structureItemId, displayName, defaultDishId: number | null, dishOptions: { id, code, name }[] }[] }[] }`. `dishOptions` là món `ACTIVE` của nhà cung cấp thuộc nhóm món của dòng.

### 10.4. Thực đơn tuần (6b)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/supplier/weekly-menus/contracts` | | 200 `{ id, contractNo, companyName, startDate, endDate }[]`: hợp đồng `CONFIRMED`, `ACTIVE`, `TERMINATING` |
| GET | `/api/supplier/contracts/{contractId}/weekly-menus` | | 200 `WeeklyMenuRow[] { id, weekStart, weekNo, weekYear, status, emptyCount }`, mới nhất trên cùng. 404 |
| POST | `/api/supplier/contracts/{contractId}/weekly-menus` | `{ weekStart }` | 201 `{ weeklyMenu: WeeklyMenuDetail, skipped: { date, servingMenuName }[], message: "Đã khởi tạo thực đơn tuần <số>/<năm>." }`. 400 T6-26; 409 T6-22, T6-23, T6-02; 409 T6-25 có `weeklyMenuId` |
| GET | `/api/supplier/weekly-menus/{id}` | | 200 `WeeklyMenuDetail { id, contractId, contractNo, companyName, weekStart, weekNo, weekYear, status, publishedAt, emptyCount, days: Day[] }`. 404 |
| PUT | `/api/supplier/weekly-menus/{id}/cells/{cellId}` | `{ dishId: number | null }` | 200 `{ cell: Cell, emptyCount, warning: string | null }`. 400 T6-27; 409 T6-32; `PUBLISHED` thì ghi `menu_cell_history` |
| POST | `/api/supplier/weekly-menus/{id}/publish` | | 200 `{ weeklyMenu, message: "Đã công bố thực đơn tuần <số>/<năm>." }`. 400 T6-29 có `missing: { cellId, date, mealTypeName, servingMenuName, displayName }[]`; 409 "Trạng thái đã thay đổi, vui lòng tải lại." khi đã `PUBLISHED` |
| GET | `/api/supplier/weekly-menus/{id}/sync-preview` | | 200 `SyncPreview { added: { date, servingMenuName }[], removed: { date, servingMenuName }[], timeChanged: { date, mealTypeName }[], lostCells, unchanged: boolean }` |
| POST | `/api/supplier/weekly-menus/{id}/sync` | | 200 `{ weeklyMenu, message: "Đã cập nhật cấu hình mới nhất; <n> ô mới cần điền." }` |

`Day { date, weekday, emptyCount, shifts: { shiftDayId, mealTypeName, openAt, closeAt, deliveryAt, locked, menus: { servingMenuId, servingMenuName, packageCode, portions: { name, groups: { categoryId, categoryName, role, selectionQuantity, cells: Cell[] }[] }[] }[] }[] }`; `Cell { id, structureItemId, displayName, dishId, dishName }`; `WeeklyMenuDetail` thêm `dishOptions: Record<categoryId, { id, code, name }[]>` cho ô chọn. `locked` là `open_at` không sau hiện tại.

## 11. Ghi chú khi làm (25/11/2026)

Làm theo chế độ một phiên, hai lượt 6a, 6b trong cùng phiên. Chỗ mã làm khác hoặc chi tiết hơn bản thiết kế:

- Giờ trong phản hồi có dạng `HH:mm:ss` (cách Jackson ghi `LocalTime`); frontend cắt còn `HH:mm`.
- Trang khung thực đơn làm sáng mục "Hợp đồng và bảng giá" thay vì "Thực đơn tuần", vì đường dẫn nằm dưới `/supplier/contracts`.
- Ngày của giờ mẫu khi thêm ca suy theo giờ giao (giờ mẫu muộn hơn hoặc bằng giờ giao là ngày hôm trước); loại bữa không có giờ mẫu thì để trống.
- Khi bảng giá đổi cơ cấu (BR-17.5), dòng mới để trống, không điền món mặc định, đúng BR-29.8. "Cập nhật cấu hình mới nhất" điền món mặc định cho thực đơn phục vụ được thêm, và cũng khớp lại dòng theo cơ cấu của phiên bản áp dụng ngày đó cho các thực đơn phục vụ còn lại.
- Ngày của ca bị xóa khỏi thực đơn tuần khi không còn ô nào (sau đồng bộ hoặc sau khi bảng giá bỏ gói).
- `afterOpenShifts` (BR-17.3) chỉ áp cho phiên bản đổi cơ cấu; trước đây hàm được gọi cho mọi phiên bản (hàm rỗng nên không có tác dụng).
- `menu_cell_history` chưa vẽ trong Class Diagram và ERD (bảng ghi lịch sử, chỉ có trong V15); `domain_model.py` đã thêm các cột mới của các bảng còn lại và quan hệ `ServingMenu`, `MenuCell`.
- Test có sẵn `DishBankTests`, `MealPackageTests` chèn `meal_shift`, `shift_day`, `menu_cell` bằng SQL theo schema cũ, được sửa theo ràng buộc của V15.
