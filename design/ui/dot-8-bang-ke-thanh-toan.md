# Thiết kế đợt 8: Bảng kê và thanh toán

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1) cho đợt 8 của `sitemap-va-phan-quyen.md` mục 5.2, chế độ một phiên (ADR-008 cập nhật 25/11/2026). Viết ngày 25/11/2026 theo đặc tả UC-22 (BR-22.1 đến BR-22.17), BR-37.7, BR-38.6, BR-21.8, Q-24, Q-82, Q-86, Q-87, Q-93, Q-94 (bảng kê do nhà cung cấp lập ở trạng thái Nháp rồi gửi, chu kỳ Ngày tự lập; thay Q-70, Q-88). Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 25/11/2026 (mục 9 như đề xuất, riêng đề xuất 4 theo review Q-94).

Đợt chia hai lượt nối tiếp, mỗi lượt một phiên, nối bằng `/handoff`:

| Lượt | Nội dung | Mục |
|---|---|---|
| 8a | Danh mục ngân hàng; phương thức thanh toán của nhà cung cấp (luồng 5b); nhà cung cấp lập bảng kê nháp theo kỳ, sửa hạn, gửi (bước 1 đến 4, luồng 3a); hệ thống tự lập bảng kê cho đơn chu kỳ Ngày (luồng 1a); khung "Kỳ chờ lập bảng kê"; xem danh sách và chi tiết bảng kê (bước 5, 6) | 2, 3, 4 |
| 8b | Phiếu thanh toán, hộp thoại thanh toán kèm mã VietQR (bước 7, 8); xác nhận đã thu, nhãn "Trễ hạn" (bước 9, 10); chế độ demo (luồng 8a); hủy lần thu (luồng 10a); quá hạn và nhắc (luồng 1d); sổ đối soát (luồng 5a) | 5, 6, 7 |

## 1. Các trang

Số bước, luồng theo đặc tả UC-22 sau Q-94 (thêm bước gửi bảng kê nên các bước từ 4 cũ lùi 2 số).

| Trang | Đường dẫn | Ai vào được | Nguồn | Lượt |
|---|---|---|---|---|
| Phương thức thanh toán | `/supplier/payment-methods` | `SUPPLIER_ADMIN` | Luồng 5b | 8a |
| Bảng kê của nhà cung cấp (khung "Kỳ chờ lập bảng kê", thẻ "Bảng kê", "Sổ đối soát"), nút "Lập bảng kê" | `/supplier/statements` | `SUPPLIER_ADMIN` | Bước 1, 5, luồng 5a | 8a (thẻ Sổ đối soát ở 8b) |
| Chi tiết bảng kê: bảng kê nháp (sửa hạn, gửi), xác nhận phiếu, hủy lần thu | `/supplier/statements/:id` | `SUPPLIER_ADMIN` | Bước 2 đến 4, 6, 9, 10, luồng 3a, 10a | 8a (thao tác thanh toán ở 8b) |
| Lập bảng kê | Hộp thoại mở từ nút "Lập bảng kê" trên `/supplier/statements` và `/supplier/contracts/:id` | `SUPPLIER_ADMIN` | Bước 1, 2 | 8a |
| Bảng kê của doanh nghiệp (thẻ "Bảng kê", "Sổ đối soát") | `/company/statements` | `COMPANY_ADMIN` | Bước 5, luồng 5a | 8a (thẻ Sổ đối soát ở 8b) |
| Chi tiết bảng kê, thanh toán | `/company/statements/:id` | `COMPANY_ADMIN` | Bước 6 đến 8, luồng 8a | 8a (thao tác ở 8b) |

Hai trang chờ `todo` trong `router.tsx` (`/supplier/statements/*`, `/company/statements/*`) được thay bằng trang thật; thêm `/supplier/payment-methods` và mục menu "Phương thức thanh toán" dưới nhóm "Thanh toán" của nhà cung cấp.

Nhãn trạng thái bảng kê: `DRAFT` "Nháp" (chỉ nhà cung cấp thấy), `UNPAID` "Chờ thanh toán", `PARTIALLY_PAID` "Thanh toán một phần", `PAID` "Đã thanh toán"; cờ `overdue` hiện thêm nhãn "Quá hạn". Nhãn lần thu: `PENDING` "Chờ xác nhận", `RECORDED` "Đã thu", `VOIDED` "Đã hủy". Nguồn lần thu `SIMULATED` hiện "Mô phỏng"; lần thu có ngày nhận sau hạn thanh toán hiện thêm nhãn "Trễ hạn". Nhãn phương thức: `CASH` "Tiền mặt", `BANK_TRANSFER` "Chuyển khoản"; trạng thái `ACTIVE` "Đang dùng", `INACTIVE` "Ngưng dùng".

## 2. Lượt 8a: Danh mục ngân hàng và phương thức thanh toán (luồng 5b, BR-22.12)

### 2.1. Danh mục ngân hàng

Bảng `bank` nạp sẵn bằng migration các ngân hàng phổ biến kèm mã BIN theo danh sách thành viên NAPAS (vd Vietcombank 970436, VietinBank 970415, BIDV 970418, Agribank 970405, Techcombank 970407, MB 970422, ACB 970416, VPBank 970432, TPBank 970423, Sacombank 970403, cùng các ngân hàng khác). Danh mục chỉ đọc, không có màn hình quản trị ở giai đoạn 1.

### 2.2. Trang `/supplier/payment-methods`

- Bảng: loại, ngân hàng, số tài khoản, chủ tài khoản, trạng thái, thao tác (Sửa, Ngưng dùng hoặc Dùng lại, Xóa). Nút "Thêm phương thức" mở hộp thoại.
- Hộp thoại: chọn loại; với Chuyển khoản thì ô chọn ngân hàng có tìm kiếm (tên viết tắt và tên đầy đủ), số tài khoản (chỉ chữ số, 6 đến 19 ký tự, đề xuất), chủ tài khoản (tự chuyển chữ hoa không dấu, vì ứng dụng ngân hàng hiển thị dạng này, đề xuất). Lưu thành công hiện "Đã lưu phương thức thanh toán."
- Phương thức đã dùng cho lần thu (có phiếu bất kỳ trạng thái nào trỏ tới): ẩn nút Sửa và Xóa, chỉ Ngưng dùng hoặc Dùng lại; dòng ghi "Đã dùng cho lần thu".
- Mỗi nhà cung cấp tối đa một phương thức Tiền mặt (đề xuất); số tài khoản trùng trong cùng ngân hàng của cùng nhà cung cấp bị chặn (đề xuất).

## 3. Lượt 8a: Lập và gửi bảng kê (bước 1 đến 4, luồng 1a, 3a, Q-94)

Không có tác vụ tạo bảng kê theo kỳ. Chu kỳ Tuần, Tháng, Quý do nhà cung cấp lập; chu kỳ Ngày do hệ thống tự lập khi đơn hoàn thành.

### 3.1. Kỳ thanh toán và hạn đề xuất (BR-22.1, BR-22.3, BR-22.5)

| Chu kỳ | Kỳ | Lập | Hạn thanh toán |
|---|---|---|---|
| Ngày | Từng đơn | Hệ thống tự lập và gửi khi đơn chuyển `COMPLETED` | Ngày hoàn thành, không sửa |
| Tuần | Thứ Hai đến Chủ Nhật | Nhà cung cấp, từ ngày sau ngày cuối kỳ | Đề xuất: ngày cuối kỳ cộng `payment_due_days`; ngày đó đã trước ngày lập thì ngày lập cộng `payment_due_days` |
| Tháng | Ngày 1 đến ngày cuối tháng | Như trên | Như trên |
| Quý | Tháng đầu đến tháng cuối quý | Như trên | Như trên |

- Kỳ đầu cắt từ ngày bắt đầu hợp đồng; kỳ cuối cắt tới ngày phục vụ cuối (giai đoạn 1 là ngày kết thúc hợp đồng; khi làm UC-21 sẽ là ngày chấm dứt nếu có).
- Ràng buộc hạn khi thiết lập hay thay đổi (lập, sửa nháp): không trước ngày lập; không sau mốc trần = ngày kết thúc hợp đồng cộng `payment_due_days`. Khi gửi: không trước ngày gửi. Ngày lập đã sau mốc trần (đơn hoàn thành rất muộn) thì hạn bằng ngày lập, không sửa.
- Hạn đề xuất luôn được kẹp vào khoảng hợp lệ ở trên.

### 3.2. Hộp thoại "Lập bảng kê" (bước 1, 2)

- Mở từ trang `/supplier/statements` (chọn hợp đồng trước) hoặc trang chi tiết hợp đồng (hợp đồng chu kỳ Tuần, Tháng, Quý ở `ACTIVE`, `TERMINATING`, `EXPIRED`, `TERMINATED`).
- Danh sách các kỳ đã kết thúc có đơn `COMPLETED` chưa vào bảng kê với ngày phục vụ trong kỳ: kỳ, số đơn, tổng tiền. Không có kỳ nào thì hiện "Không có kỳ thanh toán nào cần lập bảng kê." (2.1).
- NCC chọn một kỳ và bấm "Lập bảng kê": hệ thống gom các đơn đó (BR-22.2), tổng tiền bằng tổng `meal_order.total_amount`, tạo bảng kê `DRAFT` với hạn đề xuất, chưa có số; chuyển tới trang chi tiết bảng kê nháp. Câu "Đã lập bảng kê nháp kỳ <dd/MM/yyyy> đến <dd/MM/yyyy>." (đề xuất).
- Một kỳ có thể có nhiều bảng kê: đơn hoàn thành sau khi kỳ đã có bảng kê thì kỳ đó xuất hiện lại trong danh sách (BR-22.2, BR-22.10).
- Đồng thời: khóa dòng `contract`, gom lại đơn trong giao dịch; không còn đơn thì 409 "Các đơn của kỳ này đã được lập bảng kê." (2.2).

### 3.3. Bảng kê nháp (bước 3, 4, luồng 3a)

- Trang chi tiết bảng kê ở `DRAFT` hiện nhãn "Nháp", dòng nhắc "Doanh nghiệp chưa thấy bảng kê này cho tới khi bạn gửi." (đề xuất), ô hạn thanh toán sửa được, nút "Lưu" (luồng 3a, câu "Đã lưu hạn thanh toán.") và "Gửi bảng kê".
- Gửi: kiểm hạn theo 3.1 (4.1 "Hạn thanh toán không được trước ngày lập bảng kê.", 4.2 "Hạn thanh toán không được sau <dd/MM/yyyy>, là ngày kết thúc hợp đồng cộng <n> ngày thanh toán.", 4.3 "Hạn thanh toán không được trước ngày gửi bảng kê."), cấp số bảng kê, chuyển `UNPAID`, ghi người gửi và thời điểm, email Admin doanh nghiệp. Câu "Đã gửi bảng kê <số> cho doanh nghiệp." (đề xuất).
- Đã gửi thì ô hạn chỉ đọc. Sửa hoặc gửi bảng kê không còn `DRAFT`: 409 "Trạng thái đã thay đổi, vui lòng tải lại."
- Không có xóa nháp ở giai đoạn 1 (đặc tả không có); nháp lập nhầm kỳ thì vẫn gửi được vì số liệu do hệ thống tính.

### 3.4. Bảng kê của đơn chu kỳ Ngày (luồng 1a, BR-38.6)

`DeliveryService` gọi `StatementService.onOrderCompleted` trong giao dịch chuyển `COMPLETED` (cả doanh nghiệp xác nhận lẫn nhà cung cấp đánh dấu hoàn thành). Hợp đồng chu kỳ Ngày thì tạo ngay bảng kê `UNPAID` cho đơn đó: kỳ là ngày phục vụ, hạn là ngày hoàn thành, cấp số, người lập và người gửi để trống (hệ thống), email Admin doanh nghiệp. Chu kỳ khác không làm gì.

### 3.5. Khung "Kỳ chờ lập bảng kê" (điểm 5 của review Q-94)

Đầu trang `/supplier/statements`: các kỳ đã kết thúc còn đơn chưa vào bảng kê của mọi hợp đồng (hợp đồng, kỳ, số đơn, tổng tiền, nút "Lập bảng kê") và các bảng kê nháp chưa gửi. Không có gì thì ẩn khung. Không gửi email nhắc.

### 3.6. Thông báo khi gửi

Email cho mọi Admin doanh nghiệp: tiêu đề "Bảng kê <số> của hợp đồng <số hợp đồng>", nội dung kỳ, tổng tiền, hạn thanh toán, liên kết tới trang chi tiết. Chưa có chuông thông báo trong ứng dụng (UC-41, đợt 9).

### 3.7. Số bảng kê (BR-22.16)

`BK-<năm gửi>-<5 chữ số>` theo dãy riêng của nhà cung cấp và năm, cấp khi gửi (chu kỳ Ngày: khi tự lập) bằng bảng đếm (cùng cách với `CodeSequence`, `ContractService.nextNumber`). Bảng kê nháp hiện "Nháp" thay cho số.

## 4. Lượt 8a: Xem bảng kê (bước 5, 6)

### 4.1. Danh sách `/supplier/statements`, `/company/statements`

- Bộ lọc: trạng thái (Tất cả, Nháp (chỉ nhà cung cấp), Chưa thanh toán đủ, Quá hạn, Đã thanh toán), đối tác (doanh nghiệp hoặc nhà cung cấp). Doanh nghiệp không thấy bảng kê `DRAFT`. Không phân trang ở giai đoạn 1, sắp theo ngày lập mới nhất (đề xuất).
- Cột: số bảng kê, đối tác, số hợp đồng, kỳ, tổng tiền, đã thu, còn phải thu, hạn thanh toán, trạng thái. Trên điện thoại hiển thị dạng thẻ.

### 4.2. Chi tiết `/supplier/statements/:id`, `/company/statements/:id`

- Đầu trang: số bảng kê, nhãn trạng thái, nhãn "Quá hạn"; đối tác, hợp đồng, kỳ, ngày lập, người lập, ngày gửi, hạn thanh toán. Doanh nghiệp mở bảng kê nháp: 404.
- Ba ô số: Tổng tiền, Đã thu, Còn phải thu.
- Bảng theo ngày phục vụ và gói: ngày, mã đơn, gói, số suất (số nhận), đơn giá, giá trị. Mã đơn liên kết tới trang chi tiết đơn của đợt 7.
- Danh sách phiếu thanh toán (lượt 8b): mã phiếu, ngày tạo, phương thức trên phiếu, số tiền yêu cầu, trạng thái, số thực nhận, ngày nhận (kèm nhãn "Trễ hạn" khi sau hạn thanh toán), phương thức thực tế, mã giao dịch, nguồn, lý do hủy.

## 5. Lượt 8b: Thanh toán (bước 7 đến 10, luồng 8a, 10a)

### 5.1. Doanh nghiệp tạo phiếu (bước 7, 8, BR-22.13, BR-22.14)

- Trang chi tiết bảng kê của doanh nghiệp có khung "Thanh toán": danh sách phương thức `ACTIVE` của nhà cung cấp dạng nút chọn (Chuyển khoản hiện ngân hàng và bốn số cuối tài khoản), nút "Thanh toán".
- Không có phương thức đang dùng: ẩn nút, hiện "Nhà cung cấp chưa khai phương thức thanh toán." (6.1). Đang có phiếu `PENDING`: thay nút bằng "Xem thông tin thanh toán" mở lại hộp thoại của phiếu đó. Bảng kê `PAID`: ẩn khung.
- Bấm "Thanh toán": tạo phiếu `PENDING`, mã `PM-<năm>-<5 chữ số>`, số tiền yêu cầu bằng số còn phải thu; email nhà cung cấp "Doanh nghiệp <tên> đã tạo phiếu thanh toán <mã phiếu> cho bảng kê <số>."; mở hộp thoại.
- Hộp thoại Chuyển khoản: mã VietQR, ngân hàng, số tài khoản, chủ tài khoản, số tiền, nội dung chuyển khoản `<mã phiếu> <số hợp đồng không dấu, không gạch>` (vd `PM-2026-00008 HD20260015`), mỗi dòng có nút sao chép; câu hướng dẫn "Quét mã bằng ứng dụng ngân hàng. Nhà cung cấp sẽ xác nhận khi nhận được tiền." (đề xuất). Hộp thoại Tiền mặt: số tiền và mã phiếu.
- Mã VietQR: backend tạo chuỗi theo chuẩn EMVCo của NAPAS (QR động có số tiền, dịch vụ `QRIBFTTA`, mã BIN, số tài khoản, số tiền, nội dung ở trường 62.08, CRC16-CCITT), frontend vẽ ảnh QR từ chuỗi đó trên trình duyệt; không gửi dữ liệu ra dịch vụ ngoài (Q-93).

### 5.2. Chế độ demo (luồng 8a, BR-22.17)

- Cấu hình `app.payment.demo-mode` (mặc định `false`, bật trong `application-local.yaml`). API hộp thoại trả `simulationEnabled`.
- Bật: hộp thoại Chuyển khoản có nút "Xác nhận đã thanh toán". Bấm thì phiếu chuyển `RECORDED` với số thực nhận bằng số yêu cầu, phương thức thực tế là phương thức trên phiếu, ngày nhận hôm nay, nguồn `SIMULATED`; tính lại bảng kê như bước 10; email nhà cung cấp. Tắt: endpoint trả 404.

### 5.3. Nhà cung cấp xác nhận đã thu (bước 9, 10, BR-22.7)

- Phiếu `PENDING` trên trang chi tiết bảng kê của nhà cung cấp có nút "Xác nhận đã thu", mở hộp thoại: số tiền thực nhận (mặc định số yêu cầu), ngày nhận (mặc định hôm nay, không sau hôm nay), phương thức thực tế (mặc định phương thức trên phiếu, chọn trong mọi phương thức của nhà cung cấp kể cả đã ngưng dùng), mã giao dịch (bắt buộc với Chuyển khoản, đề xuất).
- Số tiền không lớn hơn 0 hoặc vượt số còn phải thu: 400 "Số tiền ghi nhận không hợp lệ. Số còn phải thu là <số tiền còn phải thu>." (10.1).
- Thành công: phiếu `RECORDED`, gắn nhãn "Trễ hạn" nếu ngày nhận sau hạn thanh toán của bảng kê (BR-22.8, Q-94); bảng kê `PAID` khi đã thu đủ, ngược lại `PARTIALLY_PAID`; `PAID` thì bỏ cờ quá hạn; email Admin doanh nghiệp. Câu "Đã ghi nhận <số tiền> cho bảng kê <số>." (đề xuất).
- Khóa dòng `statement` khi tạo phiếu, xác nhận, mô phỏng, hủy lần thu; trạng thái phiếu đã đổi thì 409 "Trạng thái đã thay đổi, vui lòng tải lại."

### 5.4. Hủy lần thu (luồng 10a, BR-22.11)

- Lần thu `RECORDED` có nút "Hủy lần thu", hộp thoại bắt buộc lý do. Thiếu lý do: 400 "Vui lòng nhập lý do hủy lần thu."
- Thành công: `VOIDED`, giữ lại trong danh sách kèm lý do, người hủy, thời điểm; tính lại bảng kê (`UNPAID` nếu không còn lần thu nào); email Admin doanh nghiệp; câu "Đã hủy lần thu <số tiền> ngày <dd/MM/yyyy>."

### 5.5. Nhật ký (NFR-09)

Chưa có bảng nhật ký chung. Đợt này lưu người và thời điểm trực tiếp trên dòng: phiếu có người tạo, người xác nhận, người hủy kèm thời điểm; bảng kê có người lập, thời điểm lập, người gửi, thời điểm gửi (BR-22.15). Đủ trả lời "ai, lúc nào" cho UC-22; bảng nhật ký chung để đợt dọn cuối.

## 6. Lượt 8b: Quá hạn và nhắc (luồng 1d, BR-22.8)

- Tác vụ quét mỗi phút: bảng kê đã gửi (`UNPAID`, `PARTIALLY_PAID`) có hạn thanh toán trước hôm nay thì bật `overdue`; bảng kê `DRAFT` không bao giờ quá hạn. Bảng kê đã `PAID` thì cờ tắt.
- Email nhắc Admin doanh nghiệp vào ngày đầu quá hạn, sau đó cứ 7 ngày một lần cho tới khi thu đủ; chống trùng bằng `dedupe_key` `statement-overdue:<id>:<số tuần>`.
- Lần thu bị hủy làm bảng kê đã quá hạn thiếu tiền trở lại thì lần quét sau bật lại cờ.

## 7. Lượt 8b: Sổ đối soát (luồng 5a) và đơn chu kỳ Ngày

### 7.1. Sổ đối soát

- Thẻ "Sổ đối soát" trên trang danh sách bảng kê: chọn hợp đồng (bắt buộc), khoảng ngày (mặc định tháng hiện tại, tối đa 93 ngày, đề xuất).
- Mỗi ngày phục vụ có đơn một dòng: số đặt, số giao, số nhận (chấp nhận), giá trị, đã thu (lần thu `RECORDED` có ngày nhận trong ngày đó), còn nợ lũy kế từ đầu hợp đồng tới hết ngày đó. Dòng tổng cuối bảng. Đơn giá theo gói xem ở chi tiết bảng kê, vì một ngày có thể có nhiều gói.

### 7.2. Đơn chu kỳ Ngày (BR-37.7)

`OrderDetail.awaitingPayment` từ đợt 7 nay tính thật: `true` khi bảng kê tự lập của đơn (mục 3.4) chưa `PAID`. Thêm `statementId` để trang đơn liên kết tới bảng kê (lượt 8a).

## 8. Ngoài phạm vi đợt 8

| Việc | Quy tắc | Làm ở |
|---|---|---|
| Tự động ghi nhận chuyển khoản qua webhook | Q-86 | Giai đoạn 2 |
| Khoản điều chỉnh bảng kê; bảng kê cho đơn `CANCELLED` có số tính tiền, đơn `DISPUTED` | BR-22.4, BR-22.2, Q-36, Q-54 | Giai đoạn 2 |
| Ngày chấm dứt làm ngày phục vụ cuối | BR-22.3, BR-22.10 | UC-21 (mục 3.1 dùng ngày kết thúc tới khi đó) |
| Xuất Excel sổ đối soát, báo cáo công nợ | UC-23, UC-24 | Giai đoạn 2 |
| Số đếm "bảng kê quá hạn", "bảng kê chưa thanh toán", "kỳ chờ lập bảng kê" trên trang tổng quan; email nhắc nhà cung cấp lập bảng kê | Sitemap mục 5.3 | Đợt dọn cuối; đợt 8 có khung mục 3.5 trên trang bảng kê |
| Xóa bảng kê nháp | Đặc tả không có | Thêm khi có nhu cầu |
| Chuông thông báo trong ứng dụng | UC-41 | Đợt 9; đợt 8 chỉ email |
| Bảng nhật ký thao tác chung | NFR-09 | Đợt dọn cuối (mục 5.5) |

## 9. Cần xác nhận

| Số | Vấn đề | Đề xuất |
|---|---|---|
| 1 | Chia lượt | Hai lượt 8a, 8b như bảng đầu file, mỗi lượt một phiên; tự kiểm QA và Security sau mỗi lượt |
| 2 | Cột của bảng kê | Bỏ `late_supplement` của V1 (không còn bảng kê bổ sung "Trễ"); không thêm cột loại, vì chu kỳ Ngày suy ra từ hợp đồng. Không có chỉ mục duy nhất theo kỳ, vì một kỳ có thể có nhiều bảng kê (BR-22.10) |
| 3 | Kỳ nào được lập | Kỳ đã kết thúc (từ ngày sau ngày cuối kỳ) còn đơn có ngày phục vụ trong kỳ chưa vào bảng kê (mục 3.2); khung "Kỳ chờ lập bảng kê" (mục 3.5) thay cho email nhắc |
| 4 | Hạn thanh toán | Đã chốt (Mai Văn Khai, 25/11/2026, review Q-94): sửa được khi bảng kê ở Nháp, khóa khi đã gửi; không trước ngày lập, không sau ngày kết thúc hợp đồng cộng số ngày thanh toán; khi gửi không trước ngày gửi (mục 3.1, 3.3) |
| 5 | Vẽ mã QR | Thêm thư viện frontend `qrcode.react` (vẽ SVG trên trình duyệt); backend chỉ tạo chuỗi VietQR, có test CRC. Phương án khác là ZXing ở backend trả ảnh; cũng thêm một thư viện nên chọn phía frontend cho gọn |
| 6 | Danh mục ngân hàng | Nạp khoảng 30 ngân hàng phổ biến kèm BIN theo danh sách NAPAS; khi lập trình đối chiếu lại từng mã BIN với nguồn công khai của NAPAS, VietQR |
| 7 | Ràng buộc phương thức | Tối đa một Tiền mặt mỗi nhà cung cấp; không trùng (ngân hàng, số tài khoản) trong một nhà cung cấp; phương thức chưa dùng thì sửa, xóa được |
| 8 | Mã giao dịch | Bắt buộc khi phương thức thực tế là Chuyển khoản, không bắt buộc với Tiền mặt (bước 8 chỉ ghi "không bắt buộc với Tiền mặt") |
| 9 | Phương thức thực tế khi xác nhận | Chọn trong mọi phương thức của nhà cung cấp, kể cả đã ngưng dùng, vì doanh nghiệp có thể đã chuyển vào tài khoản cũ |
| 10 | Doanh nghiệp hủy phiếu `PENDING` | Không có (đặc tả không có luồng này). Doanh nghiệp trả khác phiếu thì nhà cung cấp chọn phương thức thực tế khi xác nhận |
| 11 | Sổ đối soát | Bắt buộc chọn một hợp đồng; tối đa 93 ngày; "đã thu" theo ngày nhận của lần thu; "còn nợ" lũy kế (mục 7.1) |
| 12 | Câu thông báo đặc tả không ghi | Các câu có đánh dấu "(đề xuất)" ở mục 2, 5, 11 |
| 13 | Tiền | `BigDecimal`, cột `NUMERIC(14,0)` như `meal_order.total_amount` (nới `statement.total_amount` từ 12 lên 14 chữ số) |

## 10. Ma trận kiểm thử

Mã ca `T8-xx` ghi trong `@DisplayName` của test backend hoặc tên test Vitest, Playwright. Loại: B tích hợp backend, U kiểm thử đơn vị backend, V Vitest, E Playwright, R responsive. Test tác vụ gọi thẳng phương thức quét với `MutableClock`, không chờ lịch.

### 10.1. Lượt 8a: phương thức thanh toán

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T8-01 | Cơ sở dữ liệu mới sau migration đợt 8 | B | Có danh mục ngân hàng, mỗi dòng có BIN 6 chữ số, không trùng BIN |
| T8-02 | Thêm Chuyển khoản đủ trường; thêm Tiền mặt | B, E | 201, câu "Đã lưu phương thức thanh toán."; trạng thái `ACTIVE` |
| T8-03 | Chuyển khoản thiếu ngân hàng, số tài khoản hoặc chủ tài khoản | B, V | 400 "Vui lòng nhập ngân hàng, số tài khoản và chủ tài khoản." |
| T8-04 | Thêm Tiền mặt thứ hai; trùng ngân hàng và số tài khoản | B | 409 câu đề xuất mục 11 |
| T8-05 | Sửa, xóa phương thức chưa dùng | B | 200, 204 |
| T8-06 | Sửa tài khoản hoặc xóa phương thức đã có phiếu | B | 409 câu đề xuất mục 11; ngưng dùng, dùng lại vẫn được |

### 10.2. Lượt 8a: lập và gửi bảng kê

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T8-10 | Hàm tính kỳ và hạn: tuần, tháng, quý; kỳ đầu, kỳ cuối cắt theo thời hạn; hạn đề xuất khi lập đúng lúc, lập muộn (tính từ ngày lập), vượt mốc trần (kẹp), lập sau mốc trần (bằng ngày lập) | U | Đúng mục 3.1 |
| T8-11 | Danh sách kỳ của hợp đồng chu kỳ Tháng có đơn hoàn thành ở hai tháng đã qua và tháng hiện tại | B, E | Hai kỳ đã kết thúc, đúng số đơn, tổng tiền; tháng hiện tại không có |
| T8-12 | Lập kỳ tháng | B, E | 201 `DRAFT`, chưa có số, hạn đề xuất, tổng bằng tổng giá trị các đơn có ngày phục vụ trong kỳ, các đơn trỏ tới bảng kê, ghi người lập; doanh nghiệp không thấy (danh sách không có, chi tiết 404); không gửi email |
| T8-13 | Gửi bảng kê nháp | B, E | `UNPAID`, số `BK-<năm>-00001`, ghi người gửi; email Admin doanh nghiệp; doanh nghiệp thấy; ô hạn chỉ đọc |
| T8-14 | Sửa hạn nháp (luồng 3a): hợp lệ; trước ngày lập; sau mốc trần | B, V | 200 "Đã lưu hạn thanh toán."; 400 4.1; 400 4.2 |
| T8-15 | Gửi khi hạn đã trước ngày gửi | B | 400 "Hạn thanh toán không được trước ngày gửi bảng kê." |
| T8-16 | Sửa hạn hoặc gửi bảng kê đã gửi | B | 409 "Trạng thái đã thay đổi, vui lòng tải lại." |
| T8-17 | Lập kỳ chưa kết thúc; kỳ không còn đơn; không có kỳ nào | B, E | 400 "Không có kỳ thanh toán nào cần lập bảng kê."; hộp thoại hiện cùng câu |
| T8-18 | Lập nhảy kỳ: lập tháng 11 trước tháng 10 | B | Bảng kê tháng 11 chỉ có đơn tháng 11; tháng 10 vẫn trong danh sách |
| T8-19 | Đơn của kỳ đã có bảng kê hoàn thành muộn; hợp đồng `EXPIRED` có đơn kỳ cuối hoàn thành muộn | B | Kỳ đó liệt kê lại; lập được bảng kê thứ hai cho chính kỳ đó |
| T8-20 | Hai yêu cầu lập cùng kỳ cùng lúc | B | Đúng một 201, một 409 "Các đơn của kỳ này đã được lập bảng kê." |
| T8-21 | Hai nhà cung cấp gửi bảng kê cùng năm | B | Mỗi bên dãy riêng, cùng được `BK-<năm>-00001` |
| T8-22 | Chu kỳ Ngày: doanh nghiệp xác nhận nhận hàng; nhà cung cấp đánh dấu hoàn thành | B, E | Mỗi lần ngay một bảng kê `UNPAID` có số cho đơn đó, hạn bằng ngày hoàn thành, email Admin doanh nghiệp; hoàn thành đơn chu kỳ Tuần không tạo bảng kê |
| T8-23 | Lập theo kỳ cho hợp đồng chu kỳ Ngày | B | Danh sách kỳ rỗng; POST 400 câu T8-17 |
| T8-24 | Khung "Kỳ chờ lập bảng kê" có kỳ chưa lập của hai hợp đồng và một nháp chưa gửi | B, E | Hiện đủ; lập, gửi xong thì mất khỏi khung |
| T8-25 | Danh sách, chi tiết bảng kê hai bên | B, E | Đúng cột mục 4; chi tiết gom theo ngày và gói |

### 10.3. Lượt 8b: thanh toán

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T8-30 | Doanh nghiệp tạo phiếu Chuyển khoản | B, E | 201 `PENDING`, mã `PM-<năm>-<5 số>`, số yêu cầu bằng số còn phải thu, nội dung chuyển khoản đúng dạng, có chuỗi VietQR; email nhà cung cấp; hộp thoại hiện mã QR |
| T8-31 | Tạo phiếu Tiền mặt | B, E | Không có chuỗi QR; hộp thoại hiện số tiền và mã phiếu |
| T8-32 | Tạo phiếu khi đang có phiếu `PENDING` | B | 409 "Bảng kê đang có phiếu thanh toán chờ nhà cung cấp xác nhận." |
| T8-33 | Tạo phiếu khi bảng kê `PAID` | B | 409 "Bảng kê đã được thanh toán đủ." |
| T8-34 | Nhà cung cấp chưa có phương thức đang dùng; chọn phương thức đã ngưng hoặc của nhà cung cấp khác | B, E | Trang ẩn nút, hiện "Nhà cung cấp chưa khai phương thức thanh toán."; POST 400 |
| T8-35 | Hai yêu cầu tạo phiếu cùng lúc | B | Đúng một 201, một 409 T8-32 |
| T8-36 | Chuỗi VietQR: CRC16 của "123456789" bằng 29B1; chuỗi mẫu đủ trường 00, 01, 38, 53, 54, 58, 62, 63 | U | Đúng |
| T8-37 | Nội dung chuyển khoản từ số hợp đồng `HĐ-2026-0015` | U | `PM-2026-00008 HD20260015` |
| T8-38 | Xác nhận đủ tiền | B, E | Phiếu `RECORDED`, bảng kê `PAID`, email Admin doanh nghiệp |
| T8-47 | Xác nhận với ngày nhận bằng hạn; sau hạn một ngày; mô phỏng sau hạn | B, E | Không nhãn; `late = true`, trang hiện "Trễ hạn"; mô phỏng sau hạn cũng `late = true` |
| T8-39 | Xác nhận thiếu tiền, rồi doanh nghiệp tạo phiếu mới cho phần còn lại | B | `PARTIALLY_PAID`; phiếu mới có số yêu cầu bằng số còn lại |
| T8-40 | Số tiền bằng 0, âm, vượt số còn phải thu | B, V | 400 "Số tiền ghi nhận không hợp lệ. Số còn phải thu là <số tiền>." |
| T8-41 | Xác nhận với phương thức thực tế khác phiếu (Tiền mặt); Chuyển khoản thiếu mã giao dịch; ngày nhận sau hôm nay | B | 200 lưu phương thức thực tế; 400 câu đề xuất |
| T8-42 | Xác nhận phiếu không còn `PENDING` | B | 409 "Trạng thái đã thay đổi, vui lòng tải lại." |
| T8-43 | Hủy lần thu có lý do | B, E | `VOIDED`, giữ lý do; bảng kê tính lại; câu "Đã hủy lần thu <số tiền> ngày <dd/MM/yyyy>."; email Admin doanh nghiệp |
| T8-44 | Hủy lần thu thiếu lý do; hủy phiếu không `RECORDED` | B, V | 400 "Vui lòng nhập lý do hủy lần thu."; 409 |
| T8-45 | Chế độ demo bật: bấm "Xác nhận đã thanh toán" | B, E | `RECORDED`, nguồn `SIMULATED`, số nhận bằng số yêu cầu; email nhà cung cấp; nhà cung cấp vẫn hủy được |
| T8-46 | Chế độ demo tắt | B | `simulationEnabled = false`; endpoint mô phỏng 404 |

### 10.4. Lượt 8b: quá hạn, sổ đối soát, đơn chu kỳ Ngày

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T8-50 | Ngày hạn còn trong hạn; 00:00 ngày kế tiếp chưa thu đủ; bảng kê nháp có hạn đã qua | B | Chưa quá hạn; sau đó `overdue = true`, một email nhắc; nháp không bị đánh dấu |
| T8-51 | Quét lại cùng ngày; 7 ngày sau; 14 ngày sau | B | Không gửi thêm; gửi lần hai; gửi lần ba |
| T8-52 | Thu đủ khi đang quá hạn; hủy lần thu làm thiếu lại | B | Cờ tắt, không nhắc; lần quét sau bật lại |
| T8-53 | Sổ đối soát ba ngày có đơn, một lần thu | B, E | Mỗi ngày một dòng đúng số đặt, giao, nhận, giá trị, đã thu, còn nợ lũy kế; dòng tổng |
| T8-54 | Khoảng ngày quá 93 ngày; từ sau đến | B | 400 câu đề xuất |
| T8-55 | Đơn chu kỳ Ngày: bảng kê chưa `PAID`; đã `PAID` | B, E | `awaitingPayment` `true` rồi `false`; trang đơn liên kết tới bảng kê |

### 10.5. Phân quyền và responsive (mọi endpoint mới)

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T8-70 | Không có token | B | 401 ở mọi endpoint mới |
| T8-71 | Sai vai trò: doanh nghiệp gọi `/api/supplier/**` của đợt này, nhà cung cấp và nhân viên gọi `/api/company/statements/**`, `/api/company/payments/**`, `/api/company/ledger` | B | 403 |
| T8-72 | Bảng kê, phiếu, phương thức, hợp đồng của tổ chức khác (đọc, lập, sửa hạn, gửi, tạo phiếu, xác nhận, hủy, mô phỏng, sổ đối soát); doanh nghiệp đọc bảng kê nháp của chính mình | B | 404 |
| T8-73 | Ảnh các trang mới ở 375 x 812 và 1280 x 800 | R | Không tràn ngang, nút bấm được, mã QR đủ lớn để quét trên điện thoại |

## 11. Hợp đồng API

Quy ước như các đợt trước: `ProblemDetail` có `detail` là câu thông báo, `errors` theo trường khi 400; bản ghi của tổ chức khác trả 404; ngày `yyyy-MM-dd`, thời điểm ISO 8601, "hiện tại" từ `Clock` (Asia/Ho_Chi_Minh); tiền là số nguyên đồng. Package Java module `payment` (`entity/payment`, `repository/payment`, `dto/payment`, `service/payment`, `controller/payment`); tác vụ trong `www.n14.scheduler`.

### 11.1. Thay đổi cơ sở dữ liệu (V20 ở lượt 8a, V21 nếu lượt 8b cần)

| Bảng | Thay đổi |
|---|---|
| `bank` (mới) | `id`, `bin VARCHAR(6) UNIQUE NOT NULL`, `short_name`, `name`; nạp sẵn (mục 2.1) |
| `document_number_counter` (mới) | `supplier_id`, `prefix` (`BK`, `PM`), `year`, `last_no`; khóa chính (`supplier_id`, `prefix`, `year`) |
| `payment_method` | Thêm `bank_id` (FK `bank`), `created_at`; bỏ `bank_name`; `type`, `status` NOT NULL; chỉ mục duy nhất (`supplier_id`) WHERE `type = 'CASH'`, (`supplier_id`, `bank_id`, `account_no`) WHERE `type = 'BANK_TRANSFER'` |
| `statement` | Thêm `statement_no` (trống khi `DRAFT`), `created_at`, `created_by_id` (FK `user_account`, trống khi hệ thống lập), `sent_at`, `sent_by_id`, `status` thêm giá trị `DRAFT`, `paid_amount NUMERIC(14,0) NOT NULL DEFAULT 0`, `version`; `total_amount` thành `NUMERIC(14,0)`; bỏ `late_supplement`; các cột cũ NOT NULL; thêm `supplier_id` (FK `supplier`) để làm chỉ mục duy nhất (`supplier_id`, `statement_no`); không có chỉ mục duy nhất theo kỳ |
| `payment` | Thêm `received_method_id` (FK `payment_method`), `source` (`MANUAL`, `SIMULATED`), `created_at`, `created_by_id`, `recorded_at`, `recorded_by_id`, `voided_at`, `voided_by_id`; tiền `NUMERIC(14,0)`; chỉ mục duy nhất (`statement_id`) WHERE `status = 'PENDING'` |

Cập nhật `design/tools/domain_model.py`, `design/database/schema.sql`, ảnh ERD liên quan. Entity mới: `Bank`, `PaymentMethod`, `PaymentMethodType`, `PaymentMethodStatus`, `Statement`, `StatementStatus`, `Payment`, `PaymentStatus`, `PaymentSource`.

### 11.2. Nhà cung cấp, nhóm `/api/supplier/**` cho vai trò `SUPPLIER_ADMIN`

| Phương thức | Đường dẫn | Request | Response, lỗi | Lượt |
|---|---|---|---|---|
| GET | `/api/supplier/banks` | | 200 `Bank[] { id, bin, shortName, name }` | 8a |
| GET | `/api/supplier/payment-methods` | | 200 `PaymentMethodView[]` | 8a |
| POST | `/api/supplier/payment-methods` | `PaymentMethodRequest { type, bankId?, accountNo?, accountHolder? }` | 201 `{ method, message }`. 400 T8-03; 409 T8-04 | 8a |
| PUT | `/api/supplier/payment-methods/{id}` | `PaymentMethodRequest` | 200 `{ method, message }`. 400; 409 T8-04, T8-06 | 8a |
| POST | `/api/supplier/payment-methods/{id}/deactivate`, `/activate` | | 200 `{ method, message }` | 8a |
| DELETE | `/api/supplier/payment-methods/{id}` | | 204. 409 T8-06 | 8a |
| GET | `/api/supplier/statements?status=&partnerId=` | `status`: `DRAFT`, `OPEN`, `OVERDUE`, `PAID` | 200 `StatementRow[]` | 8a |
| GET | `/api/supplier/statements/pending` | | 200 `{ periods: (BillablePeriod & { contractId, contractNo, partnerName })[], drafts: StatementRow[] }` (mục 3.5) | 8a |
| GET | `/api/supplier/statements/{id}` | | 200 `StatementDetail`. 404 | 8a |
| GET | `/api/supplier/contracts/{id}/billable-periods` | | 200 `BillablePeriod[] { periodStart, periodEnd, orderCount, totalAmount }`; hợp đồng chu kỳ Ngày trả rỗng | 8a |
| POST | `/api/supplier/contracts/{id}/statements` | `{ periodStart }` | 201 `{ statement, message }` (bảng kê `DRAFT`). 400 T8-17, T8-23; 409 T8-20 | 8a |
| PUT | `/api/supplier/statements/{id}/due-date` | `{ dueDate }` | 200 `{ statement, message: "Đã lưu hạn thanh toán." }`. 400 T8-14; 409 T8-16 | 8a |
| POST | `/api/supplier/statements/{id}/send` | `{ dueDate }` | 200 `{ statement, message }`. 400 T8-14, T8-15; 409 T8-16 | 8a |
| POST | `/api/supplier/payments/{id}/record` | `{ amount, paidDate, methodId, transactionRef? }` | 200 `{ statement, message }`. 400 T8-40, T8-41; 409 T8-42 | 8b |
| POST | `/api/supplier/payments/{id}/void` | `{ reason }` | 200 `{ statement, message }`. 400, 409 T8-44 | 8b |
| GET | `/api/supplier/ledger?contractId=&from=&to=` | | 200 `Ledger`. 400 T8-54; 404 | 8b |

Câu đề xuất: T8-04 "Nhà cung cấp đã có phương thức Tiền mặt." và "Tài khoản này đã được khai."; T8-06 "Phương thức đã dùng cho lần thu, không sửa hay xóa được. Hãy thêm phương thức mới và ngưng dùng phương thức này."; T8-41 "Vui lòng nhập mã giao dịch." và "Ngày nhận không được sau hôm nay."; T8-54 "Khoảng ngày không hợp lệ (tối đa 93 ngày)."; T8-34 phương thức không hợp lệ "Phương thức thanh toán không còn sử dụng."

### 11.3. Doanh nghiệp, nhóm `/api/company/**` cho vai trò `COMPANY_ADMIN`

| Phương thức | Đường dẫn | Request | Response, lỗi | Lượt |
|---|---|---|---|---|
| GET | `/api/company/statements?status=&partnerId=` | | 200 `StatementRow[]` | 8a |
| GET | `/api/company/statements/{id}` | | 200 `StatementDetail` kèm `activeMethods`. 404 | 8a |
| POST | `/api/company/statements/{id}/payments` | `{ methodId }` | 201 `{ payment: PaymentInstruction, message }`. 400 T8-34; 409 T8-32, T8-33 | 8b |
| GET | `/api/company/payments/{id}/instruction` | | 200 `PaymentInstruction`. 404 | 8b |
| POST | `/api/company/payments/{id}/simulate` | | 200 `{ statement, message: "Đã ghi nhận thanh toán mô phỏng." (đề xuất) }`. 404 T8-46; 409 T8-42 | 8b |
| GET | `/api/company/ledger?contractId=&from=&to=` | | 200 `Ledger`. 400; 404 | 8b |

### 11.4. Kiểu dữ liệu

- `PaymentMethodView { id, type, bank: Bank | null, accountNo, accountHolder, status, used }`.
- `StatementRow { id, statementNo (trống khi nháp), partnerName, contractNo, periodStart, periodEnd, totalAmount, paidAmount, remainingAmount, dueDate, status, overdue }`.
- `StatementDetail` thêm `contractId, billingCycle, createdAt, createdByName, sentAt, sentByName, dueDateMin, dueDateMax` (hai giới hạn chỉ có khi nháp), `lines: { serviceDate, orderId, orderCode, packageCode, packageName, acceptedQty, unitPrice, amount }[], payments: PaymentView[], activeMethods: PaymentMethodView[]` (chỉ phía doanh nghiệp), `pendingPaymentId`.
- `PaymentView { id, code, status, source, late, requestedAmount, method, amount, paidDate, receivedMethod, transactionRef, voidReason, createdAt, createdByName, recordedAt, recordedByName, voidedAt, voidedByName }`.
- `PaymentInstruction { paymentId, code, status, amount, methodType, bankShortName, bankBin, accountNo, accountHolder, transferContent, qrPayload, simulationEnabled }`; `qrPayload` trống với Tiền mặt.
- `Ledger { contractId, from, to, days: { serviceDate, orderedQty, deliveredQty, acceptedQty, amount, received, outstanding }[], totals }`.
- `OrderDetail` (đợt 7) thêm `statementId`; `awaitingPayment` tính theo mục 7.2 (lượt 8a).
- Câu đề xuất lượt 8a: lập "Đã lập bảng kê nháp kỳ <dd/MM/yyyy> đến <dd/MM/yyyy>."; gửi "Đã gửi bảng kê <số> cho doanh nghiệp."

## 12. Ghi chú khi làm

### 12.1. Lượt 8a (25/11/2026)

- Sửa BR-22.5 khi viết test T8-10: câu cũ "nếu ngày lập đã sau ngày cuối kỳ thì tính từ ngày lập" luôn đúng (bảng kê chỉ lập sau kỳ) nên mâu thuẫn ví dụ 10/11/2026 của kịch bản. Quy tắc dùng: hạn đề xuất bằng ngày cuối kỳ cộng số ngày; ngày đó đã trước ngày lập thì bằng ngày lập cộng số ngày. Đã sửa `uc-specs.md`, `scenario.md` (Q-94 ý 3), mục 3.1.
- `StatementDetail` trả `summary` (chính là `StatementRow`) thay vì lặp các trường của dòng; mục 11.4 vẫn đúng về nội dung.
- Phương thức thanh toán không thêm mục menu riêng (menu nhà cung cấp đã 9 mục); trang `/supplier/payment-methods` mở từ liên kết trên trang Thanh toán, mục "Thanh toán" sáng ở cả hai trang.
- Lập bảng kê từ trang danh sách đi qua khung "Kỳ chờ lập bảng kê" (mục 3.5), không cần chọn hợp đồng trước; trang hợp đồng có nút mở hộp thoại kỳ của hợp đồng đó.
- Lập bảng kê cho kỳ đã có bảng kê mà không còn đơn trả 409 câu 2.2 (không phải 400), vì đó đúng là tình huống "đơn của kỳ đã được lập bảng kê".
- `MealOrder` ánh xạ `statement_id`; `DeliveryService.complete`, `receive` gọi `StatementService.onOrderCompleted` trong cùng giao dịch.
- Danh mục ngân hàng nạp 31 dòng theo trí nhớ, chưa đối chiếu trực tuyến (backlog).
- Mô hình miền (`domain_model.py`, `schema.sql`, ERD) cập nhật một lần ở cuối lượt 8b cùng bảng `payment`.
- Kiểm tra: backend 308/308; `tsc`, lint, Vitest 129/129, build đạt; Playwright `statements.spec.ts`, `delivery.spec.ts` (thêm T8-22), `responsive.spec.ts` đạt ở hai cỡ màn hình; đã xem ảnh bốn trang mới ở 375 x 812 và 1280 x 800.
- Tự kiểm QA: không có lỗi Critical, Major; 5 mục Minor ghi backlog. Tự kiểm Security: PASS (mọi endpoint mới nằm trong `/api/supplier/**` hoặc `/api/company/**`, lọc theo `supplierId`, `companyId` của `CurrentUser`, bản ghi tổ chức khác 404, có test T8-70 đến T8-72; lập bảng kê khóa dòng hợp đồng, sửa và gửi khóa dòng bảng kê; tài khoản trùng chặn bằng chỉ mục duy nhất). Kiểm tra không độc lập.

### 12.2. Lượt 8b (25/11/2026)

- V21: cột mới của `payment` (phương thức thực tế, nguồn, người và thời điểm tạo, ghi nhận, hủy, `version`), chỉ mục duy nhất một phiếu `PENDING` mỗi bảng kê, chỉ mục bảng kê chưa thu đủ theo hạn. Cấu hình `app.payment.demo-mode` (mặc định `false`, bật trong `application-local.yaml`).
- `VietQr` tạo chuỗi EMVCo (CRC16-CCITT tự viết, test đối chiếu với giá trị chuẩn 29B1); frontend vẽ bằng `qrcode.react` (mục 9 đề xuất 5).
- Bảng kê có tổng 0đ (đơn chu kỳ Ngày nhận 0 suất) chuyển thẳng `PAID` khi gửi, để không bị nhắc nợ 0đ. Kịch bản `delivery.spec.ts` đổi bước cuối sang nhận đủ 1 suất để vẫn kiểm câu chờ thanh toán (T7-61, T8-22).
- Phiếu đã ghi nhận do mô phỏng lưu người ghi nhận là Admin doanh nghiệp đã bấm nút.
- Sổ đối soát: ngày đến mặc định là hôm nay (thiết kế ghi "tháng hiện tại"); hợp đồng chọn trong danh sách hợp đồng đã từng gửi của tổ chức.
- `StatementFixture` gom dữ liệu dùng chung của `StatementTests`, `PaymentTests`; hợp đồng trong fixture có `sent_at` vì sổ đối soát phía doanh nghiệp chỉ đọc hợp đồng đã gửi.
- Mô hình miền: `domain_model.py` thêm `Bank`, `PaymentSource`, `DRAFT`, các trường mới; sinh lại `schema.sql` và ảnh ERD (`gen_erd.py`).
- Kiểm tra: backend 330/330; `tsc`, lint, Vitest 130/130, build đạt; Playwright toàn bộ 112 đạt, 2 bỏ qua có chủ đích; đã xem ảnh hộp thoại VietQR, bảng kê đã thu, sổ đối soát ở 375 x 812 và 1280 x 800.
- Tự kiểm QA: không có lỗi Critical, Major; 4 mục Minor ghi backlog. Tự kiểm Security: PASS (endpoint mới trong `/api/supplier/**`, `/api/company/**`; phiếu lọc theo nhà cung cấp hoặc doanh nghiệp của bảng kê, tổ chức khác 404, có test T8-70 đến T8-72; mô phỏng chỉ khi bật chế độ demo; số tiền kiểm lớn hơn 0, nguyên, không vượt còn phải thu; tạo phiếu, ghi nhận, hủy khóa dòng bảng kê, phiếu có `@Version`, chỉ mục duy nhất phiếu chờ). Kiểm tra không độc lập.
