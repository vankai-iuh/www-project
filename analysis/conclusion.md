# Chương 5 – Kết luận

> Nguồn cho báo cáo mục 5.1 → 5.3. **Viết hoàn chỉnh khi kết thúc development**; hiện chỉ là khung và danh sách theo dõi.
> Quy tắc (ADR-006, `analysis/use-cases.md` mục "Phạm vi theo giai đoạn"): giai đoạn 1 gồm 26 UC (25 UC theo ADR-006 cộng UC-42, Q-61), được đặc tả, thiết kế và code đầy đủ. UC giai đoạn 1 nào **chưa code hoặc code chưa đủ** thì ghi vào 5.2. Các UC và tính năng giai đoạn 2 chỉ liệt kê ở 5.3.

## 5.1 Kết quả đạt được

_(Điền cuối dự án: các UC đã hoàn thành, luồng nghiệp vụ chạy được từ đầu tới cuối, tài liệu đã nộp.)_

## 5.2 Hạn chế

**UC giai đoạn 1 chưa hoàn thành.** Cột Trạng thái code lấy từ cột Code trong `analysis/use-cases.md`; cuối dự án chỉ giữ lại các dòng chưa xong.

Ngày 26/11/2026, cả 26 UC giai đoạn 1 đều đã có bản tham khảo (backend, giao diện, kiểm thử), nên bảng này không còn dòng nào.

**Hạn chế do phạm vi giai đoạn 1** (ADR-006):

- Mỗi NCC chỉ có một tài khoản Admin NCC; bếp và tài xế dùng chung tài khoản này.
- Mọi nhân viên doanh nghiệp phải có email để tự đặt món; chưa có đặt hộ.
- Một email chỉ có một tài khoản trên toàn nền tảng và không đổi được (Q-45, Q-72): người chuyển công ty phải dùng email khác; tài khoản Admin NCC không đổi được email.
- Hợp đồng không sửa được khi đang hiệu lực (chưa có phụ lục); hết hạn thì lập hợp đồng mới. Hợp đồng kế tiếp phải lập khung thực đơn lại, chưa chép được từ hợp đồng cũ (Q-67).
- Mỗi NCC chỉ có một bếp (Q-63).
- Quản trị chỉ khóa được doanh nghiệp không có hợp đồng chưa kết thúc (Q-61).
- Doanh nghiệp không khiếu nại đơn trên hệ thống sau khi đơn hoàn thành; số suất chốt một lần khi nhận hàng.
- Danh mục hệ thống (Phường/Xã, loại bữa, mẫu hợp đồng mặc định, bộ nhóm món mặc định) là dữ liệu khởi tạo sẵn, chưa sửa qua giao diện.
- Mỗi hợp đồng chỉ có một ca cho mỗi loại bữa và một giờ giao dự kiến; nhiều đợt giao trong một bữa do hai bên thỏa thuận ngoài hệ thống (G-13).

Hạn chế khác (kỹ thuật, hiệu năng, kiểm thử), cập nhật 26/11/2026:

- Chưa đóng gói thành một file jar hay ảnh Docker; khi demo, backend và giao diện chạy riêng như lúc phát triển. Việc đóng gói làm sau buổi demo.
- Hiệu năng đo bằng test tích hợp trên một máy (300 lượt đặt, 100 yêu cầu đồng thời: thời gian phản hồi p95 là 437 ms; chốt ca 300 lượt trong 79 ms), chưa tính độ trễ mạng và chưa đo trên máy chủ thật.
- Danh sách doanh nghiệp ở trang quản trị chưa phân trang.
- Các đợt 8 và 9 mới tự kiểm tra trong phiên làm việc, chưa có lượt kiểm tra độc lập về chất lượng và bảo mật.

## 5.3 Hướng phát triển

**Giai đoạn 2** (ADR-006; nội dung nghiệp vụ ở `analysis/scenario-phase2.md`):

| UC | Tên | Mục tiêu |
|---|---|---|
| UC-05 | Quản lý tài khoản nhân viên NCC | Admin NCC tạo tài khoản và gắn quyền Quản lý, Bếp, Giao hàng cho nhân viên |
| UC-07 | Gửi và xử lý yêu cầu hỗ trợ | Doanh nghiệp và NCC gửi yêu cầu lên nền tảng, trao đổi với quản trị |
| UC-08 | Xử lý vi phạm NCC | Quản trị cảnh báo, tạm khóa, vô hiệu hóa NCC vi phạm |
| UC-09 | Quản lý danh mục hệ thống | Quản trị sửa Phường/Xã, loại bữa, mẫu hợp đồng mặc định qua giao diện |
| UC-10 | Dashboard tổng quan nền tảng | Quản trị theo dõi số tổ chức, hợp đồng, suất ăn, yêu cầu hỗ trợ |
| UC-15 | NCC mời doanh nghiệp kết nối | NCC chủ động mời, kèm bảng giá và link đăng ký |
| UC-20 | Phụ lục hợp đồng | Đổi địa chỉ giao, chu kỳ thanh toán, gia hạn, thông tin pháp lý khi hợp đồng đang hiệu lực |
| UC-23 | Báo cáo NCC | Doanh thu, công nợ, thống kê món, xuất Excel |
| UC-24 | Báo cáo doanh nghiệp | Chi phí, chi phí theo phòng ban và nhân viên, công nợ |
| UC-30 | Điều chỉnh lịch phục vụ | Ngày đặc biệt, ngày không phục vụ, đổi món đột xuất |
| UC-31 | Hủy phục vụ đột xuất | Hủy ca khi có sự cố, ghi số suất vẫn tính tiền |
| UC-33 | Đặt hộ nhân viên | Admin, Trưởng bộ phận đặt thay nhân viên không có tài khoản; import Excel |
| UC-35 | Phiếu tổng hợp sản xuất & dự trù nguyên liệu | Tính số phần từng món và nguyên liệu cần chuẩn bị từ định lượng |
| UC-36 | Đơn bổ sung suất ăn | Thêm suất sau khi ca đã chốt, NCC chấp nhận |
| UC-39 | Khiếu nại đơn | Doanh nghiệp khiếu nại số suất trong 24 giờ, hai bên thống nhất |
| UC-40 | Phát & nhận suất ăn | Danh sách phát suất, mã QR, quầy phát |

Tính năng phụ của UC giai đoạn 1 chuyển giai đoạn 2: chép thực đơn tuần sang khách hàng khác, nhân bản gói suất mẫu, mẫu hợp đồng riêng của NCC, import Excel nhân viên, đặt nhiều ngày một lần, khoản điều chỉnh bảng kê, tên riêng của cơ cấu món theo thực đơn phục vụ, danh mục nguyên liệu và định lượng của món (Q-42), nhiều bếp của một NCC (Q-63), chép khung từ hợp đồng cũ (Q-67), khóa doanh nghiệp đang có hợp đồng (Q-61).

Các mục của bản rà soát điểm mù chuyển giai đoạn 2 (15/11/2026, `analysis/scenario-phase2.md` mục cuối): sửa thông tin pháp lý của NCC sau khi đã xác minh, nhắc giấy chứng nhận an toàn thực phẩm sắp hết hạn, giới hạn số lần mời lại, tải thêm bản scan hợp đồng sau khi xác nhận, danh mục phòng ban, quản trị gán lại Admin doanh nghiệp, lùi giờ đóng của một ca đang mở, ngừng ca từ một ngày, nhiều đợt giao trong một ca, giới hạn gói theo phòng ban, thao tác giao thất bại, hoàn tác Đã giao, phiên bản mẫu hợp đồng.

**Ngoài phạm vi** (CLAUDE.md): hóa đơn điện tử VAT, thanh toán trực tuyến qua cổng thanh toán, chữ ký số, giao hàng qua bên thứ ba, một email có tài khoản ở nhiều tổ chức (Q-45), đổi email (Q-72).
