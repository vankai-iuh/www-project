# ADR-003: Phân mức MoSCoW chỉ áp dụng cho development

- **Ngày**: 2026-10-27
- **Người quyết định**: Mai Văn Khai (đại diện Nhóm 14)
- **Trạng thái**: Đã chốt. **Cập nhật bởi ADR-006** (13/11/2026): giai đoạn 1 còn 25 UC (23 Must, 2 Should: UC-21, UC-41), từ 13/11/2026 là 26 UC (thêm UC-42 mức Should, Q-61); 16 UC chuyển giai đoạn 2 và không đặc tả chi tiết trong báo cáo đợt này.

## Bối cảnh

Phạm vi gồm 40 UC, 9 vai trò, khoảng 10 máy trạng thái và 8 tác vụ theo lịch. Khối lượng code vượt khả năng của 5 thành viên trong một học kỳ, nhưng báo cáo đặc tả vẫn cần phản ánh đầy đủ nghiệp vụ.

## Quyết định

- Gán mức **Must / Should / Could** cho từng UC (cột "Ưu tiên (dev)" trong `analysis/use-cases.md`): 23 Must, 7 Should, 10 Could. _Cập nhật 2026-11-10: tách UC-03 → thêm UC-41 (Should), nay là 41 UC: 23 Must · 8 Should · 10 Could._
- Mức ưu tiên **chỉ dùng để xếp thứ tự code**. Đặc tả (Chương 3.3), Activity, Sequence, Class, ERD vẫn làm **đầy đủ và chi tiết cho cả 40 UC**.
- UC chưa code khi kết thúc dự án được trình bày ở **Chương 5 – Kết luận** (`analysis/conclusion.md`): mục Hạn chế (kèm cách thay thế tạm trong bản demo) và Hướng phát triển.

## Hệ quả

- Thiết kế (ERD, Class) phải bao phủ cả UC Should/Could, để sau này code thêm không phải sửa cấu trúc dữ liệu.
- Bản demo cần dữ liệu khởi tạo sẵn cho các UC Could chưa làm (vd danh mục Phường/Xã, loại bữa, mẫu hợp đồng của UC-09).
- Cột Code trong `use-cases.md` là nguồn để cập nhật bảng Hạn chế.
