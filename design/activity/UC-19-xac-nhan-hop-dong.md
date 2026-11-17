# Activity: UC-19 Xác nhận hợp đồng

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-19 trong `analysis/uc/uc-specs.md` (ngày 17/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-19 Xác nhận hợp đồng, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-19-xac-nhan-hop-dong.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-19-xac-nhan-hop-dong"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (17/11/2026), chờ duyệt |

![UC-19 activity](UC-19-xac-nhan-hop-dong.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-19`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| ADMIN DOANH NGHIỆP | Dòng Actor: Admin doanh nghiệp |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | ADMIN DOANH NGHIỆP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | ADMIN DOANH NGHIỆP | Mở thông báo, hoặc mở "Hợp đồng". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị hợp đồng SENT: Phần A, Phần B và nút tải file PDF. | bước 2 |
| D3_1 | Decision Node | HỆ THỐNG | NCC đã thu hồi hoặc hủy hợp đồng, hoặc một Admin khác đã phản hồi, trước khi Admin phản hồi? | ngoại lệ 3.1 |
| E3_1 | Action | HỆ THỐNG | Thông báo "Hợp đồng không còn chờ xác nhận." | ngoại lệ 3.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 3.1 (kết thúc use case) |
| A3 | Action | ADMIN DOANH NGHIỆP | Kiểm tra nội dung, tải lên bản scan đã ký (tùy chọn) và bấm "Xác nhận hợp đồng". | bước 3 |
| A4 | Action | HỆ THỐNG | Kiểm tra file và thời hạn hợp đồng. | bước 4 (vế "kiểm tra") |
| D4_1 | Decision Node | HỆ THỐNG | File scan sai loại hoặc quá dung lượng? | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB." | ngoại lệ 4.1 |
| D4_2 | Decision Node | HỆ THỐNG | Ngày kết thúc của hợp đồng đã qua? | ngoại lệ 4.2 |
| E4_2 | Action | HỆ THỐNG | Thông báo "Hợp đồng đã quá ngày kết thúc. Vui lòng đề nghị nhà cung cấp lập lại." | ngoại lệ 4.2 |
| F2 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 4.2 (kết thúc use case) |
| A4_2 | Action | HỆ THỐNG | Lưu bản scan, người và thời điểm xác nhận. | bước 4 (vế còn lại) |
| A5 | Action | HỆ THỐNG | Vì ngày bắt đầu còn ở tương lai, hệ thống chuyển hợp đồng sang CONFIRMED, thông báo cho NCC và hiển thị: "Hợp đồng <số hợp đồng> đã được xác nhận, hiệu lực từ <ngày bắt đầu>." NCC nhận thông báo kèm câu "Bạn có thể thiết lập khung thực đơn ngay." | bước 5 |
| F3 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 5 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | D3_1 |  | luồng chính |
| D3_1 | E3_1 | true | ngoại lệ 3.1 ("Nếu NCC đã thu hồi hoặc hủy hợp đồng, hoặc một Admin khác đã phản hồi, trước khi Admin phản hồi (NFR-14)") |
| E3_1 | F1 |  | ngoại lệ 3.1 |
| D3_1 | A3 | false | phủ định ngoại lệ 3.1, đi tiếp luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | true | ngoại lệ 4.1 ("Nếu file scan sai loại hoặc quá dung lượng") |
| D4_1 | D4_2 | false | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| D4_2 | E4_2 | true | ngoại lệ 4.2 ("Nếu ngày kết thúc của hợp đồng đã qua") |
| E4_2 | F2 |  | ngoại lệ 4.2 |
| D4_2 | A4_2 | false | phủ định ngoại lệ 4.2, đi tiếp luồng chính |
| A4_2 | A5 |  | luồng chính |
| A5 | F3 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | Admin bấm "Từ chối" và nhập lý do. | Không vẽ |
| 3a.2 | Hệ thống chuyển hợp đồng sang `REJECTED` và gửi lý do cho NCC. Kết thúc use case. | Không vẽ |
| 5a.1 | Nếu ngày bắt đầu là hôm nay hoặc đã qua, hệ thống chuyển hợp đồng sang `ACTIVE` ngay và thông báo cho hai bên. Kết thúc use case. | Không vẽ |
| 3a.2.1 | Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do từ chối." và quay lại bước 3a.1. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
