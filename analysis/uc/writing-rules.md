# Quy tắc viết đặc tả Use Case

> Áp dụng cho `analysis/uc/uc-specs.md` (đặc tả gộp 26 UC giai đoạn 1) và phần đặc tả UC trong báo cáo mục 3.3.2.
> Thứ tự và tên mục của một đặc tả: mục **Khung đặc tả Use Case** trong `CLAUDE.md`; bản chép sẵn: `analysis/uc/_template.md`.
> Văn phong và định dạng chung: mục **Văn phong và định dạng tài liệu** trong `CLAUDE.md`.
> Lập ngày 14/11/2026 · Mai Văn Khai + Claude.

## 1. Quy tắc hiện có

Chuyển nguyên văn từ mục "Quy tắc viết" của `CLAUDE.md` (14/11/2026).

- Đánh số liên tục 1, 2, 3… qua cả hai cột. Hành động của actor ở cột trái, phản hồi của hệ thống ở cột phải, cùng một hàng. Hệ thống làm nhiều bước liền nhau thì để trống ô actor.
- **Thay thế** (đi đường khác nhưng vẫn đạt hậu điều kiện): đánh số `<bước>a.<n>` (vd `3a.1`). **Ngoại lệ** (lỗi, không đạt hậu điều kiện): đánh số `<bước>.<n>` (vd `4.1`), mở đầu bằng "Nếu …". Cả hai kết thúc bằng "quay lại bước X" hoặc "kết thúc use case".
- Thông báo của hệ thống đặt trong ngoặc kép, đúng câu chữ sẽ hiện trên màn hình.
- Tiền điều kiện: UC cần đăng nhập ghi "Người dùng đã đăng nhập với vai trò …" (do «include» UC-03). UC giao dịch thêm điều kiện hợp đồng: UC thiết lập khung và thực đơn tuần ghi "Hợp đồng DN–NCC đã được xác nhận (Chờ hiệu lực, Hiệu lực hoặc Sắp chấm dứt)"; UC đặt món, chốt đơn, giao nhận ghi "Ngày phục vụ nằm trong thời hạn hợp đồng DN–NCC" (Q-09, Q-67).
- Phần **Bổ sung** của mỗi UC chỉ có trong file làm việc, không chép vào bảng đặc tả của báo cáo: dòng thông tin đầu UC (module, liên quan), **Yêu cầu chức năng** `FR-xx.n` (cho báo cáo mục 3.2.1), **Dữ liệu** (đầu vào ERD), **Câu hỏi còn mở** `Q-xx`.

## 2. Quy tắc bổ sung

Chờ nhóm đưa ra. Mỗi quy tắc một dòng, mã `WR-01`, `WR-02`…, kèm lý do và ví dụ đúng/sai nếu cần.

| Mã | Quy tắc | Lý do / ví dụ |
|---|---|---|
| | | |
