# Chương 5 – Kết luận

> Nguồn cho báo cáo mục 5.1 → 5.3. **Viết hoàn chỉnh khi kết thúc development**; hiện chỉ là khung và danh sách theo dõi.
> Quy tắc (xem "Mức ưu tiên phát triển" trong `analysis/use-cases.md`): cả 40 UC đều được đặc tả và thiết kế đầy đủ. UC nào **chưa code hoặc code chưa đủ** thì ghi vào 5.2 và 5.3.

## 5.1 Kết quả đạt được

_(Điền cuối dự án: các UC đã hoàn thành, luồng nghiệp vụ chạy được từ đầu tới cuối, tài liệu đã nộp.)_

## 5.2 Hạn chế

Bảng theo dõi UC chưa triển khai. Cột **Trạng thái code** cập nhật từ cột Code trong `analysis/use-cases.md`; cuối dự án chỉ giữ lại các dòng chưa xong.

| UC | Tên | Ưu tiên | Trạng thái code | Cách thay thế tạm trong bản demo | Ảnh hưởng |
|---|---|---|---|---|---|
| UC-05 | Quản lý tài khoản nhân viên NCC | Could | ⚪ | Mỗi NCC dùng một tài khoản Quản lý | NCC không tách quyền Bếp / Giao hàng |
| UC-07 | Gửi & xử lý yêu cầu hỗ trợ | Could | ⚪ | Liên hệ ngoài hệ thống | |
| UC-08 | Xử lý vi phạm NCC | Could | ⚪ | | |
| UC-09 | Quản lý danh mục hệ thống | Could | ⚪ | Dữ liệu khởi tạo sẵn (Phường/Xã, loại bữa, mẫu hợp đồng) | Không sửa danh mục qua giao diện |
| UC-10 | Dashboard tổng quan nền tảng | Could | ⚪ | | |
| UC-15 | NCC mời doanh nghiệp kết nối | Could | ⚪ | Doanh nghiệp chủ động gửi lời mời (UC-13) | Chỉ còn kết nối một chiều |
| UC-23 | Báo cáo NCC | Could | ⚪ | | |
| UC-24 | Báo cáo doanh nghiệp | Could | ⚪ | | |
| UC-30 | Điều chỉnh lịch phục vụ | Could | ⚪ | | |
| UC-31 | Hủy phục vụ đột xuất | Could | ⚪ | | |
| UC-20 | Phụ lục hợp đồng | Should | ⚪ | | |
| UC-21 | Hết hạn & chấm dứt hợp đồng | Should | ⚪ | | |
| UC-33 | Đặt hộ nhân viên | Should | ⚪ | | |
| UC-35 | Phiếu tổng hợp sản xuất | Should | ⚪ | | |
| UC-36 | Đơn bổ sung suất ăn | Should | ⚪ | | |
| UC-39 | Khiếu nại đơn | Should | ⚪ | | |
| UC-40 | Danh sách phát suất & QR | Should | ⚪ | | |

Hạn chế khác (kỹ thuật, hiệu năng, kiểm thử): _(điền cuối dự án)_

## 5.3 Hướng phát triển

- Hoàn thiện các UC còn lại ở mục 5.2.
- Các tính năng ngoài phạm vi giai đoạn 1 (CLAUDE.md): hóa đơn điện tử VAT, thanh toán trực tuyến qua cổng thanh toán, chữ ký số, giao hàng qua bên thứ ba.
