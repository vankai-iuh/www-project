# Hướng dẫn triển khai từng mục

> Đi kèm `docs/development-plan.md`. Mỗi mục của kế hoạch có một file hướng dẫn riêng, viết từ tổng quan đến chi tiết theo cùng một khung:
>
> 1. **Mục tiêu:** kết quả cần đạt khi làm xong.
> 2. **Tổng quan:** mục này nằm ở đâu trong hệ thống, vì sao cần, liên quan tới phần nào khác.
> 3. **Các vấn đề cần giải quyết:** từng vấn đề kèm giải thích vì sao nó khó hoặc dễ sai.
> 4. **Cách tiếp cận:** giải pháp cho từng vấn đề và lý do chọn.
> 5. **Các bước thực hiện:** làm gì, ở file nào, theo thứ tự nào, kèm giải thích. Sau khi dựng xong một UC (skill `/orchestrate`), mục này được viết lại theo mã đã dựng để thành viên tự code lại; mỗi bước gồm: Mục đích (một câu), File (đường dẫn tạo mới hoặc sửa), Làm (các ý theo thứ tự, đoạn mã then chốt ngắn), Vì sao (lựa chọn và bẫy đã gặp), Kiểm tra (lệnh chạy sau bước và kết quả mong đợi).
> 6. **Kiểm thử và điều kiện hoàn thành.**
> 7. **Tài liệu liên quan trong repo.**
>
> Mã nguồn ở repo riêng `enterprise-catering-platform` (ADR-007): đường dẫn `development/backend/`, `development/frontend/` trong các hướng dẫn là `backend/`, `frontend/` của repo đó. Backend theo MVC nhiều tầng, mỗi tầng chia thư mục con theo module (0.3); package bổ sung dần theo giai đoạn.
>
> Đoạn code trong hướng dẫn là khung minh họa cho Spring Boot 4.1 và React 19 (ADR-004), không phải code chép nguyên; khi API thư viện khác với ví dụ thì làm theo tài liệu chính thức của phiên bản đang dùng.

Quy tắc phát triển bắt buộc khi viết code và các bước kiểm tra sau khi làm: [quy-tac-phat-trien.md](quy-tac-phat-trien.md).

Thư viện cần cho từng mục và từng UC (tên starter Spring Boot 4, lệnh cài, chỗ đặt mã): [thu-vien.md](thu-vien.md).

## Giai đoạn 0: Nền tảng kỹ thuật

| Mục | File |
|---|---|
| 0.1 Khung project và môi trường chạy cục bộ | [0-1-khung-project.md](0-1-khung-project.md) |
| 0.2 Cơ sở dữ liệu, migration và dữ liệu danh mục | [0-2-co-so-du-lieu.md](0-2-co-so-du-lieu.md) |
| 0.3 Khuôn mã backend và xử lý lỗi | [0-3-khuon-ma-backend.md](0-3-khuon-ma-backend.md) |
| 0.4 Xác thực và phân quyền | [0-4-xac-thuc-phan-quyen.md](0-4-xac-thuc-phan-quyen.md) |
| 0.5 Tách dữ liệu theo tenant | [0-5-tach-du-lieu-tenant.md](0-5-tach-du-lieu-tenant.md) |
| 0.6 Thông báo và email | [0-6-thong-bao-email.md](0-6-thong-bao-email.md) |
| 0.7 Tác vụ theo lịch | [0-7-tac-vu-theo-lich.md](0-7-tac-vu-theo-lich.md) |
| 0.8 Lưu file tải lên | [0-8-luu-file.md](0-8-luu-file.md) |
| 0.9 Khung frontend | [0-9-khung-frontend.md](0-9-khung-frontend.md) |

## Giai đoạn 1 đến 8: các use case

| Giai đoạn | UC | File |
|---|---|---|
| 1 | UC-03 Đăng nhập | [uc-03-dang-nhap.md](uc-03-dang-nhap.md) |
| 1 | UC-01 Đăng ký tài khoản doanh nghiệp | [uc-01-dang-ky-doanh-nghiep.md](uc-01-dang-ky-doanh-nghiep.md) |
| 1 | UC-02 Đăng ký tài khoản nhà cung cấp | [uc-02-dang-ky-nha-cung-cap.md](uc-02-dang-ky-nha-cung-cap.md) |
| 1 | UC-06 Xác minh tài khoản nhà cung cấp | [uc-06-xac-minh-nha-cung-cap.md](uc-06-xac-minh-nha-cung-cap.md) |
| 1 | UC-04 Quản lý nhân viên doanh nghiệp | [uc-04-quan-ly-nhan-vien.md](uc-04-quan-ly-nhan-vien.md) |
| 2 | UC-11 Quản lý hồ sơ công khai nhà cung cấp | [uc-11-ho-so-nha-cung-cap.md](uc-11-ho-so-nha-cung-cap.md) |
| 2 | UC-12 Tìm kiếm và xem hồ sơ nhà cung cấp | [uc-12-tim-kiem-nha-cung-cap.md](uc-12-tim-kiem-nha-cung-cap.md) |
| 2 | UC-13 Gửi lời mời hợp tác | [uc-13-gui-loi-moi.md](uc-13-gui-loi-moi.md) |
| 2 | UC-14 Phản hồi lời mời hợp tác | [uc-14-phan-hoi-loi-moi.md](uc-14-phan-hoi-loi-moi.md) |
| 3 | UC-25 Quản lý ngân hàng món và nhóm món | [uc-25-ngan-hang-mon.md](uc-25-ngan-hang-mon.md) |
| 3 | UC-28 Thiết lập gói suất mẫu và cơ cấu suất | [uc-28-goi-suat-co-cau.md](uc-28-goi-suat-co-cau.md) |
| 4 | UC-16 Lập và gửi bảng giá | [uc-16-lap-bang-gia.md](uc-16-lap-bang-gia.md) |
| 4 | UC-17 Xác nhận bảng giá | [uc-17-xac-nhan-bang-gia.md](uc-17-xac-nhan-bang-gia.md) |
| 4 | UC-18 Tạo và gửi hợp đồng | [uc-18-tao-hop-dong.md](uc-18-tao-hop-dong.md) |
| 4 | UC-19 Xác nhận hợp đồng | [uc-19-xac-nhan-hop-dong.md](uc-19-xac-nhan-hop-dong.md) |
| 5 | UC-26 Thiết lập ca ăn | [uc-26-ca-an.md](uc-26-ca-an.md) |
| 5 | UC-27 Thiết lập thực đơn phục vụ | [uc-27-thuc-don-phuc-vu.md](uc-27-thuc-don-phuc-vu.md) |
| 5 | UC-29 Lập và công bố thực đơn tuần | [uc-29-thuc-don-tuan.md](uc-29-thuc-don-tuan.md) |
| 6 | UC-32 Đặt món | [uc-32-dat-mon.md](uc-32-dat-mon.md) |
| 6 | UC-34 Chốt đơn | [uc-34-chot-don.md](uc-34-chot-don.md) |
| 6 | UC-37 Giao hàng | [uc-37-giao-hang.md](uc-37-giao-hang.md) |
| 6 | UC-38 Xác nhận nhận hàng | [uc-38-xac-nhan-nhan-hang.md](uc-38-xac-nhan-nhan-hang.md) |
| 7 | UC-22 Đối soát bảng kê và ghi nhận thanh toán | [uc-22-bang-ke-thanh-toan.md](uc-22-bang-ke-thanh-toan.md) |
| 8 | UC-41 Quản lý tài khoản cá nhân và thông báo | [uc-41-tai-khoan-ca-nhan.md](uc-41-tai-khoan-ca-nhan.md) |
| 8 | UC-21 Kết thúc hợp đồng | [uc-21-ket-thuc-hop-dong.md](uc-21-ket-thuc-hop-dong.md) |
| 8 | UC-42 Khóa và mở khóa doanh nghiệp | [uc-42-khoa-doanh-nghiep.md](uc-42-khoa-doanh-nghiep.md) |

## Giai đoạn 9

| Mục | File |
|---|---|
| Hoàn thiện và demo | [9-hoan-thien-demo.md](9-hoan-thien-demo.md) |

## Hướng mở rộng sau giai đoạn 1

| Mục | File |
|---|---|
| Tìm kiếm nhà cung cấp theo ngữ nghĩa với Spring AI, Ollama và Qdrant (mở rộng UC-12) | [ai-tim-kiem-ngu-nghia-qdrant.md](ai-tim-kiem-ngu-nghia-qdrant.md) |
| Bản gọn cho người mới: chỉ Ollama `bge-m3` và Qdrant, không bản băm, API quản trị, model chat | [ai-tim-kiem-ngu-nghia-qdrant-gon.md](ai-tim-kiem-ngu-nghia-qdrant-gon.md) |
