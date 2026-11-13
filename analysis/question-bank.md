# Ngân hàng câu hỏi

> Câu hỏi thu thập yêu cầu theo module, phân loại 5W+1H (skill `/elicit`). Khi đã có câu trả lời, ghi vào file UC; câu nào chưa trả lời được thì tạo `Q-xx` trong `docs/STATUS.md`.
> Bổ sung câu hỏi mới mỗi khi phát hiện chỗ thiếu.

## Chung (mọi UC)

- [WHO] Ai thực hiện, ai nhận kết quả, ai được xem? Dữ liệu thuộc tenant nào?
- [WHEN] Có cần hợp đồng đang Hiệu lực không? Khi nào thao tác bị chặn hoặc thất bại?
- [WHAT] Cần lưu lịch sử hoặc dấu vết không (ai sửa, lúc nào)?
- [WHY] Nếu bỏ tính năng này thì chuyện gì xảy ra?

## account

- [WHAT] Đăng ký doanh nghiệp/NCC cần những trường nào? Có cần duyệt trước khi hoạt động không?
- [HOW] Import nhân viên từ Excel: cột nào bắt buộc? Trùng email xử lý thế nào?
- [WHO] Quản trị nền tảng cảnh báo / vô hiệu hóa NCC theo tiêu chí nào? Đơn đang chạy của NCC bị vô hiệu hóa xử lý thế nào?

## supplier

- [WHAT] Hồ sơ NCC công khai gồm những trường nào? (Q-01)
- [HOW] Tìm kiếm lọc theo tiêu chí gì: khu vực, năng lực, giá, loại suất?
- [WHAT] Form lời mời hợp tác gồm những gì? (Q-05, đã chốt: form liên hệ ngắn)
- [HOW] Hai bên liên hệ ngoài hệ thống thì NCC tìm doanh nghiệp để gửi bảng giá bằng cách nào? (Q-27)
- [WHAT] Món ăn: có ảnh không, có thông tin dị ứng / calo không? Món đã dùng trong thực đơn có xóa được không?

## contract

- [WHEN] Bảng giá mới có hiệu lực từ lúc nào? Doanh nghiệp từ chối thì sao?
- [WHAT] Hợp đồng gồm những thông tin gì? (Q-02)
- [WHEN] Hợp đồng hết hạn thì ca, thực đơn, đơn đang mở xử lý thế nào? (Q-04)

## menu

- [HOW] Khởi tạo thực đơn tuần: chép từ khung thiết lập hay từ tuần trước? Có chép món mặc định không?
- [WHEN] Đã có nhân viên đặt món rồi thì NCC có được sửa món nữa không?
- [WHAT] Cấu hình mẫu cho ca ăn gồm những gì?

## order

- [WHAT] Nhân viên được đặt bao nhiêu suất mỗi ca? Có được hủy hoặc đổi trước giờ đóng ca không?
- [WHEN] Ai hoặc cái gì thực hiện khóa ca: hệ thống tự động đúng giờ, hay NCC bấm khóa?
- [HOW] Giao thiếu, giao sai thì ghi nhận thế nào? Ai xác nhận số lượng thực nhận?

## payment

- [WHAT] Hóa đơn tạo thế nào, ai tạo, làm sao biết đã thanh toán? (Q-03)
- [HOW] Chu kỳ Tuần/Tháng/Quý: ai lập bảng kê, A đối soát thế nào, quá hạn xử lý ra sao?
- [WHAT] Đổi địa chỉ giao hoặc chu kỳ thanh toán giữa kỳ hợp đồng thì áp dụng từ khi nào?
