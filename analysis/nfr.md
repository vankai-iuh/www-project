# Yêu cầu phi chức năng

| Mã | Nhóm | Yêu cầu | Trạng thái |
|---|---|---|---|
| NFR-01 | Bảo mật | Phân quyền theo vai trò; mỗi doanh nghiệp/NCC chỉ thấy dữ liệu của mình. Phiên đăng nhập hết hạn sau **30 phút** không thao tác; đổi quyền, vô hiệu hóa tài khoản và khóa doanh nghiệp có hiệu lực ngay (Q-64) | Chưa làm |
| NFR-02 | Toàn vẹn dữ liệu | Đơn đã chốt giữ nguyên đơn giá tại thời điểm chốt, kể cả khi bảng giá đổi phiên bản | Chưa làm |
| NFR-03 | Thời gian | Khóa đặt món đúng giờ đóng ca (theo giờ server, NFR-07). Bảng kê chu kỳ Tuần/Tháng/Quý tạo lúc **00:00 ngày thứ 2 sau khi kỳ kết thúc** (trễ 1 ngày để đơn cuối kỳ qua hết 24 giờ khiếu nại, Q-36); chu kỳ Ngày tạo **khi đơn hoàn thành** (Q-54) | Chưa làm |
| NFR-04 | Hiệu năng | (1) Màn hình thực đơn và đặt món phản hồi **≤ 2 giây** khi có **≥ 100 người dùng đồng thời** (tương đương 300 lượt đặt trong 15 phút trước giờ đóng ca). (2) Chốt đơn (UC-34) hoàn tất **≤ 1 phút** sau giờ đóng ca với 300 lượt đặt. (3) Quét QR tại quầy phản hồi **≤ 1 giây** mỗi lượt (phát 300 suất trong khoảng 30 phút). (4) Xuất PDF hợp đồng, Excel báo cáo **≤ 10 giây** | Chưa làm |
| NFR-05 | Khả dụng | (1) Hoạt động liên tục trong **khung 06:00–22:00** các ngày phục vụ (bao trùm mọi mốc nghiệp vụ: mở ca 14:00, đóng 09:00, giao 11:15); bảo trì ngoài khung giờ này. (2) Sao lưu CSDL hằng ngày. (3) Sau sự cố, các tác vụ theo lịch tự chạy bù (NFR-06). (4) Admin doanh nghiệp tải được danh sách phát suất (Excel) để phát tay khi quầy mất mạng | Chưa làm |
| NFR-06 | Tác vụ theo lịch | Các tác vụ theo giờ (chốt đơn, tạo bảng kê, chuyển trạng thái hợp đồng/bảng giá/phụ lục) chạy đúng giờ; **idempotent** (chạy lại không tạo trùng); tự **chạy bù** khi server khởi động lại sau sự cố | Chưa làm |
| NFR-07 | Đồng thời | Khóa đặt món kiểm tra **phía server** theo giờ server; yêu cầu tới sau giờ đóng ca bị từ chối dù giao diện chưa kịp khóa | Chưa làm |
| NFR-08 | Thời gian | Mọi mốc giờ nghiệp vụ tính theo múi giờ **Asia/Ho_Chi_Minh** | Chưa làm |
| NFR-09 | Truy vết | Lưu **nhật ký thao tác** (ai, lúc nào, giá trị cũ → mới) cho bảng giá, hợp đồng/phụ lục, đổi món, xác nhận số lượng, khiếu nại, ghi nhận thanh toán, xử lý vi phạm | Chưa làm |
| NFR-10 | Bảo mật | Mọi truy vấn và API lọc theo tenant; kiểm tra quyền sở hữu khi truy cập bằng ID trên URL | Chưa làm |
| NFR-11 | Dữ liệu cá nhân | Dữ liệu nhân viên chỉ doanh nghiệp đó và NCC (trong phạm vi đơn hàng) xem được; tuân thủ Nghị định 13/2023/NĐ-CP về bảo vệ dữ liệu cá nhân | Chưa làm |
| NFR-12 | File tải lên | Giới hạn loại file (PDF, JPG, PNG, XLSX) và dung lượng; kiểm tra nội dung file Excel trước khi import | Chưa làm |
| NFR-13 | Thông báo | Thông báo ghi vào **hàng đợi** trong cùng giao dịch nghiệp vụ; khóa chống trùng (sự kiện, đối tượng, người nhận) để không gửi hai lần; tác vụ riêng gửi email, thử lại tối đa **5 lần**; lỗi gửi email không làm hỏng nghiệp vụ (Q-71) | Chưa làm |
