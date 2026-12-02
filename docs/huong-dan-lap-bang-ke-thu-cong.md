# Hướng dẫn lập bảng kê thủ công

Tài liệu mô tả cách nhà cung cấp (NCC) lập và gửi bảng kê thanh toán trên hệ thống (UC-22) và các cơ chế tự động liên quan (mục 4), theo mã nguồn hiện tại.

## 1. Phạm vi áp dụng

Lập bảng kê thủ công chỉ áp dụng cho hợp đồng có chu kỳ thanh toán Tuần, Tháng hoặc Quý. Với hợp đồng chu kỳ Ngày, hệ thống tự lập bảng kê ngay khi đơn chuyển sang `COMPLETED`, nên trên giao diện không có nút lập.

## 2. Điều kiện để có kỳ chờ lập

Một kỳ chỉ xuất hiện để lập bảng kê khi thỏa đủ ba điều kiện (BR-22.1, BR-22.2):

1. Kỳ đã kết thúc, nghĩa là ngày cuối kỳ trước ngày hôm nay. Ví dụ kỳ tuần từ 30/11 đến 06/12 thì từ ngày 07/12 mới lập được.
2. Hợp đồng có đơn `COMPLETED` (doanh nghiệp đã xác nhận nhận hàng hoặc NCC đã đánh dấu hoàn thành) với ngày phục vụ nằm trong kỳ.
3. Các đơn đó chưa thuộc bảng kê nào. Đơn hoàn thành sau khi kỳ đã có bảng kê sẽ làm kỳ xuất hiện lại để NCC lập thêm một bảng kê cho chính kỳ đó.

## 3. Các bước thực hiện

Người thực hiện là Admin NCC.

### Bước 1. Chọn kỳ cần lập

Có hai nơi để chọn kỳ:

- Mục **Thanh toán** (`/supplier/statements`): khối "Kỳ chờ lập bảng kê" liệt kê các kỳ chờ của mọi hợp đồng, mỗi dòng ghi doanh nghiệp, số hợp đồng, khoảng ngày, số đơn và tổng tiền.
- **Trang chi tiết hợp đồng**: nút "Lập bảng kê" mở hộp thoại liệt kê các kỳ chờ của riêng hợp đồng đó. Nút chỉ hiển thị khi hợp đồng không dùng chu kỳ Ngày và đang ở trạng thái cho phép lập bảng kê.

### Bước 2. Lập bảng kê nháp

NCC bấm "Lập bảng kê" ở dòng kỳ cần lập. Hệ thống thực hiện:

- Gom các đơn của kỳ và tạo bảng kê ở trạng thái nháp (`DRAFT`), chưa có số bảng kê.
- Đề xuất hạn thanh toán bằng ngày cuối kỳ cộng số ngày thanh toán theo hợp đồng. Nếu ngày đó đã trước ngày lập (lập muộn), hệ thống đề xuất ngày lập cộng số ngày thanh toán (BR-22.5).
- Thông báo "Đã lập bảng kê nháp kỳ <ngày bắt đầu> đến <ngày kết thúc>." và mở trang chi tiết bảng kê.

Doanh nghiệp chưa thấy bảng kê nháp; trang chi tiết ghi rõ "Doanh nghiệp chưa thấy bảng kê này cho tới khi bạn gửi." Bảng kê nháp vẫn hiển thị trong khối "Kỳ chờ lập bảng kê" và trong bộ lọc "Nháp" của danh sách bảng kê.

### Bước 3. Kiểm tra và chỉnh hạn thanh toán

Số liệu trên bảng kê không sửa được, vì được lấy đúng theo số suất và giá trị của các đơn. NCC chỉ sửa được ô "Hạn thanh toán", rồi bấm **Lưu** để giữ bảng kê ở trạng thái nháp (luồng 3a).

### Bước 4. Gửi bảng kê

NCC bấm **Gửi bảng kê**. Hệ thống thực hiện:

- Cấp số bảng kê dạng `BK-<năm gửi>-<5 chữ số>`, ví dụ BK-2026-00003 (BR-22.16).
- Chuyển bảng kê sang trạng thái chưa thanh toán, ghi người gửi và thời điểm gửi.
- Gửi email và thông báo trong hệ thống cho Admin doanh nghiệp.

Từ thời điểm này, doanh nghiệp thấy bảng kê trong mục Thanh toán của mình, và hai bên bắt đầu ghi nhận thanh toán.

## 4. Các cơ chế tự động liên quan đến bảng kê

Theo BR-22.1, hệ thống không tự lập bảng kê cho chu kỳ Tuần, Tháng, Quý; mã nguồn hiện tại không có tác vụ theo lịch nào lập bảng kê cho các chu kỳ này. Phần tự động gồm hai cơ chế dưới đây.

### 4.1. Tự lập bảng kê cho chu kỳ Ngày (theo sự kiện, không theo lịch)

Bảng kê chu kỳ Ngày không do tác vụ theo lịch tạo ra, mà được lập ngay trong giao dịch chuyển đơn sang `COMPLETED` (UC-22 luồng 1a, BR-38.6). Hàm thực hiện là `StatementService.onOrderCompleted`, được gọi khi:

- Admin doanh nghiệp xác nhận nhận hàng (UC-38).
- NCC đánh dấu hoàn thành đơn (UC-37 luồng 3a).

Khi đó, nếu hợp đồng dùng chu kỳ Ngày và đơn chưa thuộc bảng kê nào, hệ thống thực hiện trong cùng giao dịch:

1. Tạo bảng kê một đơn, kỳ bắt đầu và kết thúc đều là ngày phục vụ của đơn, số tiền bằng giá trị đơn.
2. Đặt hạn thanh toán là ngày hoàn thành đơn (BR-22.5).
3. Gửi ngay bảng kê: cấp số `BK-<năm>-<5 chữ số>`, chuyển sang chưa thanh toán và gửi email, thông báo cho Admin doanh nghiệp. Người gửi để trống vì do hệ thống gửi (BR-22.15).

Đơn chưa được thanh toán thì phiếu giao nhận hiện "Chờ doanh nghiệp thanh toán trước khi bàn giao" (BR-37.7).

### 4.2. Tác vụ theo lịch đánh dấu quá hạn và nhắc thanh toán

Tác vụ `ScheduledJobs.remindOverdueStatements` chạy lặp lại, mặc định mỗi 1 phút (`app.jobs.scan-delay`, chạy lần đầu sau 20 giây khi khởi động), và gọi `StatementService.remindOverdue` (BR-22.8):

1. Tìm các bảng kê đã gửi, chưa thu đủ (chưa thanh toán hoặc thanh toán một phần) mà hạn thanh toán trước ngày hôm nay.
2. Bật cờ quá hạn cho từng bảng kê.
3. Gửi email và thông báo cho mọi Admin doanh nghiệp đang hoạt động: "Bảng kê <số> đã quá hạn thanh toán (hạn <ngày>). Còn phải thu <số tiền>."

Nhắc nhở gửi vào ngày đầu quá hạn, sau đó cứ 7 ngày một lần. Khóa chống trùng gồm mã bảng kê, số tuần quá hạn và người nhận, nên dù tác vụ quét mỗi phút, mỗi người chỉ nhận một email cho mỗi tuần quá hạn. Khi bảng kê được thu đủ, cờ quá hạn được tắt.

## 5. Lưu ý khi tự kiểm thử

Kỳ phải kết thúc trước ngày hôm nay thì mới lập được. Để thử chức năng, cần một hợp đồng chu kỳ Tuần hoặc Tháng có đơn `COMPLETED` thuộc tuần hoặc tháng trước. Đơn vừa hoàn thành trong tuần hoặc tháng hiện tại chưa xuất hiện ở kỳ chờ lập.
