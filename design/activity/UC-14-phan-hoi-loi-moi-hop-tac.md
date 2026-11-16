# Activity: UC-14 Phản hồi lời mời hợp tác

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-14 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-14 Phản hồi lời mời hợp tác, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-14-phan-hoi-loi-moi-hop-tac.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-14-phan-hoi-loi-moi-hop-tac"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-14 activity](UC-14-phan-hoi-loi-moi-hop-tac.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-14`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NHÀ CUNG CẤP | Dòng Actor: NCC |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NHÀ CUNG CẤP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NHÀ CUNG CẤP | Mở "Lời mời hợp tác". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị danh sách lời mời (doanh nghiệp, ngày gửi, trạng thái). | bước 2 |
| A3 | Action | NHÀ CUNG CẤP | Chọn một lời mời. | bước 3 |
| A4 | Action | HỆ THỐNG | Hiển thị thông tin doanh nghiệp, người liên hệ, yêu cầu kèm theo, lời nhắn. Nếu lời mời đang SENT, hệ thống chuyển sang VIEWED. | bước 4 |
| A5 | Action | NHÀ CUNG CẤP | Sau khi trao đổi với doanh nghiệp ngoài hệ thống, NCC bấm "Chấp nhận". | bước 5 |
| D6_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.1 |
| E6_1 | Action | HỆ THỐNG | Thông báo "Lời mời đã bị hủy." | ngoại lệ 6.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 6.1 (kết thúc use case) |
| A6 | Action | HỆ THỐNG | Chuyển lời mời sang ACCEPTED, tạo quan hệ hợp tác, thông báo cho Admin doanh nghiệp và hiển thị nút "Gửi bảng giá". | bước 6 |
| F2 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 6 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | D6_1 |  | luồng chính |
| D6_1 | E6_1 | Lời mời đã bị hủy trước khi NCC phản hồi (doanh nghiệp hủy, hoặc doanh nghiệp bị khóa) | ngoại lệ 6.1 ("Nếu lời mời đã bị hủy trước khi NCC phản hồi (doanh nghiệp hủy, hoặc doanh nghiệp bị khóa)") |
| E6_1 | F1 |  | ngoại lệ 6.1 |
| D6_1 | A6 | Ngược lại | phủ định ngoại lệ 6.1, đi tiếp luồng chính |
| A6 | F2 |  | kết thúc luồng chính |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 5a.1 | NCC bấm "Từ chối" và nhập lý do. | Không vẽ |
| 5a.2 | Hệ thống chuyển lời mời sang `DECLINED` và gửi lý do cho Admin doanh nghiệp. Kết thúc use case. | Không vẽ |
| 5a.2.1 | Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do từ chối." và quay lại bước 5a.1. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
