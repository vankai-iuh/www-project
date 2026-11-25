# Thiết kế giao diện đợt 5: Bảng giá và hợp đồng

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1) cho đợt 5 của `sitemap-va-phan-quyen.md` mục 5.2, chế độ theo đợt (ADR-008 cập nhật 20/11/2026). Viết ngày 21/11/2026 theo đặc tả UC-16, UC-17, UC-18, UC-19 trong `analysis/uc/uc-specs.md`, hướng dẫn `docs/dev-guides/uc-16-*.md` đến `uc-19-*.md` và kế hoạch đợt 5 đã xác nhận ngày 20/11 (handoff `2026-11-20-mai-van-khai-dot-4-va-dia-chi.md`). Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 21/11/2026, chốt mục 8 như đề xuất . Phần B ở Phụ lục A: Mai Văn Khai duyệt nội dung ngày 25/11/2026, giữ nguyên bản V13.

Đợt chia hai lượt phát triển nối tiếp: lượt 5a gồm mục 2, 3, 4 (bảng giá mẫu, trang đối tác, phiên bản bảng giá); lượt 5b gồm mục 5, 6 (hợp đồng).

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn | Lượt |
|---|---|---|---|---|
| Bảng giá mẫu | `/supplier/template-prices` | `SUPPLIER_ADMIN` | UC-16 luồng 1a | 5a |
| Đối tác (doanh nghiệp đang hợp tác) | `/supplier/customers` | `SUPPLIER_ADMIN` | UC-16 bước 1, UC-18 bước 1 | 5a |
| Chi tiết đối tác, thẻ "Bảng giá", "Hợp đồng" | `/supplier/customers/:partnershipId` | `SUPPLIER_ADMIN` | UC-16 bước 2 đến 4, luồng 3a, 3b; UC-18 bước 1 đến 4 | 5a (thẻ "Hợp đồng" 5b) |
| Soạn, xem phiên bản bảng giá | `/supplier/price-lists/:id` | `SUPPLIER_ADMIN` | UC-16 bước 5, 6, luồng 5a, 5b | 5a |
| Sửa cơ cấu một gói trong phiên bản | `/supplier/price-lists/:id/packages/:itemId` | `SUPPLIER_ADMIN` | UC-16 bước 5, BR-16.8 | 5a |
| Hợp đồng và bảng giá | `/supplier/contracts` | `SUPPLIER_ADMIN` | Danh sách chung mọi đối tác | 5a (thẻ "Hợp đồng" 5b) |
| Soạn, xem hợp đồng | `/supplier/contracts/:id` | `SUPPLIER_ADMIN` | UC-18 bước 5 đến 10, luồng 1a, 1b, 1c | 5b |
| Đối tác (nhà cung cấp đang hợp tác) | `/company/partners` | `COMPANY_ADMIN` | UC-17 bước 1, UC-19 bước 1 | 5a |
| Chi tiết đối tác, thẻ "Bảng giá", "Hợp đồng" | `/company/partners/:partnershipId` | `COMPANY_ADMIN` | Như trên | 5a (thẻ "Hợp đồng" 5b) |
| Xem, xác nhận, từ chối bảng giá | `/company/price-lists/:id` | `COMPANY_ADMIN` | UC-17 | 5a |
| Hợp đồng và bảng giá | `/company/contracts` | `COMPANY_ADMIN` | Danh sách chung mọi đối tác | 5a (thẻ "Hợp đồng" 5b) |
| Xem, xác nhận, từ chối hợp đồng | `/company/contracts/:id` | `COMPANY_ADMIN` | UC-19 | 5b |

Menu (mục 8, đề xuất 3):

- Nhà cung cấp: mục "Khách hàng" trỏ tới `/supplier/customers`, sáng cả ở `/supplier/invitations`; đầu hai trang có hàng liên kết "Đối tác", "Lời mời hợp tác". Mục "Hợp đồng và bảng giá" trỏ `/supplier/contracts`, sáng cả ở `/supplier/price-lists`. Mục "Món và gói suất" sáng thêm ở `/supplier/template-prices`; `MenuLinks` thêm liên kết thứ ba "Bảng giá mẫu".
- Doanh nghiệp: mục "Nhà cung cấp" sáng thêm ở `/company/partners`; hàng liên kết thêm "Đối tác". Mục "Hợp đồng và bảng giá" trỏ `/company/contracts`, sáng cả ở `/company/price-lists`.
- `NavItem.also` đổi thành `string | string[]` để một mục sáng ở nhiều tiền tố.

Trang "Hợp đồng và bảng giá" (`/supplier/contracts`, `/company/contracts`) có hai thẻ "Hợp đồng" và "Bảng giá", mỗi thẻ là bảng mọi đối tác, mới nhất trên cùng, lọc theo trạng thái. Thẻ "Bảng giá" của doanh nghiệp mặc định lọc "Chờ xác nhận".

Nhãn trạng thái dùng chung:

| Mã | Bảng giá | Hợp đồng |
|---|---|---|
| `DRAFT` | Nháp | Nháp |
| `PENDING` | Chờ xác nhận | |
| `SENT` | | Chờ xác nhận |
| `REJECTED` | Bị từ chối | Bị từ chối |
| `CONFIRMED` | Đã xác nhận, chờ hiệu lực | Đã xác nhận, chờ hiệu lực |
| `ACTIVE` | Đang áp dụng | Hiệu lực |
| `SUPERSEDED` | Đã thay thế | |
| `CANCELLED` | Đã hủy | Đã hủy |

## 2. UC-16 luồng 1a: Bảng giá mẫu

1. Nhà cung cấp mở "Món và gói suất", liên kết "Bảng giá mẫu". Lập được từ khi kích hoạt, kể cả khi đang chờ xác minh (BR-16.10).
2. Bảng (máy tính) hoặc thẻ (điện thoại) các gói mẫu chưa xóa, theo thứ tự nhập: ô đánh dấu "Đưa vào bảng giá mẫu", mã gói, tên gói, cơ cấu tóm tắt (dùng lại cây tóm tắt của UC-28), ô "Giá mẫu (đ/suất)". Gói ngừng dùng có nhãn "Ngừng dùng", ô đánh dấu chỉ bỏ chọn được, không chọn mới được.
3. Bỏ chọn một gói thì ô giá mờ đi và không gửi lên.
4. Bấm "Lưu": toast "Đã lưu bảng giá mẫu." Lỗi giá: viền đỏ ở ô giá của đúng gói, câu 1a.4.1 "Giá mẫu phải lớn hơn 0." dưới ô.
5. Chưa có gói mẫu nào: câu "Chưa có gói suất mẫu. Vui lòng tạo gói suất trước." kèm liên kết "Gói suất mẫu".
6. Rời trang khi có thay đổi chưa lưu: hỏi như trang gói suất.

Ô giá: số nguyên đồng, hiển thị phân cách hàng nghìn bằng dấu chấm, tối đa 10.000.000.

## 3. Trang đối tác

### 3.1. Danh sách

- Nhà cung cấp `/supplier/customers`: bảng các doanh nghiệp có quan hệ hợp tác `ACTIVE`: tên doanh nghiệp, ngày bắt đầu hợp tác, bảng giá mới nhất (số phiên bản hoặc "Nháp", nhãn trạng thái), hợp đồng mới nhất (số hợp đồng, nhãn trạng thái). Bấm dòng mở chi tiết. Rỗng: "Chưa có doanh nghiệp hợp tác." kèm liên kết "Lời mời hợp tác".
- Doanh nghiệp `/company/partners`: tương tự với tên nhà cung cấp; không tính bản nháp. Rỗng: "Chưa hợp tác với nhà cung cấp nào." kèm liên kết "Tìm nhà cung cấp".

### 3.2. Chi tiết `/supplier/customers/:partnershipId`

- Đầu trang: tên doanh nghiệp, mã số thuế, địa chỉ, ngày bắt đầu hợp tác.
- Thẻ "Bảng giá": bảng các phiên bản (Số phiên bản, Ngày áp dụng đề xuất, Ngày hiệu lực, Trạng thái), nháp trên cùng rồi số phiên bản giảm dần. Nút "Tạo phiên bản mới" (mục 4.1). Bấm dòng mở `/supplier/price-lists/:id`.
- Thẻ "Hợp đồng" (5b): bảng hợp đồng (Số hợp đồng, Từ ngày, Đến ngày, Trạng thái), nút "Tạo hợp đồng" (mục 5.1).
- Tham số `?tab=contracts` mở sẵn thẻ "Hợp đồng".
- Nút "Gửi bảng giá" trên trang chi tiết lời mời của đợt 4 đổi đích thành `/supplier/customers/<partnershipId>`.

Phía doanh nghiệp `/company/partners/:partnershipId` giống vậy, không có nút tạo, không thấy bản nháp; hợp đồng chưa từng gửi không hiện (mục 8, đề xuất 8).

## 4. UC-16 phiên bản bảng giá, UC-17 xác nhận

### 4.1. Tạo phiên bản

1. Bấm "Tạo phiên bản mới". Thành công thì mở `/supplier/price-lists/:id` (bản mới, hoặc bản nháp sẵn có theo luồng 3b).
2. Lỗi 409 hiện bằng khung báo trên thẻ, giữ nguyên trang:
   - Câu 2.1 "Chưa có quan hệ hợp tác đang hoạt động với doanh nghiệp này."
   - Câu 3.1 "Đã có phiên bản <số> đang chờ xác nhận. Vui lòng thu hồi phiên bản đó để sửa." kèm liên kết "Mở phiên bản <số>".
   - Câu 4.1 "Bảng giá mẫu chưa có gói nào. Vui lòng lập bảng giá mẫu trước." kèm liên kết "Bảng giá mẫu".

### 4.2. Soạn phiên bản (`DRAFT`)

1. Đầu trang: "Bảng giá cho <tên doanh nghiệp>", nhãn "Nháp" (hoặc "Phiên bản <số>, Nháp" nếu bản nháp do thu hồi), liên kết quay về chi tiết đối tác. Nếu bản nháp từng bị từ chối trước đó (nguồn chép là phiên bản bị từ chối) thì khung xám nêu lý do từ chối của phiên bản đó.
2. Khối "Thông tin chung": "Ngày áp dụng đề xuất" (ô ngày), "Ghi chú" (nhiều dòng, gợi ý "Giá đã gồm vận chuyển trong khu vực, chưa gồm VAT"), "Lý do điều chỉnh" (nhiều dòng; có dấu bắt buộc khi `requiresReason`).
3. Khối "Các gói": mỗi gói một thẻ gồm mã, tên, cây cơ cấu tóm tắt, ô "Đơn giá (đ/suất)", hai nút "Sửa cơ cấu" (mở trang mục 4.3) và "Bỏ gói" (hộp xác nhận "Bỏ gói <mã> khỏi phiên bản này?").
4. Nút "Thêm gói" mở hộp thoại liệt kê các gói mẫu đang dùng chưa có trong phiên bản (theo mã); chọn một gói thì chép gói kèm cơ cấu, đơn giá điền sẵn giá mẫu nếu có.
5. Khối "So với phiên bản đang áp dụng" (mục 4.5), chỉ hiện khi có phiên bản đã xác nhận trước đó. Hai nút cuối trang:
   - "Lưu nháp": lưu thông tin chung và đơn giá, toast "Đã lưu nháp." Lưu nháp không kiểm đơn giá, ngày, lý do.
   - "Gửi": lưu như "Lưu nháp" rồi gọi gửi. Thành công: toast câu bước 6 "Đã gửi bảng giá phiên bản <số> cho <tên doanh nghiệp>.", trang chuyển sang chế độ xem.
6. Lỗi khi gửi:
   - 400 câu 6.1 "Vui lòng kiểm tra giá và cơ cấu của các gói được đánh dấu.": khung báo đầu trang; thẻ gói lỗi viền đỏ kèm câu lỗi của gói (`errors["packages.<itemId>"]`).
   - 400 câu 6.2, 6.3: lỗi dưới ô tương ứng.
   - 409 câu 6.4 "Phiên bản <số> đã được xác nhận và có hiệu lực từ <ngày>. Bạn gửi được phiên bản mới từ ngày đó.": khung báo; bản nháp đã được lưu.
   - 409 câu 5b.2 (kèm `droppedPackages`): hộp xác nhận nêu từng câu "Gói <mã gói> đang gắn với thực đơn phục vụ <tên>. Từ ngày hiệu lực, thực đơn phục vụ này không còn xuất hiện trong thực đơn tuần.", nút "Vẫn gửi" gọi lại với `confirmDroppedPackages: true`. Trong đợt này chưa có thực đơn phục vụ nên danh sách luôn rỗng (mục 8, đề xuất 7).
   - 409 câu 2.1: khung báo.

### 4.3. Sửa cơ cấu gói trong phiên bản

Trang dùng lại `PackageEditor` của UC-28 với `codeLocked` (BR-16.8: giữ mã gói), tên gói sửa được. Đầu trang ghi "Gói <mã> trong bảng giá cho <tên doanh nghiệp>". Lưu xong quay về trang phiên bản, toast "Đã lưu cơ cấu gói <mã>." Lỗi cơ cấu hiện như UC-28 (lỗi theo đường dẫn `portions[i].groups[j]…`). Phiên bản không còn `DRAFT` thì trang chỉ đọc.

### 4.4. Xem phiên bản đã gửi (nhà cung cấp)

Chỉ đọc: thông tin chung, các gói kèm cơ cấu và đơn giá, ngày hiệu lực (khi `CONFIRMED` trở đi), lý do từ chối (khi `REJECTED`), người và thời điểm xác nhận. Phiên bản `PENDING` có nút "Thu hồi" (hộp xác nhận "Thu hồi phiên bản <số> về nháp? Doanh nghiệp sẽ được thông báo."); xong toast "Đã thu hồi phiên bản <số> về nháp." và trang chuyển sang chế độ soạn. Doanh nghiệp đã phản hồi trước: 409 "Trạng thái đã thay đổi, vui lòng tải lại." và tải lại.

### 4.5. Khối so sánh (dùng chung hai phía)

So với phiên bản đã xác nhận mới nhất (`CONFIRMED` hoặc `ACTIVE`) của cặp (mục 8, đề xuất 6). Mỗi gói một dòng có nhãn: "Thêm mới" (xanh lá), "Bỏ" (đỏ), "Thay đổi" (vàng), "Không đổi" (xám, gập lại). Gói thay đổi nêu:

- Giá: "35.000 đ thành 37.000 đ".
- Nhóm món thêm, bỏ (theo tên phần và tên nhóm món).
- Đổi loại: "Món phụ thành Món chính".
- Đổi số lượng chọn kèm nghĩa (dùng `quantityMeaning`): "Tráng miệng: Đi kèm thành Chọn 1 trong 2".
- Cơ cấu món thêm, bỏ (theo tên hiển thị).

Dòng tóm tắt đầu khối: "Phiên bản này đổi cơ cấu suất." hoặc "Phiên bản này chỉ đổi giá." Không có phiên bản trước: khối không hiện.

### 4.6. UC-17 phía doanh nghiệp `/company/price-lists/:id`

1. Hiện như mục 4.4 cộng khối so sánh; không thấy bản nháp (404).
2. Phiên bản `PENDING` có hai nút:
   - "Xác nhận": hộp xác nhận "Xác nhận bảng giá phiên bản <số>? Đơn giá và cơ cấu suất của các gói sẽ áp dụng từ ngày hiệu lực." Xong: toast câu bước 4 "Bảng giá phiên bản <số> có hiệu lực từ <ngày hiệu lực thực tế>."
   - "Từ chối": hộp thoại ô "Lý do từ chối" (bắt buộc, tối đa 1000 ký tự). Trống: câu 3a.2.1 "Vui lòng nhập lý do từ chối." Xong: toast "Đã từ chối bảng giá phiên bản <số>."
3. 409 câu 3.1 "Bảng giá không còn chờ xác nhận.": toast lỗi và tải lại.
4. Phiên bản `CONFIRMED` có ngày hiệu lực không sau hôm nay: nút "Áp dụng bảng giá" (mục 8, đề xuất 1), hộp xác nhận "Chuyển bảng giá phiên bản <số> sang đang áp dụng? Phiên bản đang áp dụng trước đó chuyển sang đã thay thế." Xong: toast "Bảng giá phiên bản <số> đang được áp dụng."

## 5. UC-18 Tạo và gửi hợp đồng (lượt 5b)

### 5.1. Tạo

1. Thẻ "Hợp đồng" của chi tiết đối tác, nút "Tạo hợp đồng". Frontend gọi API kiểm trước.
2. Không đạt: khung báo câu 2.1 "Cần có quan hệ hợp tác đang hoạt động và bảng giá đã được doanh nghiệp xác nhận trước khi tạo hợp đồng." hoặc 2.2 "Đã có hợp đồng đang soạn hoặc chờ xác nhận với doanh nghiệp này." (kèm liên kết "Mở hợp đồng <số>").
3. Đạt: hộp thoại "Chọn mẫu hợp đồng" liệt kê mẫu mặc định của nền tảng (một mẫu, chọn sẵn), nút "Tạo". Xong mở `/supplier/contracts/:id`, toast "Đã tạo hợp đồng <số hợp đồng>."

### 5.2. Soạn (`DRAFT`, `REJECTED`)

Trang chia khối theo Phần A, rồi Phần B:

| Khối | Ô | Kiểm tra |
|---|---|---|
| Bên A (doanh nghiệp) | Tên pháp lý, mã số thuế, địa chỉ (chỉ đọc, từ hồ sơ); "Người đại diện", "Chức vụ" | Hai ô bắt buộc, tối đa 255 |
| Bên B (nhà cung cấp) | Tên pháp lý, mã số thuế, địa chỉ, bếp phục vụ B01 (chỉ đọc); "Người đại diện", "Chức vụ" | Như trên |
| Phạm vi phục vụ | Bảng nhiều dòng: "Loại bữa" (ô chọn trong các ca phục vụ nhà cung cấp đã khai), "Ngày phục vụ" (bảy ô đánh dấu T2 đến CN), "Số suất dự kiến" tối thiểu, tối đa; nút "Thêm dòng", "Xóa dòng". Ô "Đối tượng phục vụ" cho cả hợp đồng | Ít nhất một dòng; loại bữa không trùng; ít nhất một ngày; 1 ≤ tối thiểu ≤ tối đa ≤ 100.000; đối tượng bắt buộc, tối đa 255 |
| Địa chỉ giao hàng | "Tên điểm nhận", "Số nhà, đường", Tỉnh và Phường/Xã (`ProvinceWardFields`), "Người nhận hàng", "Số điện thoại", "Ghi chú giao hàng" | Tất cả bắt buộc trừ ghi chú; số điện thoại theo Q-90; ghi chú tối đa 1000 |
| Thời hạn | "Ngày bắt đầu", "Ngày kết thúc"; chữ nhỏ "Nên đặt ngày bắt đầu sớm hơn ngày phục vụ đầu tiên khoảng một tuần để kịp thiết lập thực đơn." (BR-18.8) | Bắt buộc; kết thúc sau bắt đầu |
| Thanh toán | "Chu kỳ thanh toán" (Ngày, Tuần, Tháng, Quý), "Hạn thanh toán (ngày sau khi kỳ kết thúc)"; chọn Ngày thì ô hạn ẩn và hiện câu "Thanh toán khi nhận hàng." "Số ngày báo trước khi chấm dứt" | Hạn 1 đến 90 khi chu kỳ khác Ngày; báo trước 1 đến 365 |
| Giá | Câu cố định "Đơn giá áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ." (BR-18.4) | |
| Phần B | Ô văn bản lớn (chép từ mẫu), sửa được | Bắt buộc, tối đa 50.000 ký tự |

- Lỗi trường: câu 6.1 "Vui lòng kiểm tra lại các trường được đánh dấu." ở đầu trang, lỗi dưới từng ô (`errors` theo đường dẫn, vd `scopes[0].expectedMax`, `delivery.receiverPhone`).
- Giao thời hạn: câu 6.2 "Thời hạn giao với <số hợp đồng> (từ <ngày bắt đầu> đến <ngày phục vụ cuối>). Ngày bắt đầu phải sau <ngày phục vụ cuối>." dưới ô "Ngày bắt đầu".
- Cảnh báo (không chặn) trong khung vàng sau khi lưu: "Địa chỉ giao nằm ngoài khu vực giao đã khai báo.", "Bảng giá có hiệu lực từ <ngày hiệu lực>, sau ngày bắt đầu hợp đồng."
- Hợp đồng `REJECTED` (luồng 1a): khung đỏ đầu trang "Doanh nghiệp đã từ chối: <lý do>".
- Nút cuối trang: "Lưu" (toast "Đã lưu hợp đồng."), "Xuất PDF" (lưu rồi mở bản xem trước PDF ở thẻ mới), "Gửi email" (lưu, rồi hộp xác nhận "Gửi hợp đồng <số> kèm file PDF tới Admin của <tên doanh nghiệp>?"; xong toast câu bước 10 "Đã gửi hợp đồng <số hợp đồng>."), "Hủy hợp đồng" (hộp thoại lý do bắt buộc, câu 1c.2.1 "Vui lòng nhập lý do hủy."; xong toast "Đã hủy hợp đồng <số hợp đồng>.").
- Gửi khi ngày bắt đầu ở quá khứ: câu 10.1 "Ngày bắt đầu không được ở quá khứ." dưới ô.

### 5.3. Xem (`SENT` trở đi)

Chỉ đọc theo cùng bố cục; nút "Tải PDF đã gửi". Hợp đồng `SENT` có nút "Thu hồi" (hộp xác nhận "Thu hồi hợp đồng <số>? File PDF đã gửi không còn giá trị và doanh nghiệp sẽ được thông báo."); xong toast "Đã thu hồi hợp đồng <số> về nháp.", trang chuyển chế độ soạn. 409 câu 1b.2.1 "Trạng thái đã thay đổi, vui lòng tải lại." Hợp đồng đã xác nhận hiện người, thời điểm xác nhận và nút "Tải bản scan" nếu có. Hợp đồng `CANCELLED` hiện lý do hủy.

## 6. UC-19 Xác nhận hợp đồng (lượt 5b)

1. `/company/contracts/:id`: Phần A, Phần B như mục 5.3, nút "Tải PDF".
2. Hợp đồng `SENT`:
   - Ô "Bản scan đã ký (không bắt buộc)" dùng `FilePicker`: PDF, JPG, PNG, tối đa 5 MB; kiểm ở trình duyệt trước, câu 4.1 "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB."
   - Nút "Xác nhận hợp đồng": hộp xác nhận "Xác nhận hợp đồng <số>? Hợp đồng có hiệu lực từ <ngày bắt đầu>." Xong: toast câu bước 5 "Hợp đồng <số> đã được xác nhận, hiệu lực từ <ngày bắt đầu>." hoặc, khi ngày bắt đầu là hôm nay hoặc đã qua (5a.1), "Hợp đồng <số> đã có hiệu lực."
   - Nút "Từ chối": hộp thoại lý do bắt buộc (câu 3a.2.1 "Vui lòng nhập lý do từ chối."); xong toast "Đã từ chối hợp đồng <số>."
3. Lỗi: 409 câu 3.1 "Hợp đồng không còn chờ xác nhận." (toast và tải lại); 409 câu 4.2 "Hợp đồng đã quá ngày kết thúc. Vui lòng đề nghị nhà cung cấp lập lại."; 400 câu 4.1.
4. Hợp đồng `CONFIRMED` có ngày bắt đầu không sau hôm nay: nút "Chuyển hiệu lực" (mục 8, đề xuất 1), hộp xác nhận; xong toast "Hợp đồng <số> đã có hiệu lực."

### 6.1. Trang tổng quan

- Nhà cung cấp: ô "Bảng giá bị từ chối" (số cặp có phiên bản mới nhất `REJECTED`, liên kết `/supplier/contracts?tab=price-lists&status=REJECTED`), ô "Hợp đồng chờ doanh nghiệp xác nhận" (số hợp đồng `SENT`, liên kết `/supplier/contracts?status=SENT`). Bằng 0 thì ghi "Không có."
- Doanh nghiệp: ô "Bảng giá chờ xác nhận" (số `PENDING`), ô "Hợp đồng chờ xác nhận" (số `SENT`), liên kết tới thẻ tương ứng của `/company/contracts`.

## 7. Thông báo (email) và kiểm thử

Cả đợt chỉ gửi email qua `notification_outbox` (mục 8, đề xuất 2). Người nhận phía doanh nghiệp là các Admin doanh nghiệp đang hoạt động; phía nhà cung cấp là Admin nhà cung cấp. Liên kết trong email trỏ tới trang chi tiết tương ứng.

| Sự kiện | Người nhận | Tiêu đề |
|---|---|---|
| Gửi bảng giá | Doanh nghiệp | "<tên NCC> gửi bảng giá phiên bản <số>" |
| Thu hồi bảng giá | Doanh nghiệp | "<tên NCC> đã thu hồi bảng giá phiên bản <số>" |
| Xác nhận bảng giá | Nhà cung cấp | "<tên doanh nghiệp> đã xác nhận bảng giá phiên bản <số>" (kèm ngày hiệu lực) |
| Từ chối bảng giá | Nhà cung cấp | "<tên doanh nghiệp> đã từ chối bảng giá phiên bản <số>" (kèm lý do) |
| Gửi hợp đồng | Doanh nghiệp | "Hợp đồng <số> từ <tên NCC>" (đính kèm PDF) |
| Thu hồi hợp đồng | Doanh nghiệp | "Hợp đồng <số> đã được thu hồi" ("File PDF đã gửi không còn giá trị.") |
| Hủy hợp đồng đã từng gửi | Doanh nghiệp | "Hợp đồng <số> đã bị hủy" (kèm lý do) |
| Xác nhận hợp đồng | Nhà cung cấp | "<tên doanh nghiệp> đã xác nhận hợp đồng <số>" (kèm câu "Bạn có thể thiết lập khung thực đơn ngay.") |
| Từ chối hợp đồng | Nhà cung cấp | "<tên doanh nghiệp> đã từ chối hợp đồng <số>" (kèm lý do) |
| Hợp đồng chuyển hiệu lực | Hai bên | "Hợp đồng <số> đã có hiệu lực" |

Kiểm thử giao diện:

- Vitest: schema biểu mẫu bảng giá mẫu, phiên bản (gửi), hợp đồng (phạm vi, thanh toán theo chu kỳ, thời hạn); hàm định dạng dòng so sánh.
- Playwright `e2e/price-list.spec.ts` (5a): nhà cung cấp lập bảng giá mẫu (giá 0 bị chặn), hồ sơ công khai hiện khoảng giá; tạo phiên bản 1, sửa giá, sửa cơ cấu một gói, gửi; doanh nghiệp từ chối thiếu lý do, từ chối có lý do; nhà cung cấp tạo phiên bản mới (chép từ bản bị từ chối), gửi thiếu lý do điều chỉnh bị chặn; thu hồi rồi gửi lại; doanh nghiệp xác nhận, thấy ngày hiệu lực; khối so sánh hiện đổi giá.
- Playwright `e2e/contract.spec.ts` (5b): tạo hợp đồng khi chưa có bảng giá xác nhận bị chặn; tạo, lưu thiếu trường, lưu đủ thấy cảnh báo, xem trước PDF (phản hồi `application/pdf`), gửi; tạo lần hai bị chặn câu 2.2; thu hồi, gửi lại; doanh nghiệp từ chối, nhà cung cấp sửa và gửi lại; doanh nghiệp xác nhận kèm bản scan, hợp đồng ngày bắt đầu ở tương lai thành "Đã xác nhận, chờ hiệu lực"; email gửi hợp đồng có file đính kèm (đọc Mailpit hoặc bảng outbox).
- Ảnh hai cỡ màn hình cho các trang mới; thêm vào `e2e/responsive.spec.ts`.

## 8. Cần xác nhận

| Số | Vấn đề | Đề xuất |
|---|---|---|
| 1 | Tác vụ 00:00 chuyển `CONFIRMED` sang `ACTIVE` (BR-17.4, BR-19.3) đã dời lại; ai bấm nút thay thế và khi nào | Admin doanh nghiệp (bên xác nhận) bấm "Áp dụng bảng giá" hoặc "Chuyển hiệu lực" khi trạng thái `CONFIRMED` và đã tới ngày hiệu lực (bảng giá) hoặc ngày bắt đầu (hợp đồng, và chưa quá ngày kết thúc). Bảng giá: phiên bản `ACTIVE` cũ của cặp sang `SUPERSEDED`. Thao tác chạy lại không đổi gì (trả trạng thái hiện tại). Giá luôn tra theo ngày phục vụ (`PriceLookup.versionFor`), nên trạng thái chỉ để hiển thị. Ghi `shortcut:` và một dòng `docs/backlog-loi-nho.md` vì lệch đặc tả. Cách khác ít mã hơn nếu muốn đúng đặc tả ngay: `@Scheduled` lúc 00:00 và lúc khởi động, chạy hai câu `UPDATE` không trùng |
| 2 | Thông báo trong hệ thống (chuông) | Chỉ email qua outbox như đợt 4; chuông ở UC-41 đợt 9 |
| 3 | Vị trí trang trong menu | Như mục 1: "Khách hàng" trỏ trang đối tác; "Hợp đồng và bảng giá" là danh sách chung hai thẻ; "Bảng giá mẫu" nằm cạnh "Gói suất mẫu" |
| 4 | Sửa cơ cấu gói trong phiên bản | Trang con dùng lại `PackageEditor` (khóa mã, sửa tên được). Thêm gói chép từ gói mẫu đang dùng, đơn giá điền sẵn giá mẫu nếu có; bỏ gói xóa hẳn bản chép trong bản nháp. Bản nháp chưa gắn lượt đặt nào, nên lưu cơ cấu bản chép trong nháp được thay cả cây (khác lưu ý Q-84 chỉ áp cho phiên bản đã xác nhận) |
| 5 | Lưu nháp có kiểm không | Lưu nháp chỉ kiểm định dạng (đơn giá là số không âm, độ dài văn bản); kiểm đủ theo 6.1 đến 6.4 khi gửi. Nút "Gửi" lưu nháp trước, để câu 6.4 giữ được nội dung |
| 6 | So sánh với phiên bản nào | Phiên bản đã xác nhận mới nhất (`CONFIRMED` hoặc `ACTIVE`). Theo BR-16.6, khi có `PENDING` thì không còn `CONFIRMED` chờ hiệu lực, nên đây chính là phiên bản đang áp dụng. So khớp gói theo mã, nhóm theo (mã gói, tên phần, nhóm món), dòng theo (mã gói, cơ cấu món). Lưu cờ `structure_changed` khi xác nhận |
| 7 | BR-16.13, BR-17.3, BR-17.5 (phụ thuộc thực đơn phục vụ, ca, thực đơn tuần) | Đã chốt 20/11: hàm rỗng ghi `shortcut:`. Ngày hiệu lực theo BR-17.2 (hàm thuần có test bảng); điều chỉnh BR-17.3 gọi hàm trả nguyên ngày; cảnh báo 5b luôn rỗng |
| 8 | Doanh nghiệp thấy gì | Không thấy bảng giá `DRAFT` (kể cả bản thu hồi) và hợp đồng chưa từng gửi (`sent_at` rỗng). Hợp đồng đã gửi rồi thu hồi về `DRAFT` vẫn hiện, nhãn "Nhà cung cấp đang sửa", không có nút |
| 9 | Phần A: tên pháp lý, mã số thuế, địa chỉ hai bên | Đọc trực tiếp từ hồ sơ khi hiển thị; file PDF lưu lúc gửi là bản cố định. `shortcut:` chép vào hợp đồng khi có UC đổi hồ sơ cần giữ lịch sử. Người đại diện, chức vụ lưu trong hợp đồng (BR-18.13), điền sẵn từ hợp đồng gần nhất của cặp, chưa có thì trống |
| 10 | "Đối tượng phục vụ" (BR-18.7) | Một ô văn bản cho cả hợp đồng, bắt buộc, vd "Toàn bộ nhân viên khối văn phòng" |
| 11 | Loại bữa trong phạm vi | Chỉ chọn trong các ca phục vụ nhà cung cấp đã khai ở hồ sơ (UC-11) |
| 12 | Giới hạn số | Hạn thanh toán 1 đến 90 ngày (chu kỳ Ngày thì không nhập, lưu rỗng); báo trước 1 đến 365 ngày; số suất dự kiến 1 đến 100.000; giá đến 10.000.000 đ |
| 13 | Địa chỉ giao mặc định | Chép số nhà, đường và Phường/Xã của công ty vào một dòng `address` mới; tên điểm nhận điền sẵn tên pháp lý công ty; người nhận, số điện thoại để trống |
| 14 | Xem trước và gửi PDF | "Xuất PDF" sinh tại chỗ, không lưu. "Gửi email" sinh PDF, lưu file (nhóm `contract-pdf`), ghi khóa vào hợp đồng và vào dòng outbox (cột đính kèm mới); tác vụ gửi đọc file khi gửi. Thu hồi xóa khóa file đã gửi khỏi hợp đồng, file cũ giữ trên ổ đĩa cho email đã xếp hàng |
| 15 | Mẫu hợp đồng | Một mẫu mặc định gieo trong V13, tên "Hợp đồng cung cấp suất ăn công nghiệp (mẫu chuẩn)", Phần B ở Phụ lục A, Claude soạn, Mai Văn Khai duyệt ngày 25/11/2026. Sửa Phần B sau này sửa trong migration mới, không đổi hợp đồng đã tạo |
| 16 | Thư viện PDF | `io.github.openhtmltopdf:openhtmltopdf-pdfbox` (nhánh còn bảo trì của openhtmltopdf), mẫu Thymeleaf `pdf/contract.html`, phông Noto Sans (giấy phép OFL) đặt trong `src/main/resources/fonts` |
| 17 | Phân trang | Không phân trang các danh sách của đợt này |

## 9. Hợp đồng API

Quy ước như các đợt trước: `ProblemDetail` có `detail` là câu thông báo, `errors` theo trường khi 400; mọi endpoint lọc theo `companyId` hoặc `supplierId` của người gọi, bản ghi của tổ chức khác trả 404. Ngày trong câu thông báo viết `dd/MM/yyyy`; ngày trong JSON là `yyyy-MM-dd`; tiền là số nguyên đồng. "Hôm nay" lấy từ `Clock` (giờ Việt Nam) để test cố định được. Đường dẫn theo vai trò (`/api/supplier/**`, `/api/company/**`) như đợt 4, khác hướng dẫn tự code (`/api/contract/**`).

### 9.1. Thay đổi cơ sở dữ liệu (V13)

| Bảng | Thay đổi | Nguồn |
|---|---|---|
| `template_price_item` | `UNIQUE (supplier_id, meal_package_id)`; `CHECK (sample_price > 0)`; `sample_price` NOT NULL | BR-16.10 |
| `price_list_version` | Thêm `version BIGINT NOT NULL DEFAULT 0`, `created_at TIMESTAMPTZ NOT NULL`, `sent_at TIMESTAMPTZ`, `responded_at TIMESTAMPTZ`, `confirmed_by_id BIGINT` (FK `user_account`), `structure_changed BOOLEAN`, `source_version_id BIGINT` (FK `price_list_version`, nguồn chép); `status` NOT NULL | BR-16.12, BR-17.1, BR-17.5 |
| `price_list_version` | `UNIQUE INDEX (partnership_id) WHERE status = 'DRAFT'`; `UNIQUE INDEX (partnership_id) WHERE status = 'PENDING'`; `UNIQUE INDEX (partnership_id, version_no) WHERE version_no IS NOT NULL` | BR-16.6, BR-16.12, BR-16.2 |
| `price_list_package` | `CHECK (unit_price IS NULL OR unit_price >= 0)` (nháp cho phép trống) | BR-16.3 |
| `meal_package` | `UNIQUE INDEX (price_list_package_id) WHERE price_list_package_id IS NOT NULL` | Q-84 |
| `contract` | Thêm `version BIGINT NOT NULL DEFAULT 0`, `representative_a_title`, `representative_b_title VARCHAR(255)`, `serving_target VARCHAR(255)`, `sent_at TIMESTAMPTZ`, `sent_pdf_key VARCHAR(255)`, `confirmed_at TIMESTAMPTZ`, `confirmed_by_id BIGINT` (FK `user_account`), `scan_file_key`, `scan_file_name VARCHAR(255)`, `reject_reason TEXT`, `cancel_reason TEXT`, `created_at TIMESTAMPTZ NOT NULL`; `contract_no`, `status` NOT NULL | BR-18.9, BR-18.12, BR-18.13, BR-19.2 |
| `contract` | `UNIQUE INDEX (partnership_id) WHERE status IN ('DRAFT','SENT','REJECTED')`. Không đặt `UNIQUE (contract_no)` vì số hợp đồng theo dãy riêng của từng nhà cung cấp (hai nhà cung cấp cùng có HĐ-2026-0001); V14 bỏ ràng buộc đã tạo ở V13, tính duy nhất do khóa chính của `contract_number_counter` bảo đảm | BR-18.9, BR-18.2 |
| `contract_number_counter` (mới) | `supplier_id BIGINT` FK, `year INTEGER`, `last_no INTEGER NOT NULL`, khóa chính `(supplier_id, year)`; tăng bằng `INSERT … ON CONFLICT DO UPDATE SET last_no = last_no + 1 RETURNING last_no` | BR-18.9 |
| `contract_scope` | `UNIQUE (contract_id, meal_type_id)`; `serving_weekdays` lưu chuỗi `MON,TUE,…` | BR-18.7 |
| `delivery_address` | `UNIQUE (contract_id)` (mỗi hợp đồng một địa chỉ) | BR-18.5 |
| `notification_outbox` | Thêm `attachment_file_key VARCHAR(255)`, `attachment_name VARCHAR(255)` | Mục 8, đề xuất 14 |
| `contract_template` | Gieo một mẫu (mục 8, đề xuất 15; Phụ lục A) | BR-18.3 |

Cập nhật `design/tools/domain_model.py`, `design/database/schema.sql`. Thêm entity `PriceListVersion`, `PriceListPackage`, `TemplatePriceItem`, `ContractTemplate`, `Contract`, `ContractScope`, `DeliveryAddress` (`@OneToOne Address`). `MealPackage` thêm liên kết `priceListPackage` (bản chép không có `supplier`). Package Java theo module `contract` (`entity/contract`, `service/contract`, `controller/contract`…).

Hàm dùng chung cho các đợt sau (không có nơi gọi trong đợt này):

- `PriceLookup.versionFor(partnershipId, date)`: phiên bản `CONFIRMED`, `ACTIVE` hoặc `SUPERSEDED` có `effective_date` lớn nhất không sau `date`.
- `PriceListService.cancelPendingByPartnership(partnershipId)` (BR-16.9, UC-21).
- `ContractRules.isSetupOpen(contract)`, `coversServiceDate(contract, date)` (BR-19.4).

### 9.2. Bảng giá mẫu (`SUPPLIER_ADMIN`, 5a)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/supplier/template-prices` | | 200 `TemplatePriceRow[] { packageId, code, name, status, portions: SummaryPortion[], samplePrice: number \| null, included: boolean }`: gói mẫu chưa xóa, theo id |
| PUT | `/api/supplier/template-prices` | `{ items: { packageId, samplePrice }[] }` (thay cả tập: gói không gửi thì bỏ khỏi bảng giá mẫu) | 200 `{ rows: TemplatePriceRow[], message: "Đã lưu bảng giá mẫu." }`. 400 câu 1a.4.1 "Giá mẫu phải lớn hơn 0." với `errors["items[i].samplePrice"]` (trống, không lớn hơn 0, quá 10.000.000); 400 "Gói <mã> đang ngừng dùng." khi thêm mới gói `INACTIVE`; 404 gói không thuộc nhà cung cấp hoặc đã xóa; 400 gói trùng trong danh sách |

Sau khi lưu, khoảng giá và gói mẫu trên hồ sơ công khai (UC-11, UC-12) đổi theo vì các truy vấn sẵn có đọc `template_price_item`.

### 9.3. Đối tác (5a)

| Phương thức | Đường dẫn | Vai trò | Response, lỗi |
|---|---|---|---|
| GET | `/api/supplier/partners` | `SUPPLIER_ADMIN` | 200 `PartnerRow[] { partnershipId, partnerId, partnerName, startedAt, latestPriceList: { id, versionNo, status } \| null, latestContract: { id, contractNo, status } \| null }` (quan hệ `ACTIVE`, sắp theo tên) |
| GET | `/api/supplier/partners/{partnershipId}` | `SUPPLIER_ADMIN` | 200 `PartnerDetail { partnershipId, status, startedAt, partner { id, name, taxCode, address }, priceLists: PriceListRow[], contracts: ContractRow[] }`. 404 |
| GET | `/api/company/partners` | `COMPANY_ADMIN` | Như phía nhà cung cấp, `partnerName` là tên hiển thị nhà cung cấp; `latest*` bỏ bản nháp và hợp đồng chưa từng gửi |
| GET | `/api/company/partners/{partnershipId}` | `COMPANY_ADMIN` | Như trên, lọc như mục 8, đề xuất 8 |

`PriceListRow { id, versionNo: number \| null, status, proposedEffectiveDate, effectiveDate, partnershipId, partnerName }`, nháp trước rồi `version_no` giảm dần. `ContractRow { id, contractNo, status, startDate, endDate, partnershipId, partnerName, sentEver: boolean }`, mới nhất trước.

### 9.4. Phiên bản bảng giá phía nhà cung cấp (`SUPPLIER_ADMIN`, 5a)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/supplier/price-lists?status=` | | 200 `PriceListRow[]` mọi đối tác |
| POST | `/api/supplier/partners/{partnershipId}/price-lists` | | 201 `PriceListDetail` bản mới; 200 bản nháp sẵn có (3b.2). Chép theo BR-16.12: nguồn là phiên bản `CONFIRMED` mới nhất, nếu không thì `ACTIVE`, nếu không thì `REJECTED` gần nhất, nếu không thì bảng giá mẫu (gói chưa xóa có giá mẫu). Chép sâu gói (mã, tên, phần, nhóm, danh sách cơ cấu món) và đơn giá; ghi chú, ngày áp dụng không chép. 409 câu 2.1; 409 câu 3.1 kèm `priceListId`; 409 câu 4.1; 404 |
| GET | `/api/supplier/price-lists/{id}` | | 200 `PriceListDetail` (dưới bảng). 404 |
| PUT | `/api/supplier/price-lists/{id}` | `{ proposedEffectiveDate, note, adjustmentReason, prices: { itemId, unitPrice: number \| null }[] }` | 200 `PriceListDetail`. Chỉ `DRAFT`, không thì 409 "Trạng thái đã thay đổi, vui lòng tải lại."; 400 `note`, `adjustmentReason` quá 2000 ký tự, đơn giá âm hoặc quá 10.000.000; `itemId` không thuộc phiên bản 404 |
| POST | `/api/supplier/price-lists/{id}/packages` | `{ templatePackageId }` | 201 `PriceListDetail`. Chép gói mẫu `ACTIVE` chưa xóa kèm cơ cấu; đơn giá = giá mẫu nếu có. 409 "Gói <mã> đã có trong phiên bản."; 400 "Gói <mã> đang ngừng dùng."; 409 trạng thái như PUT; 404 |
| DELETE | `/api/supplier/price-lists/{id}/packages/{itemId}` | | 200 `PriceListDetail`. Xóa `price_list_package` và bản chép. 409 trạng thái; 404 |
| GET | `/api/supplier/price-lists/{id}/packages/{itemId}` | | 200 `PackageResponse` của UC-28 (cây của bản chép; `usedInPriceList: true`, `samplePrice: null`) |
| PUT | `/api/supplier/price-lists/{id}/packages/{itemId}` | `PackageRequest` của UC-28 | 200 `PackageResponse`. Kiểm bằng `PackageStructureValidator` như UC-28, nhóm món và cơ cấu món phải thuộc nhà cung cấp; `code` khác mã hiện tại thì 400 `errors.code` "Không đổi được mã gói trong bảng giá."; 409 trạng thái; 404 |
| POST | `/api/supplier/price-lists/{id}/send` | `{ confirmDroppedPackages: boolean }` | 200 `{ priceList: PriceListDetail, message: "Đã gửi bảng giá phiên bản <số> cho <tên doanh nghiệp>." }`. Khóa `partnership` (`PESSIMISTIC_WRITE`), kiểm theo thứ tự: 409 trạng thái; 409 câu 2.1; 400 câu 6.1 với `errors["packages.<itemId>"]` ("Vui lòng nhập đơn giá lớn hơn 0." hoặc câu lỗi cơ cấu đầu tiên), phiên bản không có gói thì `errors.packages` "Phiên bản phải có ít nhất một gói."; 400 câu 6.2 `errors.proposedEffectiveDate` (trống thì "Vui lòng nhập ngày áp dụng."); 400 câu 6.3 `errors.adjustmentReason` khi cặp đã có phiên bản được cấp số; 409 câu 6.4 khi có phiên bản `CONFIRMED` có `effective_date` sau hôm nay; 409 câu 5b.2 kèm `droppedPackages: { code, servingMenuName }[]` khi chưa có cờ (đợt này luôn rỗng, `shortcut:`). Đạt: cấp `version_no = max + 1` nếu chưa có, `PENDING`, `sent_at`, email |
| POST | `/api/supplier/price-lists/{id}/withdraw` | | 200 `{ priceList, message: "Đã thu hồi phiên bản <số> về nháp." }`. Chỉ `PENDING` (kể cả xung đột `@Version`), không thì 409 "Trạng thái đã thay đổi, vui lòng tải lại."; giữ `version_no`; email |

`PriceListDetail { id, partnershipId, partnerName, versionNo, status, proposedEffectiveDate, effectiveDate, note, adjustmentReason, rejectReason, previousRejectReason, requiresReason, sentAt, respondedAt, confirmedByName, packages: { itemId, packageId, code, name, unitPrice: number \| null, portions: SummaryPortion[] }[], diff: PriceListDiff \| null }`. `previousRejectReason`: lý do từ chối của nguồn chép khi nguồn là phiên bản `REJECTED`.

`PriceListDiff { baseVersionNo, structureChanged, packages: { code, name, change: ADDED \| REMOVED \| CHANGED \| UNCHANGED, oldPrice, newPrice, groups: { portionName, categoryName, change: ADDED \| REMOVED \| CHANGED, oldRole, newRole, oldQuantity, oldItemCount, newQuantity, newItemCount, addedItems: string[], removedItems: string[] }[] }[] }`. Hàm so sánh thuần, có test đơn vị; `structureChanged` đúng khi có khác biệt ngoài giá, kể cả gói thêm hoặc bỏ (BR-16.4, BR-16.13).

### 9.5. Bảng giá phía doanh nghiệp (`COMPANY_ADMIN`, 5a)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/company/price-lists?status=` | | 200 `PriceListRow[]` không gồm `DRAFT` |
| GET | `/api/company/price-lists/{id}` | | 200 `PriceListDetail`. `DRAFT` hoặc không thuộc doanh nghiệp 404 |
| POST | `/api/company/price-lists/{id}/confirm` | | 200 `{ priceList, message: "Bảng giá phiên bản <số> có hiệu lực từ <ngày>." }`. Không còn `PENDING` (kể cả xung đột `@Version`) 409 câu 3.1 "Bảng giá không còn chờ xác nhận."; tính `effective_date` (BR-17.2: ngày đề xuất nếu sau hôm nay, không thì hôm sau; rồi hàm BR-17.3 rỗng), lưu `structure_changed`, `confirmed_by_id`, `responded_at`, `CONFIRMED`; gọi hàm BR-17.5 rỗng khi đổi cơ cấu; email |
| POST | `/api/company/price-lists/{id}/reject` | `{ reason }` | 200 `{ priceList, message: "Đã từ chối bảng giá phiên bản <số>." }`. 400 câu 3a.2.1 "Vui lòng nhập lý do từ chối." (trống sau trim), quá 1000 ký tự; 409 câu 3.1; email |
| POST | `/api/company/price-lists/{id}/activate` | | 200 `{ priceList, message: "Bảng giá phiên bản <số> đang được áp dụng." }`. Đã `ACTIVE` thì trả nguyên; không phải `CONFIRMED` 409 "Trạng thái đã thay đổi, vui lòng tải lại."; `effective_date` sau hôm nay 409 "Chưa tới ngày hiệu lực <ngày>."; `ACTIVE` cũ của cặp sang `SUPERSEDED` (`shortcut:` thay tác vụ 00:00) |

### 9.6. Hợp đồng phía nhà cung cấp (`SUPPLIER_ADMIN`, 5b)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/supplier/contracts?status=` | | 200 `ContractRow[]` mọi đối tác |
| GET | `/api/supplier/partners/{partnershipId}/contract-eligibility` | | 200 `{ templates: { id, name }[] }`. 409 câu 2.1 "Cần có quan hệ hợp tác đang hoạt động và bảng giá đã được doanh nghiệp xác nhận trước khi tạo hợp đồng."; 409 câu 2.2 kèm `contractId`; 404 |
| POST | `/api/supplier/partners/{partnershipId}/contracts` | `{ templateId }` | 201 `{ contract: ContractDetail, message: "Đã tạo hợp đồng <số>." }`. Kiểm lại như trên trong giao dịch (khóa `partnership`; vi phạm chỉ mục mở đổi thành câu 2.2); cấp số `HĐ-<năm>-<4 chữ số>` theo năm hiện tại; điền người đại diện, chức vụ từ hợp đồng gần nhất của cặp; địa chỉ giao chép từ công ty (mục 8, đề xuất 13); bếp B01; Phần B chép từ mẫu; `start_date`, `end_date`, thanh toán, phạm vi để trống. 404 mẫu không tồn tại |
| GET | `/api/supplier/contracts/{id}` | | 200 `ContractDetail`. 404 |
| PUT | `/api/supplier/contracts/{id}` | `ContractRequest` | 200 `{ contract, warnings: string[] }`. Chỉ `DRAFT`, `REJECTED`, không thì 409 "Trạng thái đã thay đổi, vui lòng tải lại."; 400 câu 6.1 kèm `errors` theo đường dẫn; 409 câu 6.2 (hợp đồng cùng cặp ở `CONFIRMED`, `ACTIVE` có khoảng `[start, end]` giao); cảnh báo mục 5.2 |
| GET | `/api/supplier/contracts/{id}/pdf` | | 200 `application/pdf` `inline`, sinh tại chỗ từ dữ liệu đã lưu (Phần A, câu giá, Phần B; không in bảng giá). 404 |
| POST | `/api/supplier/contracts/{id}/send` | | 200 `{ contract, message: "Đã gửi hợp đồng <số>.", warnings }`. Chỉ `DRAFT`, `REJECTED`; 400 câu 10.1 `errors.startDate`; kiểm lại như PUT (400 câu 6.1 khi bản lưu thiếu trường, 409 câu 6.2); 409 câu 2.1 khi quan hệ không `ACTIVE`; sinh PDF, lưu file, `sent_pdf_key`, `sent_at` (lần đầu), `SENT`, email kèm file cho từng Admin doanh nghiệp |
| POST | `/api/supplier/contracts/{id}/withdraw` | | 200 `{ contract, message: "Đã thu hồi hợp đồng <số> về nháp." }`. Chỉ `SENT` (kể cả xung đột `@Version`), không thì 409 câu 1b.2.1 "Trạng thái đã thay đổi, vui lòng tải lại."; `sent_pdf_key` thành rỗng; email |
| POST | `/api/supplier/contracts/{id}/cancel` | `{ reason }` | 200 `{ contract, message: "Đã hủy hợp đồng <số>." }`. Chỉ `DRAFT`, `REJECTED`; 400 câu 1c.2.1 "Vui lòng nhập lý do hủy.", quá 1000 ký tự; email nếu `sent_at` có giá trị |
| GET | `/api/supplier/contracts/{id}/sent-pdf` | | File PDF đã gửi, `attachment`. 404 khi không có |
| GET | `/api/supplier/contracts/{id}/scan` | | Bản scan, `inline`, `X-Content-Type-Options: nosniff`. 404 khi không có |

`ContractRequest { representativeA, representativeATitle, representativeB, representativeBTitle, servingTarget, scopes: { mealTypeId, weekdays: ("MON"\|"TUE"\|"WED"\|"THU"\|"FRI"\|"SAT"\|"SUN")[], expectedMin, expectedMax }[], delivery: { pointName, street, wardId, receiverName, receiverPhone, note }, startDate, endDate, billingCycle: DAY \| WEEK \| MONTH \| QUARTER, paymentDueDays: number \| null, noticeDays, partBText }`. Kiểm theo bảng mục 5.2; `mealTypeId` không thuộc ca phục vụ của nhà cung cấp thì lỗi trường "Loại bữa không có trong ca phục vụ của nhà cung cấp."; chu kỳ `DAY` thì bỏ qua `paymentDueDays` và lưu rỗng.

`ContractDetail { id, contractNo, status, partnershipId, templateName, partyA { legalName, taxCode, address, representative, representativeTitle }, partyB { legalName, taxCode, address, representative, representativeTitle, kitchen { code, name, address } }, servingTarget, scopes: { mealTypeId, mealTypeName, weekdays, expectedMin, expectedMax }[], delivery: { pointName, street, wardId, wardName, provinceId, provinceName, receiverName, receiverPhone, note }, startDate, endDate, billingCycle, paymentDueDays, noticeDays, priceClause, partBText, sentAt, hasSentPdf, confirmedAt, confirmedByName, hasScan, scanFileName, rejectReason, cancelReason, supplierMealTypes: { id, name }[] }`. `partyA` là doanh nghiệp, `partyB` là nhà cung cấp. `supplierMealTypes` là danh sách chọn của ô "Loại bữa".

### 9.7. Hợp đồng phía doanh nghiệp (`COMPANY_ADMIN`, 5b)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/company/contracts?status=` | | 200 `ContractRow[]`, chỉ hợp đồng có `sent_at` |
| GET | `/api/company/contracts/{id}` | | 200 `ContractDetail`. Chưa từng gửi hoặc không thuộc doanh nghiệp 404 |
| GET | `/api/company/contracts/{id}/sent-pdf` | | Như phía nhà cung cấp |
| GET | `/api/company/contracts/{id}/scan` | | Như phía nhà cung cấp |
| POST | `/api/company/contracts/{id}/confirm` | `multipart/form-data`, phần `scan` tùy chọn | 200 `{ contract, message }`. Thứ tự: 409 câu 3.1 "Hợp đồng không còn chờ xác nhận." khi không còn `SENT` (kể cả xung đột `@Version`); 409 câu 4.2 khi `end_date` trước hôm nay; 400 câu 4.1 khi file sai loại (kiểm theo byte đầu, `FileStorage`) hoặc quá 5 MB; lưu file, `confirmed_by_id`, `confirmed_at`; `start_date` sau hôm nay thì `CONFIRMED`, câu "Hợp đồng <số> đã được xác nhận, hiệu lực từ <ngày>."; không thì `ACTIVE`, câu "Hợp đồng <số> đã có hiệu lực.", email hai bên |
| POST | `/api/company/contracts/{id}/reject` | `{ reason }` | 200 `{ contract, message: "Đã từ chối hợp đồng <số>." }`. 400 câu 3a.2.1; 409 câu 3.1; email |
| POST | `/api/company/contracts/{id}/activate` | | 200 `{ contract, message: "Hợp đồng <số> đã có hiệu lực." }`. Đã `ACTIVE` thì trả nguyên; không phải `CONFIRMED` 409 trạng thái; `start_date` sau hôm nay 409 "Chưa tới ngày bắt đầu <ngày>."; `end_date` trước hôm nay 409 câu 4.2; email hai bên (`shortcut:` thay tác vụ 00:00) |

### 9.8. Trang tổng quan

| Phương thức | Đường dẫn | Vai trò | Response |
|---|---|---|---|
| GET | `/api/company/dashboard` | `COMPANY_ADMIN` | Thêm `pendingPriceLists`, `pendingContracts` vào phản hồi sẵn có |
| GET | `/api/supplier/dashboard` | `SUPPLIER_ADMIN` | 200 `{ rejectedPriceLists, sentContracts }` (mục 6.1); ô "Lời mời mới" giữ endpoint `new-count` |

## Phụ lục A. Phần B của mẫu hợp đồng mặc định (đã duyệt 25/11/2026)

Văn bản tĩnh, không có trường trộn (BR-18.3); mọi số liệu vận hành dẫn chiếu Phần A.

**Điều 1. Đối tượng hợp đồng.** Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.

**Điều 2. Thực đơn và đặt suất ăn.** Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.

**Điều 3. Đơn giá và cơ cấu suất ăn.** Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.

**Điều 4. Giao nhận.** Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.

**Điều 5. Chất lượng và an toàn thực phẩm.** Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.

**Điều 6. Thanh toán.** Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.

**Điều 7. Quyền và nghĩa vụ của Bên A.** Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.

**Điều 8. Quyền và nghĩa vụ của Bên B.** Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.

**Điều 9. Chấm dứt hợp đồng.** Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.

**Điều 10. Giải quyết tranh chấp.** Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.

**Điều 11. Điều khoản chung.** Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.
