# Handoff 2026-11-25, Mai Văn Khai: đợt 6 ca ăn, thực đơn phục vụ, thực đơn tuần (chế độ một phiên)

> Tiếp theo `2026-11-25-mai-van-khai-dot-5-bang-gia-hop-dong.md`. Nhánh `khai/dot-6-thuc-don` (từ `main` sau PR #17), ba commit `077b119`, `3fed5fe`, `6a11eda`, chưa push. Chi tiết ở `docs/progress.md` (hai mục mới nhất ngày 25/11).

## Đã làm

- Đổi quy trình phát triển: thêm chế độ một phiên (không dùng subagent) vào `/orchestrate` và đặt làm mặc định; chế độ theo đợt có agent vẫn dùng được khi gõ thêm "dùng agent" (ADR-008 cập nhật 25/11). Kiểm tra độc lập được thay bằng ma trận kiểm thử viết từ đặc tả trước khi code, bằng chứng chạy máy, hai lượt tự kiểm QA và Security tách khỏi lúc code.
- Đợt 6 theo chế độ mới, thiết kế `design/ui/dot-6-ca-an-thuc-don.md` (Mai Văn Khai xác nhận, chốt mục 8 như đề xuất), ma trận T6-01 đến T6-42:
  - Lượt 6a: UC-26 ca ăn, UC-27 thực đơn phục vụ (V15, `MenuSetupService`, 9 endpoint, 3 trang).
  - Lượt 6b: UC-29 thực đơn tuần (`WeeklyMenuService`, 8 endpoint, 2 trang: khởi tạo theo phiên bản bảng giá từng ngày, điền món, cảnh báo trùng món, công bố kèm email, "Cập nhật cấu hình mới nhất"); nối BR-16.13, BR-17.3, BR-17.5 vào `PriceListService`.
  - Tự kiểm QA tìm ra lỗi Major ở dữ liệu thử của `DishBankTests`, `MealPackageTests` (vi phạm ràng buộc V15), đã sửa. Tự kiểm Security: không có lỗi cần sửa.
- Kết quả: backend 230/230; `tsc`, lint, Vitest 112/112, build đạt; Playwright toàn bộ 104 đạt, 2 bỏ qua có chủ đích; đã xem ảnh bốn trang mới ở hai cỡ màn hình.

## File thay đổi

- `.claude/skills/orchestrate/SKILL.md`, `docs/decisions/008-quy-trinh-phat-trien-voi-agent.md`, `CLAUDE.md`: chế độ một phiên.
- `development/backend`: `V15__menu_setup_and_weekly_menu.sql`, `entity|repository|dto|service|controller/menu/**` (ca, thực đơn phục vụ, thực đơn tuần), `PriceListService`, `UserAccountRepository`, mẫu email `weekly-menu-published.html`, `weekly-menu-restructured.html`, test `menu/MenuFixture`, `MenuSetupTests`, `WeeklyMenuTests`, sửa `DishBankTests`, `MealPackageTests`.
- `development/frontend`: `src/features/menu/**` (api, `shift-schema`, `week`, các component khung thực đơn và lưới tuần), `contract-view.tsx`, `app/routes/supplier/{menu-setup-page,weekly-menus-page}.tsx`, `router.tsx`, `navigation.ts`, `schema.d.ts`, `e2e/{menu-helpers.ts,menu-setup.spec.ts,weekly-menu.spec.ts,responsive.spec.ts}`.
- `design/ui/dot-6-ca-an-thuc-don.md` (mới), `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql`, ảnh ERD 0 và 4, `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `docs/backlog-loi-nho.md`, `docs/STATUS.md`, `docs/progress.md`, file handoff này.

## Quyết định mới

- ADR-008 cập nhật 25/11/2026: chế độ một phiên là mặc định của `/orchestrate`; giữ chế độ theo đợt có agent.
- Thiết kế đợt 6 mục 8: `close_day_offset`; `shift_day` lưu bản chép ba mốc giờ; xóa mềm thực đơn phục vụ, `menu_cell.serving_menu_id`; câu 7.1 chỉ đếm ngày chưa mở; email công bố cho Admin doanh nghiệp và nhân viên. Chỗ mã làm khác thiết kế ở mục 11.

## Vấn đề còn mở

- Không có Q-xx mới.
- Phần của UC-29 hoãn sang đợt 7: tác vụ mở ca, lấp ô trống lúc mở (BR-29.9), mở ca ngay khi công bố muộn, email nhắc 17:00 Thứ Sáu và báo khi tới giờ mở mà chưa công bố (BR-29.4, BR-29.5). Đợt 6 coi "đã mở đặt món" là đã qua `open_at`.
- Năm mục backlog đợt 6 trong `docs/backlog-loi-nho.md` (đổi ô đúng lúc công bố, giới hạn `defaults`, thiếu test phiên bản chỉ đổi giá, `menu_cell_history` chưa có trong Class Diagram và ERD, Q-80 (1) màn hình ngừng món).
- Mục backlog đợt 3 "món mặc định của hợp đồng đã kết thúc vẫn được đếm" (quyết khi làm UC-27) chưa xử lý.
- Hướng dẫn tự code còn nợ UC-16 đến UC-19, UC-26, UC-27, UC-29.
- Kiểm tra của đợt 6 không độc lập; nên tự xem diff trước khi merge.

## Bước tiếp theo (cho người kế tiếp)

1. Mai Văn Khai xem diff, push nhánh (`git push -u origin khai/dot-6-thuc-don`) và mở pull request.
2. Mở phiên mới, `/start`.
3. `/orchestrate đợt 7` (UC-32 đặt món, UC-37 đơn theo ngày và giao hàng, UC-38 nhận hàng), gồm cả tác vụ mở ca, chốt đơn và phần UC-29 đã hoãn; kiểm hiệu năng NFR-04. Nên chia lượt vì đợt lớn.
