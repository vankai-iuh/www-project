# Handoff 2026-11-10 — Mai Văn Khai — Q-55, Q-56, mô tả sơ đồ Use Case, đề xuất tech stack

Phiên chiều 10/11, tiếp theo handoff `2026-11-10-mai-van-khai-hoan-thien-kich-ban.md`. Đây là "bước A" của kế hoạch: những việc làm được mà không cần họp nhóm. Các thay đổi đã commit (`ef14586`) và merge vào `main` qua PR #2. Bước C bắt đầu trên nhánh `uc-spec`.

## Đã làm

- **Q-55 (đã chốt)** (`scenario.md` GĐ8 bước 6): nếu tới giờ mở đặt món mà vẫn còn ô món trống (sau khi cơ cấu tự cập nhật theo Q-53), ca **vẫn mở**:
  - ô trống lấy món mặc định của thực đơn phục vụ (UC-27);
  - không có món mặc định thì ẩn slot, nhóm món giảm "số món được chọn" (nhóm không còn món nào thì ẩn luôn);
  - giá không đổi; hệ thống ghi lịch sử và báo F và A.
  - Có ví dụ "Tráng miệng thêm" ngày 02/11. Liên quan UC-27, UC-29, UC-32.
- **Q-56 (đã chốt)**, bảng chuyển trạng thái đơn hàng (`scenario.md` GĐ11): là bảng duy nhất, dùng để vẽ State Machine.
  - Ghi rõ trạng thái khởi đầu: đơn thường → `CLOSED`, đơn bổ sung → `PENDING_ACCEPTANCE`.
  - Thêm cột "Chuyển sang" cho cả 8 trạng thái.
  - Hủy phục vụ đột xuất (Q-37, UC-31) chỉ áp dụng cho đơn `CLOSED`; đơn bổ sung đang `PENDING_ACCEPTANCE` thì → `REJECTED` (lý do "ca bị hủy"); đã Xuất giao thì không hủy được nữa. Bảng ở GĐ10 và dòng Q-37 đã sửa cho khớp.
  - Claude tự thêm, **chờ nhóm xác nhận**: mốc 24 giờ khiếu nại tính từ **lần đầu** `COMPLETED`, đơn trở lại `COMPLETED` sau khiếu nại không mở lại thời hạn.
- **Q-57 (đề xuất, chưa chốt)**: vai trò vận hành quầy phát suất (UC-40) chưa có trong `actors.md` (xem mục *Vấn đề còn mở*).
- **Mô tả sơ đồ Use Case tổng quát** `analysis/use-case-diagram.md` (báo cáo 3.3.1, vẽ trong `design/vp/common.vpp`):
  - 10 actor, 8 generalization, 5 package, 40 UC (tên ngắn dạng động từ), 54 association.
  - Không dùng include/extend, kèm lý do.
  - Có bố cục gợi ý và bảng đối chiếu lỗi thường gặp.
  - Hai điểm thiết kế: (1) actor ngoài **Bộ hẹn giờ** thay cho "Hệ thống (tự động)"; (2) cây kế thừa *Người dùng* → Nhân viên DN → Trưởng bộ phận → Admin DN, và NCC – Quản lý kế thừa cả NCC – Bếp lẫn NCC – Giao hàng.
- **ADR-004 tech stack**, trạng thái **Đề xuất**:
  - Phương án đề xuất: Java 21, Spring Boot 3 (MVC + Thymeleaf, Security, Data JPA), MySQL 8, Flyway, Maven; OpenHTMLtoPDF, Apache POI, ZXing, Spring Mail.
  - Có so sánh với Jakarta EE và REST + SPA, cuối file có 4 câu hỏi để nhóm chốt.
- Bản văn xuôi `scenario-narrative.md` (§9, §14) đã cập nhật theo Q-55 và Q-56.

## File thay đổi

- `analysis/scenario.md` — GĐ8 (Q-55), GĐ10 (bảng hủy đột xuất), GĐ11 (bảng trạng thái đơn), mục 5 (Q-37 sửa, thêm Q-55, Q-56, Q-57), dòng đầu file (đã chốt Q-01 → Q-56, còn mở Q-57)
- `analysis/scenario-narrative.md` — §9 ô trống khi mở đặt món, §14 giới hạn hủy đột xuất
- `analysis/use-case-diagram.md` — **mới**, mô tả sơ đồ UC tổng quát cho VP
- `analysis/actors.md` — dòng "Hệ thống (tự động)" ghi chú vẽ thành actor "Bộ hẹn giờ"
- `analysis/report-outline.md` — mục 1.5 (trỏ ADR-004), mục 3.3.1 (trỏ file mô tả, trạng thái Đang viết)
- `docs/decisions/004-tech-stack.md` — **mới**, Đề xuất
- `CLAUDE.md` — mục Tech stack: chưa chốt, xem ADR-004
- `docs/STATUS.md`, `docs/progress.md`

## Quyết định mới

- Q-55, Q-56 (quy tắc nghiệp vụ, ghi trong `scenario.md` mục 5; không cần ADR).
- ADR-004 mới ở mức **Đề xuất**, chưa phải quyết định.

## Vấn đề còn mở

- **Q-57**: ai vận hành quầy phát suất? Đề xuất: Admin DN gán quyền **Phát suất** cho một tài khoản nhân viên (như gán Trưởng bộ phận, Q-50). Nếu chốt thì phải sửa `actors.md` (thêm vai trò), UC-04 (gán quyền), UC-40, và có thể thêm actor vào `use-case-diagram.md`.
- **Xác nhận quy tắc** "không mở lại 24 giờ khiếu nại" (ghi chú dưới bảng trạng thái đơn, GĐ11).
- **ADR-004** chờ nhóm chốt; 4 câu hỏi ở cuối file (giảng viên có bắt buộc Jakarta EE không, MySQL hay PostgreSQL, có ai quen React/Vue không, demo local hay deploy).

## Bước tiếp theo (cho người kế tiếp)

1. Mọi người `git pull` nhánh `main` (đã có kịch bản, 40 UC, Q-55/Q-56, mô tả sơ đồ UC, ADR-004 đề xuất).
2. Họp nhóm:
   - chốt Q-57, quy tắc "không mở lại 24 giờ khiếu nại" và ADR-004;
   - rà 40 UC, **phân công 5 nhóm** (cột "Phụ trách" trong `use-cases.md` và `STATUS.md`).
3. Một người vẽ sơ đồ UC tổng quát trong VP theo `analysis/use-case-diagram.md`, export `analysis/use-case-diagram.png`.
4. Bước C, trên nhánh `uc-spec` hoặc nhánh riêng từng người (`<tên>/<UC-xx>-mo-ta-ngan`): mỗi người `/elicit UC-xx` cho nhóm mình, ưu tiên UC mức Must (ADR-003). Nhóm 5 dùng bảng trạng thái đơn (Q-56) cho UC-34, UC-36 → UC-39.
