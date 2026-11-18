# Handoff 2026-11-18, Mai Văn Khai: sơ đồ Activity, báo cáo 3.4, rà và sửa Class Diagram, ERD

Tiếp theo handoff `2026-11-17-mai-van-khai-bao-cao-chuong-1-3-1.md`. Chi tiết từng bước: `docs/progress.md` (các mục ngày 17/11 và 18/11). Nhánh đang làm: `khai/class-diagram-review` (tách từ `main` sau PR #12), commit `24d6b44`, đã push, PR #13 vào `main` chờ duyệt.

## Đã làm

- **Activity (đã merge, PR #12):** sửa thứ tự kiểm tra ở 15 action (nút quyết định đứng trước việc lưu), vòng lặp UC-22, nút quyết định ghi điều kiện và nhánh `true`/`false`, đầu mũi tên đủ hai cánh; AK-10 mới. Báo cáo mục 3.4 có 26 sơ đồ chia theo tác nhân (`insert_activity_diagrams.py`).
- **Class Diagram (nhánh này):**
  - Mô hình: kế thừa `UserAccount` (ba lớp con theo tác nhân) và `Organization` (lớp cha của `Company`, `Supplier`); `Department`; tài khoản trỏ tới chủ (chuẩn bị giai đoạn 2); `MealRegistration` nối `ServingMenu`, `Portion`.
  - Quan hệ nhiều–nhiều (câu hỏi 5 của `design/class/drawing-rules.md`): bỏ class `PortionItem` (ERD giữ bảng `portion_item`); `DefaultDish` là Association Class; `PriceListPackage` ◆ bản chép `MealPackage` (Q-84).
  - Bố cục: đường nối vuông góc không cắt class, nhãn multiplicity và tên quan hệ (tiếng Anh) ngoài khung và không đè đường khác, tam giác kế thừa ở lớp cha.
  - Kiểm tra mới: CK-10 đến CK-13. Hiện CK-01 đến CK-13 đạt.
- **ERD:** ánh xạ kế thừa (bảng `user_account` có `account_type`), Association Class, tên bảng nối ngắn; sắp thứ tự `CREATE TABLE` theo khóa ngoại (trước đây có khóa ngoại trỏ tới bảng tạo sau). 40 bảng; còn EK-09 (bảng `order`).
- **Nghiệp vụ:** Q-83 (đặt lại sau khi hủy tạo lượt mới), Q-84 (gói trong phiên bản là bản chép riêng) ghi vào `analysis/scenario.md`.
- **Tài liệu:** `design/class/giai-thich-class-diagram.md` (mới): mô tả 40 lớp, cách xác định và lý do của 58 quan hệ, phân tích quan hệ nhiều–nhiều.

## File thay đổi (nhánh này)

- `design/tools/domain_model.py`, `design/class/tools/gen_vp_class.py`, `design/database/tools/gen_erd.py`, `design/tools/check_diagrams.py`
- `design/class/*.png`, `design/vp/class.*`, `design/database/erd-*`, `design/database/schema.sql`
- `design/class/drawing-rules.md`, `design/class/giai-thich-class-diagram.md` (mới), `design/class-diagram.md`, `design/database/erd.md`, `design/review/2026-11-16-kiem-tra-so-do.md`
- `analysis/glossary.md`, `analysis/scenario.md`, `docs/progress.md`, `docs/STATUS.md`, file handoff này

## Quyết định mới

- Không có ADR mới. Các lựa chọn mô hình ghi trong `design/class/drawing-rules.md` (câu hỏi 3, 5, 11, 12 đã chốt) và DS-04.
- Q-83, Q-84 đã chốt (83/84 câu hỏi đã chốt).

## Vấn đề còn mở

- Mai Văn Khai review và duyệt Class Diagram, ERD ngày 19/11 qua PR #13 (https://github.com/vankai-iuh/www-project/pull/13).
- Đề nghị bổ sung vào `uc-specs.md`: BR-32.4 thêm vế "tính trên lượt chưa hủy" (Q-83). Chưa sửa đặc tả.
- ERD: EK-09 (đổi tên bảng `order`); ràng buộc "đúng một trong hai" của `meal_package.supplier_id` và `price_list_package_id` chưa thành CHECK (EK-05). Chưa chạy `schema.sql` trên MySQL thật.
- Activity còn lỗi 3 đến 6 của lần rà 17/11 (nút kết thúc đè đường đi ở UC-16, UC-18; mũi tên chung đường ở UC-32; mã nội bộ trong chữ; câu "lưu bản nháp" bị cắt) và thứ tự ngoại lệ 3.1 ở UC-17, UC-19.
- File `.gitattributes` (do hook graphify tạo) chưa commit; quyết có đưa vào repo không.

## Bước tiếp theo (cho người kế tiếp)

1. Đọc `design/class/giai-thich-class-diagram.md` và xem 5 ảnh `design/class/class-*.png`; duyệt hoặc ghi chỗ cần sửa.
2. Chạy lại khi sửa mô hình: `python3 design/class/tools/gen_vp_class.py`, `python3 design/database/tools/gen_erd.py`, `python3 design/tools/check_diagrams.py`.
3. Duyệt và merge PR #13; xóa các nhánh đã merge (`khai/report-3-1-khao-sat-nghiep-vu`, `khai/activity-fix-check-order`, `khai/report-3-4-activity`) để tránh tạo PR nhầm base.
4. Đưa Class Diagram vào báo cáo mục 3.5 và ERD vào 3.6.
